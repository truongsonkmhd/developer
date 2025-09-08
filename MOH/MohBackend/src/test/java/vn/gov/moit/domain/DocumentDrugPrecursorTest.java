package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentDrugPrecursorTestSamples.*;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.OriginCountryTestSamples.*;
import static vn.gov.moit.domain.QuantityUnitTestSamples.*;

import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentDrugPrecursorTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DocumentDrugPrecursor.class);
        DocumentDrugPrecursor documentDrugPrecursor1 = getDocumentDrugPrecursorSample1();
        DocumentDrugPrecursor documentDrugPrecursor2 = new DocumentDrugPrecursor();
        assertThat(documentDrugPrecursor1).isNotEqualTo(documentDrugPrecursor2);

        documentDrugPrecursor2.setId(documentDrugPrecursor1.getId());
        assertThat(documentDrugPrecursor1).isEqualTo(documentDrugPrecursor2);

        documentDrugPrecursor2 = getDocumentDrugPrecursorSample2();
        assertThat(documentDrugPrecursor1).isNotEqualTo(documentDrugPrecursor2);
    }

    @Test
    void documentTest() throws Exception {
        DocumentDrugPrecursor documentDrugPrecursor = getDocumentDrugPrecursorRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        documentDrugPrecursor.setDocument(documentBack);
        assertThat(documentDrugPrecursor.getDocument()).isEqualTo(documentBack);

        documentDrugPrecursor.document(null);
        assertThat(documentDrugPrecursor.getDocument()).isNull();
    }

    @Test
    void originCountryTest() throws Exception {
        DocumentDrugPrecursor documentDrugPrecursor = getDocumentDrugPrecursorRandomSampleGenerator();
        OriginCountry originCountryBack = getOriginCountryRandomSampleGenerator();

        documentDrugPrecursor.setOriginCountry(originCountryBack);
        assertThat(documentDrugPrecursor.getOriginCountry()).isEqualTo(originCountryBack);

        documentDrugPrecursor.originCountry(null);
        assertThat(documentDrugPrecursor.getOriginCountry()).isNull();
    }

    @Test
    void quantityUnitTest() throws Exception {
        DocumentDrugPrecursor documentDrugPrecursor = getDocumentDrugPrecursorRandomSampleGenerator();
        QuantityUnit quantityUnitBack = getQuantityUnitRandomSampleGenerator();

        documentDrugPrecursor.setQuantityUnit(quantityUnitBack);
        assertThat(documentDrugPrecursor.getQuantityUnit()).isEqualTo(quantityUnitBack);

        documentDrugPrecursor.quantityUnit(null);
        assertThat(documentDrugPrecursor.getQuantityUnit()).isNull();
    }
}
