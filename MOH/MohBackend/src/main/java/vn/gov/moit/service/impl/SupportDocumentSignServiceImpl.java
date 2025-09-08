package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.SupportDocumentSign;
import vn.gov.moit.repository.SupportDocumentSignRepository;
import vn.gov.moit.service.SupportDocumentSignService;
import vn.gov.moit.service.dto.SupportDocumentSignDTO;
import vn.gov.moit.service.mapper.SupportDocumentSignMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.SupportDocumentSign}.
 */
@Service
@Transactional
public class SupportDocumentSignServiceImpl implements SupportDocumentSignService {

    private final Logger log = LoggerFactory.getLogger(SupportDocumentSignServiceImpl.class);

    private final SupportDocumentSignRepository supportDocumentSignRepository;

    private final SupportDocumentSignMapper supportDocumentSignMapper;

    public SupportDocumentSignServiceImpl(
        SupportDocumentSignRepository supportDocumentSignRepository,
        SupportDocumentSignMapper supportDocumentSignMapper
    ) {
        this.supportDocumentSignRepository = supportDocumentSignRepository;
        this.supportDocumentSignMapper = supportDocumentSignMapper;
    }

    @Override
    public SupportDocumentSignDTO save(SupportDocumentSignDTO supportDocumentSignDTO) {
        log.debug("Request to save SupportDocumentSign : {}", supportDocumentSignDTO);
        SupportDocumentSign supportDocumentSign = supportDocumentSignMapper.toEntity(supportDocumentSignDTO);
        supportDocumentSign = supportDocumentSignRepository.save(supportDocumentSign);
        return supportDocumentSignMapper.toDto(supportDocumentSign);
    }

    @Override
    public SupportDocumentSignDTO update(SupportDocumentSignDTO supportDocumentSignDTO) {
        log.debug("Request to update SupportDocumentSign : {}", supportDocumentSignDTO);
        SupportDocumentSign supportDocumentSign = supportDocumentSignMapper.toEntity(supportDocumentSignDTO);
        supportDocumentSign = supportDocumentSignRepository.save(supportDocumentSign);
        return supportDocumentSignMapper.toDto(supportDocumentSign);
    }

    @Override
    public Optional<SupportDocumentSignDTO> partialUpdate(SupportDocumentSignDTO supportDocumentSignDTO) {
        log.debug("Request to partially update SupportDocumentSign : {}", supportDocumentSignDTO);

        return supportDocumentSignRepository
            .findById(supportDocumentSignDTO.getId())
            .map(existingSupportDocumentSign -> {
                supportDocumentSignMapper.partialUpdate(existingSupportDocumentSign, supportDocumentSignDTO);

                return existingSupportDocumentSign;
            })
            .map(supportDocumentSignRepository::save)
            .map(supportDocumentSignMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupportDocumentSignDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SupportDocumentSigns");
        return supportDocumentSignRepository.findAll(pageable).map(supportDocumentSignMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SupportDocumentSignDTO> findOne(UUID id) {
        log.debug("Request to get SupportDocumentSign : {}", id);
        return supportDocumentSignRepository.findById(id).map(supportDocumentSignMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete SupportDocumentSign : {}", id);
        supportDocumentSignRepository.deleteById(id);
    }
}
