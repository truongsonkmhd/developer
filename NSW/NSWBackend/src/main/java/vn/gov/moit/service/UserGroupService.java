package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.UserGroupDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.UserGroup}.
 */
public interface UserGroupService {
    /**
     * Save a userGroup.
     *
     * @param userGroupDTO the entity to save.
     * @return the persisted entity.
     */
    UserGroupDTO save(UserGroupDTO userGroupDTO);

    /**
     * Updates a userGroup.
     *
     * @param userGroupDTO the entity to update.
     * @return the persisted entity.
     */
    UserGroupDTO update(UserGroupDTO userGroupDTO);

    /**
     * Partially updates a userGroup.
     *
     * @param userGroupDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<UserGroupDTO> partialUpdate(UserGroupDTO userGroupDTO);

    /**
     * Get all the userGroups.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<UserGroupDTO> findAll(Pageable pageable);

    /**
     * Get the "id" userGroup.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<UserGroupDTO> findOne(UUID id);

    /**
     * Delete the "id" userGroup.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
