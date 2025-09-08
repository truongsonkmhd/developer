package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.StepDocAsserts.*;
import static vn.gov.moit.domain.StepDocTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StepDocMapperTest {

    private StepDocMapper stepDocMapper;

    @BeforeEach
    void setUp() {
        stepDocMapper = new StepDocMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStepDocSample1();
        var actual = stepDocMapper.toEntity(stepDocMapper.toDto(expected));
        assertStepDocAllPropertiesEquals(expected, actual);
    }
}
