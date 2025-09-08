package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentCustomFormalityDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentCustomFormalityDTO.class);
        DocumentCustomFormalityDTO documentCustomFormalityDTO1 = new DocumentCustomFormalityDTO();
        documentCustomFormalityDTO1.setId(UUID.randomUUID());
        DocumentCustomFormalityDTO documentCustomFormalityDTO2 = new DocumentCustomFormalityDTO();
        assertThat(documentCustomFormalityDTO1).isNotEqualTo(documentCustomFormalityDTO2);
        documentCustomFormalityDTO2.setId(documentCustomFormalityDTO1.getId());
        assertThat(documentCustomFormalityDTO1).isEqualTo(documentCustomFormalityDTO2);
        documentCustomFormalityDTO2.setId(UUID.randomUUID());
        assertThat(documentCustomFormalityDTO1).isNotEqualTo(documentCustomFormalityDTO2);
        documentCustomFormalityDTO1.setId(null);
        assertThat(documentCustomFormalityDTO1).isNotEqualTo(documentCustomFormalityDTO2);
    }
}
