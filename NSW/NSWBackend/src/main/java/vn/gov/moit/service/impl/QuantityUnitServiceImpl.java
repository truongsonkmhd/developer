package vn.gov.moit.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.QuantityUnit;
import vn.gov.moit.repository.QuantityUnitRepository;
import vn.gov.moit.service.QuantityUnitService;
import vn.gov.moit.service.dto.QuantityUnitDTO;
import vn.gov.moit.service.mapper.QuantityUnitMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.QuantityUnit}.
 */
@Service
@Transactional
public class QuantityUnitServiceImpl implements QuantityUnitService {

    private final Logger log = LoggerFactory.getLogger(QuantityUnitServiceImpl.class);

    private final QuantityUnitRepository quantityUnitRepository;

    private final QuantityUnitMapper quantityUnitMapper;

    public QuantityUnitServiceImpl(QuantityUnitRepository quantityUnitRepository, QuantityUnitMapper quantityUnitMapper) {
        this.quantityUnitRepository = quantityUnitRepository;
        this.quantityUnitMapper = quantityUnitMapper;
    }

    @Override
    public QuantityUnitDTO save(QuantityUnitDTO quantityUnitDTO) {
        log.debug("Request to save QuantityUnit : {}", quantityUnitDTO);
        QuantityUnit quantityUnit = quantityUnitMapper.toEntity(quantityUnitDTO);
        quantityUnit = quantityUnitRepository.save(quantityUnit);
        return quantityUnitMapper.toDto(quantityUnit);
    }

    @Override
    public QuantityUnitDTO update(QuantityUnitDTO quantityUnitDTO) {
        log.debug("Request to update QuantityUnit : {}", quantityUnitDTO);
        QuantityUnit quantityUnit = quantityUnitMapper.toEntity(quantityUnitDTO);
        quantityUnit = quantityUnitRepository.save(quantityUnit);
        return quantityUnitMapper.toDto(quantityUnit);
    }

    @Override
    public Optional<QuantityUnitDTO> partialUpdate(QuantityUnitDTO quantityUnitDTO) {
        log.debug("Request to partially update QuantityUnit : {}", quantityUnitDTO);

        return quantityUnitRepository
            .findById(quantityUnitDTO.getId())
            .map(existingQuantityUnit -> {
                quantityUnitMapper.partialUpdate(existingQuantityUnit, quantityUnitDTO);

                return existingQuantityUnit;
            })
            .map(quantityUnitRepository::save)
            .map(quantityUnitMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<QuantityUnitDTO> findAll(Pageable pageable) {
        log.debug("Request to get all QuantityUnits");
        return quantityUnitRepository.findAll(pageable).map(quantityUnitMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuantityUnitDTO> getAll() {
        return quantityUnitMapper.toDto(quantityUnitRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<QuantityUnitDTO> findOne(UUID id) {
        log.debug("Request to get QuantityUnit : {}", id);
        return quantityUnitRepository.findById(id).map(quantityUnitMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete QuantityUnit : {}", id);
        quantityUnitRepository.deleteById(id);
    }
}
