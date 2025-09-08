package vn.gov.moit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.RequestRetrieveLicense;

import java.util.List;
import java.util.UUID;

@SuppressWarnings("unused")
@Repository
public interface RequestRetrieveLicenseRepository extends JpaRepository<RequestRetrieveLicense, UUID> {

    @Query("SELECT MAX(r.sttExecution) FROM RequestRetrieveLicense r WHERE r.document.id = :documentId")
    Integer findMaxSttExecutionByDocument_Id(UUID documentId);

    @Query("SELECT r FROM RequestRetrieveLicense r WHERE r.document.id = :documentId AND r.status = RequestEditStatusEnum.ChoXuLy")
    RequestRetrieveLicense findByDocumentIdAndChoXuLy(UUID documentId);

    @Query("SELECT r FROM RequestRetrieveLicense r WHERE r.document.id = :documentId AND r.status = RequestEditStatusEnum.PheDuyet")
    RequestRetrieveLicense findByDocumentIdAndPheDuyet(UUID documentId);

    List<RequestRetrieveLicense> findByRequestUser_Id(UUID userId);
}
