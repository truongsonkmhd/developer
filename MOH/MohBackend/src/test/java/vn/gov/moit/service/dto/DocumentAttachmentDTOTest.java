package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentAttachmentDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAttachmentDTO.class);
        DocumentAttachmentDTO documentAttachmentDTO1 = new DocumentAttachmentDTO();
        documentAttachmentDTO1.setId(UUID.randomUUID());
        DocumentAttachmentDTO documentAttachmentDTO2 = new DocumentAttachmentDTO();
        assertThat(documentAttachmentDTO1).isNotEqualTo(documentAttachmentDTO2);
        documentAttachmentDTO2.setId(documentAttachmentDTO1.getId());
        assertThat(documentAttachmentDTO1).isEqualTo(documentAttachmentDTO2);
        documentAttachmentDTO2.setId(UUID.randomUUID());
        assertThat(documentAttachmentDTO1).isNotEqualTo(documentAttachmentDTO2);
        documentAttachmentDTO1.setId(null);
        assertThat(documentAttachmentDTO1).isNotEqualTo(documentAttachmentDTO2);
    }
}
