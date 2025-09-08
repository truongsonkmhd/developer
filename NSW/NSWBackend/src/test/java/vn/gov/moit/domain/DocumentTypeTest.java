package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTypeTestSamples.*;
import static vn.gov.moit.domain.ProcessTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentTypeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentType.class);
        DocumentType documentType1 = getDocumentTypeSample1();
        DocumentType documentType2 = new DocumentType();
        assertThat(documentType1).isNotEqualTo(documentType2);

        documentType2.setId(documentType1.getId());
        assertThat(documentType1).isEqualTo(documentType2);

        documentType2 = getDocumentTypeSample2();
        assertThat(documentType1).isNotEqualTo(documentType2);
    }

    @Test
    void createdTest() throws Exception {
        DocumentType documentType = getDocumentTypeRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        documentType.setCreated(userBack);
        assertThat(documentType.getCreated()).isEqualTo(userBack);

        documentType.created(null);
        assertThat(documentType.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        DocumentType documentType = getDocumentTypeRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        documentType.setModified(userBack);
        assertThat(documentType.getModified()).isEqualTo(userBack);

        documentType.modified(null);
        assertThat(documentType.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        DocumentType documentType = getDocumentTypeRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        documentType.setDeleted(userBack);
        assertThat(documentType.getDeleted()).isEqualTo(userBack);

        documentType.deleted(null);
        assertThat(documentType.getDeleted()).isNull();
    }

    @Test
    void processTest() throws Exception {
        DocumentType documentType = getDocumentTypeRandomSampleGenerator();
        Process processBack = getProcessRandomSampleGenerator();

        documentType.setProcess(processBack);
        assertThat(documentType.getProcess()).isEqualTo(processBack);

        documentType.process(null);
        assertThat(documentType.getProcess()).isNull();
    }

    @Test
    void editLicenseProcessTest() throws Exception {
        DocumentType documentType = getDocumentTypeRandomSampleGenerator();
        Process processBack = getProcessRandomSampleGenerator();

        documentType.setEditLicenseProcess(processBack);
        assertThat(documentType.getEditLicenseProcess()).isEqualTo(processBack);

        documentType.editLicenseProcess(null);
        assertThat(documentType.getEditLicenseProcess()).isNull();
    }

    @Test
    void retrieveLicenseProcessTest() throws Exception {
        DocumentType documentType = getDocumentTypeRandomSampleGenerator();
        Process processBack = getProcessRandomSampleGenerator();

        documentType.setRetrieveLicenseProcess(processBack);
        assertThat(documentType.getRetrieveLicenseProcess()).isEqualTo(processBack);

        documentType.retrieveLicenseProcess(null);
        assertThat(documentType.getRetrieveLicenseProcess()).isNull();
    }
}
