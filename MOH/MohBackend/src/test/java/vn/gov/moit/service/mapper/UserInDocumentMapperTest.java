package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.UserInDocumentAsserts.*;
import static vn.gov.moit.domain.UserInDocumentTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserInDocumentMapperTest {

    private UserInDocumentMapper userInDocumentMapper;

    @BeforeEach
    void setUp() {
        userInDocumentMapper = new UserInDocumentMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getUserInDocumentSample1();
        var actual = userInDocumentMapper.toEntity(userInDocumentMapper.toDto(expected));
        assertUserInDocumentAllPropertiesEquals(expected, actual);
    }
}
