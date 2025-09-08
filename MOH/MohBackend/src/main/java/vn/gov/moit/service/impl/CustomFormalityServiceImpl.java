package vn.gov.moit.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.CustomFormality;
import vn.gov.moit.repository.CustomFormalityRepository;
import vn.gov.moit.service.CustomFormalityService;
import vn.gov.moit.service.dto.CustomFormalityDTO;
import vn.gov.moit.service.mapper.CustomFormalityMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.CustomFormality}.
 */
@Service
@Transactional
public class CustomFormalityServiceImpl implements CustomFormalityService {

    private final Logger log = LoggerFactory.getLogger(CustomFormalityServiceImpl.class);

    private final CustomFormalityRepository customFormalityRepository;

    private final CustomFormalityMapper customFormalityMapper;

    public CustomFormalityServiceImpl(CustomFormalityRepository customFormalityRepository, CustomFormalityMapper customFormalityMapper) {
        this.customFormalityRepository = customFormalityRepository;
        this.customFormalityMapper = customFormalityMapper;
    }

    @Override
    public CustomFormalityDTO save(CustomFormalityDTO customFormalityDTO) {
        log.debug("Request to save CustomFormality : {}", customFormalityDTO);
        CustomFormality customFormality = customFormalityMapper.toEntity(customFormalityDTO);
        customFormality = customFormalityRepository.save(customFormality);
        return customFormalityMapper.toDto(customFormality);
    }

    @Override
    public CustomFormalityDTO update(CustomFormalityDTO customFormalityDTO) {
        log.debug("Request to update CustomFormality : {}", customFormalityDTO);
        CustomFormality customFormality = customFormalityMapper.toEntity(customFormalityDTO);
        customFormality = customFormalityRepository.save(customFormality);
        return customFormalityMapper.toDto(customFormality);
    }

    @Override
    public Optional<CustomFormalityDTO> partialUpdate(CustomFormalityDTO customFormalityDTO) {
        log.debug("Request to partially update CustomFormality : {}", customFormalityDTO);

        return customFormalityRepository
            .findById(customFormalityDTO.getId())
            .map(existingCustomFormality -> {
                customFormalityMapper.partialUpdate(existingCustomFormality, customFormalityDTO);

                return existingCustomFormality;
            })
            .map(customFormalityRepository::save)
            .map(customFormalityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomFormalityDTO> findAll(Pageable pageable) {
        log.debug("Request to get all CustomFormalities");
        return customFormalityRepository.findAll(pageable).map(customFormalityMapper::toDto);
    }

    @Override
    public List<CustomFormalityDTO> getAll() {
        log.debug("Request to get all CustomFormalities");
        return customFormalityMapper.toDto(customFormalityRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomFormalityDTO> findOne(UUID id) {
        log.debug("Request to get CustomFormality : {}", id);
        return customFormalityRepository.findById(id).map(customFormalityMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete CustomFormality : {}", id);
        customFormalityRepository.deleteById(id);
    }
}
