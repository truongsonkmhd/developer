package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.StepTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class StepTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Step.class);
        Step step1 = getStepSample1();
        Step step2 = new Step();
        assertThat(step1).isNotEqualTo(step2);

        step2.setId(step1.getId());
        assertThat(step1).isEqualTo(step2);

        step2 = getStepSample2();
        assertThat(step1).isNotEqualTo(step2);
    }

    @Test
    void createdTest() throws Exception {
        Step step = getStepRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        step.setCreated(userBack);
        assertThat(step.getCreated()).isEqualTo(userBack);

        step.created(null);
        assertThat(step.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        Step step = getStepRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        step.setModified(userBack);
        assertThat(step.getModified()).isEqualTo(userBack);

        step.modified(null);
        assertThat(step.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        Step step = getStepRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        step.setDeleted(userBack);
        assertThat(step.getDeleted()).isEqualTo(userBack);

        step.deleted(null);
        assertThat(step.getDeleted()).isNull();
    }

    @Test
    void userInStepsTest() throws Exception {
        Step step = getStepRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        step.addUserInSteps(userBack);
        assertThat(step.getUserInSteps()).containsOnly(userBack);

        step.removeUserInSteps(userBack);
        assertThat(step.getUserInSteps()).doesNotContain(userBack);

        step.userInSteps(new HashSet<>(Set.of(userBack)));
        assertThat(step.getUserInSteps()).containsOnly(userBack);

        step.setUserInSteps(new HashSet<>());
        assertThat(step.getUserInSteps()).doesNotContain(userBack);
    }
}
