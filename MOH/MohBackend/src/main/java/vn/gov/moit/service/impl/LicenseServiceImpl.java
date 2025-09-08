package vn.gov.moit.service.impl;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.License;
import vn.gov.moit.repository.LicenseRepository;
import vn.gov.moit.service.LicenseService;
import vn.gov.moit.service.dto.LicenseDTO;
import vn.gov.moit.service.mapper.LicenseMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.License}.
 */
@Service
@Transactional
public class LicenseServiceImpl implements LicenseService {

    private final Logger log = LoggerFactory.getLogger(LicenseServiceImpl.class);

    private final LicenseRepository licenseRepository;

    private final LicenseMapper licenseMapper;

    public LicenseServiceImpl(LicenseRepository licenseRepository, LicenseMapper licenseMapper) {
        this.licenseRepository = licenseRepository;
        this.licenseMapper = licenseMapper;
    }

    @Override
    public LicenseDTO save(LicenseDTO licenseDTO) {
        log.debug("Request to save License : {}", licenseDTO);
        License license = licenseMapper.toEntity(licenseDTO);
        license = licenseRepository.save(license);
        return licenseMapper.toDto(license);
    }

    @Override
    public LicenseDTO update(LicenseDTO licenseDTO) {
        log.debug("Request to update License : {}", licenseDTO);
        License license = licenseMapper.toEntity(licenseDTO);
        license = licenseRepository.save(license);
        return licenseMapper.toDto(license);
    }

    @Override
    public Optional<LicenseDTO> partialUpdate(LicenseDTO licenseDTO) {
        log.debug("Request to partially update License : {}", licenseDTO);

        return licenseRepository
            .findById(licenseDTO.getId())
            .map(existingLicense -> {
                licenseMapper.partialUpdate(existingLicense, licenseDTO);

                return existingLicense;
            })
            .map(licenseRepository::save)
            .map(licenseMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LicenseDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Licenses");
        return licenseRepository.findAll(pageable).map(licenseMapper::toDto);
    }

    /**
     *  Get all the licenses where Document is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<LicenseDTO> findAllWhereDocumentIsNull() {
        log.debug("Request to get all licenses where Document is null");
        return StreamSupport.stream(licenseRepository.findAll().spliterator(), false)
            .filter(license -> license.getDocument() == null)
            .map(licenseMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LicenseDTO> findOne(UUID id) {
        log.debug("Request to get License : {}", id);
        return licenseRepository.findById(id).map(licenseMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete License : {}", id);
        licenseRepository.deleteById(id);
    }
}
