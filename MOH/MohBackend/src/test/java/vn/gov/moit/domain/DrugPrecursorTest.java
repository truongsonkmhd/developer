package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DrugPrecursorTestSamples.*;
import static vn.gov.moit.domain.OriginCountryTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DrugPrecursorTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DrugPrecursor.class);
        DrugPrecursor drugPrecursor1 = getDrugPrecursorSample1();
        DrugPrecursor drugPrecursor2 = new DrugPrecursor();
        assertThat(drugPrecursor1).isNotEqualTo(drugPrecursor2);

        drugPrecursor2.setId(drugPrecursor1.getId());
        assertThat(drugPrecursor1).isEqualTo(drugPrecursor2);

        drugPrecursor2 = getDrugPrecursorSample2();
        assertThat(drugPrecursor1).isNotEqualTo(drugPrecursor2);
    }

    @Test
    void originCountryTest() throws Exception {
        DrugPrecursor drugPrecursor = getDrugPrecursorRandomSampleGenerator();
        OriginCountry originCountryBack = getOriginCountryRandomSampleGenerator();

        drugPrecursor.setOriginCountry(originCountryBack);
        assertThat(drugPrecursor.getOriginCountry()).isEqualTo(originCountryBack);

        drugPrecursor.originCountry(null);
        assertThat(drugPrecursor.getOriginCountry()).isNull();
    }
}
