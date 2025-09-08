package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.LicenseDrugPrecursor;
import vn.gov.moit.repository.LicenseDrugPrecursorRepository;
import vn.gov.moit.service.LicenseDrugPrecursorService;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
import vn.gov.moit.service.mapper.LicenseDrugPrecursorMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.LicenseDrugPrecursor}.
 */
@Service
@Transactional
public class LicenseDrugPrecursorServiceImpl implements LicenseDrugPrecursorService {

    private final Logger log = LoggerFactory.getLogger(LicenseDrugPrecursorServiceImpl.class);

    private final LicenseDrugPrecursorRepository licenseDrugPrecursorRepository;

    private final LicenseDrugPrecursorMapper licenseDrugPrecursorMapper;

    public LicenseDrugPrecursorServiceImpl(
        LicenseDrugPrecursorRepository licenseDrugPrecursorRepository,
        LicenseDrugPrecursorMapper licenseDrugPrecursorMapper
    ) {
        this.licenseDrugPrecursorRepository = licenseDrugPrecursorRepository;
        this.licenseDrugPrecursorMapper = licenseDrugPrecursorMapper;
    }

    @Override
    public LicenseDrugPrecursorDTO save(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO) {
        log.debug("Request to save LicenseDrugPrecursor : {}", licenseDrugPrecursorDTO);
        LicenseDrugPrecursor licenseDrugPrecursor = licenseDrugPrecursorMapper.toEntity(licenseDrugPrecursorDTO);
        licenseDrugPrecursor = licenseDrugPrecursorRepository.save(licenseDrugPrecursor);
        return licenseDrugPrecursorMapper.toDto(licenseDrugPrecursor);
    }

    @Override
    public LicenseDrugPrecursorDTO update(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO) {
        log.debug("Request to update LicenseDrugPrecursor : {}", licenseDrugPrecursorDTO);
        LicenseDrugPrecursor licenseDrugPrecursor = licenseDrugPrecursorMapper.toEntity(licenseDrugPrecursorDTO);
        licenseDrugPrecursor = licenseDrugPrecursorRepository.save(licenseDrugPrecursor);
        return licenseDrugPrecursorMapper.toDto(licenseDrugPrecursor);
    }

    @Override
    public Optional<LicenseDrugPrecursorDTO> partialUpdate(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO) {
        log.debug("Request to partially update LicenseDrugPrecursor : {}", licenseDrugPrecursorDTO);

        return licenseDrugPrecursorRepository
            .findById(licenseDrugPrecursorDTO.getId())
            .map(existingLicenseDrugPrecursor -> {
                licenseDrugPrecursorMapper.partialUpdate(existingLicenseDrugPrecursor, licenseDrugPrecursorDTO);

                return existingLicenseDrugPrecursor;
            })
            .map(licenseDrugPrecursorRepository::save)
            .map(licenseDrugPrecursorMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LicenseDrugPrecursorDTO> findAll(Pageable pageable) {
        log.debug("Request to get all LicenseDrugPrecursors");
        return licenseDrugPrecursorRepository.findAll(pageable).map(licenseDrugPrecursorMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LicenseDrugPrecursorDTO> findOne(UUID id) {
        log.debug("Request to get LicenseDrugPrecursor : {}", id);
        return licenseDrugPrecursorRepository.findById(id).map(licenseDrugPrecursorMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete LicenseDrugPrecursor : {}", id);
        licenseDrugPrecursorRepository.deleteById(id);
    }
}
