package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class UserInDocumentDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserInDocumentDTO.class);
        UserInDocumentDTO userInDocumentDTO1 = new UserInDocumentDTO();
        userInDocumentDTO1.setId(UUID.randomUUID());
        UserInDocumentDTO userInDocumentDTO2 = new UserInDocumentDTO();
        assertThat(userInDocumentDTO1).isNotEqualTo(userInDocumentDTO2);
        userInDocumentDTO2.setId(userInDocumentDTO1.getId());
        assertThat(userInDocumentDTO1).isEqualTo(userInDocumentDTO2);
        userInDocumentDTO2.setId(UUID.randomUUID());
        assertThat(userInDocumentDTO1).isNotEqualTo(userInDocumentDTO2);
        userInDocumentDTO1.setId(null);
        assertThat(userInDocumentDTO1).isNotEqualTo(userInDocumentDTO2);
    }
}
