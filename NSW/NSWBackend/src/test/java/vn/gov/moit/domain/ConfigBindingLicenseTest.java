package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.ConfigBindingLicenseTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class ConfigBindingLicenseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ConfigBindingLicense.class);
        ConfigBindingLicense configBindingLicense1 = getConfigBindingLicenseSample1();
        ConfigBindingLicense configBindingLicense2 = new ConfigBindingLicense();
        assertThat(configBindingLicense1).isNotEqualTo(configBindingLicense2);

        configBindingLicense2.setId(configBindingLicense1.getId());
        assertThat(configBindingLicense1).isEqualTo(configBindingLicense2);

        configBindingLicense2 = getConfigBindingLicenseSample2();
        assertThat(configBindingLicense1).isNotEqualTo(configBindingLicense2);
    }
}
