package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentAttachment}.
 */
public interface DocumentAttachmentService {
    /**
     * Save a documentAttachment.
     *
     * @param documentAttachmentDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentAttachmentDTO save(DocumentAttachmentDTO documentAttachmentDTO);

    /**
     * Updates a documentAttachment.
     *
     * @param documentAttachmentDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentAttachmentDTO update(DocumentAttachmentDTO documentAttachmentDTO);

    /**
     * Partially updates a documentAttachment.
     *
     * @param documentAttachmentDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentAttachmentDTO> partialUpdate(DocumentAttachmentDTO documentAttachmentDTO);

    /**
     * Get all the documentAttachments.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentAttachmentDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentAttachment.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentAttachmentDTO> findOne(UUID id);

    /**
     * Delete the "id" documentAttachment.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
