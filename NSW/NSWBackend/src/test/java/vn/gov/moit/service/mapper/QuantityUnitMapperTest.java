package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.QuantityUnitAsserts.*;
import static vn.gov.moit.domain.QuantityUnitTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QuantityUnitMapperTest {

    private QuantityUnitMapper quantityUnitMapper;

    @BeforeEach
    void setUp() {
        quantityUnitMapper = new QuantityUnitMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getQuantityUnitSample1();
        var actual = quantityUnitMapper.toEntity(quantityUnitMapper.toDto(expected));
        assertQuantityUnitAllPropertiesEquals(expected, actual);
    }
}
