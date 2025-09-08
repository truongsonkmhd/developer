package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.LicenseBorderGate;
import vn.gov.moit.repository.LicenseBorderGateRepository;
import vn.gov.moit.service.LicenseBorderGateService;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
import vn.gov.moit.service.mapper.LicenseBorderGateMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.LicenseBorderGate}.
 */
@Service
@Transactional
public class LicenseBorderGateServiceImpl implements LicenseBorderGateService {

    private final Logger log = LoggerFactory.getLogger(LicenseBorderGateServiceImpl.class);

    private final LicenseBorderGateRepository licenseBorderGateRepository;

    private final LicenseBorderGateMapper licenseBorderGateMapper;

    public LicenseBorderGateServiceImpl(
        LicenseBorderGateRepository licenseBorderGateRepository,
        LicenseBorderGateMapper licenseBorderGateMapper
    ) {
        this.licenseBorderGateRepository = licenseBorderGateRepository;
        this.licenseBorderGateMapper = licenseBorderGateMapper;
    }

    @Override
    public LicenseBorderGateDTO save(LicenseBorderGateDTO licenseBorderGateDTO) {
        log.debug("Request to save LicenseBorderGate : {}", licenseBorderGateDTO);
        LicenseBorderGate licenseBorderGate = licenseBorderGateMapper.toEntity(licenseBorderGateDTO);
        licenseBorderGate = licenseBorderGateRepository.save(licenseBorderGate);
        return licenseBorderGateMapper.toDto(licenseBorderGate);
    }

    @Override
    public LicenseBorderGateDTO update(LicenseBorderGateDTO licenseBorderGateDTO) {
        log.debug("Request to update LicenseBorderGate : {}", licenseBorderGateDTO);
        LicenseBorderGate licenseBorderGate = licenseBorderGateMapper.toEntity(licenseBorderGateDTO);
        licenseBorderGate = licenseBorderGateRepository.save(licenseBorderGate);
        return licenseBorderGateMapper.toDto(licenseBorderGate);
    }

    @Override
    public Optional<LicenseBorderGateDTO> partialUpdate(LicenseBorderGateDTO licenseBorderGateDTO) {
        log.debug("Request to partially update LicenseBorderGate : {}", licenseBorderGateDTO);

        return licenseBorderGateRepository
            .findById(licenseBorderGateDTO.getId())
            .map(existingLicenseBorderGate -> {
                licenseBorderGateMapper.partialUpdate(existingLicenseBorderGate, licenseBorderGateDTO);

                return existingLicenseBorderGate;
            })
            .map(licenseBorderGateRepository::save)
            .map(licenseBorderGateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LicenseBorderGateDTO> findAll(Pageable pageable) {
        log.debug("Request to get all LicenseBorderGates");
        return licenseBorderGateRepository.findAll(pageable).map(licenseBorderGateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LicenseBorderGateDTO> findOne(UUID id) {
        log.debug("Request to get LicenseBorderGate : {}", id);
        return licenseBorderGateRepository.findById(id).map(licenseBorderGateMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete LicenseBorderGate : {}", id);
        licenseBorderGateRepository.deleteById(id);
    }
}
