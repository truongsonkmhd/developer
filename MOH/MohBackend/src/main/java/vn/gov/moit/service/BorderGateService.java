package vn.gov.moit.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.BorderGateDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.BorderGate}.
 */
public interface BorderGateService {
    /**
     * Save a borderGate.
     *
     * @param borderGateDTO the entity to save.
     * @return the persisted entity.
     */
    BorderGateDTO save(BorderGateDTO borderGateDTO);

    /**
     * Updates a borderGate.
     *
     * @param borderGateDTO the entity to update.
     * @return the persisted entity.
     */
    BorderGateDTO update(BorderGateDTO borderGateDTO);

    /**
     * Partially updates a borderGate.
     *
     * @param borderGateDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<BorderGateDTO> partialUpdate(BorderGateDTO borderGateDTO);

    /**
     * Get all the borderGates.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<BorderGateDTO> findAll(Pageable pageable);
    List<BorderGateDTO> getAll();

    /**
     * Get the "id" borderGate.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<BorderGateDTO> findOne(UUID id);

    /**
     * Delete the "id" borderGate.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
