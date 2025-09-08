package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.LicenseNumberYearDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.LicenseNumberYear}.
 */
public interface LicenseNumberYearService {
    /**
     * Save a licenseNumberYear.
     *
     * @param licenseNumberYearDTO the entity to save.
     * @return the persisted entity.
     */
    LicenseNumberYearDTO save(LicenseNumberYearDTO licenseNumberYearDTO);

    /**
     * Updates a licenseNumberYear.
     *
     * @param licenseNumberYearDTO the entity to update.
     * @return the persisted entity.
     */
    LicenseNumberYearDTO update(LicenseNumberYearDTO licenseNumberYearDTO);

    /**
     * Partially updates a licenseNumberYear.
     *
     * @param licenseNumberYearDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<LicenseNumberYearDTO> partialUpdate(LicenseNumberYearDTO licenseNumberYearDTO);

    /**
     * Get all the licenseNumberYears.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<LicenseNumberYearDTO> findAll(Pageable pageable);

    /**
     * Get the "id" licenseNumberYear.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<LicenseNumberYearDTO> findOne(UUID id);

    /**
     * Delete the "id" licenseNumberYear.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
