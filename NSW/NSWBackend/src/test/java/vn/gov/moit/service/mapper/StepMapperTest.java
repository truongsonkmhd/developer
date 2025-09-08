package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.StepAsserts.*;
import static vn.gov.moit.domain.StepTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StepMapperTest {

    private StepMapper stepMapper;

    @BeforeEach
    void setUp() {
        stepMapper = new StepMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStepSample1();
        var actual = stepMapper.toEntity(stepMapper.toDto(expected));
        assertStepAllPropertiesEquals(expected, actual);
    }
}
