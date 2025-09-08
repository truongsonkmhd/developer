package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseDrugPrecursorDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseDrugPrecursorDTO.class);
        LicenseDrugPrecursorDTO licenseDrugPrecursorDTO1 = new LicenseDrugPrecursorDTO();
        licenseDrugPrecursorDTO1.setId(UUID.randomUUID());
        LicenseDrugPrecursorDTO licenseDrugPrecursorDTO2 = new LicenseDrugPrecursorDTO();
        assertThat(licenseDrugPrecursorDTO1).isNotEqualTo(licenseDrugPrecursorDTO2);
        licenseDrugPrecursorDTO2.setId(licenseDrugPrecursorDTO1.getId());
        assertThat(licenseDrugPrecursorDTO1).isEqualTo(licenseDrugPrecursorDTO2);
        licenseDrugPrecursorDTO2.setId(UUID.randomUUID());
        assertThat(licenseDrugPrecursorDTO1).isNotEqualTo(licenseDrugPrecursorDTO2);
        licenseDrugPrecursorDTO1.setId(null);
        assertThat(licenseDrugPrecursorDTO1).isNotEqualTo(licenseDrugPrecursorDTO2);
    }
}
