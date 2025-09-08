package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentBorderGate;
import vn.gov.moit.repository.DocumentBorderGateRepository;
import vn.gov.moit.service.DocumentBorderGateService;
import vn.gov.moit.service.dto.DocumentBorderGateDTO;
import vn.gov.moit.service.mapper.DocumentBorderGateMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentBorderGate}.
 */
@Service
@Transactional
public class DocumentBorderGateServiceImpl implements DocumentBorderGateService {

    private final Logger log = LoggerFactory.getLogger(DocumentBorderGateServiceImpl.class);

    private final DocumentBorderGateRepository documentBorderGateRepository;

    private final DocumentBorderGateMapper documentBorderGateMapper;

    public DocumentBorderGateServiceImpl(
        DocumentBorderGateRepository documentBorderGateRepository,
        DocumentBorderGateMapper documentBorderGateMapper
    ) {
        this.documentBorderGateRepository = documentBorderGateRepository;
        this.documentBorderGateMapper = documentBorderGateMapper;
    }

    @Override
    public DocumentBorderGateDTO save(DocumentBorderGateDTO documentBorderGateDTO) {
        log.debug("Request to save DocumentBorderGate : {}", documentBorderGateDTO);
        DocumentBorderGate documentBorderGate = documentBorderGateMapper.toEntity(documentBorderGateDTO);
        documentBorderGate = documentBorderGateRepository.save(documentBorderGate);
        return documentBorderGateMapper.toDto(documentBorderGate);
    }

    @Override
    public DocumentBorderGateDTO update(DocumentBorderGateDTO documentBorderGateDTO) {
        log.debug("Request to update DocumentBorderGate : {}", documentBorderGateDTO);
        DocumentBorderGate documentBorderGate = documentBorderGateMapper.toEntity(documentBorderGateDTO);
        documentBorderGate = documentBorderGateRepository.save(documentBorderGate);
        return documentBorderGateMapper.toDto(documentBorderGate);
    }

    @Override
    public Optional<DocumentBorderGateDTO> partialUpdate(DocumentBorderGateDTO documentBorderGateDTO) {
        log.debug("Request to partially update DocumentBorderGate : {}", documentBorderGateDTO);

        return documentBorderGateRepository
            .findById(documentBorderGateDTO.getId())
            .map(existingDocumentBorderGate -> {
                documentBorderGateMapper.partialUpdate(existingDocumentBorderGate, documentBorderGateDTO);

                return existingDocumentBorderGate;
            })
            .map(documentBorderGateRepository::save)
            .map(documentBorderGateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentBorderGateDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentBorderGates");
        return documentBorderGateRepository.findAll(pageable).map(documentBorderGateMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentBorderGateDTO> findOne(UUID id) {
        log.debug("Request to get DocumentBorderGate : {}", id);
        return documentBorderGateRepository.findById(id).map(documentBorderGateMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentBorderGate : {}", id);
        documentBorderGateRepository.deleteById(id);
    }
}
