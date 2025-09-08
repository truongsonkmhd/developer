package vn.gov.moit.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.RetrieveLicenseProcessHistory;

import java.util.List;
import java.util.UUID;

@SuppressWarnings("unused")
@Repository
public interface RetrieveLicenseProcessHistoryRepository extends JpaRepository<RetrieveLicenseProcessHistory, UUID> {
    @Query("SELECT MAX(r.sttStep) FROM RetrieveLicenseProcessHistory r WHERE r.requestRetrieveLicense.id = :id")
    Integer findMaxSttExecutionByRequestRetrieveLicense_Id(UUID id);

    List<RetrieveLicenseProcessHistory> findByRequestRetrieveLicense_Id(UUID requestRetrieveLicenseId);
}
