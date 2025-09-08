package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.LicenseNumberYearTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseNumberYearTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseNumberYear.class);
        LicenseNumberYear licenseNumberYear1 = getLicenseNumberYearSample1();
        LicenseNumberYear licenseNumberYear2 = new LicenseNumberYear();
        assertThat(licenseNumberYear1).isNotEqualTo(licenseNumberYear2);

        licenseNumberYear2.setId(licenseNumberYear1.getId());
        assertThat(licenseNumberYear1).isEqualTo(licenseNumberYear2);

        licenseNumberYear2 = getLicenseNumberYearSample2();
        assertThat(licenseNumberYear1).isNotEqualTo(licenseNumberYear2);
    }
}
