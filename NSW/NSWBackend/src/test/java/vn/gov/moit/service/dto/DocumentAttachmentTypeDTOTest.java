package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentAttachmentTypeDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAttachmentTypeDTO.class);
        DocumentAttachmentTypeDTO documentAttachmentTypeDTO1 = new DocumentAttachmentTypeDTO();
        documentAttachmentTypeDTO1.setId(UUID.randomUUID());
        DocumentAttachmentTypeDTO documentAttachmentTypeDTO2 = new DocumentAttachmentTypeDTO();
        assertThat(documentAttachmentTypeDTO1).isNotEqualTo(documentAttachmentTypeDTO2);
        documentAttachmentTypeDTO2.setId(documentAttachmentTypeDTO1.getId());
        assertThat(documentAttachmentTypeDTO1).isEqualTo(documentAttachmentTypeDTO2);
        documentAttachmentTypeDTO2.setId(UUID.randomUUID());
        assertThat(documentAttachmentTypeDTO1).isNotEqualTo(documentAttachmentTypeDTO2);
        documentAttachmentTypeDTO1.setId(null);
        assertThat(documentAttachmentTypeDTO1).isNotEqualTo(documentAttachmentTypeDTO2);
    }
}
