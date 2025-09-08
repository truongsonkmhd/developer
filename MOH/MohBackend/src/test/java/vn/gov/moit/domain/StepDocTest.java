package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.ProcessDocTestSamples.*;
import static vn.gov.moit.domain.StepDocTestSamples.*;
import static vn.gov.moit.domain.UserGroupTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class StepDocTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StepDoc.class);
        StepDoc stepDoc1 = getStepDocSample1();
        StepDoc stepDoc2 = new StepDoc();
        assertThat(stepDoc1).isNotEqualTo(stepDoc2);

        stepDoc2.setId(stepDoc1.getId());
        assertThat(stepDoc1).isEqualTo(stepDoc2);

        stepDoc2 = getStepDocSample2();
        assertThat(stepDoc1).isNotEqualTo(stepDoc2);
    }

    @Test
    void defaultUserTest() throws Exception {
        StepDoc stepDoc = getStepDocRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepDoc.setDefaultUser(userBack);
        assertThat(stepDoc.getDefaultUser()).isEqualTo(userBack);

        stepDoc.defaultUser(null);
        assertThat(stepDoc.getDefaultUser()).isNull();
    }

    @Test
    void userGroupTest() throws Exception {
        StepDoc stepDoc = getStepDocRandomSampleGenerator();
        UserGroup userGroupBack = getUserGroupRandomSampleGenerator();

        stepDoc.setUserGroup(userGroupBack);
        assertThat(stepDoc.getUserGroup()).isEqualTo(userGroupBack);

        stepDoc.userGroup(null);
        assertThat(stepDoc.getUserGroup()).isNull();
    }

    @Test
    void processDocTest() throws Exception {
        StepDoc stepDoc = getStepDocRandomSampleGenerator();
        ProcessDoc processDocBack = getProcessDocRandomSampleGenerator();

        stepDoc.setProcessDoc(processDocBack);
        assertThat(stepDoc.getProcessDoc()).isEqualTo(processDocBack);

        stepDoc.processDoc(null);
        assertThat(stepDoc.getProcessDoc()).isNull();
    }

    @Test
    void userInStepDocsTest() throws Exception {
        StepDoc stepDoc = getStepDocRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepDoc.addUserInStepDocs(userBack);
        assertThat(stepDoc.getUserInStepDocs()).containsOnly(userBack);

        stepDoc.removeUserInStepDocs(userBack);
        assertThat(stepDoc.getUserInStepDocs()).doesNotContain(userBack);

        stepDoc.userInStepDocs(new HashSet<>(Set.of(userBack)));
        assertThat(stepDoc.getUserInStepDocs()).containsOnly(userBack);

        stepDoc.setUserInStepDocs(new HashSet<>());
        assertThat(stepDoc.getUserInStepDocs()).doesNotContain(userBack);
    }
}
