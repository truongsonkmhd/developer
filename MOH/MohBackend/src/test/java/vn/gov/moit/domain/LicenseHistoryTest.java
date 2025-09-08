package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.LicenseHistoryTestSamples.*;
import static vn.gov.moit.domain.LicenseTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseHistoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseHistory.class);
        LicenseHistory licenseHistory1 = getLicenseHistorySample1();
        LicenseHistory licenseHistory2 = new LicenseHistory();
        assertThat(licenseHistory1).isNotEqualTo(licenseHistory2);

        licenseHistory2.setId(licenseHistory1.getId());
        assertThat(licenseHistory1).isEqualTo(licenseHistory2);

        licenseHistory2 = getLicenseHistorySample2();
        assertThat(licenseHistory1).isNotEqualTo(licenseHistory2);
    }

    @Test
    void licenseTest() throws Exception {
        LicenseHistory licenseHistory = getLicenseHistoryRandomSampleGenerator();
        License licenseBack = getLicenseRandomSampleGenerator();

        licenseHistory.setLicense(licenseBack);
        assertThat(licenseHistory.getLicense()).isEqualTo(licenseBack);

        licenseHistory.license(null);
        assertThat(licenseHistory.getLicense()).isNull();
    }

    @Test
    void processorTest() throws Exception {
        LicenseHistory licenseHistory = getLicenseHistoryRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        licenseHistory.setProcessor(userBack);
        assertThat(licenseHistory.getProcessor()).isEqualTo(userBack);

        licenseHistory.processor(null);
        assertThat(licenseHistory.getProcessor()).isNull();
    }
}
