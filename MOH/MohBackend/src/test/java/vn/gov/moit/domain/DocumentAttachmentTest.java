package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentAttachmentTestSamples.*;
import static vn.gov.moit.domain.DocumentAttachmentTypeTestSamples.*;
import static vn.gov.moit.domain.DocumentTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentAttachmentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAttachment.class);
        DocumentAttachment documentAttachment1 = getDocumentAttachmentSample1();
        DocumentAttachment documentAttachment2 = new DocumentAttachment();
        assertThat(documentAttachment1).isNotEqualTo(documentAttachment2);

        documentAttachment2.setId(documentAttachment1.getId());
        assertThat(documentAttachment1).isEqualTo(documentAttachment2);

        documentAttachment2 = getDocumentAttachmentSample2();
        assertThat(documentAttachment1).isNotEqualTo(documentAttachment2);
    }

    @Test
    void documentTest() throws Exception {
        DocumentAttachment documentAttachment = getDocumentAttachmentRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        documentAttachment.setDocument(documentBack);
        assertThat(documentAttachment.getDocument()).isEqualTo(documentBack);

        documentAttachment.document(null);
        assertThat(documentAttachment.getDocument()).isNull();
    }

    @Test
    void docAttachmentTypeTest() throws Exception {
        DocumentAttachment documentAttachment = getDocumentAttachmentRandomSampleGenerator();
        DocumentAttachmentType documentAttachmentTypeBack = getDocumentAttachmentTypeRandomSampleGenerator();

        documentAttachment.setDocAttachmentType(documentAttachmentTypeBack);
        assertThat(documentAttachment.getDocAttachmentType()).isEqualTo(documentAttachmentTypeBack);

        documentAttachment.docAttachmentType(null);
        assertThat(documentAttachment.getDocAttachmentType()).isNull();
    }
}
