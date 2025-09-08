package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentBorderGateDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentBorderGate}.
 */
public interface DocumentBorderGateService {
    /**
     * Save a documentBorderGate.
     *
     * @param documentBorderGateDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentBorderGateDTO save(DocumentBorderGateDTO documentBorderGateDTO);

    /**
     * Updates a documentBorderGate.
     *
     * @param documentBorderGateDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentBorderGateDTO update(DocumentBorderGateDTO documentBorderGateDTO);

    /**
     * Partially updates a documentBorderGate.
     *
     * @param documentBorderGateDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentBorderGateDTO> partialUpdate(DocumentBorderGateDTO documentBorderGateDTO);

    /**
     * Get all the documentBorderGates.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentBorderGateDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentBorderGate.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentBorderGateDTO> findOne(UUID id);

    /**
     * Delete the "id" documentBorderGate.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
