package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.LicenseBorderGateTestSamples.*;
import static vn.gov.moit.domain.LicenseDrugPrecursorTestSamples.*;
import static vn.gov.moit.domain.LicenseTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class LicenseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(License.class);
        License license1 = getLicenseSample1();
        License license2 = new License();
        assertThat(license1).isNotEqualTo(license2);

        license2.setId(license1.getId());
        assertThat(license1).isEqualTo(license2);

        license2 = getLicenseSample2();
        assertThat(license1).isNotEqualTo(license2);
    }

    @Test
    void borderGateListTest() throws Exception {
        License license = getLicenseRandomSampleGenerator();
        LicenseBorderGate licenseBorderGateBack = getLicenseBorderGateRandomSampleGenerator();

        license.addBorderGateList(licenseBorderGateBack);
        assertThat(license.getBorderGateLists()).containsOnly(licenseBorderGateBack);
        assertThat(licenseBorderGateBack.getLicenses()).isEqualTo(license);

        license.removeBorderGateList(licenseBorderGateBack);
        assertThat(license.getBorderGateLists()).doesNotContain(licenseBorderGateBack);
        assertThat(licenseBorderGateBack.getLicenses()).isNull();

        license.borderGateLists(new HashSet<>(Set.of(licenseBorderGateBack)));
        assertThat(license.getBorderGateLists()).containsOnly(licenseBorderGateBack);
        assertThat(licenseBorderGateBack.getLicenses()).isEqualTo(license);

        license.setBorderGateLists(new HashSet<>());
        assertThat(license.getBorderGateLists()).doesNotContain(licenseBorderGateBack);
        assertThat(licenseBorderGateBack.getLicenses()).isNull();
    }

    @Test
    void issuedByTest() throws Exception {
        License license = getLicenseRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        license.setIssuedBy(userBack);
        assertThat(license.getIssuedBy()).isEqualTo(userBack);

        license.issuedBy(null);
        assertThat(license.getIssuedBy()).isNull();
    }

    @Test
    void createdTest() throws Exception {
        License license = getLicenseRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        license.setCreated(userBack);
        assertThat(license.getCreated()).isEqualTo(userBack);

        license.created(null);
        assertThat(license.getCreated()).isNull();
    }

    @Test
    void modifiedTest() throws Exception {
        License license = getLicenseRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        license.setModified(userBack);
        assertThat(license.getModified()).isEqualTo(userBack);

        license.modified(null);
        assertThat(license.getModified()).isNull();
    }

    @Test
    void drugPrecursorListTest() throws Exception {
        License license = getLicenseRandomSampleGenerator();
        LicenseDrugPrecursor licenseDrugPrecursorBack = getLicenseDrugPrecursorRandomSampleGenerator();

        license.addDrugPrecursorList(licenseDrugPrecursorBack);
        assertThat(license.getDrugPrecursorLists()).containsOnly(licenseDrugPrecursorBack);
        assertThat(licenseDrugPrecursorBack.getLicense()).isEqualTo(license);

        license.removeDrugPrecursorList(licenseDrugPrecursorBack);
        assertThat(license.getDrugPrecursorLists()).doesNotContain(licenseDrugPrecursorBack);
        assertThat(licenseDrugPrecursorBack.getLicense()).isNull();

        license.drugPrecursorLists(new HashSet<>(Set.of(licenseDrugPrecursorBack)));
        assertThat(license.getDrugPrecursorLists()).containsOnly(licenseDrugPrecursorBack);
        assertThat(licenseDrugPrecursorBack.getLicense()).isEqualTo(license);

        license.setDrugPrecursorLists(new HashSet<>());
        assertThat(license.getDrugPrecursorLists()).doesNotContain(licenseDrugPrecursorBack);
        assertThat(licenseDrugPrecursorBack.getLicense()).isNull();
    }

    @Test
    void documentTest() throws Exception {
        License license = getLicenseRandomSampleGenerator();
        Document documentBack = getDocumentRandomSampleGenerator();

        license.setDocument(documentBack);
        assertThat(license.getDocument()).isEqualTo(documentBack);
        assertThat(documentBack.getLicense()).isEqualTo(license);

        license.document(null);
        assertThat(license.getDocument()).isNull();
        assertThat(documentBack.getLicense()).isNull();
    }
}
