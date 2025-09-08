package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class StepDocDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(StepDocDTO.class);
        StepDocDTO stepDocDTO1 = new StepDocDTO();
        stepDocDTO1.setId(UUID.randomUUID());
        StepDocDTO stepDocDTO2 = new StepDocDTO();
        assertThat(stepDocDTO1).isNotEqualTo(stepDocDTO2);
        stepDocDTO2.setId(stepDocDTO1.getId());
        assertThat(stepDocDTO1).isEqualTo(stepDocDTO2);
        stepDocDTO2.setId(UUID.randomUUID());
        assertThat(stepDocDTO1).isNotEqualTo(stepDocDTO2);
        stepDocDTO1.setId(null);
        assertThat(stepDocDTO1).isNotEqualTo(stepDocDTO2);
    }
}
