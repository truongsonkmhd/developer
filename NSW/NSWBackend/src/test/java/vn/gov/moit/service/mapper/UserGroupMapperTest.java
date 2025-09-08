package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.UserGroupAsserts.*;
import static vn.gov.moit.domain.UserGroupTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserGroupMapperTest {

    private UserGroupMapper userGroupMapper;

    @BeforeEach
    void setUp() {
        userGroupMapper = new UserGroupMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getUserGroupSample1();
        var actual = userGroupMapper.toEntity(userGroupMapper.toDto(expected));
        assertUserGroupAllPropertiesEquals(expected, actual);
    }
}
