package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.LicenseDrugPrecursor}.
 */
public interface LicenseDrugPrecursorService {
    /**
     * Save a licenseDrugPrecursor.
     *
     * @param licenseDrugPrecursorDTO the entity to save.
     * @return the persisted entity.
     */
    LicenseDrugPrecursorDTO save(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO);

    /**
     * Updates a licenseDrugPrecursor.
     *
     * @param licenseDrugPrecursorDTO the entity to update.
     * @return the persisted entity.
     */
    LicenseDrugPrecursorDTO update(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO);

    /**
     * Partially updates a licenseDrugPrecursor.
     *
     * @param licenseDrugPrecursorDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<LicenseDrugPrecursorDTO> partialUpdate(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO);

    /**
     * Get all the licenseDrugPrecursors.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<LicenseDrugPrecursorDTO> findAll(Pageable pageable);

    /**
     * Get the "id" licenseDrugPrecursor.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<LicenseDrugPrecursorDTO> findOne(UUID id);

    /**
     * Delete the "id" licenseDrugPrecursor.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
