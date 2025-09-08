package vn.gov.moit.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentCustomFormality;
import vn.gov.moit.repository.DocumentCustomFormalityRepository;
import vn.gov.moit.service.DocumentCustomFormalityService;
import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;
import vn.gov.moit.service.mapper.DocumentCustomFormalityMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentCustomFormality}.
 */
@Service
@Transactional
public class DocumentCustomFormalityServiceImpl implements DocumentCustomFormalityService {

    private final Logger log = LoggerFactory.getLogger(DocumentCustomFormalityServiceImpl.class);

    private final DocumentCustomFormalityRepository documentCustomFormalityRepository;

    private final DocumentCustomFormalityMapper documentCustomFormalityMapper;

    public DocumentCustomFormalityServiceImpl(
        DocumentCustomFormalityRepository documentCustomFormalityRepository,
        DocumentCustomFormalityMapper documentCustomFormalityMapper
    ) {
        this.documentCustomFormalityRepository = documentCustomFormalityRepository;
        this.documentCustomFormalityMapper = documentCustomFormalityMapper;
    }

    @Override
    public DocumentCustomFormalityDTO save(DocumentCustomFormalityDTO documentCustomFormalityDTO) {
        log.debug("Request to save DocumentCustomFormality : {}", documentCustomFormalityDTO);
        DocumentCustomFormality documentCustomFormality = documentCustomFormalityMapper.toEntity(documentCustomFormalityDTO);
        documentCustomFormality = documentCustomFormalityRepository.save(documentCustomFormality);
        return documentCustomFormalityMapper.toDto(documentCustomFormality);
    }

    @Override
    public DocumentCustomFormalityDTO update(DocumentCustomFormalityDTO documentCustomFormalityDTO) {
        log.debug("Request to update DocumentCustomFormality : {}", documentCustomFormalityDTO);
        DocumentCustomFormality documentCustomFormality = documentCustomFormalityMapper.toEntity(documentCustomFormalityDTO);
        documentCustomFormality = documentCustomFormalityRepository.save(documentCustomFormality);
        return documentCustomFormalityMapper.toDto(documentCustomFormality);
    }

    @Override
    public Optional<DocumentCustomFormalityDTO> partialUpdate(DocumentCustomFormalityDTO documentCustomFormalityDTO) {
        log.debug("Request to partially update DocumentCustomFormality : {}", documentCustomFormalityDTO);

        return documentCustomFormalityRepository
            .findById(documentCustomFormalityDTO.getId())
            .map(existingDocumentCustomFormality -> {
                documentCustomFormalityMapper.partialUpdate(existingDocumentCustomFormality, documentCustomFormalityDTO);

                return existingDocumentCustomFormality;
            })
            .map(documentCustomFormalityRepository::save)
            .map(documentCustomFormalityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentCustomFormalityDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentCustomFormalities");
        return documentCustomFormalityRepository.findAll(pageable).map(documentCustomFormalityMapper::toDto);
    }

    @Override
    public List<DocumentCustomFormalityDTO> getAll() {
        log.debug("Request to get all DocumentCustomFormalities");
        return documentCustomFormalityMapper.toDto(documentCustomFormalityRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentCustomFormalityDTO> findOne(UUID id) {
        log.debug("Request to get DocumentCustomFormality : {}", id);
        return documentCustomFormalityRepository.findById(id).map(documentCustomFormalityMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentCustomFormality : {}", id);
        documentCustomFormalityRepository.deleteById(id);
    }
}
