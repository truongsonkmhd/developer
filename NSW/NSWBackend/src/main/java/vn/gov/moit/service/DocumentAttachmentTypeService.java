package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentAttachmentType}.
 */
public interface DocumentAttachmentTypeService {
    /**
     * Save a documentAttachmentType.
     *
     * @param documentAttachmentTypeDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentAttachmentTypeDTO save(DocumentAttachmentTypeDTO documentAttachmentTypeDTO);

    /**
     * Updates a documentAttachmentType.
     *
     * @param documentAttachmentTypeDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentAttachmentTypeDTO update(DocumentAttachmentTypeDTO documentAttachmentTypeDTO);

    /**
     * Partially updates a documentAttachmentType.
     *
     * @param documentAttachmentTypeDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentAttachmentTypeDTO> partialUpdate(DocumentAttachmentTypeDTO documentAttachmentTypeDTO);

    /**
     * Get all the documentAttachmentTypes.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentAttachmentTypeDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentAttachmentType.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentAttachmentTypeDTO> findOne(UUID id);

    /**
     * Delete the "id" documentAttachmentType.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
