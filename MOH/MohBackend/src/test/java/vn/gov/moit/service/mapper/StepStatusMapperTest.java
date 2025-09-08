package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.StepStatusAsserts.*;
import static vn.gov.moit.domain.StepStatusTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StepStatusMapperTest {

    private StepStatusMapper stepStatusMapper;

    @BeforeEach
    void setUp() {
        stepStatusMapper = new StepStatusMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStepStatusSample1();
        var actual = stepStatusMapper.toEntity(stepStatusMapper.toDto(expected));
        assertStepStatusAllPropertiesEquals(expected, actual);
    }
}
