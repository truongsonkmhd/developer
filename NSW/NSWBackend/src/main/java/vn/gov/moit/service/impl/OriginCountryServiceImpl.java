package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.OriginCountry;
import vn.gov.moit.repository.OriginCountryRepository;
import vn.gov.moit.service.OriginCountryService;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.mapper.OriginCountryMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.OriginCountry}.
 */
@Service
@Transactional
public class OriginCountryServiceImpl implements OriginCountryService {

    private final Logger log = LoggerFactory.getLogger(OriginCountryServiceImpl.class);

    private final OriginCountryRepository originCountryRepository;

    private final OriginCountryMapper originCountryMapper;

    public OriginCountryServiceImpl(OriginCountryRepository originCountryRepository, OriginCountryMapper originCountryMapper) {
        this.originCountryRepository = originCountryRepository;
        this.originCountryMapper = originCountryMapper;
    }

    @Override
    public OriginCountryDTO save(OriginCountryDTO originCountryDTO) {
        log.debug("Request to save OriginCountry : {}", originCountryDTO);
        OriginCountry originCountry = originCountryMapper.toEntity(originCountryDTO);
        originCountry = originCountryRepository.save(originCountry);
        return originCountryMapper.toDto(originCountry);
    }

    @Override
    public OriginCountryDTO update(OriginCountryDTO originCountryDTO) {
        log.debug("Request to update OriginCountry : {}", originCountryDTO);
        OriginCountry originCountry = originCountryMapper.toEntity(originCountryDTO);
        originCountry = originCountryRepository.save(originCountry);
        return originCountryMapper.toDto(originCountry);
    }

    @Override
    public Optional<OriginCountryDTO> partialUpdate(OriginCountryDTO originCountryDTO) {
        log.debug("Request to partially update OriginCountry : {}", originCountryDTO);

        return originCountryRepository
            .findById(originCountryDTO.getId())
            .map(existingOriginCountry -> {
                originCountryMapper.partialUpdate(existingOriginCountry, originCountryDTO);

                return existingOriginCountry;
            })
            .map(originCountryRepository::save)
            .map(originCountryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OriginCountryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all OriginCountries");
        return originCountryRepository.findAll(pageable).map(originCountryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OriginCountryDTO> findOne(UUID id) {
        log.debug("Request to get OriginCountry : {}", id);
        return originCountryRepository.findById(id).map(originCountryMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete OriginCountry : {}", id);
        originCountryRepository.deleteById(id);
    }
}
