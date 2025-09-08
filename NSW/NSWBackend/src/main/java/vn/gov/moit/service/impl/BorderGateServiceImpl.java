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
import vn.gov.moit.domain.BorderGate;
import vn.gov.moit.repository.BorderGateRepository;
import vn.gov.moit.service.BorderGateService;
import vn.gov.moit.service.dto.BorderGateDTO;
import vn.gov.moit.service.mapper.BorderGateMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.BorderGate}.
 */
@Service
@Transactional
public class BorderGateServiceImpl implements BorderGateService {

    private final Logger log = LoggerFactory.getLogger(BorderGateServiceImpl.class);

    private final BorderGateRepository borderGateRepository;

    private final BorderGateMapper borderGateMapper;

    public BorderGateServiceImpl(BorderGateRepository borderGateRepository, BorderGateMapper borderGateMapper) {
        this.borderGateRepository = borderGateRepository;
        this.borderGateMapper = borderGateMapper;
    }

    @Override
    public BorderGateDTO save(BorderGateDTO borderGateDTO) {
        log.debug("Request to save BorderGate : {}", borderGateDTO);
        BorderGate borderGate = borderGateMapper.toEntity(borderGateDTO);
        borderGate = borderGateRepository.save(borderGate);
        return borderGateMapper.toDto(borderGate);
    }

    @Override
    public BorderGateDTO update(BorderGateDTO borderGateDTO) {
        log.debug("Request to update BorderGate : {}", borderGateDTO);
        BorderGate borderGate = borderGateMapper.toEntity(borderGateDTO);
        borderGate = borderGateRepository.save(borderGate);
        return borderGateMapper.toDto(borderGate);
    }

    @Override
    public Optional<BorderGateDTO> partialUpdate(BorderGateDTO borderGateDTO) {
        log.debug("Request to partially update BorderGate : {}", borderGateDTO);

        return borderGateRepository
            .findById(borderGateDTO.getId())
            .map(existingBorderGate -> {
                borderGateMapper.partialUpdate(existingBorderGate, borderGateDTO);

                return existingBorderGate;
            })
            .map(borderGateRepository::save)
            .map(borderGateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BorderGateDTO> findAll(Pageable pageable) {
        log.debug("Request to get all BorderGates");
        return borderGateRepository.findAll(pageable).map(borderGateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorderGateDTO> getAll() {
        return borderGateMapper.toDto(borderGateRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BorderGateDTO> findOne(UUID id) {
        log.debug("Request to get BorderGate : {}", id);
        return borderGateRepository.findById(id).map(borderGateMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete BorderGate : {}", id);
        borderGateRepository.deleteById(id);
    }
}
