package vn.gov.moit.service.impl;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.repository.ProcessDocRepository;
import vn.gov.moit.service.ProcessDocService;
import vn.gov.moit.service.dto.ProcessDocDTO;
import vn.gov.moit.service.mapper.ProcessDocMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.ProcessDoc}.
 */
@Service
@Transactional
public class ProcessDocServiceImpl implements ProcessDocService {

    private final Logger log = LoggerFactory.getLogger(ProcessDocServiceImpl.class);

    private final ProcessDocRepository processDocRepository;

    private final ProcessDocMapper processDocMapper;

    public ProcessDocServiceImpl(ProcessDocRepository processDocRepository, ProcessDocMapper processDocMapper) {
        this.processDocRepository = processDocRepository;
        this.processDocMapper = processDocMapper;
    }

    @Override
    public ProcessDocDTO save(ProcessDocDTO processDocDTO) {
        log.debug("Request to save ProcessDoc : {}", processDocDTO);
        ProcessDoc processDoc = processDocMapper.toEntity(processDocDTO);
        processDoc = processDocRepository.save(processDoc);
        return processDocMapper.toDto(processDoc);
    }

    @Override
    public ProcessDocDTO update(ProcessDocDTO processDocDTO) {
        log.debug("Request to update ProcessDoc : {}", processDocDTO);
        ProcessDoc processDoc = processDocMapper.toEntity(processDocDTO);
        processDoc = processDocRepository.save(processDoc);
        return processDocMapper.toDto(processDoc);
    }

    @Override
    public Optional<ProcessDocDTO> partialUpdate(ProcessDocDTO processDocDTO) {
        log.debug("Request to partially update ProcessDoc : {}", processDocDTO);

        return processDocRepository
            .findById(processDocDTO.getId())
            .map(existingProcessDoc -> {
                processDocMapper.partialUpdate(existingProcessDoc, processDocDTO);

                return existingProcessDoc;
            })
            .map(processDocRepository::save)
            .map(processDocMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcessDocDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ProcessDocs");
        return processDocRepository.findAll(pageable).map(processDocMapper::toDto);
    }

    public Page<ProcessDocDTO> findAllWithEagerRelationships(Pageable pageable) {
        return processDocRepository.findAllWithEagerRelationships(pageable).map(processDocMapper::toDto);
    }

    /**
     *  Get all the processDocs where Document is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ProcessDocDTO> findAllWhereDocumentIsNull() {
        log.debug("Request to get all processDocs where Document is null");
        return StreamSupport.stream(processDocRepository.findAll().spliterator(), false)
            .filter(processDoc -> processDoc.getDocument() == null)
            .map(processDocMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     *  Get all the processDocs where DocumentEditLicense is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ProcessDocDTO> findAllWhereDocumentEditLicenseIsNull() {
        log.debug("Request to get all processDocs where DocumentEditLicense is null");
        return StreamSupport.stream(processDocRepository.findAll().spliterator(), false)
            .filter(processDoc -> processDoc.getDocumentEditLicense() == null)
            .map(processDocMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     *  Get all the processDocs where DocumentRetrieveLicense is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<ProcessDocDTO> findAllWhereDocumentRetrieveLicenseIsNull() {
        log.debug("Request to get all processDocs where DocumentRetrieveLicense is null");
        return StreamSupport.stream(processDocRepository.findAll().spliterator(), false)
            .filter(processDoc -> processDoc.getDocumentRetrieveLicense() == null)
            .map(processDocMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProcessDocDTO> findOne(UUID id) {
        log.debug("Request to get ProcessDoc : {}", id);
        return processDocRepository.findOneWithEagerRelationships(id).map(processDocMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete ProcessDoc : {}", id);
        processDocRepository.deleteById(id);
    }
}
