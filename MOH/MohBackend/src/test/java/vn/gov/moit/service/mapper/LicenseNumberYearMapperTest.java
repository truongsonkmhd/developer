package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.LicenseNumberYearAsserts.*;
import static vn.gov.moit.domain.LicenseNumberYearTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LicenseNumberYearMapperTest {

    private LicenseNumberYearMapper licenseNumberYearMapper;

    @BeforeEach
    void setUp() {
        licenseNumberYearMapper = new LicenseNumberYearMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLicenseNumberYearSample1();
        var actual = licenseNumberYearMapper.toEntity(licenseNumberYearMapper.toDto(expected));
        assertLicenseNumberYearAllPropertiesEquals(expected, actual);
    }
}
