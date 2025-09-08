package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentCustomFormalityTestSamples.*;
import static vn.gov.moit.domain.DocumentTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentCustomFormalityTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentCustomFormality.class);
        DocumentCustomFormality documentCustomFormality1 = getDocumentCustomFormalitySample1();
        DocumentCustomFormality documentCustomFormality2 = new DocumentCustomFormality();
        assertThat(documentCustomFormality1).isNotEqualTo(documentCustomFormality2);

        documentCustomFormality2.setId(documentCustomFormality1.getId());
        assertThat(documentCustomFormality1).isEqualTo(documentCustomFormality2);

        documentCustomFormality2 = getDocumentCustomFormalitySample2();
        assertThat(documentCustomFormality1).isNotEqualTo(documentCustomFormality2);
    }

    @Test
    void documentTest() throws Exception {
        DocumentCustomFormality documentCustomFormality = getDocumentCustomFormalityRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        documentCustomFormality.setDocument(documentBack);
        assertThat(documentCustomFormality.getDocument()).isEqualTo(documentBack);

        documentCustomFormality.document(null);
        assertThat(documentCustomFormality.getDocument()).isNull();
    }
}
