package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class SignatureInformationDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SignatureInformationDTO.class);
        SignatureInformationDTO signatureInformationDTO1 = new SignatureInformationDTO();
        signatureInformationDTO1.setId(UUID.randomUUID());
        SignatureInformationDTO signatureInformationDTO2 = new SignatureInformationDTO();
        assertThat(signatureInformationDTO1).isNotEqualTo(signatureInformationDTO2);
        signatureInformationDTO2.setId(signatureInformationDTO1.getId());
        assertThat(signatureInformationDTO1).isEqualTo(signatureInformationDTO2);
        signatureInformationDTO2.setId(UUID.randomUUID());
        assertThat(signatureInformationDTO1).isNotEqualTo(signatureInformationDTO2);
        signatureInformationDTO1.setId(null);
        assertThat(signatureInformationDTO1).isNotEqualTo(signatureInformationDTO2);
    }
}
