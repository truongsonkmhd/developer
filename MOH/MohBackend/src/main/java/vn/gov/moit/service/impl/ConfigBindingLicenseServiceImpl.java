package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.ConfigBindingLicense;
import vn.gov.moit.repository.ConfigBindingLicenseRepository;
import vn.gov.moit.service.ConfigBindingLicenseService;
import vn.gov.moit.service.dto.ConfigBindingLicenseDTO;
import vn.gov.moit.service.mapper.ConfigBindingLicenseMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.ConfigBindingLicense}.
 */
@Service
@Transactional
public class ConfigBindingLicenseServiceImpl implements ConfigBindingLicenseService {

    private final Logger log = LoggerFactory.getLogger(ConfigBindingLicenseServiceImpl.class);

    private final ConfigBindingLicenseRepository configBindingLicenseRepository;

    private final ConfigBindingLicenseMapper configBindingLicenseMapper;

    public ConfigBindingLicenseServiceImpl(
        ConfigBindingLicenseRepository configBindingLicenseRepository,
        ConfigBindingLicenseMapper configBindingLicenseMapper
    ) {
        this.configBindingLicenseRepository = configBindingLicenseRepository;
        this.configBindingLicenseMapper = configBindingLicenseMapper;
    }

    @Override
    public ConfigBindingLicenseDTO save(ConfigBindingLicenseDTO configBindingLicenseDTO) {
        log.debug("Request to save ConfigBindingLicense : {}", configBindingLicenseDTO);
        ConfigBindingLicense configBindingLicense = configBindingLicenseMapper.toEntity(configBindingLicenseDTO);
        configBindingLicense = configBindingLicenseRepository.save(configBindingLicense);
        return configBindingLicenseMapper.toDto(configBindingLicense);
    }

    @Override
    public ConfigBindingLicenseDTO update(ConfigBindingLicenseDTO configBindingLicenseDTO) {
        log.debug("Request to update ConfigBindingLicense : {}", configBindingLicenseDTO);
        ConfigBindingLicense configBindingLicense = configBindingLicenseMapper.toEntity(configBindingLicenseDTO);
        configBindingLicense = configBindingLicenseRepository.save(configBindingLicense);
        return configBindingLicenseMapper.toDto(configBindingLicense);
    }

    @Override
    public Optional<ConfigBindingLicenseDTO> partialUpdate(ConfigBindingLicenseDTO configBindingLicenseDTO) {
        log.debug("Request to partially update ConfigBindingLicense : {}", configBindingLicenseDTO);

        return configBindingLicenseRepository
            .findById(configBindingLicenseDTO.getId())
            .map(existingConfigBindingLicense -> {
                configBindingLicenseMapper.partialUpdate(existingConfigBindingLicense, configBindingLicenseDTO);

                return existingConfigBindingLicense;
            })
            .map(configBindingLicenseRepository::save)
            .map(configBindingLicenseMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConfigBindingLicenseDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ConfigBindingLicenses");
        return configBindingLicenseRepository.findAll(pageable).map(configBindingLicenseMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConfigBindingLicenseDTO> findOne(UUID id) {
        log.debug("Request to get ConfigBindingLicense : {}", id);
        return configBindingLicenseRepository.findById(id).map(configBindingLicenseMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete ConfigBindingLicense : {}", id);
        configBindingLicenseRepository.deleteById(id);
    }
}
