package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.OriginCountryAsserts.*;
import static vn.gov.moit.domain.OriginCountryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OriginCountryMapperTest {

    private OriginCountryMapper originCountryMapper;

    @BeforeEach
    void setUp() {
        originCountryMapper = new OriginCountryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getOriginCountrySample1();
        var actual = originCountryMapper.toEntity(originCountryMapper.toDto(expected));
        assertOriginCountryAllPropertiesEquals(expected, actual);
    }
}
