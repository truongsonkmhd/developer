package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.DocumentVehicleTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentVehicleTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentVehicle.class);
        DocumentVehicle documentVehicle1 = getDocumentVehicleSample1();
        DocumentVehicle documentVehicle2 = new DocumentVehicle();
        assertThat(documentVehicle1).isNotEqualTo(documentVehicle2);

        documentVehicle2.setId(documentVehicle1.getId());
        assertThat(documentVehicle1).isEqualTo(documentVehicle2);

        documentVehicle2 = getDocumentVehicleSample2();
        assertThat(documentVehicle1).isNotEqualTo(documentVehicle2);
    }

    @Test
    void documentTest() throws Exception {
        DocumentVehicle documentVehicle = getDocumentVehicleRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        documentVehicle.setDocument(documentBack);
        assertThat(documentVehicle.getDocument()).isEqualTo(documentBack);

        documentVehicle.document(null);
        assertThat(documentVehicle.getDocument()).isNull();
    }
}
