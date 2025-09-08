package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.SignatureInformation;
import vn.gov.moit.repository.SignatureInformationRepository;
import vn.gov.moit.service.SignatureInformationService;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.mapper.SignatureInformationMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.SignatureInformation}.
 */
@Service
@Transactional
public class SignatureInformationServiceImpl implements SignatureInformationService {

    private final Logger log = LoggerFactory.getLogger(SignatureInformationServiceImpl.class);

    private final SignatureInformationRepository signatureInformationRepository;

    private final SignatureInformationMapper signatureInformationMapper;

    public SignatureInformationServiceImpl(
        SignatureInformationRepository signatureInformationRepository,
        SignatureInformationMapper signatureInformationMapper
    ) {
        this.signatureInformationRepository = signatureInformationRepository;
        this.signatureInformationMapper = signatureInformationMapper;
    }

    @Override
    public SignatureInformationDTO save(SignatureInformationDTO signatureInformationDTO) {
        log.debug("Request to save SignatureInformation : {}", signatureInformationDTO);
        SignatureInformation signatureInformation = signatureInformationMapper.toEntity(signatureInformationDTO);
        signatureInformation = signatureInformationRepository.save(signatureInformation);
        return signatureInformationMapper.toDto(signatureInformation);
    }

    @Override
    public SignatureInformationDTO update(SignatureInformationDTO signatureInformationDTO) {
        log.debug("Request to update SignatureInformation : {}", signatureInformationDTO);
        SignatureInformation signatureInformation = signatureInformationMapper.toEntity(signatureInformationDTO);
        signatureInformation = signatureInformationRepository.save(signatureInformation);
        return signatureInformationMapper.toDto(signatureInformation);
    }

    @Override
    public Optional<SignatureInformationDTO> partialUpdate(SignatureInformationDTO signatureInformationDTO) {
        log.debug("Request to partially update SignatureInformation : {}", signatureInformationDTO);

        return signatureInformationRepository
            .findById(signatureInformationDTO.getId())
            .map(existingSignatureInformation -> {
                signatureInformationMapper.partialUpdate(existingSignatureInformation, signatureInformationDTO);

                return existingSignatureInformation;
            })
            .map(signatureInformationRepository::save)
            .map(signatureInformationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SignatureInformationDTO> findAll(Pageable pageable) {
        log.debug("Request to get all SignatureInformations");
        return signatureInformationRepository.findAll(pageable).map(signatureInformationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SignatureInformationDTO> findOne(UUID id) {
        log.debug("Request to get SignatureInformation : {}", id);
        return signatureInformationRepository.findById(id).map(signatureInformationMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete SignatureInformation : {}", id);
        signatureInformationRepository.deleteById(id);
    }
}
