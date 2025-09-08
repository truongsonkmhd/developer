package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentAttachment;
import vn.gov.moit.repository.DocumentAttachmentRepository;
import vn.gov.moit.service.DocumentAttachmentService;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentAttachment}.
 */
@Service
@Transactional
public class DocumentAttachmentServiceImpl implements DocumentAttachmentService {

    private final Logger log = LoggerFactory.getLogger(DocumentAttachmentServiceImpl.class);

    private final DocumentAttachmentRepository documentAttachmentRepository;

    private final DocumentAttachmentMapper documentAttachmentMapper;

    public DocumentAttachmentServiceImpl(
        DocumentAttachmentRepository documentAttachmentRepository,
        DocumentAttachmentMapper documentAttachmentMapper
    ) {
        this.documentAttachmentRepository = documentAttachmentRepository;
        this.documentAttachmentMapper = documentAttachmentMapper;
    }

    @Override
    public DocumentAttachmentDTO save(DocumentAttachmentDTO documentAttachmentDTO) {
        log.debug("Request to save DocumentAttachment : {}", documentAttachmentDTO);
        DocumentAttachment documentAttachment = documentAttachmentMapper.toEntity(documentAttachmentDTO);
        documentAttachment = documentAttachmentRepository.save(documentAttachment);
        return documentAttachmentMapper.toDto(documentAttachment);
    }

    @Override
    public DocumentAttachmentDTO update(DocumentAttachmentDTO documentAttachmentDTO) {
        log.debug("Request to update DocumentAttachment : {}", documentAttachmentDTO);
        DocumentAttachment documentAttachment = documentAttachmentMapper.toEntity(documentAttachmentDTO);
        documentAttachment = documentAttachmentRepository.save(documentAttachment);
        return documentAttachmentMapper.toDto(documentAttachment);
    }

    @Override
    public Optional<DocumentAttachmentDTO> partialUpdate(DocumentAttachmentDTO documentAttachmentDTO) {
        log.debug("Request to partially update DocumentAttachment : {}", documentAttachmentDTO);

        return documentAttachmentRepository
            .findById(documentAttachmentDTO.getId())
            .map(existingDocumentAttachment -> {
                documentAttachmentMapper.partialUpdate(existingDocumentAttachment, documentAttachmentDTO);

                return existingDocumentAttachment;
            })
            .map(documentAttachmentRepository::save)
            .map(documentAttachmentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentAttachmentDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentAttachments");
        return documentAttachmentRepository.findAll(pageable).map(documentAttachmentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentAttachmentDTO> findOne(UUID id) {
        log.debug("Request to get DocumentAttachment : {}", id);
        return documentAttachmentRepository.findById(id).map(documentAttachmentMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentAttachment : {}", id);
        documentAttachmentRepository.deleteById(id);
    }
}
