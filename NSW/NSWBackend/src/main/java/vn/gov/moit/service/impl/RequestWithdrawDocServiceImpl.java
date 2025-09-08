package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.RequestWithdrawDoc;
import vn.gov.moit.repository.RequestWithdrawDocRepository;
import vn.gov.moit.service.RequestWithdrawDocService;
import vn.gov.moit.service.dto.RequestWithdrawDocDTO;
import vn.gov.moit.service.mapper.RequestWithdrawDocMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.RequestWithdrawDoc}.
 */
@Service
@Transactional
public class RequestWithdrawDocServiceImpl implements RequestWithdrawDocService {

    private final Logger log = LoggerFactory.getLogger(RequestWithdrawDocServiceImpl.class);

    private final RequestWithdrawDocRepository requestWithdrawDocRepository;

    private final RequestWithdrawDocMapper requestWithdrawDocMapper;

    public RequestWithdrawDocServiceImpl(
        RequestWithdrawDocRepository requestWithdrawDocRepository,
        RequestWithdrawDocMapper requestWithdrawDocMapper
    ) {
        this.requestWithdrawDocRepository = requestWithdrawDocRepository;
        this.requestWithdrawDocMapper = requestWithdrawDocMapper;
    }

    @Override
    public RequestWithdrawDocDTO save(RequestWithdrawDocDTO requestWithdrawDocDTO) {
        log.debug("Request to save RequestWithdrawDoc : {}", requestWithdrawDocDTO);
        RequestWithdrawDoc requestWithdrawDoc = requestWithdrawDocMapper.toEntity(requestWithdrawDocDTO);
        requestWithdrawDoc = requestWithdrawDocRepository.save(requestWithdrawDoc);
        return requestWithdrawDocMapper.toDto(requestWithdrawDoc);
    }

    @Override
    public RequestWithdrawDocDTO update(RequestWithdrawDocDTO requestWithdrawDocDTO) {
        log.debug("Request to update RequestWithdrawDoc : {}", requestWithdrawDocDTO);
        RequestWithdrawDoc requestWithdrawDoc = requestWithdrawDocMapper.toEntity(requestWithdrawDocDTO);
        requestWithdrawDoc = requestWithdrawDocRepository.save(requestWithdrawDoc);
        return requestWithdrawDocMapper.toDto(requestWithdrawDoc);
    }

    @Override
    public Optional<RequestWithdrawDocDTO> partialUpdate(RequestWithdrawDocDTO requestWithdrawDocDTO) {
        log.debug("Request to partially update RequestWithdrawDoc : {}", requestWithdrawDocDTO);

        return requestWithdrawDocRepository
            .findById(requestWithdrawDocDTO.getId())
            .map(existingRequestWithdrawDoc -> {
                requestWithdrawDocMapper.partialUpdate(existingRequestWithdrawDoc, requestWithdrawDocDTO);

                return existingRequestWithdrawDoc;
            })
            .map(requestWithdrawDocRepository::save)
            .map(requestWithdrawDocMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RequestWithdrawDocDTO> findAll(Pageable pageable) {
        log.debug("Request to get all RequestWithdrawDocs");
        return requestWithdrawDocRepository.findAll(pageable).map(requestWithdrawDocMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RequestWithdrawDocDTO> findOne(UUID id) {
        log.debug("Request to get RequestWithdrawDoc : {}", id);
        return requestWithdrawDocRepository.findById(id).map(requestWithdrawDocMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete RequestWithdrawDoc : {}", id);
        requestWithdrawDocRepository.deleteById(id);
    }
}
