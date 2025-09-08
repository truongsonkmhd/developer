package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentPaymentHistory;
import vn.gov.moit.domain.DocumentPaymentInfo;

/**
 * Spring Data JPA repository for the DocumentPaymentHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentPaymentHistoryRepository extends JpaRepository<DocumentPaymentHistory, UUID> {
    List<DocumentPaymentHistory> findAllByDocumentPaymentInfo_Id(UUID documentPaymentInfoId);

    Optional<DocumentPaymentHistory> findFirstByDocumentPaymentInfo_IdAndIsNSWOrderByActionTimeDesc(
        UUID documentPaymentInfoId,
        boolean isNSW
    );

    Optional<DocumentPaymentHistory> findByDocumentPaymentInfo(DocumentPaymentInfo documentPaymentInfo);
}
