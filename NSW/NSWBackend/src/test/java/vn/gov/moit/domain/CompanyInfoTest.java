package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.CompanyInfoTestSamples.*;
import static vn.gov.moit.domain.DistrictTestSamples.*;
import static vn.gov.moit.domain.ProvinceTestSamples.*;
import static vn.gov.moit.domain.WardTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class CompanyInfoTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CompanyInfo.class);
        CompanyInfo companyInfo1 = getCompanyInfoSample1();
        CompanyInfo companyInfo2 = new CompanyInfo();
        assertThat(companyInfo1).isNotEqualTo(companyInfo2);

        companyInfo2.setId(companyInfo1.getId());
        assertThat(companyInfo1).isEqualTo(companyInfo2);

        companyInfo2 = getCompanyInfoSample2();
        assertThat(companyInfo1).isNotEqualTo(companyInfo2);
    }

    @Test
    void provinceTest() throws Exception {
        CompanyInfo companyInfo = getCompanyInfoRandomSampleGenerator();
        Province provinceBack = getProvinceRandomSampleGenerator();

        companyInfo.setProvince(provinceBack);
        assertThat(companyInfo.getProvince()).isEqualTo(provinceBack);

        companyInfo.province(null);
        assertThat(companyInfo.getProvince()).isNull();
    }

    @Test
    void districtTest() throws Exception {
        CompanyInfo companyInfo = getCompanyInfoRandomSampleGenerator();
        District districtBack = getDistrictRandomSampleGenerator();

        companyInfo.setDistrict(districtBack);
        assertThat(companyInfo.getDistrict()).isEqualTo(districtBack);

        companyInfo.district(null);
        assertThat(companyInfo.getDistrict()).isNull();
    }

    @Test
    void wardTest() throws Exception {
        CompanyInfo companyInfo = getCompanyInfoRandomSampleGenerator();
        Ward wardBack = getWardRandomSampleGenerator();

        companyInfo.setWard(wardBack);
        assertThat(companyInfo.getWard()).isEqualTo(wardBack);

        companyInfo.ward(null);
        assertThat(companyInfo.getWard()).isNull();
    }
}
