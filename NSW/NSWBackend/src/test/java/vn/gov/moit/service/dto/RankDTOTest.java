package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class RankDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RankDTO.class);
        RankDTO rankDTO1 = new RankDTO();
        rankDTO1.setId(UUID.randomUUID());
        RankDTO rankDTO2 = new RankDTO();
        assertThat(rankDTO1).isNotEqualTo(rankDTO2);
        rankDTO2.setId(rankDTO1.getId());
        assertThat(rankDTO1).isEqualTo(rankDTO2);
        rankDTO2.setId(UUID.randomUUID());
        assertThat(rankDTO1).isNotEqualTo(rankDTO2);
        rankDTO1.setId(null);
        assertThat(rankDTO1).isNotEqualTo(rankDTO2);
    }
}
