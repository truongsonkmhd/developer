package vn.gov.moit.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.DocumentAttachmentType;

/**
 * Spring Data JPA repository for the DocumentAttachmentType entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DocumentAttachmentTypeRepository extends JpaRepository<DocumentAttachmentType, UUID> {

    Optional<DocumentAttachmentType> findByCode(String code);
}
