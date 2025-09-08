package vn.gov.moit.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.ProcessDocDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.ProcessDoc}.
 */
public interface ProcessDocService {
    /**
     * Save a processDoc.
     *
     * @param processDocDTO the entity to save.
     * @return the persisted entity.
     */
    ProcessDocDTO save(ProcessDocDTO processDocDTO);

    /**
     * Updates a processDoc.
     *
     * @param processDocDTO the entity to update.
     * @return the persisted entity.
     */
    ProcessDocDTO update(ProcessDocDTO processDocDTO);

    /**
     * Partially updates a processDoc.
     *
     * @param processDocDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ProcessDocDTO> partialUpdate(ProcessDocDTO processDocDTO);

    /**
     * Get all the processDocs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ProcessDocDTO> findAll(Pageable pageable);

    /**
     * Get all the ProcessDocDTO where Document is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<ProcessDocDTO> findAllWhereDocumentIsNull();
    /**
     * Get all the ProcessDocDTO where DocumentEditLicense is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<ProcessDocDTO> findAllWhereDocumentEditLicenseIsNull();
    /**
     * Get all the ProcessDocDTO where DocumentRetrieveLicense is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<ProcessDocDTO> findAllWhereDocumentRetrieveLicenseIsNull();

    /**
     * Get all the processDocs with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ProcessDocDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" processDoc.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ProcessDocDTO> findOne(UUID id);

    /**
     * Delete the "id" processDoc.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
