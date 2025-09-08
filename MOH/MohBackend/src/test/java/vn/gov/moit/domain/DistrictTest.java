package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DistrictTestSamples.*;
import static vn.gov.moit.domain.ProvinceTestSamples.*;
import static vn.gov.moit.domain.WardTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DistrictTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(District.class);
        District district1 = getDistrictSample1();
        District district2 = new District();
        assertThat(district1).isNotEqualTo(district2);

        district2.setId(district1.getId());
        assertThat(district1).isEqualTo(district2);

        district2 = getDistrictSample2();
        assertThat(district1).isNotEqualTo(district2);
    }

    @Test
    void provinceTest() throws Exception {
        District district = getDistrictRandomSampleGenerator();
        Province provinceBack = getProvinceRandomSampleGenerator();

        district.setProvince(provinceBack);
        assertThat(district.getProvince()).isEqualTo(provinceBack);

        district.province(null);
        assertThat(district.getProvince()).isNull();
    }

    @Test
    void wardsTest() throws Exception {
        District district = getDistrictRandomSampleGenerator();
        Ward wardBack = getWardRandomSampleGenerator();

//        district.addWards(wardBack);
//        assertThat(district.getWards()).containsOnly(wardBack);
//        assertThat(wardBack.getDistrict()).isEqualTo(district);
//
//        district.removeWards(wardBack);
//        assertThat(district.getWards()).doesNotContain(wardBack);
//        assertThat(wardBack.getDistrict()).isNull();
//
//        district.wards(new HashSet<>(Set.of(wardBack)));
//        assertThat(district.getWards()).containsOnly(wardBack);
//        assertThat(wardBack.getDistrict()).isEqualTo(district);
//
//        district.setWards(new HashSet<>());
//        assertThat(district.getWards()).doesNotContain(wardBack);
//        assertThat(wardBack.getDistrict()).isNull();
    }
}
