package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.OriginCountryDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.OriginCountry}.
 */
public interface OriginCountryService {
    /**
     * Save a originCountry.
     *
     * @param originCountryDTO the entity to save.
     * @return the persisted entity.
     */
    OriginCountryDTO save(OriginCountryDTO originCountryDTO);

    /**
     * Updates a originCountry.
     *
     * @param originCountryDTO the entity to update.
     * @return the persisted entity.
     */
    OriginCountryDTO update(OriginCountryDTO originCountryDTO);

    /**
     * Partially updates a originCountry.
     *
     * @param originCountryDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<OriginCountryDTO> partialUpdate(OriginCountryDTO originCountryDTO);

    /**
     * Get all the originCountries.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<OriginCountryDTO> findAll(Pageable pageable);

    /**
     * Get the "id" originCountry.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<OriginCountryDTO> findOne(UUID id);

    /**
     * Delete the "id" originCountry.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
