package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseHistoryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LicenseHistoryDTO.class);
        LicenseHistoryDTO licenseHistoryDTO1 = new LicenseHistoryDTO();
        licenseHistoryDTO1.setId(UUID.randomUUID());
        LicenseHistoryDTO licenseHistoryDTO2 = new LicenseHistoryDTO();
        assertThat(licenseHistoryDTO1).isNotEqualTo(licenseHistoryDTO2);
        licenseHistoryDTO2.setId(licenseHistoryDTO1.getId());
        assertThat(licenseHistoryDTO1).isEqualTo(licenseHistoryDTO2);
        licenseHistoryDTO2.setId(UUID.randomUUID());
        assertThat(licenseHistoryDTO1).isNotEqualTo(licenseHistoryDTO2);
        licenseHistoryDTO1.setId(null);
        assertThat(licenseHistoryDTO1).isNotEqualTo(licenseHistoryDTO2);
    }
}
