package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.StepInProcessDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.StepInProcess}.
 */
public interface StepInProcessService {
    /**
     * Save a stepInProcess.
     *
     * @param stepInProcessDTO the entity to save.
     * @return the persisted entity.
     */
    StepInProcessDTO save(StepInProcessDTO stepInProcessDTO);

    /**
     * Updates a stepInProcess.
     *
     * @param stepInProcessDTO the entity to update.
     * @return the persisted entity.
     */
    StepInProcessDTO update(StepInProcessDTO stepInProcessDTO);

    /**
     * Partially updates a stepInProcess.
     *
     * @param stepInProcessDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<StepInProcessDTO> partialUpdate(StepInProcessDTO stepInProcessDTO);

    /**
     * Get all the stepInProcesses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<StepInProcessDTO> findAll(Pageable pageable);

    /**
     * Get all the stepInProcesses with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<StepInProcessDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" stepInProcess.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<StepInProcessDTO> findOne(UUID id);

    /**
     * Delete the "id" stepInProcess.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
