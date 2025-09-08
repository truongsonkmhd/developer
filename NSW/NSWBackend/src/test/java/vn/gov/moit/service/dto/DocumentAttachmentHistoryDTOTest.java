package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentAttachmentHistoryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAttachmentHistoryDTO.class);
        DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO1 = new DocumentAttachmentHistoryDTO();
        documentAttachmentHistoryDTO1.setId(UUID.randomUUID());
        DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO2 = new DocumentAttachmentHistoryDTO();
        assertThat(documentAttachmentHistoryDTO1).isNotEqualTo(documentAttachmentHistoryDTO2);
        documentAttachmentHistoryDTO2.setId(documentAttachmentHistoryDTO1.getId());
        assertThat(documentAttachmentHistoryDTO1).isEqualTo(documentAttachmentHistoryDTO2);
        documentAttachmentHistoryDTO2.setId(UUID.randomUUID());
        assertThat(documentAttachmentHistoryDTO1).isNotEqualTo(documentAttachmentHistoryDTO2);
        documentAttachmentHistoryDTO1.setId(null);
        assertThat(documentAttachmentHistoryDTO1).isNotEqualTo(documentAttachmentHistoryDTO2);
    }
}
