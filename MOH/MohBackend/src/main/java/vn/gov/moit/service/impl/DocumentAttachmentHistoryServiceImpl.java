package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentAttachmentHistory;
import vn.gov.moit.repository.DocumentAttachmentHistoryRepository;
import vn.gov.moit.service.DocumentAttachmentHistoryService;
import vn.gov.moit.service.dto.DocumentAttachmentHistoryDTO;
import vn.gov.moit.service.mapper.DocumentAttachmentHistoryMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentAttachmentHistory}.
 */
@Service
@Transactional
public class DocumentAttachmentHistoryServiceImpl implements DocumentAttachmentHistoryService {

    private final Logger log = LoggerFactory.getLogger(DocumentAttachmentHistoryServiceImpl.class);

    private final DocumentAttachmentHistoryRepository documentAttachmentHistoryRepository;

    private final DocumentAttachmentHistoryMapper documentAttachmentHistoryMapper;

    public DocumentAttachmentHistoryServiceImpl(
        DocumentAttachmentHistoryRepository documentAttachmentHistoryRepository,
        DocumentAttachmentHistoryMapper documentAttachmentHistoryMapper
    ) {
        this.documentAttachmentHistoryRepository = documentAttachmentHistoryRepository;
        this.documentAttachmentHistoryMapper = documentAttachmentHistoryMapper;
    }

    @Override
    public DocumentAttachmentHistoryDTO save(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO) {
        log.debug("Request to save DocumentAttachmentHistory : {}", documentAttachmentHistoryDTO);
        DocumentAttachmentHistory documentAttachmentHistory = documentAttachmentHistoryMapper.toEntity(documentAttachmentHistoryDTO);
        documentAttachmentHistory = documentAttachmentHistoryRepository.save(documentAttachmentHistory);
        return documentAttachmentHistoryMapper.toDto(documentAttachmentHistory);
    }

    @Override
    public DocumentAttachmentHistoryDTO update(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO) {
        log.debug("Request to update DocumentAttachmentHistory : {}", documentAttachmentHistoryDTO);
        DocumentAttachmentHistory documentAttachmentHistory = documentAttachmentHistoryMapper.toEntity(documentAttachmentHistoryDTO);
        documentAttachmentHistory = documentAttachmentHistoryRepository.save(documentAttachmentHistory);
        return documentAttachmentHistoryMapper.toDto(documentAttachmentHistory);
    }

    @Override
    public Optional<DocumentAttachmentHistoryDTO> partialUpdate(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO) {
        log.debug("Request to partially update DocumentAttachmentHistory : {}", documentAttachmentHistoryDTO);

        return documentAttachmentHistoryRepository
            .findById(documentAttachmentHistoryDTO.getId())
            .map(existingDocumentAttachmentHistory -> {
                documentAttachmentHistoryMapper.partialUpdate(existingDocumentAttachmentHistory, documentAttachmentHistoryDTO);

                return existingDocumentAttachmentHistory;
            })
            .map(documentAttachmentHistoryRepository::save)
            .map(documentAttachmentHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentAttachmentHistoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentAttachmentHistories");
        return documentAttachmentHistoryRepository.findAll(pageable).map(documentAttachmentHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentAttachmentHistoryDTO> findOne(UUID id) {
        log.debug("Request to get DocumentAttachmentHistory : {}", id);
        return documentAttachmentHistoryRepository.findById(id).map(documentAttachmentHistoryMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentAttachmentHistory : {}", id);
        documentAttachmentHistoryRepository.deleteById(id);
    }
}
