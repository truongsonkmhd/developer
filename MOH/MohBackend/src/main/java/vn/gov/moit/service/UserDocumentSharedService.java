package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.UserDocumentSharedDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.UserDocumentShared}.
 */
public interface UserDocumentSharedService {
    /**
     * Save a userDocumentShared.
     *
     * @param userDocumentSharedDTO the entity to save.
     * @return the persisted entity.
     */
    UserDocumentSharedDTO save(UserDocumentSharedDTO userDocumentSharedDTO);

    /**
     * Updates a userDocumentShared.
     *
     * @param userDocumentSharedDTO the entity to update.
     * @return the persisted entity.
     */
    UserDocumentSharedDTO update(UserDocumentSharedDTO userDocumentSharedDTO);

    /**
     * Partially updates a userDocumentShared.
     *
     * @param userDocumentSharedDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<UserDocumentSharedDTO> partialUpdate(UserDocumentSharedDTO userDocumentSharedDTO);

    /**
     * Get all the userDocumentShareds.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<UserDocumentSharedDTO> findAll(Pageable pageable);

    /**
     * Get the "id" userDocumentShared.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<UserDocumentSharedDTO> findOne(UUID id);

    /**
     * Delete the "id" userDocumentShared.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
