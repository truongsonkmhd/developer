package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.CustomFormalityAsserts.*;
import static vn.gov.moit.domain.CustomFormalityTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomFormalityMapperTest {

    private CustomFormalityMapper customFormalityMapper;

    @BeforeEach
    void setUp() {
        customFormalityMapper = new CustomFormalityMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCustomFormalitySample1();
        var actual = customFormalityMapper.toEntity(customFormalityMapper.toDto(expected));
        assertCustomFormalityAllPropertiesEquals(expected, actual);
    }
}
