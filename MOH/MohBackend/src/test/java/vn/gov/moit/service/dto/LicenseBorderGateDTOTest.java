package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseBorderGateDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseBorderGateDTO.class);
        LicenseBorderGateDTO licenseBorderGateDTO1 = new LicenseBorderGateDTO();
        licenseBorderGateDTO1.setId(UUID.randomUUID());
        LicenseBorderGateDTO licenseBorderGateDTO2 = new LicenseBorderGateDTO();
        assertThat(licenseBorderGateDTO1).isNotEqualTo(licenseBorderGateDTO2);
        licenseBorderGateDTO2.setId(licenseBorderGateDTO1.getId());
        assertThat(licenseBorderGateDTO1).isEqualTo(licenseBorderGateDTO2);
        licenseBorderGateDTO2.setId(UUID.randomUUID());
        assertThat(licenseBorderGateDTO1).isNotEqualTo(licenseBorderGateDTO2);
        licenseBorderGateDTO1.setId(null);
        assertThat(licenseBorderGateDTO1).isNotEqualTo(licenseBorderGateDTO2);
    }
}
