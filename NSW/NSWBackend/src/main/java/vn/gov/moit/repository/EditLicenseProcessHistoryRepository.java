package vn.gov.moit.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.EditLicenseProcessHistory;

import java.util.List;
import java.util.UUID;

@SuppressWarnings("unused")
@Repository
public interface EditLicenseProcessHistoryRepository extends JpaRepository<EditLicenseProcessHistory, UUID> {

    @Query("SELECT MAX(r.sttStep) FROM EditLicenseProcessHistory r WHERE r.requestEditLicense.id = :id")
    Integer findMaxSttExecutionByRequestEditLicense_Id(UUID id);

    List<EditLicenseProcessHistory> findByRequestEditLicense_Id(UUID requestEditLicenseId);

}
