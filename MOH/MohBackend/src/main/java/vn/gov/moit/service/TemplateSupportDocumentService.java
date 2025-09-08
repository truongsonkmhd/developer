package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.TemplateSupportDocumentDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.TemplateSupportDocument}.
 */
public interface TemplateSupportDocumentService {
    /**
     * Save a templateSupportDocument.
     *
     * @param templateSupportDocumentDTO the entity to save.
     * @return the persisted entity.
     */
    TemplateSupportDocumentDTO save(TemplateSupportDocumentDTO templateSupportDocumentDTO);

    /**
     * Updates a templateSupportDocument.
     *
     * @param templateSupportDocumentDTO the entity to update.
     * @return the persisted entity.
     */
    TemplateSupportDocumentDTO update(TemplateSupportDocumentDTO templateSupportDocumentDTO);

    /**
     * Partially updates a templateSupportDocument.
     *
     * @param templateSupportDocumentDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TemplateSupportDocumentDTO> partialUpdate(TemplateSupportDocumentDTO templateSupportDocumentDTO);

    /**
     * Get all the templateSupportDocuments.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<TemplateSupportDocumentDTO> findAll(Pageable pageable);

    /**
     * Get the "id" templateSupportDocument.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TemplateSupportDocumentDTO> findOne(UUID id);

    /**
     * Delete the "id" templateSupportDocument.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
