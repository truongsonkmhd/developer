package vn.gov.moit.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.BankInfomationDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.BankInfomation}.
 */
public interface BankInfomationService {
    /**
     * Save a bankInfomation.
     *
     * @param bankInfomationDTO the entity to save.
     * @return the persisted entity.
     */
    BankInfomationDTO save(BankInfomationDTO bankInfomationDTO);

    /**
     * Updates a bankInfomation.
     *
     * @param bankInfomationDTO the entity to update.
     * @return the persisted entity.
     */
    BankInfomationDTO update(BankInfomationDTO bankInfomationDTO);

    /**
     * Partially updates a bankInfomation.
     *
     * @param bankInfomationDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<BankInfomationDTO> partialUpdate(BankInfomationDTO bankInfomationDTO);

    /**
     * Get all the bankInfomations.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<BankInfomationDTO> findAll(Pageable pageable);

    /**
     * Get all the BankInfomationDTO where DocumentType is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<BankInfomationDTO> findAllWhereDocumentTypeIsNull();

    /**
     * Get the "id" bankInfomation.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<BankInfomationDTO> findOne(UUID id);

    /**
     * Delete the "id" bankInfomation.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
