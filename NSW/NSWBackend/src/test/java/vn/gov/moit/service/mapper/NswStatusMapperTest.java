package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.NswStatusAsserts.*;
import static vn.gov.moit.domain.NswStatusTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NswStatusMapperTest {

    private NswStatusMapper nswStatusMapper;

    @BeforeEach
    void setUp() {
        nswStatusMapper = new NswStatusMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getNswStatusSample1();
        var actual = nswStatusMapper.toEntity(nswStatusMapper.toDto(expected));
        assertNswStatusAllPropertiesEquals(expected, actual);
    }
}
