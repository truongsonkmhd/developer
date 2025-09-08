package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.SupportDocumentDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.SupportDocument}.
 */
public interface SupportDocumentService {
    /**
     * Save a supportDocument.
     *
     * @param supportDocumentDTO the entity to save.
     * @return the persisted entity.
     */
    SupportDocumentDTO save(SupportDocumentDTO supportDocumentDTO);

    /**
     * Updates a supportDocument.
     *
     * @param supportDocumentDTO the entity to update.
     * @return the persisted entity.
     */
    SupportDocumentDTO update(SupportDocumentDTO supportDocumentDTO);

    /**
     * Partially updates a supportDocument.
     *
     * @param supportDocumentDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<SupportDocumentDTO> partialUpdate(SupportDocumentDTO supportDocumentDTO);

    /**
     * Get all the supportDocuments.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<SupportDocumentDTO> findAll(Pageable pageable);

    /**
     * Get the "id" supportDocument.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<SupportDocumentDTO> findOne(UUID id);

    /**
     * Delete the "id" supportDocument.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
