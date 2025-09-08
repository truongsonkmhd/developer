package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DrugPrecursorDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DrugPrecursor}.
 */
public interface DrugPrecursorService {
    /**
     * Save a drugPrecursor.
     *
     * @param drugPrecursorDTO the entity to save.
     * @return the persisted entity.
     */
    DrugPrecursorDTO save(DrugPrecursorDTO drugPrecursorDTO);

    /**
     * Updates a drugPrecursor.
     *
     * @param drugPrecursorDTO the entity to update.
     * @return the persisted entity.
     */
    DrugPrecursorDTO update(DrugPrecursorDTO drugPrecursorDTO);

    /**
     * Partially updates a drugPrecursor.
     *
     * @param drugPrecursorDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DrugPrecursorDTO> partialUpdate(DrugPrecursorDTO drugPrecursorDTO);

    /**
     * Get all the drugPrecursors.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DrugPrecursorDTO> findAll(Pageable pageable);

    /**
     * Get the "id" drugPrecursor.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DrugPrecursorDTO> findOne(UUID id);

    /**
     * Delete the "id" drugPrecursor.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
