package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.QuantityUnitTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class QuantityUnitTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(QuantityUnit.class);
        QuantityUnit quantityUnit1 = getQuantityUnitSample1();
        QuantityUnit quantityUnit2 = new QuantityUnit();
        assertThat(quantityUnit1).isNotEqualTo(quantityUnit2);

        quantityUnit2.setId(quantityUnit1.getId());
        assertThat(quantityUnit1).isEqualTo(quantityUnit2);

        quantityUnit2 = getQuantityUnitSample2();
        assertThat(quantityUnit1).isNotEqualTo(quantityUnit2);
    }
}
