package vn.gov.moit.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.QuantityUnitDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.QuantityUnit}.
 */
public interface QuantityUnitService {
    /**
     * Save a quantityUnit.
     *
     * @param quantityUnitDTO the entity to save.
     * @return the persisted entity.
     */
    QuantityUnitDTO save(QuantityUnitDTO quantityUnitDTO);

    /**
     * Updates a quantityUnit.
     *
     * @param quantityUnitDTO the entity to update.
     * @return the persisted entity.
     */
    QuantityUnitDTO update(QuantityUnitDTO quantityUnitDTO);

    /**
     * Partially updates a quantityUnit.
     *
     * @param quantityUnitDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<QuantityUnitDTO> partialUpdate(QuantityUnitDTO quantityUnitDTO);

    /**
     * Get all the quantityUnits.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<QuantityUnitDTO> findAll(Pageable pageable);

    List<QuantityUnitDTO> getAll();

    /**
     * Get the "id" quantityUnit.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<QuantityUnitDTO> findOne(UUID id);

    /**
     * Delete the "id" quantityUnit.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
