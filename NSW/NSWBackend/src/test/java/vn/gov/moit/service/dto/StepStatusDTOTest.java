package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class StepStatusDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(StepStatusDTO.class);
        StepStatusDTO stepStatusDTO1 = new StepStatusDTO();
        stepStatusDTO1.setId(UUID.randomUUID());
        StepStatusDTO stepStatusDTO2 = new StepStatusDTO();
        assertThat(stepStatusDTO1).isNotEqualTo(stepStatusDTO2);
        stepStatusDTO2.setId(stepStatusDTO1.getId());
        assertThat(stepStatusDTO1).isEqualTo(stepStatusDTO2);
        stepStatusDTO2.setId(UUID.randomUUID());
        assertThat(stepStatusDTO1).isNotEqualTo(stepStatusDTO2);
        stepStatusDTO1.setId(null);
        assertThat(stepStatusDTO1).isNotEqualTo(stepStatusDTO2);
    }
}
