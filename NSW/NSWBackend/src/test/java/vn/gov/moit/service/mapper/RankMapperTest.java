package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.RankAsserts.*;
import static vn.gov.moit.domain.RankTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RankMapperTest {

    private RankMapper rankMapper;

    @BeforeEach
    void setUp() {
        rankMapper = new RankMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getRankSample1();
        var actual = rankMapper.toEntity(rankMapper.toDto(expected));
        assertRankAllPropertiesEquals(expected, actual);
    }
}
