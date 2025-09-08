package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentVehicle;
import vn.gov.moit.repository.DocumentVehicleRepository;
import vn.gov.moit.service.DocumentVehicleService;
import vn.gov.moit.service.dto.DocumentVehicleDTO;
import vn.gov.moit.service.mapper.DocumentVehicleMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentVehicle}.
 */
@Service
@Transactional
public class DocumentVehicleServiceImpl implements DocumentVehicleService {

    private final Logger log = LoggerFactory.getLogger(DocumentVehicleServiceImpl.class);

    private final DocumentVehicleRepository documentVehicleRepository;

    private final DocumentVehicleMapper documentVehicleMapper;

    public DocumentVehicleServiceImpl(DocumentVehicleRepository documentVehicleRepository, DocumentVehicleMapper documentVehicleMapper) {
        this.documentVehicleRepository = documentVehicleRepository;
        this.documentVehicleMapper = documentVehicleMapper;
    }

    @Override
    public DocumentVehicleDTO save(DocumentVehicleDTO documentVehicleDTO) {
        log.debug("Request to save DocumentVehicle : {}", documentVehicleDTO);
        DocumentVehicle documentVehicle = documentVehicleMapper.toEntity(documentVehicleDTO);
        documentVehicle = documentVehicleRepository.save(documentVehicle);
        return documentVehicleMapper.toDto(documentVehicle);
    }

    @Override
    public DocumentVehicleDTO update(DocumentVehicleDTO documentVehicleDTO) {
        log.debug("Request to update DocumentVehicle : {}", documentVehicleDTO);
        DocumentVehicle documentVehicle = documentVehicleMapper.toEntity(documentVehicleDTO);
        documentVehicle = documentVehicleRepository.save(documentVehicle);
        return documentVehicleMapper.toDto(documentVehicle);
    }

    @Override
    public Optional<DocumentVehicleDTO> partialUpdate(DocumentVehicleDTO documentVehicleDTO) {
        log.debug("Request to partially update DocumentVehicle : {}", documentVehicleDTO);

        return documentVehicleRepository
            .findById(documentVehicleDTO.getId())
            .map(existingDocumentVehicle -> {
                documentVehicleMapper.partialUpdate(existingDocumentVehicle, documentVehicleDTO);

                return existingDocumentVehicle;
            })
            .map(documentVehicleRepository::save)
            .map(documentVehicleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentVehicleDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentVehicles");
        return documentVehicleRepository.findAll(pageable).map(documentVehicleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentVehicleDTO> findOne(UUID id) {
        log.debug("Request to get DocumentVehicle : {}", id);
        return documentVehicleRepository.findById(id).map(documentVehicleMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentVehicle : {}", id);
        documentVehicleRepository.deleteById(id);
    }
}
