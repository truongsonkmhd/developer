package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class GiveBackRequestDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiveBackRequestDTO.class);
        GiveBackRequestDTO giveBackRequestDTO1 = new GiveBackRequestDTO();
        giveBackRequestDTO1.setId(UUID.randomUUID());
        GiveBackRequestDTO giveBackRequestDTO2 = new GiveBackRequestDTO();
        assertThat(giveBackRequestDTO1).isNotEqualTo(giveBackRequestDTO2);
        giveBackRequestDTO2.setId(giveBackRequestDTO1.getId());
        assertThat(giveBackRequestDTO1).isEqualTo(giveBackRequestDTO2);
        giveBackRequestDTO2.setId(UUID.randomUUID());
        assertThat(giveBackRequestDTO1).isNotEqualTo(giveBackRequestDTO2);
        giveBackRequestDTO1.setId(null);
        assertThat(giveBackRequestDTO1).isNotEqualTo(giveBackRequestDTO2);
    }
}
