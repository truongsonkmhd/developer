package vn.gov.moit.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentVehicleDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentVehicleDTO.class);
        DocumentVehicleDTO documentVehicleDTO1 = new DocumentVehicleDTO();
        documentVehicleDTO1.setId(UUID.randomUUID());
        DocumentVehicleDTO documentVehicleDTO2 = new DocumentVehicleDTO();
        assertThat(documentVehicleDTO1).isNotEqualTo(documentVehicleDTO2);
        documentVehicleDTO2.setId(documentVehicleDTO1.getId());
        assertThat(documentVehicleDTO1).isEqualTo(documentVehicleDTO2);
        documentVehicleDTO2.setId(UUID.randomUUID());
        assertThat(documentVehicleDTO1).isNotEqualTo(documentVehicleDTO2);
        documentVehicleDTO1.setId(null);
        assertThat(documentVehicleDTO1).isNotEqualTo(documentVehicleDTO2);
    }
}
