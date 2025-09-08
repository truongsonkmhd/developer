package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentPaymentInfo;
import vn.gov.moit.repository.DocumentPaymentInfoRepository;
import vn.gov.moit.service.DocumentPaymentInfoService;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.mapper.DocumentPaymentInfoMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.DocumentPaymentInfo}.
 */
@Service
@Transactional
public class DocumentPaymentInfoServiceImpl implements DocumentPaymentInfoService {

    private final Logger log = LoggerFactory.getLogger(DocumentPaymentInfoServiceImpl.class);

    private final DocumentPaymentInfoRepository documentPaymentInfoRepository;

    private final DocumentPaymentInfoMapper documentPaymentInfoMapper;

    public DocumentPaymentInfoServiceImpl(
        DocumentPaymentInfoRepository documentPaymentInfoRepository,
        DocumentPaymentInfoMapper documentPaymentInfoMapper
    ) {
        this.documentPaymentInfoRepository = documentPaymentInfoRepository;
        this.documentPaymentInfoMapper = documentPaymentInfoMapper;
    }

    @Override
    public DocumentPaymentInfoDTO save(DocumentPaymentInfoDTO documentPaymentInfoDTO) {
        log.debug("Request to save DocumentPaymentInfo : {}", documentPaymentInfoDTO);
        DocumentPaymentInfo documentPaymentInfo = documentPaymentInfoMapper.toEntity(documentPaymentInfoDTO);
        documentPaymentInfo = documentPaymentInfoRepository.save(documentPaymentInfo);
        return documentPaymentInfoMapper.toDto(documentPaymentInfo);
    }

    @Override
    public DocumentPaymentInfoDTO update(DocumentPaymentInfoDTO documentPaymentInfoDTO) {
        log.debug("Request to update DocumentPaymentInfo : {}", documentPaymentInfoDTO);
        DocumentPaymentInfo documentPaymentInfo = documentPaymentInfoMapper.toEntity(documentPaymentInfoDTO);
        documentPaymentInfo = documentPaymentInfoRepository.save(documentPaymentInfo);
        return documentPaymentInfoMapper.toDto(documentPaymentInfo);
    }

    @Override
    public Optional<DocumentPaymentInfoDTO> partialUpdate(DocumentPaymentInfoDTO documentPaymentInfoDTO) {
        log.debug("Request to partially update DocumentPaymentInfo : {}", documentPaymentInfoDTO);

        return documentPaymentInfoRepository
            .findById(documentPaymentInfoDTO.getId())
            .map(existingDocumentPaymentInfo -> {
                documentPaymentInfoMapper.partialUpdate(existingDocumentPaymentInfo, documentPaymentInfoDTO);

                return existingDocumentPaymentInfo;
            })
            .map(documentPaymentInfoRepository::save)
            .map(documentPaymentInfoMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentPaymentInfoDTO> findAll(Pageable pageable) {
        log.debug("Request to get all DocumentPaymentInfos");
        return documentPaymentInfoRepository.findAll(pageable).map(documentPaymentInfoMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentPaymentInfoDTO> findOne(UUID id) {
        log.debug("Request to get DocumentPaymentInfo : {}", id);
        return documentPaymentInfoRepository.findById(id).map(documentPaymentInfoMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete DocumentPaymentInfo : {}", id);
        documentPaymentInfoRepository.deleteById(id);
    }
}
