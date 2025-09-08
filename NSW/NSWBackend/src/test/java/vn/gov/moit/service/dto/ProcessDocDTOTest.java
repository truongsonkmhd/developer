package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class ProcessDocDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProcessDocDTO.class);
        ProcessDocDTO processDocDTO1 = new ProcessDocDTO();
        processDocDTO1.setId(UUID.randomUUID());
        ProcessDocDTO processDocDTO2 = new ProcessDocDTO();
        assertThat(processDocDTO1).isNotEqualTo(processDocDTO2);
        processDocDTO2.setId(processDocDTO1.getId());
        assertThat(processDocDTO1).isEqualTo(processDocDTO2);
        processDocDTO2.setId(UUID.randomUUID());
        assertThat(processDocDTO1).isNotEqualTo(processDocDTO2);
        processDocDTO1.setId(null);
        assertThat(processDocDTO1).isNotEqualTo(processDocDTO2);
    }
}
