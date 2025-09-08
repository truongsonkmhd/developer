package vn.gov.moit.service.custom.dvc;

import lombok.extern.log4j.Log4j2;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import vn.gov.moit.constant.ErrorSynDvc;
import vn.gov.moit.domain.SyncDVCHistory;
import vn.gov.moit.domain.enumeration.QueueStatus;
import vn.gov.moit.domain.enumeration.SyncActionType;
import vn.gov.moit.repository.SyncDVCHistoryRepository;
import vn.gov.moit.service.dto.custom.request.MessageQueue;

import java.time.Instant;

@Service
@Log4j2
public class QueueService {

    @Value("${queue.main_exchange}")
    private String MAIN_EXCHANGE;
    @Value("${queue.dvc}")
    private String DVC_ROUTING_KEY = "dvc";

    private final RabbitTemplate rabbitTemplate;

    private final SyncDVCHistoryRepository syncDVCHistoryRepository;

    public QueueService(RabbitTemplate rabbitTemplate, SyncDVCHistoryRepository syncDVCHistoryRepository) {
        this.rabbitTemplate = rabbitTemplate;
        this.syncDVCHistoryRepository = syncDVCHistoryRepository;
    }

    @Async
    public void sendMessageToQueue(String nswCode, SyncActionType syncAction) {
        QueueStatus status;
        String errorMessage = null;
        try {
            MessageQueue messageQueue = new MessageQueue(nswCode, syncAction);
            rabbitTemplate.convertAndSend(MAIN_EXCHANGE, DVC_ROUTING_KEY, messageQueue);
            status = QueueStatus.Sent;
        } catch (Exception e) {
            status = QueueStatus.Failed;
            errorMessage = ErrorSynDvc.SEND_ERROR.getValue();
            log.error("Failed to send message to queue for nswCode {}: {}", nswCode, e.getMessage(), e);
        }
        syncDVCHistoryRepository.save(buildSyncHistory(nswCode, syncAction, status, errorMessage));
    }

    private SyncDVCHistory buildSyncHistory(String nswCode, SyncActionType syncAction, QueueStatus status, String errorMessage) {
        SyncDVCHistory history = new SyncDVCHistory();
        history.setNswCode(nswCode);
        history.setSyncActionType(syncAction);
        history.setStatus(status);
        history.setCreateAt(Instant.now());
        history.setUpdateAt(Instant.now());
        history.setQueueName("dvc_queue");
        history.setErrorMessage(errorMessage);
        return history;
    }

}
