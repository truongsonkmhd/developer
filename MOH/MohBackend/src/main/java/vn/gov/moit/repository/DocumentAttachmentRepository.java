package vn.gov.moit.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentAttachment;

/**
 * Spring Data JPA repository for the DocumentAttachment entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentAttachmentRepository extends JpaRepository<DocumentAttachment, UUID> {

    List<DocumentAttachment> findAllByDocument_Id(UUID documentId);
}
