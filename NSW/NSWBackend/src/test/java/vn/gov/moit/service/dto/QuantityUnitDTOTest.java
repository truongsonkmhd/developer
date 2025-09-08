package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class QuantityUnitDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(QuantityUnitDTO.class);
        QuantityUnitDTO quantityUnitDTO1 = new QuantityUnitDTO();
        quantityUnitDTO1.setId(UUID.randomUUID());
        QuantityUnitDTO quantityUnitDTO2 = new QuantityUnitDTO();
        assertThat(quantityUnitDTO1).isNotEqualTo(quantityUnitDTO2);
        quantityUnitDTO2.setId(quantityUnitDTO1.getId());
        assertThat(quantityUnitDTO1).isEqualTo(quantityUnitDTO2);
        quantityUnitDTO2.setId(UUID.randomUUID());
        assertThat(quantityUnitDTO1).isNotEqualTo(quantityUnitDTO2);
        quantityUnitDTO1.setId(null);
        assertThat(quantityUnitDTO1).isNotEqualTo(quantityUnitDTO2);
    }
}
