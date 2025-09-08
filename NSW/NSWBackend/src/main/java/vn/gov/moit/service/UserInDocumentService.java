package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.UserInDocumentDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.UserInDocument}.
 */
public interface UserInDocumentService {
    /**
     * Save a userInDocument.
     *
     * @param userInDocumentDTO the entity to save.
     * @return the persisted entity.
     */
    UserInDocumentDTO save(UserInDocumentDTO userInDocumentDTO);

    /**
     * Updates a userInDocument.
     *
     * @param userInDocumentDTO the entity to update.
     * @return the persisted entity.
     */
    UserInDocumentDTO update(UserInDocumentDTO userInDocumentDTO);

    /**
     * Partially updates a userInDocument.
     *
     * @param userInDocumentDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<UserInDocumentDTO> partialUpdate(UserInDocumentDTO userInDocumentDTO);

    /**
     * Get all the userInDocuments.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<UserInDocumentDTO> findAll(Pageable pageable);

    /**
     * Get the "id" userInDocument.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<UserInDocumentDTO> findOne(UUID id);

    /**
     * Delete the "id" userInDocument.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
