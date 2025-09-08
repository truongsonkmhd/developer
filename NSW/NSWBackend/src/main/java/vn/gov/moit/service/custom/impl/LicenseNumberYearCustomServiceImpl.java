package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.LicenseNumberYear;
import vn.gov.moit.repository.LicenseNumberYearRepository;
import vn.gov.moit.service.custom.ILicenseNumberYearCustomService;

@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Slf4j

@Service
public class LicenseNumberYearCustomServiceImpl implements ILicenseNumberYearCustomService {

    private LicenseNumberYearRepository licenseNumberYearRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateCommitNow(LicenseNumberYear licenseNumberYear) {
        this.licenseNumberYearRepository.save(licenseNumberYear);
    }
}
