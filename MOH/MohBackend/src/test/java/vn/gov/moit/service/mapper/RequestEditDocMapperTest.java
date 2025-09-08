package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.RequestEditDocAsserts.*;
import static vn.gov.moit.domain.RequestEditDocTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RequestEditDocMapperTest {

    private RequestEditDocMapper requestEditDocMapper;

    @BeforeEach
    void setUp() {
        requestEditDocMapper = new RequestEditDocMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getRequestEditDocSample1();
        var actual = requestEditDocMapper.toEntity(requestEditDocMapper.toDto(expected));
        assertRequestEditDocAllPropertiesEquals(expected, actual);
    }
}
