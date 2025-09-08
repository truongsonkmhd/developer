package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.LicenseNumberYear;
import vn.gov.moit.repository.LicenseNumberYearRepository;
import vn.gov.moit.service.LicenseNumberYearService;
import vn.gov.moit.service.dto.LicenseNumberYearDTO;
import vn.gov.moit.service.mapper.LicenseNumberYearMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.LicenseNumberYear}.
 */
@Service
@Transactional
public class LicenseNumberYearServiceImpl implements LicenseNumberYearService {

    private final Logger log = LoggerFactory.getLogger(LicenseNumberYearServiceImpl.class);

    private final LicenseNumberYearRepository licenseNumberYearRepository;

    private final LicenseNumberYearMapper licenseNumberYearMapper;

    public LicenseNumberYearServiceImpl(
        LicenseNumberYearRepository licenseNumberYearRepository,
        LicenseNumberYearMapper licenseNumberYearMapper
    ) {
        this.licenseNumberYearRepository = licenseNumberYearRepository;
        this.licenseNumberYearMapper = licenseNumberYearMapper;
    }

    @Override
    public LicenseNumberYearDTO save(LicenseNumberYearDTO licenseNumberYearDTO) {
        log.debug("Request to save LicenseNumberYear : {}", licenseNumberYearDTO);
        LicenseNumberYear licenseNumberYear = licenseNumberYearMapper.toEntity(licenseNumberYearDTO);
        licenseNumberYear = licenseNumberYearRepository.save(licenseNumberYear);
        return licenseNumberYearMapper.toDto(licenseNumberYear);
    }

    @Override
    public LicenseNumberYearDTO update(LicenseNumberYearDTO licenseNumberYearDTO) {
        log.debug("Request to update LicenseNumberYear : {}", licenseNumberYearDTO);
        LicenseNumberYear licenseNumberYear = licenseNumberYearMapper.toEntity(licenseNumberYearDTO);
        licenseNumberYear = licenseNumberYearRepository.save(licenseNumberYear);
        return licenseNumberYearMapper.toDto(licenseNumberYear);
    }

    @Override
    public Optional<LicenseNumberYearDTO> partialUpdate(LicenseNumberYearDTO licenseNumberYearDTO) {
        log.debug("Request to partially update LicenseNumberYear : {}", licenseNumberYearDTO);

        return licenseNumberYearRepository
            .findById(licenseNumberYearDTO.getId())
            .map(existingLicenseNumberYear -> {
                licenseNumberYearMapper.partialUpdate(existingLicenseNumberYear, licenseNumberYearDTO);

                return existingLicenseNumberYear;
            })
            .map(licenseNumberYearRepository::save)
            .map(licenseNumberYearMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LicenseNumberYearDTO> findAll(Pageable pageable) {
        log.debug("Request to get all LicenseNumberYears");
        return licenseNumberYearRepository.findAll(pageable).map(licenseNumberYearMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LicenseNumberYearDTO> findOne(UUID id) {
        log.debug("Request to get LicenseNumberYear : {}", id);
        return licenseNumberYearRepository.findById(id).map(licenseNumberYearMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete LicenseNumberYear : {}", id);
        licenseNumberYearRepository.deleteById(id);
    }
}
