package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.ConfigBindingLicenseDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.ConfigBindingLicense}.
 */
public interface ConfigBindingLicenseService {
    /**
     * Save a configBindingLicense.
     *
     * @param configBindingLicenseDTO the entity to save.
     * @return the persisted entity.
     */
    ConfigBindingLicenseDTO save(ConfigBindingLicenseDTO configBindingLicenseDTO);

    /**
     * Updates a configBindingLicense.
     *
     * @param configBindingLicenseDTO the entity to update.
     * @return the persisted entity.
     */
    ConfigBindingLicenseDTO update(ConfigBindingLicenseDTO configBindingLicenseDTO);

    /**
     * Partially updates a configBindingLicense.
     *
     * @param configBindingLicenseDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ConfigBindingLicenseDTO> partialUpdate(ConfigBindingLicenseDTO configBindingLicenseDTO);

    /**
     * Get all the configBindingLicenses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ConfigBindingLicenseDTO> findAll(Pageable pageable);

    /**
     * Get the "id" configBindingLicense.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ConfigBindingLicenseDTO> findOne(UUID id);

    /**
     * Delete the "id" configBindingLicense.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
