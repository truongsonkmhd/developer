package vn.gov.moit.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentAttachmentHistory;

/**
 * Spring Data JPA repository for the DocumentAttachmentHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentAttachmentHistoryRepository extends JpaRepository<DocumentAttachmentHistory, UUID> {
    DocumentAttachmentHistory findByDocumentHistory_Id(UUID id);
}
