package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.SignatureInformationDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.SignatureInformation}.
 */
public interface SignatureInformationService {
    /**
     * Save a signatureInformation.
     *
     * @param signatureInformationDTO the entity to save.
     * @return the persisted entity.
     */
    SignatureInformationDTO save(SignatureInformationDTO signatureInformationDTO);

    /**
     * Updates a signatureInformation.
     *
     * @param signatureInformationDTO the entity to update.
     * @return the persisted entity.
     */
    SignatureInformationDTO update(SignatureInformationDTO signatureInformationDTO);

    /**
     * Partially updates a signatureInformation.
     *
     * @param signatureInformationDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<SignatureInformationDTO> partialUpdate(SignatureInformationDTO signatureInformationDTO);

    /**
     * Get all the signatureInformations.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<SignatureInformationDTO> findAll(Pageable pageable);

    /**
     * Get the "id" signatureInformation.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<SignatureInformationDTO> findOne(UUID id);

    /**
     * Delete the "id" signatureInformation.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
