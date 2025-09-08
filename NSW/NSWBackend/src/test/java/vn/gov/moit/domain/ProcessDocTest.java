package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.ProcessDocTestSamples.*;
import static vn.gov.moit.domain.StepDocTestSamples.*;
import static vn.gov.moit.domain.StepStatusTestSamples.*;
import static vn.gov.moit.domain.UserGroupTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class ProcessDocTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProcessDoc.class);
        ProcessDoc processDoc1 = getProcessDocSample1();
        ProcessDoc processDoc2 = new ProcessDoc();
        assertThat(processDoc1).isNotEqualTo(processDoc2);

        processDoc2.setId(processDoc1.getId());
        assertThat(processDoc1).isEqualTo(processDoc2);

        processDoc2 = getProcessDocSample2();
        assertThat(processDoc1).isNotEqualTo(processDoc2);
    }

    @Test
    void initStepStatusTest() throws Exception {
        ProcessDoc processDoc = getProcessDocRandomSampleGenerator();
        StepStatus stepStatusBack = getStepStatusRandomSampleGenerator();

        processDoc.setInitStepStatus(stepStatusBack);
        assertThat(processDoc.getInitStepStatus()).isEqualTo(stepStatusBack);

        processDoc.initStepStatus(null);
        assertThat(processDoc.getInitStepStatus()).isNull();
    }

    @Test
    void withDrawStatusTest() throws Exception {
        ProcessDoc processDoc = getProcessDocRandomSampleGenerator();
        StepStatus stepStatusBack = getStepStatusRandomSampleGenerator();

//        processDoc.setWithDrawStatus(stepStatusBack);
//        assertThat(processDoc.getWithDrawStatus()).isEqualTo(stepStatusBack);

//        processDoc.withDrawStatus(null);
//        assertThat(processDoc.getWithDrawStatus()).isNull();
    }

    @Test
    void userGroupsTest() throws Exception {
        ProcessDoc processDoc = getProcessDocRandomSampleGenerator();
        UserGroup userGroupBack = getUserGroupRandomSampleGenerator();

        processDoc.addUserGroups(userGroupBack);
        assertThat(processDoc.getUserGroups()).containsOnly(userGroupBack);

        processDoc.removeUserGroups(userGroupBack);
        assertThat(processDoc.getUserGroups()).doesNotContain(userGroupBack);

        processDoc.userGroups(new HashSet<>(Set.of(userGroupBack)));
        assertThat(processDoc.getUserGroups()).containsOnly(userGroupBack);

        processDoc.setUserGroups(new HashSet<>());
        assertThat(processDoc.getUserGroups()).doesNotContain(userGroupBack);
    }

    @Test
    void documentTest() throws Exception {
        ProcessDoc processDoc = getProcessDocRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        processDoc.setDocument(documentBack);
        assertThat(processDoc.getDocument()).isEqualTo(documentBack);
        assertThat(documentBack.getProcess()).isEqualTo(processDoc);

        processDoc.document(null);
        assertThat(processDoc.getDocument()).isNull();
        assertThat(documentBack.getProcess()).isNull();
    }

    @Test
    void documentEditLicenseTest() throws Exception {
        ProcessDoc processDoc = getProcessDocRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        processDoc.setDocumentEditLicense(documentBack);
        assertThat(processDoc.getDocumentEditLicense()).isEqualTo(documentBack);
        assertThat(documentBack.getEditLicenseProcess()).isEqualTo(processDoc);

        processDoc.documentEditLicense(null);
        assertThat(processDoc.getDocumentEditLicense()).isNull();
        assertThat(documentBack.getEditLicenseProcess()).isNull();
    }

    @Test
    void documentRetrieveLicenseTest() throws Exception {
        ProcessDoc processDoc = getProcessDocRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        processDoc.setDocumentRetrieveLicense(documentBack);
        assertThat(processDoc.getDocumentRetrieveLicense()).isEqualTo(documentBack);
        assertThat(documentBack.getRetrieveLicenseProcess()).isEqualTo(processDoc);

        processDoc.documentRetrieveLicense(null);
        assertThat(processDoc.getDocumentRetrieveLicense()).isNull();
        assertThat(documentBack.getRetrieveLicenseProcess()).isNull();
    }

    @Test
    void stepDocsTest() throws Exception {
        ProcessDoc processDoc = getProcessDocRandomSampleGenerator();
        StepDoc stepDocBack = getStepDocRandomSampleGenerator();

        processDoc.addStepDocs(stepDocBack);
        assertThat(processDoc.getStepDocs()).containsOnly(stepDocBack);
        assertThat(stepDocBack.getProcessDoc()).isEqualTo(processDoc);

        processDoc.removeStepDocs(stepDocBack);
        assertThat(processDoc.getStepDocs()).doesNotContain(stepDocBack);
        assertThat(stepDocBack.getProcessDoc()).isNull();

        processDoc.stepDocs(new HashSet<>(Set.of(stepDocBack)));
        assertThat(processDoc.getStepDocs()).containsOnly(stepDocBack);
        assertThat(stepDocBack.getProcessDoc()).isEqualTo(processDoc);

        processDoc.setStepDocs(new HashSet<>());
        assertThat(processDoc.getStepDocs()).doesNotContain(stepDocBack);
        assertThat(stepDocBack.getProcessDoc()).isNull();
    }
}
