package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class StepInProcessDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(StepInProcessDTO.class);
        StepInProcessDTO stepInProcessDTO1 = new StepInProcessDTO();
        stepInProcessDTO1.setId(UUID.randomUUID());
        StepInProcessDTO stepInProcessDTO2 = new StepInProcessDTO();
        assertThat(stepInProcessDTO1).isNotEqualTo(stepInProcessDTO2);
        stepInProcessDTO2.setId(stepInProcessDTO1.getId());
        assertThat(stepInProcessDTO1).isEqualTo(stepInProcessDTO2);
        stepInProcessDTO2.setId(UUID.randomUUID());
        assertThat(stepInProcessDTO1).isNotEqualTo(stepInProcessDTO2);
        stepInProcessDTO1.setId(null);
        assertThat(stepInProcessDTO1).isNotEqualTo(stepInProcessDTO2);
    }
}
