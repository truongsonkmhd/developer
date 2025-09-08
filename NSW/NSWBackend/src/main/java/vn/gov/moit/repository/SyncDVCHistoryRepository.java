package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.SyncDVCHistory;
import vn.gov.moit.domain.enumeration.QueueStatus;

import java.util.List;
import java.util.UUID;

@Repository
public interface SyncDVCHistoryRepository extends JpaRepository<SyncDVCHistory, UUID> {
    List<SyncDVCHistory> findByStatusInOrderByCreateAtAsc(List<QueueStatus> statuses);
    List<SyncDVCHistory> findByNswCodeAndStatusInOrderByCreateAtAsc(String nswCode, List<QueueStatus> statuses);
}
