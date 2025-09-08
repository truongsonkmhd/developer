package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.TermsDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.Terms}.
 */
public interface TermsService {
    /**
     * Save a terms.
     *
     * @param termsDTO the entity to save.
     * @return the persisted entity.
     */
    TermsDTO save(TermsDTO termsDTO);

    /**
     * Updates a terms.
     *
     * @param termsDTO the entity to update.
     * @return the persisted entity.
     */
    TermsDTO update(TermsDTO termsDTO);

    /**
     * Partially updates a terms.
     *
     * @param termsDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TermsDTO> partialUpdate(TermsDTO termsDTO);

    /**
     * Get all the terms.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<TermsDTO> findAll(Pageable pageable);

    /**
     * Get the "id" terms.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TermsDTO> findOne(UUID id);

    /**
     * Delete the "id" terms.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
