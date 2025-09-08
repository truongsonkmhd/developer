package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentPaymentHistory;
import vn.gov.moit.repository.DocumentPaymentHistoryRepository;
import vn.gov.moit.service.DocumentPaymentHistoryService;
import vn.gov.moit.service.dto.DocumentPaymentHistoryDTO;
import vn.gov.moit.service.mapper.DocumentPaymentHistoryMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentPaymentHistory}.
 */
@Service
@Transactional
public class DocumentPaymentHistoryServiceImpl implements DocumentPaymentHistoryService {

    private final Logger log = LoggerFactory.getLogger(DocumentPaymentHistoryServiceImpl.class);

    private final DocumentPaymentHistoryRepository documentPaymentHistoryRepository;

    private final DocumentPaymentHistoryMapper documentPaymentHistoryMapper;

    public DocumentPaymentHistoryServiceImpl(
        DocumentPaymentHistoryRepository documentPaymentHistoryRepository,
        DocumentPaymentHistoryMapper documentPaymentHistoryMapper
    ) {
        this.documentPaymentHistoryRepository = documentPaymentHistoryRepository;
        this.documentPaymentHistoryMapper = documentPaymentHistoryMapper;
    }

    @Override
    public DocumentPaymentHistoryDTO save(DocumentPaymentHistoryDTO documentPaymentHistoryDTO) {
        log.debug("Request to save DocumentPaymentHistory : {}", documentPaymentHistoryDTO);
        DocumentPaymentHistory documentPaymentHistory = documentPaymentHistoryMapper.toEntity(documentPaymentHistoryDTO);
        documentPaymentHistory = documentPaymentHistoryRepository.save(documentPaymentHistory);
        return documentPaymentHistoryMapper.toDto(documentPaymentHistory);
    }

    @Override
    public DocumentPaymentHistoryDTO update(DocumentPaymentHistoryDTO documentPaymentHistoryDTO) {
        log.debug("Request to update DocumentPaymentHistory : {}", documentPaymentHistoryDTO);
        DocumentPaymentHistory documentPaymentHistory = documentPaymentHistoryMapper.toEntity(documentPaymentHistoryDTO);
        documentPaymentHistory = documentPaymentHistoryRepository.save(documentPaymentHistory);
        return documentPaymentHistoryMapper.toDto(documentPaymentHistory);
    }

    @Override
    public Optional<DocumentPaymentHistoryDTO> partialUpdate(DocumentPaymentHistoryDTO documentPaymentHistoryDTO) {
        log.debug("Request to partially update DocumentPaymentHistory : {}", documentPaymentHistoryDTO);

        return documentPaymentHistoryRepository
            .findById(documentPaymentHistoryDTO.getId())
            .map(existingDocumentPaymentHistory -> {
                documentPaymentHistoryMapper.partialUpdate(existingDocumentPaymentHistory, documentPaymentHistoryDTO);

                return existingDocumentPaymentHistory;
            })
            .map(documentPaymentHistoryRepository::save)
            .map(documentPaymentHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentPaymentHistoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentPaymentHistories");
        return documentPaymentHistoryRepository.findAll(pageable).map(documentPaymentHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentPaymentHistoryDTO> findOne(UUID id) {
        log.debug("Request to get DocumentPaymentHistory : {}", id);
        return documentPaymentHistoryRepository.findById(id).map(documentPaymentHistoryMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentPaymentHistory : {}", id);
        documentPaymentHistoryRepository.deleteById(id);
    }
}
