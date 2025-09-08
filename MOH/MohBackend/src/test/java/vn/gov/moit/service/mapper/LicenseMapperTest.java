package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.LicenseAsserts.*;
import static vn.gov.moit.domain.LicenseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LicenseMapperTest {

    private LicenseMapper licenseMapper;

    @BeforeEach
    void setUp() {
        licenseMapper = new LicenseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLicenseSample1();
        var actual = licenseMapper.toEntity(licenseMapper.toDto(expected));
        assertLicenseAllPropertiesEquals(expected, actual);
    }
}
