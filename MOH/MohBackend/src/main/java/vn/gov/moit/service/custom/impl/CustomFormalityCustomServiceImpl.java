package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.CustomFormalityRepository;
import vn.gov.moit.service.custom.ICustomFormalityCustomService;
import vn.gov.moit.service.dto.CustomFormalityDTO;
import vn.gov.moit.service.mapper.CustomFormalityMapper;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j

@Service
public class CustomFormalityCustomServiceImpl implements ICustomFormalityCustomService {

    CustomFormalityRepository customFormalityRepository;
    CustomFormalityMapper customFormalityMapper;


    @Override
    @Transactional(readOnly = true)
    public CustomFormalityDTO getByCode(String code) {
        log.debug("getByCustomFormalityCode(code: {}): ", code);
        return this.customFormalityMapper.toDto(this.customFormalityRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomFormalityDTO> getAll() {
        log.debug("getAll(): ");
        return this.customFormalityRepository.findAll().stream().map(this.customFormalityMapper::toDto).collect(Collectors.toList());
    }
}
