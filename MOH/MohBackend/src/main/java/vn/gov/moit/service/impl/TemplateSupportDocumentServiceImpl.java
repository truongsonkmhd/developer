package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.TemplateSupportDocument;
import vn.gov.moit.repository.TemplateSupportDocumentRepository;
import vn.gov.moit.service.TemplateSupportDocumentService;
import vn.gov.moit.service.dto.TemplateSupportDocumentDTO;
import vn.gov.moit.service.mapper.TemplateSupportDocumentMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.TemplateSupportDocument}.
 */
@Service
@Transactional
public class TemplateSupportDocumentServiceImpl implements TemplateSupportDocumentService {

    private final Logger log = LoggerFactory.getLogger(TemplateSupportDocumentServiceImpl.class);

    private final TemplateSupportDocumentRepository templateSupportDocumentRepository;

    private final TemplateSupportDocumentMapper templateSupportDocumentMapper;

    public TemplateSupportDocumentServiceImpl(
        TemplateSupportDocumentRepository templateSupportDocumentRepository,
        TemplateSupportDocumentMapper templateSupportDocumentMapper
    ) {
        this.templateSupportDocumentRepository = templateSupportDocumentRepository;
        this.templateSupportDocumentMapper = templateSupportDocumentMapper;
    }

    @Override
    public TemplateSupportDocumentDTO save(TemplateSupportDocumentDTO templateSupportDocumentDTO) {
        log.debug("Request to save TemplateSupportDocument : {}", templateSupportDocumentDTO);
        TemplateSupportDocument templateSupportDocument = templateSupportDocumentMapper.toEntity(templateSupportDocumentDTO);
        templateSupportDocument = templateSupportDocumentRepository.save(templateSupportDocument);
        return templateSupportDocumentMapper.toDto(templateSupportDocument);
    }

    @Override
    public TemplateSupportDocumentDTO update(TemplateSupportDocumentDTO templateSupportDocumentDTO) {
        log.debug("Request to update TemplateSupportDocument : {}", templateSupportDocumentDTO);
        TemplateSupportDocument templateSupportDocument = templateSupportDocumentMapper.toEntity(templateSupportDocumentDTO);
        templateSupportDocument = templateSupportDocumentRepository.save(templateSupportDocument);
        return templateSupportDocumentMapper.toDto(templateSupportDocument);
    }

    @Override
    public Optional<TemplateSupportDocumentDTO> partialUpdate(TemplateSupportDocumentDTO templateSupportDocumentDTO) {
        log.debug("Request to partially update TemplateSupportDocument : {}", templateSupportDocumentDTO);

        return templateSupportDocumentRepository
            .findById(templateSupportDocumentDTO.getId())
            .map(existingTemplateSupportDocument -> {
                templateSupportDocumentMapper.partialUpdate(existingTemplateSupportDocument, templateSupportDocumentDTO);

                return existingTemplateSupportDocument;
            })
            .map(templateSupportDocumentRepository::save)
            .map(templateSupportDocumentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TemplateSupportDocumentDTO> findAll(Pageable pageable) {
        log.debug("Request to get all TemplateSupportDocuments");
        return templateSupportDocumentRepository.findAll(pageable).map(templateSupportDocumentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TemplateSupportDocumentDTO> findOne(UUID id) {
        log.debug("Request to get TemplateSupportDocument : {}", id);
        return templateSupportDocumentRepository.findById(id).map(templateSupportDocumentMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete TemplateSupportDocument : {}", id);
        templateSupportDocumentRepository.deleteById(id);
    }
}
