package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class BorderGateDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(BorderGateDTO.class);
        BorderGateDTO borderGateDTO1 = new BorderGateDTO();
        borderGateDTO1.setId(UUID.randomUUID());
        BorderGateDTO borderGateDTO2 = new BorderGateDTO();
        assertThat(borderGateDTO1).isNotEqualTo(borderGateDTO2);
        borderGateDTO2.setId(borderGateDTO1.getId());
        assertThat(borderGateDTO1).isEqualTo(borderGateDTO2);
        borderGateDTO2.setId(UUID.randomUUID());
        assertThat(borderGateDTO1).isNotEqualTo(borderGateDTO2);
        borderGateDTO1.setId(null);
        assertThat(borderGateDTO1).isNotEqualTo(borderGateDTO2);
    }
}
