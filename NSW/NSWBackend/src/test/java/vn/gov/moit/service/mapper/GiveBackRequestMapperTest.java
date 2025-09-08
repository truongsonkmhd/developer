package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.GiveBackRequestAsserts.*;
import static vn.gov.moit.domain.GiveBackRequestTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GiveBackRequestMapperTest {

    private GiveBackRequestMapper giveBackRequestMapper;

    @BeforeEach
    void setUp() {
        giveBackRequestMapper = new GiveBackRequestMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getGiveBackRequestSample1();
        var actual = giveBackRequestMapper.toEntity(giveBackRequestMapper.toDto(expected));
        assertGiveBackRequestAllPropertiesEquals(expected, actual);
    }
}
