package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.StepDocDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.StepDoc}.
 */
public interface StepDocService {
    /**
     * Save a stepDoc.
     *
     * @param stepDocDTO the entity to save.
     * @return the persisted entity.
     */
    StepDocDTO save(StepDocDTO stepDocDTO);

    /**
     * Updates a stepDoc.
     *
     * @param stepDocDTO the entity to update.
     * @return the persisted entity.
     */
    StepDocDTO update(StepDocDTO stepDocDTO);

    /**
     * Partially updates a stepDoc.
     *
     * @param stepDocDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<StepDocDTO> partialUpdate(StepDocDTO stepDocDTO);

    /**
     * Get all the stepDocs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<StepDocDTO> findAll(Pageable pageable);

    /**
     * Get all the stepDocs with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<StepDocDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" stepDoc.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<StepDocDTO> findOne(UUID id);

    /**
     * Delete the "id" stepDoc.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
