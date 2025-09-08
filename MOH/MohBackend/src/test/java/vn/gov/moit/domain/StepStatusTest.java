package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.StepStatusTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class StepStatusTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StepStatus.class);
        StepStatus stepStatus1 = getStepStatusSample1();
        StepStatus stepStatus2 = new StepStatus();
        assertThat(stepStatus1).isNotEqualTo(stepStatus2);

        stepStatus2.setId(stepStatus1.getId());
        assertThat(stepStatus1).isEqualTo(stepStatus2);

        stepStatus2 = getStepStatusSample2();
        assertThat(stepStatus1).isNotEqualTo(stepStatus2);
    }

    @Test
    void createdTest() throws Exception {
        StepStatus stepStatus = getStepStatusRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepStatus.setCreated(userBack);
        assertThat(stepStatus.getCreated()).isEqualTo(userBack);

        stepStatus.created(null);
        assertThat(stepStatus.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        StepStatus stepStatus = getStepStatusRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepStatus.setModified(userBack);
        assertThat(stepStatus.getModified()).isEqualTo(userBack);

        stepStatus.modified(null);
        assertThat(stepStatus.getModified()).isNull();
    }

    @Test
    void deletedTest() throws Exception {
        StepStatus stepStatus = getStepStatusRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        stepStatus.setDeleted(userBack);
        assertThat(stepStatus.getDeleted()).isEqualTo(userBack);

        stepStatus.deleted(null);
        assertThat(stepStatus.getDeleted()).isNull();
    }
}
