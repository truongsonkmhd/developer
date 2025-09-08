package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.OrganizationTestSamples.*;
import static vn.gov.moit.domain.RankTestSamples.*;
import static vn.gov.moit.domain.RoleTestSamples.*;
import static vn.gov.moit.domain.StepDocTestSamples.*;
import static vn.gov.moit.domain.StepInProcessTestSamples.*;
import static vn.gov.moit.domain.StepTestSamples.*;
import static vn.gov.moit.domain.UserGroupTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class UserTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(User.class);
        User user1 = getUserSample1();
        User user2 = new User();
        assertThat(user1).isNotEqualTo(user2);

        user2.setId(user1.getId());
        assertThat(user1).isEqualTo(user2);

        user2 = getUserSample2();
        assertThat(user1).isNotEqualTo(user2);
    }

    @Test
    void organizationTest() throws Exception {
        User user = getUserRandomSampleGenerator();
        Organization organizationBack = getOrganizationRandomSampleGenerator();

        user.setOrganization(organizationBack);
        assertThat(user.getOrganization()).isEqualTo(organizationBack);

        user.organization(null);
        assertThat(user.getOrganization()).isNull();
    }

    @Test
    void rankTest() throws Exception {
        User user = getUserRandomSampleGenerator();
        Rank rankBack = getRankRandomSampleGenerator();

        user.setRank(rankBack);
        assertThat(user.getRank()).isEqualTo(rankBack);

        user.rank(null);
        assertThat(user.getRank()).isNull();
    }

    @Test
    void userGroupsTest() throws Exception {
        User user = getUserRandomSampleGenerator();
        UserGroup userGroupBack = getUserGroupRandomSampleGenerator();

        user.addUserGroups(userGroupBack);
        assertThat(user.getUserGroups()).containsOnly(userGroupBack);

        user.removeUserGroups(userGroupBack);
        assertThat(user.getUserGroups()).doesNotContain(userGroupBack);

        user.userGroups(new HashSet<>(Set.of(userGroupBack)));
        assertThat(user.getUserGroups()).containsOnly(userGroupBack);

        user.setUserGroups(new HashSet<>());
        assertThat(user.getUserGroups()).doesNotContain(userGroupBack);
    }

    @Test
    void rolesTest() throws Exception {
        User user = getUserRandomSampleGenerator();
        Role roleBack = getRoleRandomSampleGenerator();

        user.addRoles(roleBack);
        assertThat(user.getRoles()).containsOnly(roleBack);

        user.removeRoles(roleBack);
        assertThat(user.getRoles()).doesNotContain(roleBack);

        user.roles(new HashSet<>(Set.of(roleBack)));
        assertThat(user.getRoles()).containsOnly(roleBack);

        user.setRoles(new HashSet<>());
        assertThat(user.getRoles()).doesNotContain(roleBack);
    }

    @Test
    void stepsTest() throws Exception {
        User user = getUserRandomSampleGenerator();
        Step stepBack = getStepRandomSampleGenerator();

        user.addSteps(stepBack);
        assertThat(user.getSteps()).containsOnly(stepBack);
        assertThat(stepBack.getUserInSteps()).containsOnly(user);

        user.removeSteps(stepBack);
        assertThat(user.getSteps()).doesNotContain(stepBack);
        assertThat(stepBack.getUserInSteps()).doesNotContain(user);

        user.steps(new HashSet<>(Set.of(stepBack)));
        assertThat(user.getSteps()).containsOnly(stepBack);
        assertThat(stepBack.getUserInSteps()).containsOnly(user);

        user.setSteps(new HashSet<>());
        assertThat(user.getSteps()).doesNotContain(stepBack);
        assertThat(stepBack.getUserInSteps()).doesNotContain(user);
    }

    @Test
    void stepInProcessesTest() throws Exception {
        User user = getUserRandomSampleGenerator();
        StepInProcess stepInProcessBack = getStepInProcessRandomSampleGenerator();

        user.addStepInProcesses(stepInProcessBack);
        assertThat(user.getStepInProcesses()).containsOnly(stepInProcessBack);
        assertThat(stepInProcessBack.getUserInSteps()).containsOnly(user);

        user.removeStepInProcesses(stepInProcessBack);
        assertThat(user.getStepInProcesses()).doesNotContain(stepInProcessBack);
        assertThat(stepInProcessBack.getUserInSteps()).doesNotContain(user);

        user.stepInProcesses(new HashSet<>(Set.of(stepInProcessBack)));
        assertThat(user.getStepInProcesses()).containsOnly(stepInProcessBack);
        assertThat(stepInProcessBack.getUserInSteps()).containsOnly(user);

        user.setStepInProcesses(new HashSet<>());
        assertThat(user.getStepInProcesses()).doesNotContain(stepInProcessBack);
        assertThat(stepInProcessBack.getUserInSteps()).doesNotContain(user);
    }

    @Test
    void stepDocsTest() throws Exception {
        User user = getUserRandomSampleGenerator();
        StepDoc stepDocBack = getStepDocRandomSampleGenerator();

        user.addStepDocs(stepDocBack);
        assertThat(user.getStepDocs()).containsOnly(stepDocBack);
        assertThat(stepDocBack.getUserInStepDocs()).containsOnly(user);

        user.removeStepDocs(stepDocBack);
        assertThat(user.getStepDocs()).doesNotContain(stepDocBack);
        assertThat(stepDocBack.getUserInStepDocs()).doesNotContain(user);

        user.stepDocs(new HashSet<>(Set.of(stepDocBack)));
        assertThat(user.getStepDocs()).containsOnly(stepDocBack);
        assertThat(stepDocBack.getUserInStepDocs()).containsOnly(user);

        user.setStepDocs(new HashSet<>());
        assertThat(user.getStepDocs()).doesNotContain(stepDocBack);
        assertThat(stepDocBack.getUserInStepDocs()).doesNotContain(user);
    }
}
