package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class OriginCountryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(OriginCountryDTO.class);
        OriginCountryDTO originCountryDTO1 = new OriginCountryDTO();
        originCountryDTO1.setId(UUID.randomUUID());
        OriginCountryDTO originCountryDTO2 = new OriginCountryDTO();
        assertThat(originCountryDTO1).isNotEqualTo(originCountryDTO2);
        originCountryDTO2.setId(originCountryDTO1.getId());
        assertThat(originCountryDTO1).isEqualTo(originCountryDTO2);
        originCountryDTO2.setId(UUID.randomUUID());
        assertThat(originCountryDTO1).isNotEqualTo(originCountryDTO2);
        originCountryDTO1.setId(null);
        assertThat(originCountryDTO1).isNotEqualTo(originCountryDTO2);
    }
}
