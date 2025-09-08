package vn.gov.moit.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentCustomFormality}.
 */
public interface DocumentCustomFormalityService {
    /**
     * Save a documentCustomFormality.
     *
     * @param documentCustomFormalityDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentCustomFormalityDTO save(DocumentCustomFormalityDTO documentCustomFormalityDTO);

    /**
     * Updates a documentCustomFormality.
     *
     * @param documentCustomFormalityDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentCustomFormalityDTO update(DocumentCustomFormalityDTO documentCustomFormalityDTO);

    /**
     * Partially updates a documentCustomFormality.
     *
     * @param documentCustomFormalityDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentCustomFormalityDTO> partialUpdate(DocumentCustomFormalityDTO documentCustomFormalityDTO);

    /**
     * Get all the documentCustomFormalities.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentCustomFormalityDTO> findAll(Pageable pageable);
    List<DocumentCustomFormalityDTO> getAll();

    /**
     * Get the "id" documentCustomFormality.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentCustomFormalityDTO> findOne(UUID id);

    /**
     * Delete the "id" documentCustomFormality.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
