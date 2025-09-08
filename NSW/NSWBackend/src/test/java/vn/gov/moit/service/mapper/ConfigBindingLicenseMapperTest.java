package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.ConfigBindingLicenseAsserts.*;
import static vn.gov.moit.domain.ConfigBindingLicenseTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConfigBindingLicenseMapperTest {

    private ConfigBindingLicenseMapper configBindingLicenseMapper;

    @BeforeEach
    void setUp() {
        configBindingLicenseMapper = new ConfigBindingLicenseMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getConfigBindingLicenseSample1();
        var actual = configBindingLicenseMapper.toEntity(configBindingLicenseMapper.toDto(expected));
        assertConfigBindingLicenseAllPropertiesEquals(expected, actual);
    }
}
