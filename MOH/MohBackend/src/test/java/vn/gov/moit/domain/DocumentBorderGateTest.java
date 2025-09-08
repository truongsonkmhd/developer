package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentBorderGateTestSamples.*;
import static vn.gov.moit.domain.DocumentTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentBorderGateTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentBorderGate.class);
        DocumentBorderGate documentBorderGate1 = getDocumentBorderGateSample1();
        DocumentBorderGate documentBorderGate2 = new DocumentBorderGate();
        assertThat(documentBorderGate1).isNotEqualTo(documentBorderGate2);

        documentBorderGate2.setId(documentBorderGate1.getId());
        assertThat(documentBorderGate1).isEqualTo(documentBorderGate2);

        documentBorderGate2 = getDocumentBorderGateSample2();
        assertThat(documentBorderGate1).isNotEqualTo(documentBorderGate2);
    }

    @Test
    void documentTest() throws Exception {
        DocumentBorderGate documentBorderGate = getDocumentBorderGateRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        documentBorderGate.setDocument(documentBack);
        assertThat(documentBorderGate.getDocument()).isEqualTo(documentBack);

        documentBorderGate.document(null);
        assertThat(documentBorderGate.getDocument()).isNull();
    }
}
