package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.LicenseHistory;
import vn.gov.moit.repository.LicenseHistoryRepository;
import vn.gov.moit.service.LicenseHistoryService;
import vn.gov.moit.service.dto.LicenseHistoryDTO;
import vn.gov.moit.service.mapper.LicenseHistoryMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.LicenseHistory}.
 */
@Service
@Transactional
public class LicenseHistoryServiceImpl implements LicenseHistoryService {

    private final Logger log = LoggerFactory.getLogger(LicenseHistoryServiceImpl.class);

    private final LicenseHistoryRepository licenseHistoryRepository;

    private final LicenseHistoryMapper licenseHistoryMapper;

    public LicenseHistoryServiceImpl(LicenseHistoryRepository licenseHistoryRepository, LicenseHistoryMapper licenseHistoryMapper) {
        this.licenseHistoryRepository = licenseHistoryRepository;
        this.licenseHistoryMapper = licenseHistoryMapper;
    }

    @Override
    public LicenseHistoryDTO save(LicenseHistoryDTO licenseHistoryDTO) {
        log.debug("Request to save LicenseHistory : {}", licenseHistoryDTO);
        LicenseHistory licenseHistory = licenseHistoryMapper.toEntity(licenseHistoryDTO);
        licenseHistory = licenseHistoryRepository.save(licenseHistory);
        return licenseHistoryMapper.toDto(licenseHistory);
    }

    @Override
    public LicenseHistoryDTO update(LicenseHistoryDTO licenseHistoryDTO) {
        log.debug("Request to update LicenseHistory : {}", licenseHistoryDTO);
        LicenseHistory licenseHistory = licenseHistoryMapper.toEntity(licenseHistoryDTO);
        licenseHistory = licenseHistoryRepository.save(licenseHistory);
        return licenseHistoryMapper.toDto(licenseHistory);
    }

    @Override
    public Optional<LicenseHistoryDTO> partialUpdate(LicenseHistoryDTO licenseHistoryDTO) {
        log.debug("Request to partially update LicenseHistory : {}", licenseHistoryDTO);

        return licenseHistoryRepository
            .findById(licenseHistoryDTO.getId())
            .map(existingLicenseHistory -> {
                licenseHistoryMapper.partialUpdate(existingLicenseHistory, licenseHistoryDTO);

                return existingLicenseHistory;
            })
            .map(licenseHistoryRepository::save)
            .map(licenseHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LicenseHistoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all LicenseHistories");
        return licenseHistoryRepository.findAll(pageable).map(licenseHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LicenseHistoryDTO> findOne(UUID id) {
        log.debug("Request to get LicenseHistory : {}", id);
        return licenseHistoryRepository.findById(id).map(licenseHistoryMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete LicenseHistory : {}", id);
        licenseHistoryRepository.deleteById(id);
    }
}
