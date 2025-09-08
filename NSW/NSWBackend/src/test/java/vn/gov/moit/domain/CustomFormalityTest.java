package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.CustomFormalityTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class CustomFormalityTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CustomFormality.class);
        CustomFormality customFormality1 = getCustomFormalitySample1();
        CustomFormality customFormality2 = new CustomFormality();
        assertThat(customFormality1).isNotEqualTo(customFormality2);

        customFormality2.setId(customFormality1.getId());
        assertThat(customFormality1).isEqualTo(customFormality2);

        customFormality2 = getCustomFormalitySample2();
        assertThat(customFormality1).isNotEqualTo(customFormality2);
    }
}
