package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentHistory;
import vn.gov.moit.repository.DocumentHistoryRepository;
import vn.gov.moit.service.DocumentHistoryService;
import vn.gov.moit.service.dto.DocumentHistoryDTO;
import vn.gov.moit.service.mapper.DocumentHistoryMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentHistory}.
 */
@Service
@Transactional
public class DocumentHistoryServiceImpl implements DocumentHistoryService {

    private final Logger log = LoggerFactory.getLogger(DocumentHistoryServiceImpl.class);

    private final DocumentHistoryRepository documentHistoryRepository;

    private final DocumentHistoryMapper documentHistoryMapper;

    public DocumentHistoryServiceImpl(DocumentHistoryRepository documentHistoryRepository, DocumentHistoryMapper documentHistoryMapper) {
        this.documentHistoryRepository = documentHistoryRepository;
        this.documentHistoryMapper = documentHistoryMapper;
    }

    @Override
    public DocumentHistoryDTO save(DocumentHistoryDTO documentHistoryDTO) {
        log.debug("Request to save DocumentHistory : {}", documentHistoryDTO);
        DocumentHistory documentHistory = documentHistoryMapper.toEntity(documentHistoryDTO);
        documentHistory = documentHistoryRepository.save(documentHistory);
        return documentHistoryMapper.toDto(documentHistory);
    }

    @Override
    public DocumentHistoryDTO update(DocumentHistoryDTO documentHistoryDTO) {
        log.debug("Request to update DocumentHistory : {}", documentHistoryDTO);
        DocumentHistory documentHistory = documentHistoryMapper.toEntity(documentHistoryDTO);
        documentHistory = documentHistoryRepository.save(documentHistory);
        return documentHistoryMapper.toDto(documentHistory);
    }

    @Override
    public Optional<DocumentHistoryDTO> partialUpdate(DocumentHistoryDTO documentHistoryDTO) {
        log.debug("Request to partially update DocumentHistory : {}", documentHistoryDTO);

        return documentHistoryRepository
            .findById(documentHistoryDTO.getId())
            .map(existingDocumentHistory -> {
                documentHistoryMapper.partialUpdate(existingDocumentHistory, documentHistoryDTO);

                return existingDocumentHistory;
            })
            .map(documentHistoryRepository::save)
            .map(documentHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentHistoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentHistories");
        return documentHistoryRepository.findAll(pageable).map(documentHistoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentHistoryDTO> findOne(UUID id) {
        log.debug("Request to get DocumentHistory : {}", id);
        return documentHistoryRepository.findById(id).map(documentHistoryMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentHistory : {}", id);
        documentHistoryRepository.deleteById(id);
    }
}
