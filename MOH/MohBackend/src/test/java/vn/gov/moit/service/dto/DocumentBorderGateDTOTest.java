package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentBorderGateDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentBorderGateDTO.class);
        DocumentBorderGateDTO documentBorderGateDTO1 = new DocumentBorderGateDTO();
        documentBorderGateDTO1.setId(UUID.randomUUID());
        DocumentBorderGateDTO documentBorderGateDTO2 = new DocumentBorderGateDTO();
        assertThat(documentBorderGateDTO1).isNotEqualTo(documentBorderGateDTO2);
        documentBorderGateDTO2.setId(documentBorderGateDTO1.getId());
        assertThat(documentBorderGateDTO1).isEqualTo(documentBorderGateDTO2);
        documentBorderGateDTO2.setId(UUID.randomUUID());
        assertThat(documentBorderGateDTO1).isNotEqualTo(documentBorderGateDTO2);
        documentBorderGateDTO1.setId(null);
        assertThat(documentBorderGateDTO1).isNotEqualTo(documentBorderGateDTO2);
    }
}
