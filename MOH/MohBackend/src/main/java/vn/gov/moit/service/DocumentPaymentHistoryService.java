package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentPaymentHistoryDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentPaymentHistory}.
 */
public interface DocumentPaymentHistoryService {
    /**
     * Save a documentPaymentHistory.
     *
     * @param documentPaymentHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentPaymentHistoryDTO save(DocumentPaymentHistoryDTO documentPaymentHistoryDTO);

    /**
     * Updates a documentPaymentHistory.
     *
     * @param documentPaymentHistoryDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentPaymentHistoryDTO update(DocumentPaymentHistoryDTO documentPaymentHistoryDTO);

    /**
     * Partially updates a documentPaymentHistory.
     *
     * @param documentPaymentHistoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentPaymentHistoryDTO> partialUpdate(DocumentPaymentHistoryDTO documentPaymentHistoryDTO);

    /**
     * Get all the documentPaymentHistories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentPaymentHistoryDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentPaymentHistory.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentPaymentHistoryDTO> findOne(UUID id);

    /**
     * Delete the "id" documentPaymentHistory.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
