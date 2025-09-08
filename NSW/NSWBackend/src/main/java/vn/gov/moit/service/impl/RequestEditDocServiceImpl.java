package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.RequestEditDoc;
import vn.gov.moit.repository.RequestEditDocRepository;
import vn.gov.moit.service.RequestEditDocService;
import vn.gov.moit.service.dto.RequestEditDocDTO;
import vn.gov.moit.service.mapper.RequestEditDocMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.RequestEditDoc}.
 */
@Service
@Transactional
public class RequestEditDocServiceImpl implements RequestEditDocService {

    private final Logger log = LoggerFactory.getLogger(RequestEditDocServiceImpl.class);

    private final RequestEditDocRepository requestEditDocRepository;

    private final RequestEditDocMapper requestEditDocMapper;

    public RequestEditDocServiceImpl(RequestEditDocRepository requestEditDocRepository, RequestEditDocMapper requestEditDocMapper) {
        this.requestEditDocRepository = requestEditDocRepository;
        this.requestEditDocMapper = requestEditDocMapper;
    }

    @Override
    public RequestEditDocDTO save(RequestEditDocDTO requestEditDocDTO) {
        log.debug("Request to save RequestEditDoc : {}", requestEditDocDTO);
        RequestEditDoc requestEditDoc = requestEditDocMapper.toEntity(requestEditDocDTO);
        requestEditDoc = requestEditDocRepository.save(requestEditDoc);
        return requestEditDocMapper.toDto(requestEditDoc);
    }

    @Override
    public RequestEditDocDTO update(RequestEditDocDTO requestEditDocDTO) {
        log.debug("Request to update RequestEditDoc : {}", requestEditDocDTO);
        RequestEditDoc requestEditDoc = requestEditDocMapper.toEntity(requestEditDocDTO);
        requestEditDoc = requestEditDocRepository.save(requestEditDoc);
        return requestEditDocMapper.toDto(requestEditDoc);
    }

    @Override
    public Optional<RequestEditDocDTO> partialUpdate(RequestEditDocDTO requestEditDocDTO) {
        log.debug("Request to partially update RequestEditDoc : {}", requestEditDocDTO);

        return requestEditDocRepository
            .findById(requestEditDocDTO.getId())
            .map(existingRequestEditDoc -> {
                requestEditDocMapper.partialUpdate(existingRequestEditDoc, requestEditDocDTO);

                return existingRequestEditDoc;
            })
            .map(requestEditDocRepository::save)
            .map(requestEditDocMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RequestEditDocDTO> findAll(Pageable pageable) {
        log.debug("Request to get all RequestEditDocs");
        return requestEditDocRepository.findAll(pageable).map(requestEditDocMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RequestEditDocDTO> findOne(UUID id) {
        log.debug("Request to get RequestEditDoc : {}", id);
        return requestEditDocRepository.findById(id).map(requestEditDocMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete RequestEditDoc : {}", id);
        requestEditDocRepository.deleteById(id);
    }
}
