package vn.gov.moit.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.LicenseDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.License}.
 */
public interface LicenseService {
    /**
     * Save a license.
     *
     * @param licenseDTO the entity to save.
     * @return the persisted entity.
     */
    LicenseDTO save(LicenseDTO licenseDTO);

    /**
     * Updates a license.
     *
     * @param licenseDTO the entity to update.
     * @return the persisted entity.
     */
    LicenseDTO update(LicenseDTO licenseDTO);

    /**
     * Partially updates a license.
     *
     * @param licenseDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<LicenseDTO> partialUpdate(LicenseDTO licenseDTO);

    /**
     * Get all the licenses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<LicenseDTO> findAll(Pageable pageable);

    /**
     * Get all the LicenseDTO where Document is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<LicenseDTO> findAllWhereDocumentIsNull();

    /**
     * Get the "id" license.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<LicenseDTO> findOne(UUID id);

    /**
     * Delete the "id" license.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
