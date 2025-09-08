package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentHistoryDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentHistory}.
 */
public interface DocumentHistoryService {
    /**
     * Save a documentHistory.
     *
     * @param documentHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentHistoryDTO save(DocumentHistoryDTO documentHistoryDTO);

    /**
     * Updates a documentHistory.
     *
     * @param documentHistoryDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentHistoryDTO update(DocumentHistoryDTO documentHistoryDTO);

    /**
     * Partially updates a documentHistory.
     *
     * @param documentHistoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentHistoryDTO> partialUpdate(DocumentHistoryDTO documentHistoryDTO);

    /**
     * Get all the documentHistories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentHistoryDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentHistory.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentHistoryDTO> findOne(UUID id);

    /**
     * Delete the "id" documentHistory.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
