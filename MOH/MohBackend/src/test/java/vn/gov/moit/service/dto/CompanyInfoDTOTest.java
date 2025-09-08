package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class CompanyInfoDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CompanyInfoDTO.class);
        CompanyInfoDTO companyInfoDTO1 = new CompanyInfoDTO();
        companyInfoDTO1.setId(UUID.randomUUID());
        CompanyInfoDTO companyInfoDTO2 = new CompanyInfoDTO();
        assertThat(companyInfoDTO1).isNotEqualTo(companyInfoDTO2);
        companyInfoDTO2.setId(companyInfoDTO1.getId());
        assertThat(companyInfoDTO1).isEqualTo(companyInfoDTO2);
        companyInfoDTO2.setId(UUID.randomUUID());
        assertThat(companyInfoDTO1).isNotEqualTo(companyInfoDTO2);
        companyInfoDTO1.setId(null);
        assertThat(companyInfoDTO1).isNotEqualTo(companyInfoDTO2);
    }
}
