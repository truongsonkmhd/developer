package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentAttachmentType;
import vn.gov.moit.repository.DocumentAttachmentTypeRepository;
import vn.gov.moit.service.DocumentAttachmentTypeService;
import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;
import vn.gov.moit.service.mapper.DocumentAttachmentTypeMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentAttachmentType}.
 */
@Service
@Transactional
public class DocumentAttachmentTypeServiceImpl implements DocumentAttachmentTypeService {

    private final Logger log = LoggerFactory.getLogger(DocumentAttachmentTypeServiceImpl.class);

    private final DocumentAttachmentTypeRepository documentAttachmentTypeRepository;

    private final DocumentAttachmentTypeMapper documentAttachmentTypeMapper;

    public DocumentAttachmentTypeServiceImpl(
        DocumentAttachmentTypeRepository documentAttachmentTypeRepository,
        DocumentAttachmentTypeMapper documentAttachmentTypeMapper
    ) {
        this.documentAttachmentTypeRepository = documentAttachmentTypeRepository;
        this.documentAttachmentTypeMapper = documentAttachmentTypeMapper;
    }

    @Override
    public DocumentAttachmentTypeDTO save(DocumentAttachmentTypeDTO documentAttachmentTypeDTO) {
        log.debug("Request to save DocumentAttachmentType : {}", documentAttachmentTypeDTO);
        DocumentAttachmentType documentAttachmentType = documentAttachmentTypeMapper.toEntity(documentAttachmentTypeDTO);
        documentAttachmentType = documentAttachmentTypeRepository.save(documentAttachmentType);
        return documentAttachmentTypeMapper.toDto(documentAttachmentType);
    }

    @Override
    public DocumentAttachmentTypeDTO update(DocumentAttachmentTypeDTO documentAttachmentTypeDTO) {
        log.debug("Request to update DocumentAttachmentType : {}", documentAttachmentTypeDTO);
        DocumentAttachmentType documentAttachmentType = documentAttachmentTypeMapper.toEntity(documentAttachmentTypeDTO);
        documentAttachmentType = documentAttachmentTypeRepository.save(documentAttachmentType);
        return documentAttachmentTypeMapper.toDto(documentAttachmentType);
    }

    @Override
    public Optional<DocumentAttachmentTypeDTO> partialUpdate(DocumentAttachmentTypeDTO documentAttachmentTypeDTO) {
        log.debug("Request to partially update DocumentAttachmentType : {}", documentAttachmentTypeDTO);

        return documentAttachmentTypeRepository
            .findById(documentAttachmentTypeDTO.getId())
            .map(existingDocumentAttachmentType -> {
                documentAttachmentTypeMapper.partialUpdate(existingDocumentAttachmentType, documentAttachmentTypeDTO);

                return existingDocumentAttachmentType;
            })
            .map(documentAttachmentTypeRepository::save)
            .map(documentAttachmentTypeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentAttachmentTypeDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentAttachmentTypes");
        return documentAttachmentTypeRepository.findAll(pageable).map(documentAttachmentTypeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentAttachmentTypeDTO> findOne(UUID id) {
        log.debug("Request to get DocumentAttachmentType : {}", id);
        return documentAttachmentTypeRepository.findById(id).map(documentAttachmentTypeMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentAttachmentType : {}", id);
        documentAttachmentTypeRepository.deleteById(id);
    }
}
