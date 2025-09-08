package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.NswStatus;
import vn.gov.moit.repository.NswStatusRepository;
import vn.gov.moit.service.NswStatusService;
import vn.gov.moit.service.dto.NswStatusDTO;
import vn.gov.moit.service.mapper.NswStatusMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.NswStatus}.
 */
@Service
@Transactional
public class NswStatusServiceImpl implements NswStatusService {

    private final Logger log = LoggerFactory.getLogger(NswStatusServiceImpl.class);

    private final NswStatusRepository nswStatusRepository;

    private final NswStatusMapper nswStatusMapper;

    public NswStatusServiceImpl(NswStatusRepository nswStatusRepository, NswStatusMapper nswStatusMapper) {
        this.nswStatusRepository = nswStatusRepository;
        this.nswStatusMapper = nswStatusMapper;
    }

    @Override
    public NswStatusDTO save(NswStatusDTO nswStatusDTO) {
        log.debug("Request to save NswStatus : {}", nswStatusDTO);
        NswStatus nswStatus = nswStatusMapper.toEntity(nswStatusDTO);
        nswStatus = nswStatusRepository.save(nswStatus);
        return nswStatusMapper.toDto(nswStatus);
    }

    @Override
    public NswStatusDTO update(NswStatusDTO nswStatusDTO) {
        log.debug("Request to update NswStatus : {}", nswStatusDTO);
        NswStatus nswStatus = nswStatusMapper.toEntity(nswStatusDTO);
        nswStatus = nswStatusRepository.save(nswStatus);
        return nswStatusMapper.toDto(nswStatus);
    }

    @Override
    public Optional<NswStatusDTO> partialUpdate(NswStatusDTO nswStatusDTO) {
        log.debug("Request to partially update NswStatus : {}", nswStatusDTO);

        return nswStatusRepository
            .findById(nswStatusDTO.getId())
            .map(existingNswStatus -> {
                nswStatusMapper.partialUpdate(existingNswStatus, nswStatusDTO);

                return existingNswStatus;
            })
            .map(nswStatusRepository::save)
            .map(nswStatusMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NswStatusDTO> findAll(Pageable pageable) {
        log.debug("Request to get all NswStatuses");
        return nswStatusRepository.findAll(pageable).map(nswStatusMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NswStatusDTO> findOne(UUID id) {
        log.debug("Request to get NswStatus : {}", id);
        return nswStatusRepository.findById(id).map(nswStatusMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete NswStatus : {}", id);
        nswStatusRepository.deleteById(id);
    }
}
