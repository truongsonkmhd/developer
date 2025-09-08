package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseDTO.class);
        LicenseDTO licenseDTO1 = new LicenseDTO();
        licenseDTO1.setId(UUID.randomUUID());
        LicenseDTO licenseDTO2 = new LicenseDTO();
        assertThat(licenseDTO1).isNotEqualTo(licenseDTO2);
        licenseDTO2.setId(licenseDTO1.getId());
        assertThat(licenseDTO1).isEqualTo(licenseDTO2);
        licenseDTO2.setId(UUID.randomUUID());
        assertThat(licenseDTO1).isNotEqualTo(licenseDTO2);
        licenseDTO1.setId(null);
        assertThat(licenseDTO1).isNotEqualTo(licenseDTO2);
    }
}
