package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.DrugPrecursorAsserts.*;
import static vn.gov.moit.domain.DrugPrecursorTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DrugPrecursorMapperTest {

    private DrugPrecursorMapper drugPrecursorMapper;

    @BeforeEach
    void setUp() {
        drugPrecursorMapper = new DrugPrecursorMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDrugPrecursorSample1();
        var actual = drugPrecursorMapper.toEntity(drugPrecursorMapper.toDto(expected));
        assertDrugPrecursorAllPropertiesEquals(expected, actual);
    }
}
