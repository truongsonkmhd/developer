package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.ProcessTestSamples.*;
import static vn.gov.moit.domain.StepStatusTestSamples.*;
import static vn.gov.moit.domain.UserGroupTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class ProcessTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Process.class);
        Process process1 = getProcessSample1();
        Process process2 = new Process();
        assertThat(process1).isNotEqualTo(process2);

        process2.setId(process1.getId());
        assertThat(process1).isEqualTo(process2);

        process2 = getProcessSample2();
        assertThat(process1).isNotEqualTo(process2);
    }

    @Test
    void createdTest() throws Exception {
        Process process = getProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        process.setCreated(userBack);
        assertThat(process.getCreated()).isEqualTo(userBack);

        process.created(null);
        assertThat(process.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        Process process = getProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        process.setModified(userBack);
        assertThat(process.getModified()).isEqualTo(userBack);

        process.modified(null);
        assertThat(process.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        Process process = getProcessRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        process.setDeleted(userBack);
        assertThat(process.getDeleted()).isEqualTo(userBack);

        process.deleted(null);
        assertThat(process.getDeleted()).isNull();
    }

    @Test
    void initStepStatusTest() throws Exception {
        Process process = getProcessRandomSampleGenerator();
        StepStatus stepStatusBack = getStepStatusRandomSampleGenerator();

        process.setInitStepStatus(stepStatusBack);
        assertThat(process.getInitStepStatus()).isEqualTo(stepStatusBack);

        process.initStepStatus(null);
        assertThat(process.getInitStepStatus()).isNull();
    }

    @Test
    void withDrawStatusTest() throws Exception {
        Process process = getProcessRandomSampleGenerator();
        StepStatus stepStatusBack = getStepStatusRandomSampleGenerator();

//        process.setWithDrawStatus(stepStatusBack);
//        assertThat(process.getWithDrawStatus()).isEqualTo(stepStatusBack);

//        process.withDrawStatus(null);
//        assertThat(process.getWithDrawStatus()).isNull();
    }

    @Test
    void userGroupsTest() throws Exception {
        Process process = getProcessRandomSampleGenerator();
        UserGroup userGroupBack = getUserGroupRandomSampleGenerator();

        process.addUserGroups(userGroupBack);
        assertThat(process.getUserGroups()).containsOnly(userGroupBack);

        process.removeUserGroups(userGroupBack);
        assertThat(process.getUserGroups()).doesNotContain(userGroupBack);

        process.userGroups(new HashSet<>(Set.of(userGroupBack)));
        assertThat(process.getUserGroups()).containsOnly(userGroupBack);

        process.setUserGroups(new HashSet<>());
        assertThat(process.getUserGroups()).doesNotContain(userGroupBack);
    }
}
