package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.ProcessTestSamples.*;
import static vn.gov.moit.domain.StepInProcessTestSamples.*;
import static vn.gov.moit.domain.UserGroupTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class StepInProcessTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StepInProcess.class);
        StepInProcess stepInProcess1 = getStepInProcessSample1();
        StepInProcess stepInProcess2 = new StepInProcess();
        assertThat(stepInProcess1).isNotEqualTo(stepInProcess2);

        stepInProcess2.setId(stepInProcess1.getId());
        assertThat(stepInProcess1).isEqualTo(stepInProcess2);

        stepInProcess2 = getStepInProcessSample2();
        assertThat(stepInProcess1).isNotEqualTo(stepInProcess2);
    }

    @Test
    void createdTest() throws Exception {
        StepInProcess stepInProcess = getStepInProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepInProcess.setCreated(userBack);
        assertThat(stepInProcess.getCreated()).isEqualTo(userBack);

        stepInProcess.created(null);
        assertThat(stepInProcess.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        StepInProcess stepInProcess = getStepInProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepInProcess.setModified(userBack);
        assertThat(stepInProcess.getModified()).isEqualTo(userBack);

        stepInProcess.modified(null);
        assertThat(stepInProcess.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        StepInProcess stepInProcess = getStepInProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepInProcess.setDeleted(userBack);
        assertThat(stepInProcess.getDeleted()).isEqualTo(userBack);

        stepInProcess.deleted(null);
        assertThat(stepInProcess.getDeleted()).isNull();
    }

    @Test
    void processTest() throws Exception {
        StepInProcess stepInProcess = getStepInProcessRandomSampleGenerator();
        Process processBack = getProcessRandomSampleGenerator();

        stepInProcess.setProcess(processBack);
        assertThat(stepInProcess.getProcess()).isEqualTo(processBack);

        stepInProcess.process(null);
        assertThat(stepInProcess.getProcess()).isNull();
    }

    @Test
    void defaultUserTest() throws Exception {
        StepInProcess stepInProcess = getStepInProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepInProcess.setDefaultUser(userBack);
        assertThat(stepInProcess.getDefaultUser()).isEqualTo(userBack);

        stepInProcess.defaultUser(null);
        assertThat(stepInProcess.getDefaultUser()).isNull();
    }

    @Test
    void userGroupTest() throws Exception {
        StepInProcess stepInProcess = getStepInProcessRandomSampleGenerator();
        UserGroup userGroupBack = getUserGroupRandomSampleGenerator();

        stepInProcess.setUserGroup(userGroupBack);
        assertThat(stepInProcess.getUserGroup()).isEqualTo(userGroupBack);

        stepInProcess.userGroup(null);
        assertThat(stepInProcess.getUserGroup()).isNull();
    }

    @Test
    void userInStepsTest() throws Exception {
        StepInProcess stepInProcess = getStepInProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepInProcess.addUserInSteps(userBack);
        assertThat(stepInProcess.getUserInSteps()).containsOnly(userBack);

        stepInProcess.removeUserInSteps(userBack);
        assertThat(stepInProcess.getUserInSteps()).doesNotContain(userBack);

        stepInProcess.userInSteps(new HashSet<>(Set.of(userBack)));
        assertThat(stepInProcess.getUserInSteps()).containsOnly(userBack);

        stepInProcess.setUserInSteps(new HashSet<>());
        assertThat(stepInProcess.getUserInSteps()).doesNotContain(userBack);
    }
}
