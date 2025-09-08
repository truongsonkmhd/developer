package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.LicenseHistoryAsserts.*;
import static vn.gov.moit.domain.LicenseHistoryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LicenseHistoryMapperTest {

    private LicenseHistoryMapper licenseHistoryMapper;

    @BeforeEach
    void setUp() {
        licenseHistoryMapper = new LicenseHistoryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLicenseHistorySample1();
        var actual = licenseHistoryMapper.toEntity(licenseHistoryMapper.toDto(expected));
        assertLicenseHistoryAllPropertiesEquals(expected, actual);
    }
}
