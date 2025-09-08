package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.ProcessDocAsserts.*;
import static vn.gov.moit.domain.ProcessDocTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProcessDocMapperTest {

    private ProcessDocMapper processDocMapper;

    @BeforeEach
    void setUp() {
        processDocMapper = new ProcessDocMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getProcessDocSample1();
        var actual = processDocMapper.toEntity(processDocMapper.toDto(expected));
        assertProcessDocAllPropertiesEquals(expected, actual);
    }
}
