package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.ProcessAsserts.*;
import static vn.gov.moit.domain.ProcessTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProcessMapperTest {

    private ProcessMapper processMapper;

    @BeforeEach
    void setUp() {
        processMapper = new ProcessMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getProcessSample1();
        var actual = processMapper.toEntity(processMapper.toDto(expected));
        assertProcessAllPropertiesEquals(expected, actual);
    }
}
