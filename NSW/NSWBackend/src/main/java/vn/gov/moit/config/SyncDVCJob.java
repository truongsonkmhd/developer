//package vn.gov.moit.config;
//
//
//import lombok.extern.log4j.Log4j2;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.scheduling.annotation.Scheduled;
//import vn.gov.moit.domain.SyncDVCHistory;
//import vn.gov.moit.domain.enumeration.QueueStatus;
//import vn.gov.moit.repository.SyncDVCHistoryRepository;
//import vn.gov.moit.service.dto.custom.request.MessageQueue;
//
//import java.time.Instant;
//import java.util.List;
//
////@Component
//@Log4j2
//public class SyncDVCJob {
//    private static final String MAIN_EXCHANGE = "main_exchange";
//    private static final String DVC_ROUTING_KEY = "dvc";
//    private static final int MAX_RETRIES = 5;
//
//    private SyncDVCHistoryRepository syncDVCHistoryRepository;
//
//    private RabbitTemplate rabbitTemplate;
//
//    public SyncDVCJob(SyncDVCHistoryRepository syncDVCHistoryRepository, RabbitTemplate rabbitTemplate) {
//        this.syncDVCHistoryRepository = syncDVCHistoryRepository;
//        this.rabbitTemplate = rabbitTemplate;
//    }
//
//
////    @Scheduled(cron = "0 0 8,20 * * *") // Chạy lúc 8h sáng và 8h tối
//    public void retryFailedMessages() {
//        List<SyncDVCHistory> histories = syncDVCHistoryRepository.findByStatusInOrderByCreateAtAsc(
//            List.of(QueueStatus.Failed));
//
//        for (SyncDVCHistory history : histories) {
//            if (history.getRetryCount() >= MAX_RETRIES) {
//                log.warn("Max retries reached for nsw_code={}", history.getNswCode());
//                continue;
//            }
//            try {
//                MessageQueue messageQueue = new MessageQueue(
//                    history.getNswCode(),
//                    null,
//                    null
//                );
//                rabbitTemplate.convertAndSend(MAIN_EXCHANGE, DVC_ROUTING_KEY, messageQueue);
//                log.info("Retry sending message to queue: nsw_code={}", history.getNswCode());
//            } catch (Exception e) {
//                log.error("Failed to retry message: nsw_code={}, error={}", history.getNswCode(), e.getMessage());
//                history.setStatus(QueueStatus.Failed);
//                history.setErrorMessage(e.getMessage());
//                history.setUpdateAt(Instant.now());
//                history.setRetryCount(history.getRetryCount() + 1);
//                syncDVCHistoryRepository.save(history);
//            }
//        }
//    }
//
//
//}
