package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.ConfigBindingTemplate;
import vn.gov.moit.repository.ConfigBindingTemplateRepository;
import vn.gov.moit.service.ConfigBindingTemplateService;
import vn.gov.moit.service.dto.ConfigBindingTemplateDTO;
import vn.gov.moit.service.mapper.ConfigBindingTemplateMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.ConfigBindingTemplate}.
 */
@Service
@Transactional
public class ConfigBindingTemplateServiceImpl implements ConfigBindingTemplateService {

    private final Logger log = LoggerFactory.getLogger(ConfigBindingTemplateServiceImpl.class);

    private final ConfigBindingTemplateRepository configBindingTemplateRepository;

    private final ConfigBindingTemplateMapper configBindingTemplateMapper;

    public ConfigBindingTemplateServiceImpl(
        ConfigBindingTemplateRepository configBindingTemplateRepository,
        ConfigBindingTemplateMapper configBindingTemplateMapper
    ) {
        this.configBindingTemplateRepository = configBindingTemplateRepository;
        this.configBindingTemplateMapper = configBindingTemplateMapper;
    }

    @Override
    public ConfigBindingTemplateDTO save(ConfigBindingTemplateDTO configBindingTemplateDTO) {
        log.debug("Request to save ConfigBindingTemplate : {}", configBindingTemplateDTO);
        ConfigBindingTemplate configBindingTemplate = configBindingTemplateMapper.toEntity(configBindingTemplateDTO);
        configBindingTemplate = configBindingTemplateRepository.save(configBindingTemplate);
        return configBindingTemplateMapper.toDto(configBindingTemplate);
    }

    @Override
    public ConfigBindingTemplateDTO update(ConfigBindingTemplateDTO configBindingTemplateDTO) {
        log.debug("Request to update ConfigBindingTemplate : {}", configBindingTemplateDTO);
        ConfigBindingTemplate configBindingTemplate = configBindingTemplateMapper.toEntity(configBindingTemplateDTO);
        configBindingTemplate = configBindingTemplateRepository.save(configBindingTemplate);
        return configBindingTemplateMapper.toDto(configBindingTemplate);
    }

    @Override
    public Optional<ConfigBindingTemplateDTO> partialUpdate(ConfigBindingTemplateDTO configBindingTemplateDTO) {
        log.debug("Request to partially update ConfigBindingTemplate : {}", configBindingTemplateDTO);

        return configBindingTemplateRepository
            .findById(configBindingTemplateDTO.getId())
            .map(existingConfigBindingTemplate -> {
                configBindingTemplateMapper.partialUpdate(existingConfigBindingTemplate, configBindingTemplateDTO);

                return existingConfigBindingTemplate;
            })
            .map(configBindingTemplateRepository::save)
            .map(configBindingTemplateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConfigBindingTemplateDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ConfigBindingTemplates");
        return configBindingTemplateRepository.findAll(pageable).map(configBindingTemplateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConfigBindingTemplateDTO> findOne(UUID id) {
        log.debug("Request to get ConfigBindingTemplate : {}", id);
        return configBindingTemplateRepository.findById(id).map(configBindingTemplateMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete ConfigBindingTemplate : {}", id);
        configBindingTemplateRepository.deleteById(id);
    }
}
