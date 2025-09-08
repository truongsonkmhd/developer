package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.repository.StepStatusRepository;
import vn.gov.moit.service.StepStatusService;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.mapper.StepStatusMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.StepStatus}.
 */
@Service
@Transactional
public class StepStatusServiceImpl implements StepStatusService {

    private final Logger log = LoggerFactory.getLogger(StepStatusServiceImpl.class);

    private final StepStatusRepository stepStatusRepository;

    private final StepStatusMapper stepStatusMapper;

    public StepStatusServiceImpl(StepStatusRepository stepStatusRepository, StepStatusMapper stepStatusMapper) {
        this.stepStatusRepository = stepStatusRepository;
        this.stepStatusMapper = stepStatusMapper;
    }

    @Override
    public StepStatusDTO save(StepStatusDTO stepStatusDTO) {
        log.debug("Request to save StepStatus : {}", stepStatusDTO);
        StepStatus stepStatus = stepStatusMapper.toEntity(stepStatusDTO);
        stepStatus = stepStatusRepository.save(stepStatus);
        return stepStatusMapper.toDto(stepStatus);
    }

    @Override
    public StepStatusDTO update(StepStatusDTO stepStatusDTO) {
        log.debug("Request to update StepStatus : {}", stepStatusDTO);
        StepStatus stepStatus = stepStatusMapper.toEntity(stepStatusDTO);
        stepStatus = stepStatusRepository.save(stepStatus);
        return stepStatusMapper.toDto(stepStatus);
    }

    @Override
    public Optional<StepStatusDTO> partialUpdate(StepStatusDTO stepStatusDTO) {
        log.debug("Request to partially update StepStatus : {}", stepStatusDTO);

        return stepStatusRepository
            .findById(stepStatusDTO.getId())
            .map(existingStepStatus -> {
                stepStatusMapper.partialUpdate(existingStepStatus, stepStatusDTO);

                return existingStepStatus;
            })
            .map(stepStatusRepository::save)
            .map(stepStatusMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StepStatusDTO> findAll(Pageable pageable) {
        log.debug("Request to get all StepStatuses");
        return stepStatusRepository.findAll(pageable).map(stepStatusMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StepStatusDTO> findOne(UUID id) {
        log.debug("Request to get StepStatus : {}", id);
        return stepStatusRepository.findById(id).map(stepStatusMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete StepStatus : {}", id);
        stepStatusRepository.deleteById(id);
    }
}
