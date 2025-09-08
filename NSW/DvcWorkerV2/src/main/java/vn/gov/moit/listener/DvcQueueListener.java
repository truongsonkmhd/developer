package vn.gov.moit.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import vn.gov.moit.constant.NswBackendConstant;
import vn.gov.moit.constant.QueueStatus;
import vn.gov.moit.constant.SuccessResponseMessage;
import vn.gov.moit.evenlop.common.response.Result;
import vn.gov.moit.service.DVCWorkerService;
import vn.gov.moit.service.DvcErrorHandlingStrategy;
import vn.gov.moit.service.MetricTracker;
import vn.gov.moit.service.RetryPolicyService;
import vn.gov.moit.service.dto.custom.request.MessageQueue;
import vn.gov.moit.service.dto.custom.request.SyncDVCHistoryDto;
import vn.gov.moit.service.dto.custom.response.DocumentSyncDvcDto;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.mail.MailService;

import java.text.MessageFormat;
import java.util.Map;

@Component
@Slf4j
public class DvcQueueListener {

    @Value("${back-end-util.base-url}")
    private String nswBackendUrl;

    @Value("${queue.max-retries:3}")
    private int maxRetries;

    @Value("${queue.retry-delay-base:5000}")
    private long retryDelayBase;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final CallApiUtil callApiUtil;
    private final DVCWorkerService dvcService;
    private final RabbitTemplate rabbitTemplate;
    private final MetricTracker metricTracker;
    private final RetryPolicyService retryPolicyService;
    private final MailService mailService;
    private final DvcErrorHandlingStrategy errorStrategy;

    static {
        OBJECT_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        OBJECT_MAPPER.registerModule(new JSR310Module());
    }

    public DvcQueueListener(DVCWorkerService dvcService, RabbitTemplate rabbitTemplate,
                            CallApiUtil callApiUtil, MetricTracker metricTracker,
                            RetryPolicyService retryPolicyService, MailService mailService,
                            DvcErrorHandlingStrategy errorStrategy) {
        this.dvcService = dvcService;
        this.rabbitTemplate = rabbitTemplate;
        this.callApiUtil = callApiUtil;
        this.metricTracker = metricTracker;
        this.retryPolicyService = retryPolicyService;
        this.mailService = mailService;
        this.errorStrategy = errorStrategy;
    }

    @Async("dvcMessageProcessorExecutor")
    @RabbitListener(queues = "dvc_queue")
    public void processDvcQueueMessage(MessageQueue message, Message amqpMessage) {
        log.info("ĐÃ NHẬN ĐƯỢC MESSAGE HÀNG ĐỢI - queue: dvc_queue, nswCode: {}", message.getNswCode());
        metricTracker.incrementCounter("message.received");
        processMessage(message, amqpMessage, false, "dvc_queue");
    }

    @Async("dvcRetryProcessorExecutor")
    @RabbitListener(queues = "retry_queue")
    public void processRetryQueueMessage(MessageQueue message, Message amqpMessage) {
        log.info("ĐÃ NHẬN ĐƯỢC MESSAGE HÀNG ĐỢI - queue: retry_queue, nswCode: {}", message.getNswCode());
        metricTracker.incrementCounter("message.retry.received");
        processMessage(message, amqpMessage, true, "retry_queue");
    }

    @RabbitListener(queues = "dlq_queue")
    public void processDlqQueueMessage(MessageQueue message, Message amqpMessage) {
        log.info("ĐÃ NHẬN ĐƯỢC MESSAGE HÀNG ĐỢI - queue: dlq_queue - nswCode: {}, actionType: {}",
            message.getNswCode(), message.getSyncActionType());
        metricTracker.incrementCounter("message.dlq.received");

        saveSyncHistoryWithRetry(message, QueueStatus.Failed,
            "Đồng bộ thất bại sau khi thử lại tối đa", maxRetries, "dlq_queue");

        mailService.notifyAdmin(
            "Hồ sơ đồng bộ DVC thất bại cuối cùng",
            String.format("NSW Code: %s, Action: %s, Retry Count: %d",
                message.getNswCode(), message.getSyncActionType(), maxRetries)
        );

        log.info("ĐÃ GỬI THÔNG BÁO QUẢN TRỊ VIÊN - nswCode: {}", message.getNswCode());
    }

    private void processMessage(MessageQueue message, Message amqpMessage, boolean isRetry, String queueName) {
        final int retryCount = getRetryCount(amqpMessage);
        final String nswCode = message.getNswCode();

        log.info("BẮT ĐẦU XỬ LÝ MESSAGE - nswCode: {}, retryCount: {}, isRetry: {}",
            nswCode, retryCount, isRetry);

        try {
            // Xác thực tin nhắn
            if (!isValidMessage(message)) {
                metricTracker.incrementCounter("message.invalid");
                handleInvalidMessage(message, retryCount, "Dữ liệu message không hợp lệ", queueName);
                return;
            }

            // Lấy dữ liệu document
            DocumentSyncDvcDto documentOpt = fetchDocumentData(message);
            if (documentOpt == null) {
                metricTracker.incrementCounter("document.fetch.failed");
                handleInvalidMessage(message, retryCount, "Không thể lấy dữ liệu hồ sơ", queueName);
                return;
            }

            // Đồng bộ lên dịch vụ công BYT
            Result syncResult = dvcService.syncToDvc(documentOpt, message.getSyncActionType());

            // Phân tích kết quả
            handleSyncResult(message, syncResult, retryCount, queueName);

        } catch (Exception e) {
            metricTracker.incrementCounter("message.processing.error");
            log.error("LỖI TRONG QUÁ TRÌNH XỬ LÝ - nswCode: {}, retryCount: {}", nswCode, retryCount, e);

            boolean shouldRetry = retryPolicyService.shouldRetry(e, retryCount, maxRetries);
            handleProcessingError(message, e, retryCount, shouldRetry, queueName);
        }
    }

    private void handleSyncResult(MessageQueue message, Result syncResult, int retryCount, String queueName) {
        String nswCode = message.getNswCode();

        // phân tích lỗi và quyết định thử lại
        DvcErrorHandlingStrategy.RetryDecision decision =
            errorStrategy.analyzeError(syncResult, retryCount, maxRetries);

        String errorAnalysis = errorStrategy.getErrorAnalysis(syncResult);

        switch (decision) {
            case SUCCESS:
                metricTracker.incrementCounter("sync.success");
                log.info("ĐỒNG BỘ THÀNH CÔNG - nswCode: {}, retryCount: {}", nswCode, retryCount);
                saveSyncHistoryWithRetry(message, QueueStatus.Success, "Đồng bộ thành công", retryCount, queueName);
                break;

            case RETRY_WITH_DELAY:
                metricTracker.incrementCounter("sync.retry_scheduled");
                log.warn("LỊCH TRÌNH THỬ LẠI ĐỒNG BỘ - nswCode: {}, errorCode: {}, analysis: {}",
                    nswCode, syncResult.getCode(), errorAnalysis);

                sendToRetryQueueWithStrategy(message, retryCount);
                saveSyncHistoryWithRetry(message, QueueStatus.Retrying, errorAnalysis, retryCount, queueName);
                break;

            case NO_RETRY_SUCCESS:
                metricTracker.incrementCounter("sync.success_no_retry");
                log.info("THÀNH CÔNG KHÔNG CẦN THỬ LẠI - nswCode: {}, errorCode: {} (được coi là thành công)",
                    nswCode, syncResult.getCode());
                saveSyncHistoryWithRetry(message, QueueStatus.Success,
                    "Thành công (trường hợp đặc biệt): " + errorAnalysis, retryCount, queueName);
                break;

            case NO_RETRY_DLQ:
                metricTracker.incrementCounter("sync.failed_final");
                log.error("THẤT BẠI CUỐI CÙNG - nswCode: {}, errorCode: {}, analysis: {}",
                    nswCode, syncResult.getCode(), errorAnalysis);

                sendToDlq(message, errorAnalysis);
                // Lịch sử sẽ được lưu trong trình xử lý DLQ
                break;

            default:
                log.error("THỬ LẠI KHÔNG XÁC ĐỊNH - nswCode: {}, decision: {}", nswCode, decision);
                sendToDlq(message, "Lỗi logic xử lý: " + errorAnalysis);
                break;
        }
    }

    private void handleInvalidMessage(MessageQueue message, int retryCount, String errorMessage, String queueName) {
        log.error("MESSAGE KHÔNG HỢP LỆ - nswCode: {}, error: {}", message.getNswCode(), errorMessage);
        saveSyncHistoryWithRetry(message, QueueStatus.Failed, errorMessage, retryCount, queueName);
        sendToDlq(message, errorMessage);
    }

    private void handleProcessingError(MessageQueue message, Exception e, int retryCount, boolean shouldRetry, String queueName) {
        log.error("LỖI XỬ LÝ - nswCode: {}, retryCount: {}, shouldRetry: {}",
            message.getNswCode(), retryCount, shouldRetry, e);

        if (shouldRetry && retryCount < maxRetries) {
            sendToRetryQueue(message, retryCount);
            saveSyncHistoryWithRetry(message, QueueStatus.Retrying,
                "Lỗi xử lý: " + e.getMessage(), retryCount, queueName);
        } else {
            sendToDlq(message, "Lỗi xử lý cuối cùng: " + e.getMessage());
        }
    }

    private void saveSyncHistoryWithRetry(MessageQueue message, QueueStatus status,
                                          String errorMessage, int retryCount, String queueName) {
        try {
            saveSyncHistory(message, status, errorMessage, retryCount, queueName);
        } catch (Exception e) {
            log.error("LỖI LƯU LỊCH SỬ - nswCode: {}, status: {}",
                message.getNswCode(), status, e);
        }
    }

    private boolean isValidMessage(MessageQueue message) {
        return message != null &&
            message.getNswCode() != null &&
            !message.getNswCode().trim().isEmpty() &&
            message.getSyncActionType() != null;
    }

    private DocumentSyncDvcDto fetchDocumentData(MessageQueue message) {
        log.debug("ĐANG LẤY DỮ LIỆU HỒ SƠ - nswCode: {}", message.getNswCode());
        try {
            String apiUrl = NswBackendConstant.API_POST_DOCUMENT;
            DocumentSyncDvcDto documentDto = postOneDto(
                apiUrl,
                DocumentSyncDvcDto.class,
                HttpMethod.POST,
                null,
                Map.of("nswCode", message.getNswCode())
            );

            log.debug("ĐÃ LẤY ĐƯỢC DỮ LIỆU HỒ SƠ - nswCode: {}", message.getNswCode());
            return documentDto;

        } catch (Exception e) {
            log.error("LỖI KHI LẤY DỮ LIỆU HỒ SƠ - nswCode: {}", message.getNswCode(), e);
            return null;
        }
    }

    private void saveSyncHistory(MessageQueue message, QueueStatus status,
                                 String errorMessage, int retryCount, String queueName) {
        log.debug("ĐANG LƯU LỊCH SỬ - nswCode: {}, status: {}, retryCount: {}",
            message.getNswCode(), status, retryCount);
        try {
            SyncDVCHistoryDto dto = new SyncDVCHistoryDto();
            dto.setNswCode(message.getNswCode());
            dto.setSyncActionType(message.getSyncActionType());
            dto.setStatus(status);
            dto.setErrorMessage(errorMessage);
            dto.setRetryCount(retryCount);
            dto.setQueueName(queueName);

            String apiUrl = NswBackendConstant.API_POST_SYNC_HISTORY;
            Boolean result = this.postOneDto(
                apiUrl,
                Boolean.class,
                HttpMethod.POST,
                dto,
                null
            );

            if (Boolean.TRUE.equals(result)) {
                log.debug("ĐÃ LƯU LỊCH SỬ - nswCode: {}, status: {}", message.getNswCode(), status);
            } else {
                throw new RuntimeException("API trả về false");
            }

        } catch (Exception e) {
            throw new RuntimeException("Lưu lịch sử đồng bộ thất bại: nsw_code=" + message.getNswCode(), e);
        }
    }

    private void sendToRetryQueueWithStrategy(MessageQueue message, int retryCount) {
        log.info("ĐANG GỬI VÀO HÀNG ĐỢI RETRY - nswCode: {}, newRetryCount: {}",
            message.getNswCode(), retryCount + 1);

        long delay = errorStrategy.calculateRetryDelay(retryCount, retryDelayBase);

        rabbitTemplate.convertAndSend(
            "retry_exchange",
            "retry",
            message,
            m -> {
                m.getMessageProperties().setHeader("x-delay", delay);
                m.getMessageProperties().getHeaders().put("x-retry-count", retryCount + 1);
                return m;
            }
        );
        metricTracker.incrementCounter("message.retry.sent");
        log.debug("ĐÃ GỬI VÀO HÀNG ĐỢI RETRY - nswCode: {}, delay: {}ms",
            message.getNswCode(), delay);
    }

    private void sendToDlq(MessageQueue message, String errorMessage) {
        log.error("ĐANG GỬI VÀO HÀNG ĐỢI LỖI - nswCode: {}, reason: {}", message.getNswCode(), errorMessage);

        rabbitTemplate.convertAndSend(
            "dlx_exchange",
            "dlq",
            message,
            m -> {
                m.getMessageProperties().setHeader("x-error-message", errorMessage);
                m.getMessageProperties().setHeader("x-failed-at", System.currentTimeMillis());
                return m;
            }
        );
        metricTracker.incrementCounter("message.dlq.sent");
    }

    private Integer getRetryCount(Message message) {
        return (Integer) message.getMessageProperties().getHeaders().getOrDefault("x-retry-count", 0);
    }

    public <T, E> T postOneDto(String url, Class<T> tclass, HttpMethod method, E body,
                               Map<String, Object> requestParams, Object... params)
        throws InstantiationException, IllegalAccessException {
        StringBuilder builder = new StringBuilder();
        builder.append(nswBackendUrl);
        builder.append(url);
        SuccessResponseMessage responseMessage = callApiUtil.createRestTemplateService(
            createURL(builder.toString(), params), body, method, requestParams, SuccessResponseMessage.class
        );
        T result = OBJECT_MAPPER.convertValue(responseMessage.getData(), tclass);
        return result;
    }

    private void sendToRetryQueue(MessageQueue message, int retryCount) {
        log.info("ĐANG GỬI VÀO HÀNG ĐỢI RETRY - nswCode: {}, newRetryCount: {}",
            message.getNswCode(), retryCount + 1);

        rabbitTemplate.convertAndSend(
            "retry_exchange",
            "retry",
            message,
            m -> {
                long delay = retryDelayBase * (long) Math.pow(2, retryCount);
                m.getMessageProperties().setHeader("x-delay", delay);
                m.getMessageProperties().getHeaders().put("x-retry-count", retryCount + 1);
                return m;
            }
        );
        metricTracker.incrementCounter("message.retry.sent");
        log.debug("ĐÃ GỬI VÀO HÀNG ĐỢI RETRY - nswCode: {}, delay: {}ms", message.getNswCode(),
            retryDelayBase * (long) Math.pow(2, retryCount));
    }

    private String createURL(String restURL, Object... params) {
        return new MessageFormat(restURL).format(params);
    }
}
