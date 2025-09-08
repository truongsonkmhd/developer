package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.LicenseDrugPrecursorTestSamples.*;
import static vn.gov.moit.domain.LicenseTestSamples.*;
import static vn.gov.moit.domain.OriginCountryTestSamples.*;
import static vn.gov.moit.domain.QuantityUnitTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseDrugPrecursorTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseDrugPrecursor.class);
        LicenseDrugPrecursor licenseDrugPrecursor1 = getLicenseDrugPrecursorSample1();
        LicenseDrugPrecursor licenseDrugPrecursor2 = new LicenseDrugPrecursor();
        assertThat(licenseDrugPrecursor1).isNotEqualTo(licenseDrugPrecursor2);

        licenseDrugPrecursor2.setId(licenseDrugPrecursor1.getId());
        assertThat(licenseDrugPrecursor1).isEqualTo(licenseDrugPrecursor2);

        licenseDrugPrecursor2 = getLicenseDrugPrecursorSample2();
        assertThat(licenseDrugPrecursor1).isNotEqualTo(licenseDrugPrecursor2);
    }

    @Test
    void licenseTest() throws Exception {
        LicenseDrugPrecursor licenseDrugPrecursor = getLicenseDrugPrecursorRandomSampleGenerator();
        License licenseBack = getLicenseRandomSampleGenerator();

        licenseDrugPrecursor.setLicense(licenseBack);
        assertThat(licenseDrugPrecursor.getLicense()).isEqualTo(licenseBack);

        licenseDrugPrecursor.license(null);
        assertThat(licenseDrugPrecursor.getLicense()).isNull();
    }

    @Test
    void quantityUnitTest() throws Exception {
        LicenseDrugPrecursor licenseDrugPrecursor = getLicenseDrugPrecursorRandomSampleGenerator();
        QuantityUnit quantityUnitBack = getQuantityUnitRandomSampleGenerator();

        licenseDrugPrecursor.setQuantityUnit(quantityUnitBack);
        assertThat(licenseDrugPrecursor.getQuantityUnit()).isEqualTo(quantityUnitBack);

        licenseDrugPrecursor.quantityUnit(null);
        assertThat(licenseDrugPrecursor.getQuantityUnit()).isNull();
    }

    @Test
    void originCountryTest() throws Exception {
        LicenseDrugPrecursor licenseDrugPrecursor = getLicenseDrugPrecursorRandomSampleGenerator();
        OriginCountry originCountryBack = getOriginCountryRandomSampleGenerator();

        licenseDrugPrecursor.setOriginCountry(originCountryBack);
        assertThat(licenseDrugPrecursor.getOriginCountry()).isEqualTo(originCountryBack);

        licenseDrugPrecursor.originCountry(null);
        assertThat(licenseDrugPrecursor.getOriginCountry()).isNull();
    }
}
