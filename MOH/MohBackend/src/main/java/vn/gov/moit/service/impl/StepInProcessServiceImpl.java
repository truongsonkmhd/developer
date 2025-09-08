package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.StepInProcess;
import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.service.StepInProcessService;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.mapper.StepInProcessMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.StepInProcess}.
 */
@Service
@Transactional
public class StepInProcessServiceImpl implements StepInProcessService {

    private final Logger log = LoggerFactory.getLogger(StepInProcessServiceImpl.class);

    private final StepInProcessRepository stepInProcessRepository;

    private final StepInProcessMapper stepInProcessMapper;

    public StepInProcessServiceImpl(StepInProcessRepository stepInProcessRepository, StepInProcessMapper stepInProcessMapper) {
        this.stepInProcessRepository = stepInProcessRepository;
        this.stepInProcessMapper = stepInProcessMapper;
    }

    @Override
    public StepInProcessDTO save(StepInProcessDTO stepInProcessDTO) {
        log.debug("Request to save StepInProcess : {}", stepInProcessDTO);
        StepInProcess stepInProcess = stepInProcessMapper.toEntity(stepInProcessDTO);
        stepInProcess = stepInProcessRepository.save(stepInProcess);
        return stepInProcessMapper.toDto(stepInProcess);
    }

    @Override
    public StepInProcessDTO update(StepInProcessDTO stepInProcessDTO) {
        log.debug("Request to update StepInProcess : {}", stepInProcessDTO);
        StepInProcess stepInProcess = stepInProcessMapper.toEntity(stepInProcessDTO);
        stepInProcess = stepInProcessRepository.save(stepInProcess);
        return stepInProcessMapper.toDto(stepInProcess);
    }

    @Override
    public Optional<StepInProcessDTO> partialUpdate(StepInProcessDTO stepInProcessDTO) {
        log.debug("Request to partially update StepInProcess : {}", stepInProcessDTO);

        return stepInProcessRepository
            .findById(stepInProcessDTO.getId())
            .map(existingStepInProcess -> {
                stepInProcessMapper.partialUpdate(existingStepInProcess, stepInProcessDTO);

                return existingStepInProcess;
            })
            .map(stepInProcessRepository::save)
            .map(stepInProcessMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StepInProcessDTO> findAll(Pageable pageable) {
        log.debug("Request to get all StepInProcesses");
        return stepInProcessRepository.findAll(pageable).map(stepInProcessMapper::toDto);
    }

    public Page<StepInProcessDTO> findAllWithEagerRelationships(Pageable pageable) {
        return stepInProcessRepository.findAllWithEagerRelationships(pageable).map(stepInProcessMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StepInProcessDTO> findOne(UUID id) {
        log.debug("Request to get StepInProcess : {}", id);
        return stepInProcessRepository.findOneWithEagerRelationships(id).map(stepInProcessMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete StepInProcess : {}", id);
        stepInProcessRepository.deleteById(id);
    }
}
