package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.NswStatusTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class NswStatusTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(NswStatus.class);
        NswStatus nswStatus1 = getNswStatusSample1();
        NswStatus nswStatus2 = new NswStatus();
        assertThat(nswStatus1).isNotEqualTo(nswStatus2);

        nswStatus2.setId(nswStatus1.getId());
        assertThat(nswStatus1).isEqualTo(nswStatus2);

        nswStatus2 = getNswStatusSample2();
        assertThat(nswStatus1).isNotEqualTo(nswStatus2);
    }
}
