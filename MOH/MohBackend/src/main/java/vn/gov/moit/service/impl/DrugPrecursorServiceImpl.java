package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DrugPrecursor;
import vn.gov.moit.repository.DrugPrecursorRepository;
import vn.gov.moit.service.DrugPrecursorService;
import vn.gov.moit.service.dto.DrugPrecursorDTO;
import vn.gov.moit.service.mapper.DrugPrecursorMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DrugPrecursor}.
 */
@Service
@Transactional
public class DrugPrecursorServiceImpl implements DrugPrecursorService {

    private final Logger log = LoggerFactory.getLogger(DrugPrecursorServiceImpl.class);

    private final DrugPrecursorRepository drugPrecursorRepository;

    private final DrugPrecursorMapper drugPrecursorMapper;

    public DrugPrecursorServiceImpl(DrugPrecursorRepository drugPrecursorRepository, DrugPrecursorMapper drugPrecursorMapper) {
        this.drugPrecursorRepository = drugPrecursorRepository;
        this.drugPrecursorMapper = drugPrecursorMapper;
    }

    @Override
    public DrugPrecursorDTO save(DrugPrecursorDTO drugPrecursorDTO) {
        log.debug("Request to save DrugPrecursor : {}", drugPrecursorDTO);
        DrugPrecursor drugPrecursor = drugPrecursorMapper.toEntity(drugPrecursorDTO);
        drugPrecursor = drugPrecursorRepository.save(drugPrecursor);
        return drugPrecursorMapper.toDto(drugPrecursor);
    }

    @Override
    public DrugPrecursorDTO update(DrugPrecursorDTO drugPrecursorDTO) {
        log.debug("Request to update DrugPrecursor : {}", drugPrecursorDTO);
        DrugPrecursor drugPrecursor = drugPrecursorMapper.toEntity(drugPrecursorDTO);
        drugPrecursor = drugPrecursorRepository.save(drugPrecursor);
        return drugPrecursorMapper.toDto(drugPrecursor);
    }

    @Override
    public Optional<DrugPrecursorDTO> partialUpdate(DrugPrecursorDTO drugPrecursorDTO) {
        log.debug("Request to partially update DrugPrecursor : {}", drugPrecursorDTO);

        return drugPrecursorRepository
            .findById(drugPrecursorDTO.getId())
            .map(existingDrugPrecursor -> {
                drugPrecursorMapper.partialUpdate(existingDrugPrecursor, drugPrecursorDTO);

                return existingDrugPrecursor;
            })
            .map(drugPrecursorRepository::save)
            .map(drugPrecursorMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DrugPrecursorDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DrugPrecursors");
        return drugPrecursorRepository.findAll(pageable).map(drugPrecursorMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DrugPrecursorDTO> findOne(UUID id) {
        log.debug("Request to get DrugPrecursor : {}", id);
        return drugPrecursorRepository.findById(id).map(drugPrecursorMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DrugPrecursor : {}", id);
        drugPrecursorRepository.deleteById(id);
    }
}
