package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentVehicleDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentVehicle}.
 */
public interface DocumentVehicleService {
    /**
     * Save a documentVehicle.
     *
     * @param documentVehicleDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentVehicleDTO save(DocumentVehicleDTO documentVehicleDTO);

    /**
     * Updates a documentVehicle.
     *
     * @param documentVehicleDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentVehicleDTO update(DocumentVehicleDTO documentVehicleDTO);

    /**
     * Partially updates a documentVehicle.
     *
     * @param documentVehicleDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentVehicleDTO> partialUpdate(DocumentVehicleDTO documentVehicleDTO);

    /**
     * Get all the documentVehicles.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentVehicleDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentVehicle.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentVehicleDTO> findOne(UUID id);

    /**
     * Delete the "id" documentVehicle.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
