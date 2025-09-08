package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class ProcessDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProcessDTO.class);
        ProcessDTO processDTO1 = new ProcessDTO();
        processDTO1.setId(UUID.randomUUID());
        ProcessDTO processDTO2 = new ProcessDTO();
        assertThat(processDTO1).isNotEqualTo(processDTO2);
        processDTO2.setId(processDTO1.getId());
        assertThat(processDTO1).isEqualTo(processDTO2);
        processDTO2.setId(UUID.randomUUID());
        assertThat(processDTO1).isNotEqualTo(processDTO2);
        processDTO1.setId(null);
        assertThat(processDTO1).isNotEqualTo(processDTO2);
    }
}
