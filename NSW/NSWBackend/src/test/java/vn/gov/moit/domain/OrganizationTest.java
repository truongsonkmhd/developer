package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.OrganizationTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class OrganizationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Organization.class);
        Organization organization1 = getOrganizationSample1();
        Organization organization2 = new Organization();
        assertThat(organization1).isNotEqualTo(organization2);

        organization2.setId(organization1.getId());
        assertThat(organization1).isEqualTo(organization2);

        organization2 = getOrganizationSample2();
        assertThat(organization1).isNotEqualTo(organization2);
    }

    @Test
    void createdTest() throws Exception {
        Organization organization = getOrganizationRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        organization.setCreated(userBack);
        assertThat(organization.getCreated()).isEqualTo(userBack);

        organization.created(null);
        assertThat(organization.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        Organization organization = getOrganizationRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        organization.setModified(userBack);
        assertThat(organization.getModified()).isEqualTo(userBack);

        organization.modified(null);
        assertThat(organization.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        Organization organization = getOrganizationRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        organization.setDeleted(userBack);
        assertThat(organization.getDeleted()).isEqualTo(userBack);

        organization.deleted(null);
        assertThat(organization.getDeleted()).isNull();
    }
}
