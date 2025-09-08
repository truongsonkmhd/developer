package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.RoleTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class RoleTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Role.class);
        Role role1 = getRoleSample1();
        Role role2 = new Role();
        assertThat(role1).isNotEqualTo(role2);

        role2.setId(role1.getId());
        assertThat(role1).isEqualTo(role2);

        role2 = getRoleSample2();
        assertThat(role1).isNotEqualTo(role2);
    }

    @Test
    void createdTest() throws Exception {
        Role role = getRoleRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        role.setCreated(userBack);
        assertThat(role.getCreated()).isEqualTo(userBack);

        role.created(null);
        assertThat(role.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        Role role = getRoleRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        role.setModified(userBack);
        assertThat(role.getModified()).isEqualTo(userBack);

        role.modified(null);
        assertThat(role.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        Role role = getRoleRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        role.setDeleted(userBack);
        assertThat(role.getDeleted()).isEqualTo(userBack);

        role.deleted(null);
        assertThat(role.getDeleted()).isNull();
    }

    @Test
    void userTest() throws Exception {
        Role role = getRoleRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        role.addUser(userBack);
        assertThat(role.getUsers()).containsOnly(userBack);
        assertThat(userBack.getRoles()).containsOnly(role);

        role.removeUser(userBack);
        assertThat(role.getUsers()).doesNotContain(userBack);
        assertThat(userBack.getRoles()).doesNotContain(role);

        role.users(new HashSet<>(Set.of(userBack)));
        assertThat(role.getUsers()).containsOnly(userBack);
        assertThat(userBack.getRoles()).containsOnly(role);

        role.setUsers(new HashSet<>());
        assertThat(role.getUsers()).doesNotContain(userBack);
        assertThat(userBack.getRoles()).doesNotContain(role);
    }
}
