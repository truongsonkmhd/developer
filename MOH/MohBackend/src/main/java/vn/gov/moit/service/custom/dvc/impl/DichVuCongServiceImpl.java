package vn.gov.moit.service.custom.dvc.impl;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.dvc.DocumentQueue;
import vn.gov.moit.domain.enumeration.QueueStatus;
import vn.gov.moit.repository.dvc.DocumentQueueRepository;
import vn.gov.moit.service.custom.dvc.DichVuCongService;
import vn.gov.moit.service.dto.custom.request.dvc.DinhDanhCHS;
import vn.gov.moit.service.dto.custom.request.dvc.DongBoHoSoMC;
import vn.gov.moit.service.dto.custom.request.dvc.KetNoiCSDL;
import vn.gov.moit.service.mapper.custom.dvc.DongBoHoSoMCMapper;

@Service
public class DichVuCongServiceImpl implements DichVuCongService {

    private static final Logger logger = LoggerFactory.getLogger(DichVuCongServiceImpl.class);
    private static final String DVC_QUEUE = "dvc_queue";
    private static final String RETRY_QUEUE = "retry_queue";
    private static final String DLQ_QUEUE = "dlq_queue";
    private static final int MAX_RETRIES = 5;

    private final DongBoHoSoMCMapper dongBoHoSoMCMapper;
    private final RabbitTemplate rabbitTemplate;
    private final DocumentQueueRepository documentQueueRepository;

    public DichVuCongServiceImpl(
        DongBoHoSoMCMapper dongBoHoSoMCMapper,
        RabbitTemplate rabbitTemplate,
        DocumentQueueRepository documentQueueRepository
    ) {
        this.dongBoHoSoMCMapper = dongBoHoSoMCMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.documentQueueRepository = documentQueueRepository;
    }

    @Override
    @Transactional
    public void queueForDVC(Document document) {
        DongBoHoSoMC dongBoHoSoMC = dongBoHoSoMCMapper.toDongBoHoSoMC(document);

        DinhDanhCHS dinhDanhCHS = new DinhDanhCHS();
        dinhDanhCHS.setLoaiDinhDanh("3");
        dinhDanhCHS.setSoDinhDanh(document.getCompanyCode());
        dongBoHoSoMC.setDinhDanhCHS(Collections.singletonList(dinhDanhCHS));

        KetNoiCSDL ketNoiCSDL = new KetNoiCSDL();
        ketNoiCSDL.setMaCSDL("7");
        dongBoHoSoMC.setDsKetNoiCSDL(Collections.singletonList(ketNoiCSDL));

        DocumentQueue documentQueue = new DocumentQueue();
        documentQueue.setDocumentId(document.getId());
        documentQueue.setStatus(QueueStatus.PENDING);
        documentQueue.setRetryCount(0);
        documentQueue.setNswCode(document.getNswCode());
        documentQueueRepository.save(documentQueue);

        // đẩy vào hàng đợi
        rabbitTemplate.convertAndSend(DVC_QUEUE, dongBoHoSoMC);

        logger.info("Đã đẩy hồ sơ mã {} vào hàng đợi {}", document.getNswCode(), DVC_QUEUE);
    }

//    @RabbitListener(queues = DVC_QUEUE)
    @CircuitBreaker(name = "dvcService", fallbackMethod = "fallbackPushToDVC")
    public void processDVCQueue(DongBoHoSoMC message) {
        if (message == null || message.getMaHoSo() == null) {
            logger.error("Bản tin không hợp lệ: {}", message);
            return;
        }

        try {
            boolean success = pushToDVC(message);
            if (success) {
                updateDocumentQueueStatus(message.getMaHoSo(), QueueStatus.SUCCESS, null);
                logger.info("Đã đẩy thành công hồ sơ mã {} tới DVC", message.getMaHoSo());
            } else {
                handleFailure(message, "Lỗi không xác định từ DVC");
            }
        } catch (Exception e) {
            handleFailure(message, e.getMessage());
        }
    }

    @Transactional
    public void handleFailure(DongBoHoSoMC message, String errorMessage) {
        DocumentQueue documentQueue = documentQueueRepository.findByNswCode(message.getMaHoSo());
        if (documentQueue == null) {
            logger.error("Không tìm thấy DocumentQueue cho mã hồ sơ {}", message.getMaHoSo());
            return;
        }
        documentQueue.setRetryCount(documentQueue.getRetryCount() + 1);
        documentQueue.setErrorMessage(errorMessage);
        if (documentQueue.getRetryCount() < MAX_RETRIES) {
            documentQueue.setStatus(QueueStatus.PENDING);
            rabbitTemplate.convertAndSend(RETRY_QUEUE, message, m -> {
                m.getMessageProperties().setDelayLong(calculateDelay(documentQueue.getRetryCount()));
                return m;
            });
            logger.warn("Đang thử lại tài liệu {}, thử {}", message.getMaHoSo(), documentQueue.getRetryCount());
        } else {
            documentQueue.setStatus(QueueStatus.FAILED);
            rabbitTemplate.convertAndSend(DLQ_QUEUE, message);
            sendFailureNotification(message.getMaHoSo(), errorMessage);
            logger.error("Hồ sơ {} đã được chuyển vào DLQ sau {} lần thử: {}", message.getMaHoSo(), MAX_RETRIES, errorMessage);
        }
        documentQueueRepository.save(documentQueue);
    }

    @Transactional
    public void updateDocumentQueueStatus(String nswCode, QueueStatus status, String errorMessage) {
        DocumentQueue documentQueue = documentQueueRepository.findByNswCode(nswCode);
        if (documentQueue == null) {
            logger.error("Không tìm thấy DocumentQueue cho mã hồ sơ {}", nswCode);
            return;
        }
        documentQueue.setStatus(status);
        documentQueue.setErrorMessage(errorMessage);
        documentQueueRepository.save(documentQueue);
    }

    private Long calculateDelay(int retryCount) {
        return (long) (Math.pow(5, retryCount) * 1000);
    }

    @Retry(name = "emailService", fallbackMethod = "emailFallback")
    private void sendFailureNotification(String maHoSo, String errorMessage) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo("hungdev04@gmail.com");
        mailMessage.setSubject("Thông báo: Hồ sơ thất bại khi đẩy lên DVC");
        mailMessage.setText(
            String.format(
                "Hồ sơ mã %s đã thất bại sau %d lần thử.\nLý do: %s\nVui lòng kiểm tra trong DLQ.",
                maHoSo,
                MAX_RETRIES,
                errorMessage
            )
        );
        //        mailSender.send(mailMessage);
        logger.info("Đã gửi email thông báo cho admin về hồ sơ thất bại {}", maHoSo);
    }

    private void emailFallback(String maHoSo, String errorMessage, Throwable t) {
        logger.error("Không thể gửi email cho hồ sơ {} sau các lần thử lại: {}", maHoSo, t.getMessage());
    }

    public void fallbackPushToDVC(DongBoHoSoMC message, Throwable t) {
        handleFailure(message, "Circuit breaker open or service unavailable: " + t.getMessage());
    }

    private boolean pushToDVC(DongBoHoSoMC dongBoHoSoMC) {
        return true;
    }
}
