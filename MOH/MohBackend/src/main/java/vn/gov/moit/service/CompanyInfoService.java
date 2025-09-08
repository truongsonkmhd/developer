package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.CompanyInfoDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.CompanyInfo}.
 */
public interface CompanyInfoService {
    /**
     * Save a companyInfo.
     *
     * @param companyInfoDTO the entity to save.
     * @return the persisted entity.
     */
    CompanyInfoDTO save(CompanyInfoDTO companyInfoDTO);

    /**
     * Updates a companyInfo.
     *
     * @param companyInfoDTO the entity to update.
     * @return the persisted entity.
     */
    CompanyInfoDTO update(CompanyInfoDTO companyInfoDTO);

    /**
     * Partially updates a companyInfo.
     *
     * @param companyInfoDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<CompanyInfoDTO> partialUpdate(CompanyInfoDTO companyInfoDTO);

    /**
     * Get all the companyInfos.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<CompanyInfoDTO> findAll(Pageable pageable);

    /**
     * Get the "id" companyInfo.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<CompanyInfoDTO> findOne(UUID id);

    /**
     * Delete the "id" companyInfo.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
