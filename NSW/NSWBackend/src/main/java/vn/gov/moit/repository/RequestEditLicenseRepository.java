package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.RequestEditLicense;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@SuppressWarnings("unused")
@Repository
public interface RequestEditLicenseRepository extends JpaRepository<RequestEditLicense, UUID> {

    @Query("SELECT MAX(r.sttExecution) FROM RequestEditLicense r WHERE r.document.id = :documentId")
    Integer findMaxSttExecutionByDocument_Id(UUID documentId);

    @Query("SELECT r FROM RequestEditLicense r WHERE r.document.id = :documentId AND r.status = RequestEditStatusEnum.ChoXuLy")
    RequestEditLicense findByDocumentIdAndChoXuLy(UUID documentId);

    @Query("SELECT r FROM RequestEditLicense r WHERE r.document.id = :documentId AND r.status = RequestEditStatusEnum.PheDuyet ORDER BY r.sttExecution DESC LIMIT 1")
    RequestEditLicense findHighestApprovedByDocument_Id(UUID documentId);

    List<RequestEditLicense> findByRequestUser_Id(UUID userId);

    Optional<RequestEditLicense> findByDocument_IdAndStatus(UUID documentId, RequestEditStatusEnum status);
}
