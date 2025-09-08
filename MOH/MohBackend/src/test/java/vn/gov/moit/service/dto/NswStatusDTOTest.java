package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class NswStatusDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(NswStatusDTO.class);
        NswStatusDTO nswStatusDTO1 = new NswStatusDTO();
        nswStatusDTO1.setId(UUID.randomUUID());
        NswStatusDTO nswStatusDTO2 = new NswStatusDTO();
        assertThat(nswStatusDTO1).isNotEqualTo(nswStatusDTO2);
        nswStatusDTO2.setId(nswStatusDTO1.getId());
        assertThat(nswStatusDTO1).isEqualTo(nswStatusDTO2);
        nswStatusDTO2.setId(UUID.randomUUID());
        assertThat(nswStatusDTO1).isNotEqualTo(nswStatusDTO2);
        nswStatusDTO1.setId(null);
        assertThat(nswStatusDTO1).isNotEqualTo(nswStatusDTO2);
    }
}
