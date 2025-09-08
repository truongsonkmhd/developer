package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentPaymentInfo;

/**
 * Spring Data JPA repository for the DocumentPaymentInfo entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentPaymentInfoRepository extends JpaRepository<DocumentPaymentInfo, UUID> {
    Optional<DocumentPaymentInfo> findOneByDocument_Id(UUID documentId);
}
