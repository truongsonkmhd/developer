package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.ProcessDocTestSamples.*;
import static vn.gov.moit.domain.ProcessTestSamples.*;
import static vn.gov.moit.domain.UserGroupTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class UserGroupTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserGroup.class);
        UserGroup userGroup1 = getUserGroupSample1();
        UserGroup userGroup2 = new UserGroup();
        assertThat(userGroup1).isNotEqualTo(userGroup2);

        userGroup2.setId(userGroup1.getId());
        assertThat(userGroup1).isEqualTo(userGroup2);

        userGroup2 = getUserGroupSample2();
        assertThat(userGroup1).isNotEqualTo(userGroup2);
    }

    @Test
    void createdTest() throws Exception {
        UserGroup userGroup = getUserGroupRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        userGroup.setCreated(userBack);
        assertThat(userGroup.getCreated()).isEqualTo(userBack);

        userGroup.created(null);
        assertThat(userGroup.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        UserGroup userGroup = getUserGroupRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        userGroup.setModified(userBack);
        assertThat(userGroup.getModified()).isEqualTo(userBack);

        userGroup.modified(null);
        assertThat(userGroup.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        UserGroup userGroup = getUserGroupRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        userGroup.setDeleted(userBack);
        assertThat(userGroup.getDeleted()).isEqualTo(userBack);

        userGroup.deleted(null);
        assertThat(userGroup.getDeleted()).isNull();
    }

    @Test
    void usersTest() throws Exception {
        UserGroup userGroup = getUserGroupRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        userGroup.addUsers(userBack);
        assertThat(userGroup.getUsers()).containsOnly(userBack);
        assertThat(userBack.getUserGroups()).containsOnly(userGroup);

        userGroup.removeUsers(userBack);
        assertThat(userGroup.getUsers()).doesNotContain(userBack);
        assertThat(userBack.getUserGroups()).doesNotContain(userGroup);

        userGroup.users(new HashSet<>(Set.of(userBack)));
        assertThat(userGroup.getUsers()).containsOnly(userBack);
        assertThat(userBack.getUserGroups()).containsOnly(userGroup);

        userGroup.setUsers(new HashSet<>());
        assertThat(userGroup.getUsers()).doesNotContain(userBack);
        assertThat(userBack.getUserGroups()).doesNotContain(userGroup);
    }

    @Test
    void processTest() throws Exception {
        UserGroup userGroup = getUserGroupRandomSampleGenerator();
        Process processBack = getProcessRandomSampleGenerator();

        userGroup.addProcess(processBack);
        assertThat(userGroup.getProcesses()).containsOnly(processBack);
        assertThat(processBack.getUserGroups()).containsOnly(userGroup);

        userGroup.removeProcess(processBack);
        assertThat(userGroup.getProcesses()).doesNotContain(processBack);
        assertThat(processBack.getUserGroups()).doesNotContain(userGroup);

        userGroup.processes(new HashSet<>(Set.of(processBack)));
        assertThat(userGroup.getProcesses()).containsOnly(processBack);
        assertThat(processBack.getUserGroups()).containsOnly(userGroup);

        userGroup.setProcesses(new HashSet<>());
        assertThat(userGroup.getProcesses()).doesNotContain(processBack);
        assertThat(processBack.getUserGroups()).doesNotContain(userGroup);
    }

    @Test
    void processDocTest() throws Exception {
        UserGroup userGroup = getUserGroupRandomSampleGenerator();
        ProcessDoc processDocBack = getProcessDocRandomSampleGenerator();

        userGroup.addProcessDoc(processDocBack);
        assertThat(userGroup.getProcessDocs()).containsOnly(processDocBack);
        assertThat(processDocBack.getUserGroups()).containsOnly(userGroup);

        userGroup.removeProcessDoc(processDocBack);
        assertThat(userGroup.getProcessDocs()).doesNotContain(processDocBack);
        assertThat(processDocBack.getUserGroups()).doesNotContain(userGroup);

        userGroup.processDocs(new HashSet<>(Set.of(processDocBack)));
        assertThat(userGroup.getProcessDocs()).containsOnly(processDocBack);
        assertThat(processDocBack.getUserGroups()).containsOnly(userGroup);

        userGroup.setProcessDocs(new HashSet<>());
        assertThat(userGroup.getProcessDocs()).doesNotContain(processDocBack);
        assertThat(processDocBack.getUserGroups()).doesNotContain(userGroup);
    }
}
