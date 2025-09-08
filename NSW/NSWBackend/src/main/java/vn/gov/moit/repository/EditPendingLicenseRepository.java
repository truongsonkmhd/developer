package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.EditPendingLicense;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@SuppressWarnings("unused")
@Repository
public interface EditPendingLicenseRepository extends JpaRepository<EditPendingLicense, UUID> {

    @Query("SELECT MAX(e.sttStep) FROM EditPendingLicense e WHERE e.requestEditLicense.id = :id")
    Integer findMaxSttExecutionByRequestEditLicense_Id(UUID id);

    List<EditPendingLicense> findByRequestEditLicense_Id(UUID id);

    @Query("SELECT e FROM EditPendingLicense e WHERE e.requestEditLicense.id = :id and e.sttStep = :sttStep")
    Optional<EditPendingLicense> findByRequestEditLicense_IdAndSttStep(UUID id, Integer sttStep);

}
