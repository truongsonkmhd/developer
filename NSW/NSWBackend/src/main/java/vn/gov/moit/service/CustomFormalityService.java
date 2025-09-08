package vn.gov.moit.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.CustomFormalityDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.CustomFormality}.
 */
public interface CustomFormalityService {
    /**
     * Save a customFormality.
     *
     * @param customFormalityDTO the entity to save.
     * @return the persisted entity.
     */
    CustomFormalityDTO save(CustomFormalityDTO customFormalityDTO);

    /**
     * Updates a customFormality.
     *
     * @param customFormalityDTO the entity to update.
     * @return the persisted entity.
     */
    CustomFormalityDTO update(CustomFormalityDTO customFormalityDTO);

    /**
     * Partially updates a customFormality.
     *
     * @param customFormalityDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<CustomFormalityDTO> partialUpdate(CustomFormalityDTO customFormalityDTO);

    /**
     * Get all the customFormalities.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<CustomFormalityDTO> findAll(Pageable pageable);
    List<CustomFormalityDTO> getAll();

    /**
     * Get the "id" customFormality.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<CustomFormalityDTO> findOne(UUID id);

    /**
     * Delete the "id" customFormality.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
