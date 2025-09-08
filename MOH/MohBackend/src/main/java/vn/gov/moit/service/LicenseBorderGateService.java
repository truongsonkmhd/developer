package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.LicenseBorderGate}.
 */
public interface LicenseBorderGateService {
    /**
     * Save a licenseBorderGate.
     *
     * @param licenseBorderGateDTO the entity to save.
     * @return the persisted entity.
     */
    LicenseBorderGateDTO save(LicenseBorderGateDTO licenseBorderGateDTO);

    /**
     * Updates a licenseBorderGate.
     *
     * @param licenseBorderGateDTO the entity to update.
     * @return the persisted entity.
     */
    LicenseBorderGateDTO update(LicenseBorderGateDTO licenseBorderGateDTO);

    /**
     * Partially updates a licenseBorderGate.
     *
     * @param licenseBorderGateDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<LicenseBorderGateDTO> partialUpdate(LicenseBorderGateDTO licenseBorderGateDTO);

    /**
     * Get all the licenseBorderGates.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<LicenseBorderGateDTO> findAll(Pageable pageable);

    /**
     * Get the "id" licenseBorderGate.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<LicenseBorderGateDTO> findOne(UUID id);

    /**
     * Delete the "id" licenseBorderGate.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
