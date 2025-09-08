package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.LicenseBorderGateRepository;
import vn.gov.moit.service.custom.ILicenseBorderGateCustomService;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
import vn.gov.moit.service.mapper.LicenseBorderGateMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class LicenseBorderGateCustomServiceImpl implements ILicenseBorderGateCustomService {

    LicenseBorderGateRepository licenseBorderGateRepository;
    LicenseBorderGateMapper licenseBorderGateMapper;

    @Override
    @Transactional(readOnly = true)
    public List<LicenseBorderGateDTO> getAllByLicense(UUID licenseId) {
        log.debug("getAllByLicense(licenseId: {}): ", licenseId);
        return this.licenseBorderGateRepository.findAllByLicenses_Id(licenseId).stream().map(this.licenseBorderGateMapper::toDto)
            .sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList());
    }
}
