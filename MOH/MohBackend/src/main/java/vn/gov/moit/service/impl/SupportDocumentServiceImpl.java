package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.repository.SupportDocumentRepository;
import vn.gov.moit.service.SupportDocumentService;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.mapper.SupportDocumentMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.SupportDocument}.
 */
@Service
@Transactional
public class SupportDocumentServiceImpl implements SupportDocumentService {

    private final Logger log = LoggerFactory.getLogger(SupportDocumentServiceImpl.class);

    private final SupportDocumentRepository supportDocumentRepository;

    private final SupportDocumentMapper supportDocumentMapper;

    public SupportDocumentServiceImpl(SupportDocumentRepository supportDocumentRepository, SupportDocumentMapper supportDocumentMapper) {
        this.supportDocumentRepository = supportDocumentRepository;
        this.supportDocumentMapper = supportDocumentMapper;
    }

    @Override
    public SupportDocumentDTO save(SupportDocumentDTO supportDocumentDTO) {
        log.debug("Request to save SupportDocument : {}", supportDocumentDTO);
        SupportDocument supportDocument = supportDocumentMapper.toEntity(supportDocumentDTO);
        supportDocument = supportDocumentRepository.save(supportDocument);
        return supportDocumentMapper.toDto(supportDocument);
    }

    @Override
    public SupportDocumentDTO update(SupportDocumentDTO supportDocumentDTO) {
        log.debug("Request to update SupportDocument : {}", supportDocumentDTO);
        SupportDocument supportDocument = supportDocumentMapper.toEntity(supportDocumentDTO);
        supportDocument = supportDocumentRepository.save(supportDocument);
        return supportDocumentMapper.toDto(supportDocument);
    }

    @Override
    public Optional<SupportDocumentDTO> partialUpdate(SupportDocumentDTO supportDocumentDTO) {
        log.debug("Request to partially update SupportDocument : {}", supportDocumentDTO);

        return supportDocumentRepository
            .findById(supportDocumentDTO.getId())
            .map(existingSupportDocument -> {
                supportDocumentMapper.partialUpdate(existingSupportDocument, supportDocumentDTO);

                return existingSupportDocument;
            })
            .map(supportDocumentRepository::save)
            .map(supportDocumentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupportDocumentDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SupportDocuments");
        return supportDocumentRepository.findAll(pageable).map(supportDocumentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SupportDocumentDTO> findOne(UUID id) {
        log.debug("Request to get SupportDocument : {}", id);
        return supportDocumentRepository.findById(id).map(supportDocumentMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete SupportDocument : {}", id);
        supportDocumentRepository.deleteById(id);
    }
}
