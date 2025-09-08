package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.OriginCountryTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class OriginCountryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(OriginCountry.class);
        OriginCountry originCountry1 = getOriginCountrySample1();
        OriginCountry originCountry2 = new OriginCountry();
        assertThat(originCountry1).isNotEqualTo(originCountry2);

        originCountry2.setId(originCountry1.getId());
        assertThat(originCountry1).isEqualTo(originCountry2);

        originCountry2 = getOriginCountrySample2();
        assertThat(originCountry1).isNotEqualTo(originCountry2);
    }
}
