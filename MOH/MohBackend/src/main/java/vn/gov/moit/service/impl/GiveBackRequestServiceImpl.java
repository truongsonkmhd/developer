package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.GiveBackRequest;
import vn.gov.moit.repository.GiveBackRequestRepository;
import vn.gov.moit.service.GiveBackRequestService;
import vn.gov.moit.service.dto.GiveBackRequestDTO;
import vn.gov.moit.service.mapper.GiveBackRequestMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.GiveBackRequest}.
 */
@Service
@Transactional
public class GiveBackRequestServiceImpl implements GiveBackRequestService {

    private final Logger log = LoggerFactory.getLogger(GiveBackRequestServiceImpl.class);

    private final GiveBackRequestRepository giveBackRequestRepository;

    private final GiveBackRequestMapper giveBackRequestMapper;

    public GiveBackRequestServiceImpl(GiveBackRequestRepository giveBackRequestRepository, GiveBackRequestMapper giveBackRequestMapper) {
        this.giveBackRequestRepository = giveBackRequestRepository;
        this.giveBackRequestMapper = giveBackRequestMapper;
    }

    @Override
    public GiveBackRequestDTO save(GiveBackRequestDTO giveBackRequestDTO) {
        log.debug("Request to save GiveBackRequest : {}", giveBackRequestDTO);
        GiveBackRequest giveBackRequest = giveBackRequestMapper.toEntity(giveBackRequestDTO);
        giveBackRequest = giveBackRequestRepository.save(giveBackRequest);
        return giveBackRequestMapper.toDto(giveBackRequest);
    }

    @Override
    public GiveBackRequestDTO update(GiveBackRequestDTO giveBackRequestDTO) {
        log.debug("Request to update GiveBackRequest : {}", giveBackRequestDTO);
        GiveBackRequest giveBackRequest = giveBackRequestMapper.toEntity(giveBackRequestDTO);
        giveBackRequest = giveBackRequestRepository.save(giveBackRequest);
        return giveBackRequestMapper.toDto(giveBackRequest);
    }

    @Override
    public Optional<GiveBackRequestDTO> partialUpdate(GiveBackRequestDTO giveBackRequestDTO) {
        log.debug("Request to partially update GiveBackRequest : {}", giveBackRequestDTO);

        return giveBackRequestRepository
            .findById(giveBackRequestDTO.getId())
            .map(existingGiveBackRequest -> {
                giveBackRequestMapper.partialUpdate(existingGiveBackRequest, giveBackRequestDTO);

                return existingGiveBackRequest;
            })
            .map(giveBackRequestRepository::save)
            .map(giveBackRequestMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GiveBackRequestDTO> findAll(Pageable pageable) {
        log.debug("Request to get all GiveBackRequests");
        return giveBackRequestRepository.findAll(pageable).map(giveBackRequestMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GiveBackRequestDTO> findOne(UUID id) {
        log.debug("Request to get GiveBackRequest : {}", id);
        return giveBackRequestRepository.findById(id).map(giveBackRequestMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete GiveBackRequest : {}", id);
        giveBackRequestRepository.deleteById(id);
    }
}
