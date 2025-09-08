package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.StepStatusDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.StepStatus}.
 */
public interface StepStatusService {
    /**
     * Save a stepStatus.
     *
     * @param stepStatusDTO the entity to save.
     * @return the persisted entity.
     */
    StepStatusDTO save(StepStatusDTO stepStatusDTO);

    /**
     * Updates a stepStatus.
     *
     * @param stepStatusDTO the entity to update.
     * @return the persisted entity.
     */
    StepStatusDTO update(StepStatusDTO stepStatusDTO);

    /**
     * Partially updates a stepStatus.
     *
     * @param stepStatusDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<StepStatusDTO> partialUpdate(StepStatusDTO stepStatusDTO);

    /**
     * Get all the stepStatuses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<StepStatusDTO> findAll(Pageable pageable);

    /**
     * Get the "id" stepStatus.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<StepStatusDTO> findOne(UUID id);

    /**
     * Delete the "id" stepStatus.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
