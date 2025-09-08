package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DrugPrecursorDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DrugPrecursorDTO.class);
        DrugPrecursorDTO drugPrecursorDTO1 = new DrugPrecursorDTO();
        drugPrecursorDTO1.setId(UUID.randomUUID());
        DrugPrecursorDTO drugPrecursorDTO2 = new DrugPrecursorDTO();
        assertThat(drugPrecursorDTO1).isNotEqualTo(drugPrecursorDTO2);
        drugPrecursorDTO2.setId(drugPrecursorDTO1.getId());
        assertThat(drugPrecursorDTO1).isEqualTo(drugPrecursorDTO2);
        drugPrecursorDTO2.setId(UUID.randomUUID());
        assertThat(drugPrecursorDTO1).isNotEqualTo(drugPrecursorDTO2);
        drugPrecursorDTO1.setId(null);
        assertThat(drugPrecursorDTO1).isNotEqualTo(drugPrecursorDTO2);
    }
}
