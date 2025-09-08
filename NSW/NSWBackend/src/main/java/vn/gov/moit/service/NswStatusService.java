package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.NswStatusDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.NswStatus}.
 */
public interface NswStatusService {
    /**
     * Save a nswStatus.
     *
     * @param nswStatusDTO the entity to save.
     * @return the persisted entity.
     */
    NswStatusDTO save(NswStatusDTO nswStatusDTO);

    /**
     * Updates a nswStatus.
     *
     * @param nswStatusDTO the entity to update.
     * @return the persisted entity.
     */
    NswStatusDTO update(NswStatusDTO nswStatusDTO);

    /**
     * Partially updates a nswStatus.
     *
     * @param nswStatusDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<NswStatusDTO> partialUpdate(NswStatusDTO nswStatusDTO);

    /**
     * Get all the nswStatuses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<NswStatusDTO> findAll(Pageable pageable);

    /**
     * Get the "id" nswStatus.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<NswStatusDTO> findOne(UUID id);

    /**
     * Delete the "id" nswStatus.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
