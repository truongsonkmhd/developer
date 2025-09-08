package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.GiveBackRequestDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.GiveBackRequest}.
 */
public interface GiveBackRequestService {
    /**
     * Save a giveBackRequest.
     *
     * @param giveBackRequestDTO the entity to save.
     * @return the persisted entity.
     */
    GiveBackRequestDTO save(GiveBackRequestDTO giveBackRequestDTO);

    /**
     * Updates a giveBackRequest.
     *
     * @param giveBackRequestDTO the entity to update.
     * @return the persisted entity.
     */
    GiveBackRequestDTO update(GiveBackRequestDTO giveBackRequestDTO);

    /**
     * Partially updates a giveBackRequest.
     *
     * @param giveBackRequestDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<GiveBackRequestDTO> partialUpdate(GiveBackRequestDTO giveBackRequestDTO);

    /**
     * Get all the giveBackRequests.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<GiveBackRequestDTO> findAll(Pageable pageable);

    /**
     * Get the "id" giveBackRequest.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<GiveBackRequestDTO> findOne(UUID id);

    /**
     * Delete the "id" giveBackRequest.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
