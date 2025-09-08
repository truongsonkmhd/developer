package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.RequestWithdrawDocAsserts.*;
import static vn.gov.moit.domain.RequestWithdrawDocTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RequestWithdrawDocMapperTest {

    private RequestWithdrawDocMapper requestWithdrawDocMapper;

    @BeforeEach
    void setUp() {
        requestWithdrawDocMapper = new RequestWithdrawDocMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getRequestWithdrawDocSample1();
        var actual = requestWithdrawDocMapper.toEntity(requestWithdrawDocMapper.toDto(expected));
        assertRequestWithdrawDocAllPropertiesEquals(expected, actual);
    }
}
