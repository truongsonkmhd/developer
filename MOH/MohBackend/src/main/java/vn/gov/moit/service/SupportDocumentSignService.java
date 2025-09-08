package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.SupportDocumentSignDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.SupportDocumentSign}.
 */
public interface SupportDocumentSignService {
    /**
     * Save a supportDocumentSign.
     *
     * @param supportDocumentSignDTO the entity to save.
     * @return the persisted entity.
     */
    SupportDocumentSignDTO save(SupportDocumentSignDTO supportDocumentSignDTO);

    /**
     * Updates a supportDocumentSign.
     *
     * @param supportDocumentSignDTO the entity to update.
     * @return the persisted entity.
     */
    SupportDocumentSignDTO update(SupportDocumentSignDTO supportDocumentSignDTO);

    /**
     * Partially updates a supportDocumentSign.
     *
     * @param supportDocumentSignDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<SupportDocumentSignDTO> partialUpdate(SupportDocumentSignDTO supportDocumentSignDTO);

    /**
     * Get all the supportDocumentSigns.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<SupportDocumentSignDTO> findAll(Pageable pageable);

    /**
     * Get the "id" supportDocumentSign.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<SupportDocumentSignDTO> findOne(UUID id);

    /**
     * Delete the "id" supportDocumentSign.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
