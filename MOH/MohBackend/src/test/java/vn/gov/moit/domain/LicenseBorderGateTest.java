package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.LicenseBorderGateTestSamples.*;
import static vn.gov.moit.domain.LicenseTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseBorderGateTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseBorderGate.class);
        LicenseBorderGate licenseBorderGate1 = getLicenseBorderGateSample1();
        LicenseBorderGate licenseBorderGate2 = new LicenseBorderGate();
        assertThat(licenseBorderGate1).isNotEqualTo(licenseBorderGate2);

        licenseBorderGate2.setId(licenseBorderGate1.getId());
        assertThat(licenseBorderGate1).isEqualTo(licenseBorderGate2);

        licenseBorderGate2 = getLicenseBorderGateSample2();
        assertThat(licenseBorderGate1).isNotEqualTo(licenseBorderGate2);
    }

    @Test
    void licensesTest() throws Exception {
        LicenseBorderGate licenseBorderGate = getLicenseBorderGateRandomSampleGenerator();
        License licenseBack = getLicenseRandomSampleGenerator();

        licenseBorderGate.setLicenses(licenseBack);
        assertThat(licenseBorderGate.getLicenses()).isEqualTo(licenseBack);

        licenseBorderGate.licenses(null);
        assertThat(licenseBorderGate.getLicenses()).isNull();
    }
}
