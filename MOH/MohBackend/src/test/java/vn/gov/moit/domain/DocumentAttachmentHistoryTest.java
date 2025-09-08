package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentAttachmentHistoryTestSamples.*;
import static vn.gov.moit.domain.DocumentHistoryTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentAttachmentHistoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAttachmentHistory.class);
        DocumentAttachmentHistory documentAttachmentHistory1 = getDocumentAttachmentHistorySample1();
        DocumentAttachmentHistory documentAttachmentHistory2 = new DocumentAttachmentHistory();
        assertThat(documentAttachmentHistory1).isNotEqualTo(documentAttachmentHistory2);

        documentAttachmentHistory2.setId(documentAttachmentHistory1.getId());
        assertThat(documentAttachmentHistory1).isEqualTo(documentAttachmentHistory2);

        documentAttachmentHistory2 = getDocumentAttachmentHistorySample2();
        assertThat(documentAttachmentHistory1).isNotEqualTo(documentAttachmentHistory2);
    }

    @Test
    void documentHistoryTest() throws Exception {
        DocumentAttachmentHistory documentAttachmentHistory = getDocumentAttachmentHistoryRandomSampleGenerator();
        DocumentHistory documentHistoryBack = getDocumentHistoryRandomSampleGenerator();

        documentAttachmentHistory.setDocumentHistory(documentHistoryBack);
        assertThat(documentAttachmentHistory.getDocumentHistory()).isEqualTo(documentHistoryBack);

        documentAttachmentHistory.documentHistory(null);
        assertThat(documentAttachmentHistory.getDocumentHistory()).isNull();
    }
}
