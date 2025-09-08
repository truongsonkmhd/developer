package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentHistoryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentHistoryDTO.class);
        DocumentHistoryDTO documentHistoryDTO1 = new DocumentHistoryDTO();
        documentHistoryDTO1.setId(UUID.randomUUID());
        DocumentHistoryDTO documentHistoryDTO2 = new DocumentHistoryDTO();
        assertThat(documentHistoryDTO1).isNotEqualTo(documentHistoryDTO2);
        documentHistoryDTO2.setId(documentHistoryDTO1.getId());
        assertThat(documentHistoryDTO1).isEqualTo(documentHistoryDTO2);
        documentHistoryDTO2.setId(UUID.randomUUID());
        assertThat(documentHistoryDTO1).isNotEqualTo(documentHistoryDTO2);
        documentHistoryDTO1.setId(null);
        assertThat(documentHistoryDTO1).isNotEqualTo(documentHistoryDTO2);
    }
}
