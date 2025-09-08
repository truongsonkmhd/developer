package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.BorderGateAsserts.*;
import static vn.gov.moit.domain.BorderGateTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BorderGateMapperTest {

    private BorderGateMapper borderGateMapper;

    @BeforeEach
    void setUp() {
        borderGateMapper = new BorderGateMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBorderGateSample1();
        var actual = borderGateMapper.toEntity(borderGateMapper.toDto(expected));
        assertBorderGateAllPropertiesEquals(expected, actual);
    }
}
