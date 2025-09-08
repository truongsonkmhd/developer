package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Process;
import vn.gov.moit.repository.ProcessRepository;
import vn.gov.moit.service.ProcessService;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.mapper.ProcessMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.Process}.
 */
@Service
@Transactional
public class ProcessServiceImpl implements ProcessService {

    private final Logger log = LoggerFactory.getLogger(ProcessServiceImpl.class);

    private final ProcessRepository processRepository;

    private final ProcessMapper processMapper;

    public ProcessServiceImpl(ProcessRepository processRepository, ProcessMapper processMapper) {
        this.processRepository = processRepository;
        this.processMapper = processMapper;
    }

    @Override
    public ProcessDTO save(ProcessDTO processDTO) {
        log.debug("Request to save Process : {}", processDTO);
        Process process = processMapper.toEntity(processDTO);
        process = processRepository.save(process);
        return processMapper.toDto(process);
    }

    @Override
    public ProcessDTO update(ProcessDTO processDTO) {
        log.debug("Request to update Process : {}", processDTO);
        Process process = processMapper.toEntity(processDTO);
        process = processRepository.save(process);
        return processMapper.toDto(process);
    }

    @Override
    public Optional<ProcessDTO> partialUpdate(ProcessDTO processDTO) {
        log.debug("Request to partially update Process : {}", processDTO);

        return processRepository
            .findById(processDTO.getId())
            .map(existingProcess -> {
                processMapper.partialUpdate(existingProcess, processDTO);

                return existingProcess;
            })
            .map(processRepository::save)
            .map(processMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcessDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Processes");
        return processRepository.findAll(pageable).map(processMapper::toDto);
    }

    public Page<ProcessDTO> findAllWithEagerRelationships(Pageable pageable) {
        return processRepository.findAllWithEagerRelationships(pageable).map(processMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProcessDTO> findOne(UUID id) {
        log.debug("Request to get Process : {}", id);
        return processRepository.findOneWithEagerRelationships(id).map(processMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete Process : {}", id);
        processRepository.deleteById(id);
    }
}
