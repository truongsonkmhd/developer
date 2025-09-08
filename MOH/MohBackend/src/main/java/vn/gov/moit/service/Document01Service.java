package vn.gov.moit.service;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.domain.documentDetail.Document01;
import vn.gov.moit.service.dto.Document01Dto;

/**
 * Service Interface for managing {@link Document01}.
 */
public interface Document01Service {
    /**
     * Save a document01.
     *
     * @param document01DTO the entity to save.
     * @return the persisted entity.
     */
    Document01Dto save(Document01Dto document01DTO);

    /**
     * Updates a document01.
     *
     * @param document01DTO the entity to update.
     * @return the persisted entity.
     */
    Document01Dto update(Document01Dto document01DTO);

    /**
     * Partially updates a document01.
     *
     * @param document01DTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<Document01Dto> partialUpdate(Document01Dto document01DTO);

    /**
     * Get all the document01s.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<Document01Dto> findAll(Pageable pageable);

    /**
     * Get the "id" document01.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<Document01Dto> findOne(Long id);

    /**
     * Delete the "id" document01.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
