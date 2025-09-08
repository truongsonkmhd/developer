package vn.gov.moit.service.mapper;

import static vn.gov.moit.domain.CompanyInfoAsserts.*;
import static vn.gov.moit.domain.CompanyInfoTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CompanyInfoMapperTest {

    private CompanyInfoMapper companyInfoMapper;

    @BeforeEach
    void setUp() {
        companyInfoMapper = new CompanyInfoMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCompanyInfoSample1();
        var actual = companyInfoMapper.toEntity(companyInfoMapper.toDto(expected));
        assertCompanyInfoAllPropertiesEquals(expected, actual);
    }
}
