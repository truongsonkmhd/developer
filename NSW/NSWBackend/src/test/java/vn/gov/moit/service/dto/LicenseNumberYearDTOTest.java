package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseNumberYearDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseNumberYearDTO.class);
        LicenseNumberYearDTO licenseNumberYearDTO1 = new LicenseNumberYearDTO();
        licenseNumberYearDTO1.setId(UUID.randomUUID());
        LicenseNumberYearDTO licenseNumberYearDTO2 = new LicenseNumberYearDTO();
        assertThat(licenseNumberYearDTO1).isNotEqualTo(licenseNumberYearDTO2);
        licenseNumberYearDTO2.setId(licenseNumberYearDTO1.getId());
        assertThat(licenseNumberYearDTO1).isEqualTo(licenseNumberYearDTO2);
        licenseNumberYearDTO2.setId(UUID.randomUUID());
        assertThat(licenseNumberYearDTO1).isNotEqualTo(licenseNumberYearDTO2);
        licenseNumberYearDTO1.setId(null);
        assertThat(licenseNumberYearDTO1).isNotEqualTo(licenseNumberYearDTO2);
    }
}
