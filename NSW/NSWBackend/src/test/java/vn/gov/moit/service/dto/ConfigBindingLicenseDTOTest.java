package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class ConfigBindingLicenseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ConfigBindingLicenseDTO.class);
        ConfigBindingLicenseDTO configBindingLicenseDTO1 = new ConfigBindingLicenseDTO();
        configBindingLicenseDTO1.setId(UUID.randomUUID());
        ConfigBindingLicenseDTO configBindingLicenseDTO2 = new ConfigBindingLicenseDTO();
        assertThat(configBindingLicenseDTO1).isNotEqualTo(configBindingLicenseDTO2);
        configBindingLicenseDTO2.setId(configBindingLicenseDTO1.getId());
        assertThat(configBindingLicenseDTO1).isEqualTo(configBindingLicenseDTO2);
        configBindingLicenseDTO2.setId(UUID.randomUUID());
        assertThat(configBindingLicenseDTO1).isNotEqualTo(configBindingLicenseDTO2);
        configBindingLicenseDTO1.setId(null);
        assertThat(configBindingLicenseDTO1).isNotEqualTo(configBindingLicenseDTO2);
    }
}
