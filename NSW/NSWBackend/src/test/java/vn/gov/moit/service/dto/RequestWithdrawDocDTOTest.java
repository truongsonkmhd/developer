package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class RequestWithdrawDocDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RequestWithdrawDocDTO.class);
        RequestWithdrawDocDTO requestWithdrawDocDTO1 = new RequestWithdrawDocDTO();
        requestWithdrawDocDTO1.setId(UUID.randomUUID());
        RequestWithdrawDocDTO requestWithdrawDocDTO2 = new RequestWithdrawDocDTO();
        assertThat(requestWithdrawDocDTO1).isNotEqualTo(requestWithdrawDocDTO2);
        requestWithdrawDocDTO2.setId(requestWithdrawDocDTO1.getId());
        assertThat(requestWithdrawDocDTO1).isEqualTo(requestWithdrawDocDTO2);
        requestWithdrawDocDTO2.setId(UUID.randomUUID());
        assertThat(requestWithdrawDocDTO1).isNotEqualTo(requestWithdrawDocDTO2);
        requestWithdrawDocDTO1.setId(null);
        assertThat(requestWithdrawDocDTO1).isNotEqualTo(requestWithdrawDocDTO2);
    }
}
