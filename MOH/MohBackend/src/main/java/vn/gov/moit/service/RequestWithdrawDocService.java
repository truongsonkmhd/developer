package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.RequestWithdrawDocDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.RequestWithdrawDoc}.
 */
public interface RequestWithdrawDocService {
    /**
     * Save a requestWithdrawDoc.
     *
     * @param requestWithdrawDocDTO the entity to save.
     * @return the persisted entity.
     */
    RequestWithdrawDocDTO save(RequestWithdrawDocDTO requestWithdrawDocDTO);

    /**
     * Updates a requestWithdrawDoc.
     *
     * @param requestWithdrawDocDTO the entity to update.
     * @return the persisted entity.
     */
    RequestWithdrawDocDTO update(RequestWithdrawDocDTO requestWithdrawDocDTO);

    /**
     * Partially updates a requestWithdrawDoc.
     *
     * @param requestWithdrawDocDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<RequestWithdrawDocDTO> partialUpdate(RequestWithdrawDocDTO requestWithdrawDocDTO);

    /**
     * Get all the requestWithdrawDocs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<RequestWithdrawDocDTO> findAll(Pageable pageable);

    /**
     * Get the "id" requestWithdrawDoc.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<RequestWithdrawDocDTO> findOne(UUID id);

    /**
     * Delete the "id" requestWithdrawDoc.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
