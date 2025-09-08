package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentDrugPrecursor;
import vn.gov.moit.repository.DocumentDrugPrecursorRepository;
import vn.gov.moit.service.DocumentDrugPrecursorService;
import vn.gov.moit.service.dto.DocumentDrugPrecursorDTO;
import vn.gov.moit.service.mapper.DocumentDrugPrecursorMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentDrugPrecursor}.
 */
@Service
@Transactional
public class DocumentDrugPrecursorServiceImpl implements DocumentDrugPrecursorService {

    private final Logger log = LoggerFactory.getLogger(DocumentDrugPrecursorServiceImpl.class);

    private final DocumentDrugPrecursorRepository documentDrugPrecursorRepository;

    private final DocumentDrugPrecursorMapper documentDrugPrecursorMapper;

    public DocumentDrugPrecursorServiceImpl(
        DocumentDrugPrecursorRepository documentDrugPrecursorRepository,
        DocumentDrugPrecursorMapper documentDrugPrecursorMapper
    ) {
        this.documentDrugPrecursorRepository = documentDrugPrecursorRepository;
        this.documentDrugPrecursorMapper = documentDrugPrecursorMapper;
    }

    @Override
    public DocumentDrugPrecursorDTO save(DocumentDrugPrecursorDTO documentDrugPrecursorDTO) {
        log.debug("Request to save DocumentDrugPrecursor : {}", documentDrugPrecursorDTO);
        DocumentDrugPrecursor documentDrugPrecursor = documentDrugPrecursorMapper.toEntity(documentDrugPrecursorDTO);
        documentDrugPrecursor = documentDrugPrecursorRepository.save(documentDrugPrecursor);
        return documentDrugPrecursorMapper.toDto(documentDrugPrecursor);
    }

    @Override
    public DocumentDrugPrecursorDTO update(DocumentDrugPrecursorDTO documentDrugPrecursorDTO) {
        log.debug("Request to update DocumentDrugPrecursor : {}", documentDrugPrecursorDTO);
        DocumentDrugPrecursor documentDrugPrecursor = documentDrugPrecursorMapper.toEntity(documentDrugPrecursorDTO);
        documentDrugPrecursor = documentDrugPrecursorRepository.save(documentDrugPrecursor);
        return documentDrugPrecursorMapper.toDto(documentDrugPrecursor);
    }

    @Override
    public Optional<DocumentDrugPrecursorDTO> partialUpdate(DocumentDrugPrecursorDTO documentDrugPrecursorDTO) {
        log.debug("Request to partially update DocumentDrugPrecursor : {}", documentDrugPrecursorDTO);

        return documentDrugPrecursorRepository
            .findById(documentDrugPrecursorDTO.getId())
            .map(existingDocumentDrugPrecursor -> {
                documentDrugPrecursorMapper.partialUpdate(existingDocumentDrugPrecursor, documentDrugPrecursorDTO);

                return existingDocumentDrugPrecursor;
            })
            .map(documentDrugPrecursorRepository::save)
            .map(documentDrugPrecursorMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDrugPrecursorDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentDrugPrecursors");
        return documentDrugPrecursorRepository.findAll(pageable).map(documentDrugPrecursorMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentDrugPrecursorDTO> findOne(UUID id) {
        log.debug("Request to get DocumentDrugPrecursor : {}", id);
        return documentDrugPrecursorRepository.findById(id).map(documentDrugPrecursorMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentDrugPrecursor : {}", id);
        documentDrugPrecursorRepository.deleteById(id);
    }
}
