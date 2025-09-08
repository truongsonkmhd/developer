package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentAttachmentHistoryTestSamples.*;
import static vn.gov.moit.domain.DocumentHistoryTestSamples.*;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentHistoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentHistory.class);
        DocumentHistory documentHistory1 = getDocumentHistorySample1();
        DocumentHistory documentHistory2 = new DocumentHistory();
        assertThat(documentHistory1).isNotEqualTo(documentHistory2);

        documentHistory2.setId(documentHistory1.getId());
        assertThat(documentHistory1).isEqualTo(documentHistory2);

        documentHistory2 = getDocumentHistorySample2();
        assertThat(documentHistory1).isNotEqualTo(documentHistory2);
    }

    @Test
    void documentTest() throws Exception {
        DocumentHistory documentHistory = getDocumentHistoryRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        documentHistory.setDocument(documentBack);
        assertThat(documentHistory.getDocument()).isEqualTo(documentBack);

        documentHistory.document(null);
        assertThat(documentHistory.getDocument()).isNull();
    }

    @Test
    void processorTest() throws Exception {
        DocumentHistory documentHistory = getDocumentHistoryRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        documentHistory.setProcessor(userBack);
        assertThat(documentHistory.getProcessor()).isEqualTo(userBack);

        documentHistory.processor(null);
        assertThat(documentHistory.getProcessor()).isNull();
    }

    @Test
    void documentAttachmentHistoriesTest() throws Exception {
        DocumentHistory documentHistory = getDocumentHistoryRandomSampleGenerator();
        DocumentAttachmentHistory documentAttachmentHistoryBack = getDocumentAttachmentHistoryRandomSampleGenerator();

        documentHistory.addDocumentAttachmentHistories(documentAttachmentHistoryBack);
        assertThat(documentHistory.getDocumentAttachmentHistories()).containsOnly(documentAttachmentHistoryBack);
        assertThat(documentAttachmentHistoryBack.getDocumentHistory()).isEqualTo(documentHistory);

        documentHistory.removeDocumentAttachmentHistories(documentAttachmentHistoryBack);
        assertThat(documentHistory.getDocumentAttachmentHistories()).doesNotContain(documentAttachmentHistoryBack);
        assertThat(documentAttachmentHistoryBack.getDocumentHistory()).isNull();

        documentHistory.documentAttachmentHistories(new HashSet<>(Set.of(documentAttachmentHistoryBack)));
        assertThat(documentHistory.getDocumentAttachmentHistories()).containsOnly(documentAttachmentHistoryBack);
        assertThat(documentAttachmentHistoryBack.getDocumentHistory()).isEqualTo(documentHistory);

        documentHistory.setDocumentAttachmentHistories(new HashSet<>());
        assertThat(documentHistory.getDocumentAttachmentHistories()).doesNotContain(documentAttachmentHistoryBack);
        assertThat(documentAttachmentHistoryBack.getDocumentHistory()).isNull();
    }
}
