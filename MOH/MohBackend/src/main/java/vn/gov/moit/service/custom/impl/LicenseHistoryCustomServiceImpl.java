package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.LicenseHistoryRepository;
import vn.gov.moit.service.custom.ILicenseHistoryCustomService;
import vn.gov.moit.service.dto.LicenseHistoryDTO;
import vn.gov.moit.service.mapper.LicenseHistoryMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class LicenseHistoryCustomServiceImpl implements ILicenseHistoryCustomService {

    LicenseHistoryRepository licenseHistoryRepository;
    LicenseHistoryMapper licenseHistoryMapper;


    @Override
    @Transactional(readOnly = true)
    public List<LicenseHistoryDTO> getAllByLicense(UUID licenseId) {
        log.debug("getAllByDocument(licenseId: {})", licenseId);
        return this.licenseHistoryRepository.findAllByLicense_Id(licenseId).stream().map(this.licenseHistoryMapper::toDto)
            .sorted((e1, e2) -> e2.getActionTime().compareTo(e1.getActionTime())).collect(Collectors.toList());
    }
}
