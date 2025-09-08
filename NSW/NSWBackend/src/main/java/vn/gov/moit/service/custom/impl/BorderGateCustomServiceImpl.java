package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.License;
import vn.gov.moit.repository.BorderGateRepository;
import vn.gov.moit.repository.LicenseRepository;
import vn.gov.moit.service.custom.IBorderGateCustomService;
import vn.gov.moit.service.dto.BorderGateDTO;
import vn.gov.moit.service.mapper.BorderGateMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class BorderGateCustomServiceImpl implements IBorderGateCustomService {

    BorderGateRepository borderGateRepository;
    BorderGateMapper borderGateMapper;
    LicenseRepository licenseRepository;

    @Override
    @Transactional(readOnly = true)
    public BorderGateDTO getByCode(String borderGateCode) {
        log.debug("getByBorderGateCode(borderGateCode: {}): ", borderGateCode);
        return this.borderGateMapper.toDto(this.borderGateRepository.findByCode(borderGateCode).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorderGateDTO> getAll() {
        log.debug("getAll(): ");
        return this.borderGateRepository.findAll().stream().map(this.borderGateMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorderGateDTO> getAllByLicense(UUID licenseId) {
        log.debug("getAllByLicense(licenseId: {}): ", licenseId);
        License license = this.licenseRepository.findById(licenseId).orElseThrow(() -> new RuntimeException(AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST));
//        return license.getBorderGateLists().stream().map(this.borderGateMapper::toDto).collect(Collectors.toList());
        return null;
    }
}
