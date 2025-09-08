package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.LicenseBorderGateAsserts.*;
import static vn.gov.moit.domain.LicenseBorderGateTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LicenseBorderGateMapperTest {

    private LicenseBorderGateMapper licenseBorderGateMapper;

    @BeforeEach
    void setUp() {
        licenseBorderGateMapper = new LicenseBorderGateMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLicenseBorderGateSample1();
        var actual = licenseBorderGateMapper.toEntity(licenseBorderGateMapper.toDto(expected));
        assertLicenseBorderGateAllPropertiesEquals(expected, actual);
    }
}
