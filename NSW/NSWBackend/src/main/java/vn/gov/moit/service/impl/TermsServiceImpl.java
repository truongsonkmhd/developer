package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Terms;
import vn.gov.moit.repository.TermsRepository;
import vn.gov.moit.service.TermsService;
import vn.gov.moit.service.dto.TermsDTO;
import vn.gov.moit.service.mapper.TermsMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.Terms}.
 */
@Service
@Transactional
public class TermsServiceImpl implements TermsService {

    private final Logger log = LoggerFactory.getLogger(TermsServiceImpl.class);

    private final TermsRepository termsRepository;

    private final TermsMapper termsMapper;

    public TermsServiceImpl(TermsRepository termsRepository, TermsMapper termsMapper) {
        this.termsRepository = termsRepository;
        this.termsMapper = termsMapper;
    }

    @Override
    public TermsDTO save(TermsDTO termsDTO) {
        log.debug("Request to save Terms : {}", termsDTO);
        Terms terms = termsMapper.toEntity(termsDTO);
        terms = termsRepository.save(terms);
        return termsMapper.toDto(terms);
    }

    @Override
    public TermsDTO update(TermsDTO termsDTO) {
        log.debug("Request to update Terms : {}", termsDTO);
        Terms terms = termsMapper.toEntity(termsDTO);
        terms = termsRepository.save(terms);
        return termsMapper.toDto(terms);
    }

    @Override
    public Optional<TermsDTO> partialUpdate(TermsDTO termsDTO) {
        log.debug("Request to partially update Terms : {}", termsDTO);

        return termsRepository
            .findById(termsDTO.getId())
            .map(existingTerms -> {
                termsMapper.partialUpdate(existingTerms, termsDTO);

                return existingTerms;
            })
            .map(termsRepository::save)
            .map(termsMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TermsDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Terms");
        return termsRepository.findAll(pageable).map(termsMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TermsDTO> findOne(UUID id) {
        log.debug("Request to get Terms : {}", id);
        return termsRepository.findById(id).map(termsMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete Terms : {}", id);
        termsRepository.deleteById(id);
    }
}
