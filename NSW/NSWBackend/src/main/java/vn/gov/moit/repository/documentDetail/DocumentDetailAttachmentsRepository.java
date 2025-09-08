package vn.gov.moit.repository.documentDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.gov.moit.domain.DocumentDetailAttachments;

import java.util.List;
import java.util.UUID;

public interface DocumentDetailAttachmentsRepository extends JpaRepository<DocumentDetailAttachments, UUID> {
    List<DocumentDetailAttachments> findByOwnerId(Long ownerId);
}
