package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentAttachmentHistoryDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentAttachmentHistory}.
 */
public interface DocumentAttachmentHistoryService {
    /**
     * Save a documentAttachmentHistory.
     *
     * @param documentAttachmentHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentAttachmentHistoryDTO save(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO);

    /**
     * Updates a documentAttachmentHistory.
     *
     * @param documentAttachmentHistoryDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentAttachmentHistoryDTO update(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO);

    /**
     * Partially updates a documentAttachmentHistory.
     *
     * @param documentAttachmentHistoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentAttachmentHistoryDTO> partialUpdate(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO);

    /**
     * Get all the documentAttachmentHistories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentAttachmentHistoryDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentAttachmentHistory.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentAttachmentHistoryDTO> findOne(UUID id);

    /**
     * Delete the "id" documentAttachmentHistory.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
