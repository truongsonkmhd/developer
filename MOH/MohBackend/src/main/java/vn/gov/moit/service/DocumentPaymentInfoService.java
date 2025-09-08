package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.DocumentPaymentInfo}.
 */
public interface DocumentPaymentInfoService {
    /**
     * Save a documentPaymentInfo.
     *
     * @param documentPaymentInfoDTO the entity to save.
     * @return the persisted entity.
     */
    DocumentPaymentInfoDTO save(DocumentPaymentInfoDTO documentPaymentInfoDTO);

    /**
     * Updates a documentPaymentInfo.
     *
     * @param documentPaymentInfoDTO the entity to update.
     * @return the persisted entity.
     */
    DocumentPaymentInfoDTO update(DocumentPaymentInfoDTO documentPaymentInfoDTO);

    /**
     * Partially updates a documentPaymentInfo.
     *
     * @param documentPaymentInfoDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DocumentPaymentInfoDTO> partialUpdate(DocumentPaymentInfoDTO documentPaymentInfoDTO);

    /**
     * Get all the documentPaymentInfos.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<DocumentPaymentInfoDTO> findAll(Pageable pageable);

    /**
     * Get the "id" documentPaymentInfo.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DocumentPaymentInfoDTO> findOne(UUID id);

    /**
     * Delete the "id" documentPaymentInfo.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
