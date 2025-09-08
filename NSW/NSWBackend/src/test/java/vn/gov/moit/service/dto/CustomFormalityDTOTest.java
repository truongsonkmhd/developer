package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class CustomFormalityDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CustomFormalityDTO.class);
        CustomFormalityDTO customFormalityDTO1 = new CustomFormalityDTO();
        customFormalityDTO1.setId(UUID.randomUUID());
        CustomFormalityDTO customFormalityDTO2 = new CustomFormalityDTO();
        assertThat(customFormalityDTO1).isNotEqualTo(customFormalityDTO2);
        customFormalityDTO2.setId(customFormalityDTO1.getId());
        assertThat(customFormalityDTO1).isEqualTo(customFormalityDTO2);
        customFormalityDTO2.setId(UUID.randomUUID());
        assertThat(customFormalityDTO1).isNotEqualTo(customFormalityDTO2);
        customFormalityDTO1.setId(null);
        assertThat(customFormalityDTO1).isNotEqualTo(customFormalityDTO2);
    }
}
