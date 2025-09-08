package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.LicenseHistoryDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.LicenseHistory}.
 */
public interface LicenseHistoryService {
    /**
     * Save a licenseHistory.
     *
     * @param licenseHistoryDTO the entity to save.
     * @return the persisted entity.
     */
    LicenseHistoryDTO save(LicenseHistoryDTO licenseHistoryDTO);

    /**
     * Updates a licenseHistory.
     *
     * @param licenseHistoryDTO the entity to update.
     * @return the persisted entity.
     */
    LicenseHistoryDTO update(LicenseHistoryDTO licenseHistoryDTO);

    /**
     * Partially updates a licenseHistory.
     *
     * @param licenseHistoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<LicenseHistoryDTO> partialUpdate(LicenseHistoryDTO licenseHistoryDTO);

    /**
     * Get all the licenseHistories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<LicenseHistoryDTO> findAll(Pageable pageable);

    /**
     * Get the "id" licenseHistory.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<LicenseHistoryDTO> findOne(UUID id);

    /**
     * Delete the "id" licenseHistory.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
