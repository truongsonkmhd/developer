package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentAttachmentTypeTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentAttachmentTypeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentAttachmentType.class);
        DocumentAttachmentType documentAttachmentType1 = getDocumentAttachmentTypeSample1();
        DocumentAttachmentType documentAttachmentType2 = new DocumentAttachmentType();
        assertThat(documentAttachmentType1).isNotEqualTo(documentAttachmentType2);

        documentAttachmentType2.setId(documentAttachmentType1.getId());
        assertThat(documentAttachmentType1).isEqualTo(documentAttachmentType2);

        documentAttachmentType2 = getDocumentAttachmentTypeSample2();
        assertThat(documentAttachmentType1).isNotEqualTo(documentAttachmentType2);
    }
}
