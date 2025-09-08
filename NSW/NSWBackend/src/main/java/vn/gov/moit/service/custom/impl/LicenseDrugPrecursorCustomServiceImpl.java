package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.LicenseDrugPrecursorRepository;
import vn.gov.moit.service.custom.ILicenseDrugPrecursorCustomService;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
import vn.gov.moit.service.mapper.LicenseDrugPrecursorMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class LicenseDrugPrecursorCustomServiceImpl implements ILicenseDrugPrecursorCustomService {

    LicenseDrugPrecursorRepository licenseDrugPrecursorRepository;
    LicenseDrugPrecursorMapper licenseDrugPrecursorMapper;

    @Override
    @Transactional(readOnly = true)
    public List<LicenseDrugPrecursorDTO> getAllByLicense(UUID licenseId) {
        log.debug("getAllByLicense(licenseId: {}): ", licenseId);
        return this.licenseDrugPrecursorRepository.findAllByLicense_Id(licenseId)
            .stream().map(this.licenseDrugPrecursorMapper::toDto).collect(Collectors.toList());
    }
}
