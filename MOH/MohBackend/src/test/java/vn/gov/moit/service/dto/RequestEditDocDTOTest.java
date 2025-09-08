package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class RequestEditDocDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RequestEditDocDTO.class);
        RequestEditDocDTO requestEditDocDTO1 = new RequestEditDocDTO();
        requestEditDocDTO1.setId(UUID.randomUUID());
        RequestEditDocDTO requestEditDocDTO2 = new RequestEditDocDTO();
        assertThat(requestEditDocDTO1).isNotEqualTo(requestEditDocDTO2);
        requestEditDocDTO2.setId(requestEditDocDTO1.getId());
        assertThat(requestEditDocDTO1).isEqualTo(requestEditDocDTO2);
        requestEditDocDTO2.setId(UUID.randomUUID());
        assertThat(requestEditDocDTO1).isNotEqualTo(requestEditDocDTO2);
        requestEditDocDTO1.setId(null);
        assertThat(requestEditDocDTO1).isNotEqualTo(requestEditDocDTO2);
    }
}
