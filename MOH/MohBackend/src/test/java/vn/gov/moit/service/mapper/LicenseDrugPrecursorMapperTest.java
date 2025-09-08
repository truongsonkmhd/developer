package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.LicenseDrugPrecursorAsserts.*;
import static vn.gov.moit.domain.LicenseDrugPrecursorTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LicenseDrugPrecursorMapperTest {

    private LicenseDrugPrecursorMapper licenseDrugPrecursorMapper;

    @BeforeEach
    void setUp() {
        licenseDrugPrecursorMapper = new LicenseDrugPrecursorMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLicenseDrugPrecursorSample1();
        var actual = licenseDrugPrecursorMapper.toEntity(licenseDrugPrecursorMapper.toDto(expected));
        assertLicenseDrugPrecursorAllPropertiesEquals(expected, actual);
    }
}
