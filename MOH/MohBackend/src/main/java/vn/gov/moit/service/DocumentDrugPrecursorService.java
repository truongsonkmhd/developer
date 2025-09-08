package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentDrugPrecursorDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentDrugPrecursor}.
 */
public interface DocumentDrugPrecursorService {
    /**
     * Save a documentDrugPrecursor.
     *
     * @param documentDrugPrecursorDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentDrugPrecursorDTO save(DocumentDrugPrecursorDTO documentDrugPrecursorDTO);

    /**
     * Updates a documentDrugPrecursor.
     *
     * @param documentDrugPrecursorDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentDrugPrecursorDTO update(DocumentDrugPrecursorDTO documentDrugPrecursorDTO);

    /**
     * Partially updates a documentDrugPrecursor.
     *
     * @param documentDrugPrecursorDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentDrugPrecursorDTO> partialUpdate(DocumentDrugPrecursorDTO documentDrugPrecursorDTO);

    /**
     * Get all the documentDrugPrecursors.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentDrugPrecursorDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentDrugPrecursor.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentDrugPrecursorDTO> findOne(UUID id);

    /**
     * Delete the "id" documentDrugPrecursor.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
