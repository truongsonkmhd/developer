package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.BorderGateTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class BorderGateTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(BorderGate.class);
        BorderGate borderGate1 = getBorderGateSample1();
        BorderGate borderGate2 = new BorderGate();
        assertThat(borderGate1).isNotEqualTo(borderGate2);

        borderGate2.setId(borderGate1.getId());
        assertThat(borderGate1).isEqualTo(borderGate2);

        borderGate2 = getBorderGateSample2();
        assertThat(borderGate1).isNotEqualTo(borderGate2);
    }
}
