package vn.gov.moit.repository;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.GiveBackRequest;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;

/**
 * Spring Data JPA repository for the GiveBackRequest entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GiveBackRequestRepository extends JpaRepository<GiveBackRequest, UUID> {
    Page<GiveBackRequest> findByDocumentIdAndProcesserId(UUID documentId, UUID processerId, Pageable pageable);

    long countByDocumentIdAndStatus(UUID documentId, GiveBackRequestStatusEnum status);
}
