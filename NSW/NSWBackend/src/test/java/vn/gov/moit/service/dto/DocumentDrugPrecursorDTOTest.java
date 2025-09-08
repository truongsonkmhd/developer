package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentDrugPrecursorDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentDrugPrecursorDTO.class);
        DocumentDrugPrecursorDTO documentDrugPrecursorDTO1 = new DocumentDrugPrecursorDTO();
        documentDrugPrecursorDTO1.setId(UUID.randomUUID());
        DocumentDrugPrecursorDTO documentDrugPrecursorDTO2 = new DocumentDrugPrecursorDTO();
        assertThat(documentDrugPrecursorDTO1).isNotEqualTo(documentDrugPrecursorDTO2);
        documentDrugPrecursorDTO2.setId(documentDrugPrecursorDTO1.getId());
        assertThat(documentDrugPrecursorDTO1).isEqualTo(documentDrugPrecursorDTO2);
        documentDrugPrecursorDTO2.setId(UUID.randomUUID());
        assertThat(documentDrugPrecursorDTO1).isNotEqualTo(documentDrugPrecursorDTO2);
        documentDrugPrecursorDTO1.setId(null);
        assertThat(documentDrugPrecursorDTO1).isNotEqualTo(documentDrugPrecursorDTO2);
    }
}
