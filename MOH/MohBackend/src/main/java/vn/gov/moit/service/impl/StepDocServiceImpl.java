package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.repository.StepDocRepository;
import vn.gov.moit.service.StepDocService;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.mapper.StepDocMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.StepDoc}.
 */
@Service
@Transactional
public class StepDocServiceImpl implements StepDocService {

    private final Logger log = LoggerFactory.getLogger(StepDocServiceImpl.class);

    private final StepDocRepository stepDocRepository;

    private final StepDocMapper stepDocMapper;

    public StepDocServiceImpl(StepDocRepository stepDocRepository, StepDocMapper stepDocMapper) {
        this.stepDocRepository = stepDocRepository;
        this.stepDocMapper = stepDocMapper;
    }

    @Override
    public StepDocDTO save(StepDocDTO stepDocDTO) {
        log.debug("Request to save StepDoc : {}", stepDocDTO);
        StepDoc stepDoc = stepDocMapper.toEntity(stepDocDTO);
        stepDoc = stepDocRepository.save(stepDoc);
        return stepDocMapper.toDto(stepDoc);
    }

    @Override
    public StepDocDTO update(StepDocDTO stepDocDTO) {
        log.debug("Request to update StepDoc : {}", stepDocDTO);
        StepDoc stepDoc = stepDocMapper.toEntity(stepDocDTO);
        stepDoc = stepDocRepository.save(stepDoc);
        return stepDocMapper.toDto(stepDoc);
    }

    @Override
    public Optional<StepDocDTO> partialUpdate(StepDocDTO stepDocDTO) {
        log.debug("Request to partially update StepDoc : {}", stepDocDTO);

        return stepDocRepository
            .findById(stepDocDTO.getId())
            .map(existingStepDoc -> {
                stepDocMapper.partialUpdate(existingStepDoc, stepDocDTO);

                return existingStepDoc;
            })
            .map(stepDocRepository::save)
            .map(stepDocMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StepDocDTO> findAll(Pageable pageable) {
        log.debug("Request to get all StepDocs");
        return stepDocRepository.findAll(pageable).map(stepDocMapper::toDto);
    }

    public Page<StepDocDTO> findAllWithEagerRelationships(Pageable pageable) {
        return stepDocRepository.findAllWithEagerRelationships(pageable).map(stepDocMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StepDocDTO> findOne(UUID id) {
        log.debug("Request to get StepDoc : {}", id);
        return stepDocRepository.findOneWithEagerRelationships(id).map(stepDocMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete StepDoc : {}", id);
        stepDocRepository.deleteById(id);
    }
}
