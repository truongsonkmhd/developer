package vn.gov.moit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import vn.gov.moit.domain.TemplateSupportDocument;

/**
 * Spring Data JPA repository for the TemplateSupportDocument entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TemplateSupportDocumentRepository extends JpaRepository<TemplateSupportDocument, UUID> {
    List<TemplateSupportDocument> findAllByIsActivated(boolean isActivated);

    List<TemplateSupportDocument> findAllByDocumentTypeCodeAndIsActivated(String documentTypeCode, boolean isActivated);

    Optional<TemplateSupportDocument> findOneByCode(String code);
}
