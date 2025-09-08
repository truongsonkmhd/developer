package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.StepInProcessAsserts.*;
import static vn.gov.moit.domain.StepInProcessTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StepInProcessMapperTest {

    private StepInProcessMapper stepInProcessMapper;

    @BeforeEach
    void setUp() {
        stepInProcessMapper = new StepInProcessMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStepInProcessSample1();
        var actual = stepInProcessMapper.toEntity(stepInProcessMapper.toDto(expected));
        assertStepInProcessAllPropertiesEquals(expected, actual);
    }
}
