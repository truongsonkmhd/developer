package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.RequestEditDocDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.RequestEditDoc}.
 */
public interface RequestEditDocService {
    /**
     * Save a requestEditDoc.
     *
     * @param requestEditDocDTO the entity to save.
     * @return the persisted entity.
     */
    RequestEditDocDTO save(RequestEditDocDTO requestEditDocDTO);

    /**
     * Updates a requestEditDoc.
     *
     * @param requestEditDocDTO the entity to update.
     * @return the persisted entity.
     */
    RequestEditDocDTO update(RequestEditDocDTO requestEditDocDTO);

    /**
     * Partially updates a requestEditDoc.
     *
     * @param requestEditDocDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<RequestEditDocDTO> partialUpdate(RequestEditDocDTO requestEditDocDTO);

    /**
     * Get all the requestEditDocs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<RequestEditDocDTO> findAll(Pageable pageable);

    /**
     * Get the "id" requestEditDoc.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<RequestEditDocDTO> findOne(UUID id);

    /**
     * Delete the "id" requestEditDoc.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
