package vn.gov.moit.web.rest.custom.dvc;

import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.domain.SyncDVCHistory;
import vn.gov.moit.domain.enumeration.QueueStatus;
import vn.gov.moit.repository.SyncDVCHistoryRepository;
import vn.gov.moit.service.custom.dvc.SyncDVCService;
import vn.gov.moit.service.dto.custom.request.dvc.SyncDVCHistoryDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/nsw/sync")
@Log4j2
public class DocumentSyncDvcNswController {

    private final SyncDVCService syncDVCService;

    private final SyncDVCHistoryRepository syncDVCHistoryRepository;

    public DocumentSyncDvcNswController(SyncDVCService syncDVCService, SyncDVCHistoryRepository syncDVCHistoryRepository) {
        this.syncDVCService = syncDVCService;
        this.syncDVCHistoryRepository = syncDVCHistoryRepository;
    }

    @PostMapping("/document")
    public ResponseEntity<IResponseMessage> getDocumentByNswCode(
        @RequestParam("nswCode") String nswCode) {
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(syncDVCService.getDocumentByNswCode(nswCode)));
    }

    @PostMapping("/history")
    public ResponseEntity<IResponseMessage> saveSyncHistory(@RequestBody SyncDVCHistoryDto dto) {
        try {
            SyncDVCHistory history = new SyncDVCHistory();
            history.setId(UUID.randomUUID());
            history.setNswCode(dto.getNswCode());
            history.setSyncActionType(dto.getSyncActionType());
            history.setQueueName(dto.getQueueName());
            history.setStatus(dto.getStatus());
            history.setErrorMessage(dto.getErrorMessage());
            history.setRetryCount(dto.getRetryCount());
            history.setCreateAt(Instant.now());
            history.setUpdateAt(Instant.now());
            syncDVCHistoryRepository.save(history);
            return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(true));
        } catch (Exception e) {
            log.error("Error saving sync history: nsw_code={}, error={}", dto.getNswCode(), e.getMessage());
            return ResponseEntity.status(500).body(SuccessResponseMessage.LoadedSuccess(false));
        }
    }

    @PostMapping("/check-status")
    public ResponseEntity<Boolean> checkSyncStatus(@RequestParam("nswCode") String nswCode) {
        List<SyncDVCHistory> pendingHistories = syncDVCHistoryRepository.findByNswCodeAndStatusInOrderByCreateAtAsc(
            nswCode, List.of(QueueStatus.Pending, QueueStatus.Processing));
        boolean canProcess = pendingHistories.isEmpty();
        log.info("Check sync status for nsw_code={}: canProcess={}", nswCode, canProcess);
        return ResponseEntity.ok(canProcess);
    }

}
