package vn.gov.moit.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.ConfigBindingTemplateDTO;

/**
 * Service Interface for managing {@link vn.gov.moit.domain.ConfigBindingTemplate}.
 */
public interface ConfigBindingTemplateService {
    /**
     * Save a configBindingTemplate.
     *
     * @param configBindingTemplateDTO the entity to save.
     * @return the persisted entity.
     */
    ConfigBindingTemplateDTO save(ConfigBindingTemplateDTO configBindingTemplateDTO);

    /**
     * Updates a configBindingTemplate.
     *
     * @param configBindingTemplateDTO the entity to update.
     * @return the persisted entity.
     */
    ConfigBindingTemplateDTO update(ConfigBindingTemplateDTO configBindingTemplateDTO);

    /**
     * Partially updates a configBindingTemplate.
     *
     * @param configBindingTemplateDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ConfigBindingTemplateDTO> partialUpdate(ConfigBindingTemplateDTO configBindingTemplateDTO);

    /**
     * Get all the configBindingTemplates.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ConfigBindingTemplateDTO> findAll(Pageable pageable);

    /**
     * Get the "id" configBindingTemplate.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ConfigBindingTemplateDTO> findOne(UUID id);

    /**
     * Delete the "id" configBindingTemplate.
     *
     * @param id the id of the entity.
     */
    void delete(UUID id);
}
