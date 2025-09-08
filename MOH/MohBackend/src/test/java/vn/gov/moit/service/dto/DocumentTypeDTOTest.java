package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentTypeDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentTypeDTO.class);
        DocumentTypeDTO documentTypeDTO1 = new DocumentTypeDTO();
        documentTypeDTO1.setId(UUID.randomUUID());
        DocumentTypeDTO documentTypeDTO2 = new DocumentTypeDTO();
        assertThat(documentTypeDTO1).isNotEqualTo(documentTypeDTO2);
        documentTypeDTO2.setId(documentTypeDTO1.getId());
        assertThat(documentTypeDTO1).isEqualTo(documentTypeDTO2);
        documentTypeDTO2.setId(UUID.randomUUID());
        assertThat(documentTypeDTO1).isNotEqualTo(documentTypeDTO2);
        documentTypeDTO1.setId(null);
        assertThat(documentTypeDTO1).isNotEqualTo(documentTypeDTO2);
    }
}
