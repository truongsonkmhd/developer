package vn.gov.moit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.gov.moit.domain.DistrictTestSamples.*;
import static vn.gov.moit.domain.DocumentAttachmentTestSamples.*;
import static vn.gov.moit.domain.DocumentBorderGateTestSamples.*;
import static vn.gov.moit.domain.DocumentCustomFormalityTestSamples.*;
import static vn.gov.moit.domain.DocumentDrugPrecursorTestSamples.*;
import static vn.gov.moit.domain.DocumentHistoryTestSamples.*;
import static vn.gov.moit.domain.DocumentTestSamples.*;
import static vn.gov.moit.domain.DocumentTypeTestSamples.*;
import static vn.gov.moit.domain.DocumentVehicleTestSamples.*;
import static vn.gov.moit.domain.LicenseTestSamples.*;
import static vn.gov.moit.domain.NswStatusTestSamples.*;
import static vn.gov.moit.domain.ProcessDocTestSamples.*;
import static vn.gov.moit.domain.ProvinceTestSamples.*;
import static vn.gov.moit.domain.RequestEditDocTestSamples.*;
import static vn.gov.moit.domain.RequestWithdrawDocTestSamples.*;
import static vn.gov.moit.domain.StatusTestSamples.*;
import static vn.gov.moit.domain.StepStatusTestSamples.*;
import static vn.gov.moit.domain.UserInDocumentTestSamples.*;
import static vn.gov.moit.domain.UserTestSamples.*;
import static vn.gov.moit.domain.WardTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import vn.gov.moit.web.rest.TestUtil;

class DocumentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Document.class);
        Document document1 = getDocumentSample1();
        Document document2 = new Document();
        assertThat(document1).isNotEqualTo(document2);

        document2.setId(document1.getId());
        assertThat(document1).isEqualTo(document2);

        document2 = getDocumentSample2();
        assertThat(document1).isNotEqualTo(document2);
    }

    @Test
    void processTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        ProcessDoc processDocBack = getProcessDocRandomSampleGenerator();

        document.setProcess(processDocBack);
        assertThat(document.getProcess()).isEqualTo(processDocBack);

        document.process(null);
        assertThat(document.getProcess()).isNull();
    }

    @Test
    void editLicenseProcessTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        ProcessDoc processDocBack = getProcessDocRandomSampleGenerator();

        document.setEditLicenseProcess(processDocBack);
        assertThat(document.getEditLicenseProcess()).isEqualTo(processDocBack);

        document.editLicenseProcess(null);
        assertThat(document.getEditLicenseProcess()).isNull();
    }

    @Test
    void retrieveLicenseProcessTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        ProcessDoc processDocBack = getProcessDocRandomSampleGenerator();

        document.setRetrieveLicenseProcess(processDocBack);
        assertThat(document.getRetrieveLicenseProcess()).isEqualTo(processDocBack);

        document.retrieveLicenseProcess(null);
        assertThat(document.getRetrieveLicenseProcess()).isNull();
    }

    @Test
    void licenseTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        License licenseBack = getLicenseRandomSampleGenerator();

        document.setLicense(licenseBack);
        assertThat(document.getLicense()).isEqualTo(licenseBack);

        document.license(null);
        assertThat(document.getLicense()).isNull();
    }

    @Test
    void borderGateListTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        DocumentBorderGate documentBorderGateBack = getDocumentBorderGateRandomSampleGenerator();

        document.addBorderGateList(documentBorderGateBack);
        assertThat(document.getBorderGateLists()).containsOnly(documentBorderGateBack);
        assertThat(documentBorderGateBack.getDocument()).isEqualTo(document);

        document.removeBorderGateList(documentBorderGateBack);
        assertThat(document.getBorderGateLists()).doesNotContain(documentBorderGateBack);
        assertThat(documentBorderGateBack.getDocument()).isNull();

        document.borderGateLists(new HashSet<>(Set.of(documentBorderGateBack)));
        assertThat(document.getBorderGateLists()).containsOnly(documentBorderGateBack);
        assertThat(documentBorderGateBack.getDocument()).isEqualTo(document);

        document.setBorderGateLists(new HashSet<>());
        assertThat(document.getBorderGateLists()).doesNotContain(documentBorderGateBack);
        assertThat(documentBorderGateBack.getDocument()).isNull();
    }

    @Test
    void customFormalityListTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        DocumentCustomFormality documentCustomFormalityBack = getDocumentCustomFormalityRandomSampleGenerator();

        document.addCustomFormalityList(documentCustomFormalityBack);
        assertThat(document.getCustomFormalityLists()).containsOnly(documentCustomFormalityBack);
        assertThat(documentCustomFormalityBack.getDocument()).isEqualTo(document);

        document.removeCustomFormalityList(documentCustomFormalityBack);
        assertThat(document.getCustomFormalityLists()).doesNotContain(documentCustomFormalityBack);
        assertThat(documentCustomFormalityBack.getDocument()).isNull();

        document.customFormalityLists(new HashSet<>(Set.of(documentCustomFormalityBack)));
        assertThat(document.getCustomFormalityLists()).containsOnly(documentCustomFormalityBack);
        assertThat(documentCustomFormalityBack.getDocument()).isEqualTo(document);

        document.setCustomFormalityLists(new HashSet<>());
        assertThat(document.getCustomFormalityLists()).doesNotContain(documentCustomFormalityBack);
        assertThat(documentCustomFormalityBack.getDocument()).isNull();
    }

    @Test
    void vehicleListTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        DocumentVehicle documentVehicleBack = getDocumentVehicleRandomSampleGenerator();

        document.addVehicleList(documentVehicleBack);
        assertThat(document.getVehicleLists()).containsOnly(documentVehicleBack);
        assertThat(documentVehicleBack.getDocument()).isEqualTo(document);

        document.removeVehicleList(documentVehicleBack);
        assertThat(document.getVehicleLists()).doesNotContain(documentVehicleBack);
        assertThat(documentVehicleBack.getDocument()).isNull();

        document.vehicleLists(new HashSet<>(Set.of(documentVehicleBack)));
        assertThat(document.getVehicleLists()).containsOnly(documentVehicleBack);
        assertThat(documentVehicleBack.getDocument()).isEqualTo(document);

        document.setVehicleLists(new HashSet<>());
        assertThat(document.getVehicleLists()).doesNotContain(documentVehicleBack);
        assertThat(documentVehicleBack.getDocument()).isNull();
    }

    @Test
    void documentTypeTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        DocumentType documentTypeBack = getDocumentTypeRandomSampleGenerator();

        document.setDocumentType(documentTypeBack);
        assertThat(document.getDocumentType()).isEqualTo(documentTypeBack);

        document.documentType(null);
        assertThat(document.getDocumentType()).isNull();
    }

    @Test
    void expertTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        document.setExpert(userBack);
        assertThat(document.getExpert()).isEqualTo(userBack);

        document.expert(null);
        assertThat(document.getExpert()).isNull();
    }

    @Test
    void issuedByTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        document.setIssuedBy(userBack);
        assertThat(document.getIssuedBy()).isEqualTo(userBack);

        document.issuedBy(null);
        assertThat(document.getIssuedBy()).isNull();
    }

    @Test
    void requestEditLicenseUserTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        document.setRequestEditLicenseUser(userBack);
        assertThat(document.getRequestEditLicenseUser()).isEqualTo(userBack);

        document.requestEditLicenseUser(null);
        assertThat(document.getRequestEditLicenseUser()).isNull();
    }

    @Test
    void approveEditLicenseUserTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        document.setApproveEditLicenseUser(userBack);
        assertThat(document.getApproveEditLicenseUser()).isEqualTo(userBack);

        document.approveEditLicenseUser(null);
        assertThat(document.getApproveEditLicenseUser()).isNull();
    }

    @Test
    void requestRetrieveLicenseUserTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        document.setRequestRetrieveLicenseUser(userBack);
        assertThat(document.getRequestRetrieveLicenseUser()).isEqualTo(userBack);

        document.requestRetrieveLicenseUser(null);
        assertThat(document.getRequestRetrieveLicenseUser()).isNull();
    }

    @Test
    void approveRetrieveLicenseUserTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        User userBack = getUserRandomSampleGenerator();

        document.setApproveRetrieveLicenseUser(userBack);
        assertThat(document.getApproveRetrieveLicenseUser()).isEqualTo(userBack);

        document.approveRetrieveLicenseUser(null);
        assertThat(document.getApproveRetrieveLicenseUser()).isNull();
    }

    @Test
    void statusTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        Status statusBack = getStatusRandomSampleGenerator();

        document.setStatus(statusBack);
        assertThat(document.getStatus()).isEqualTo(statusBack);

        document.status(null);
        assertThat(document.getStatus()).isNull();
    }

    @Test
    void nswStatusTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        NswStatus nswStatusBack = getNswStatusRandomSampleGenerator();

        document.setNswStatus(nswStatusBack);
        assertThat(document.getNswStatus()).isEqualTo(nswStatusBack);

        document.nswStatus(null);
        assertThat(document.getNswStatus()).isNull();
    }

    @Test
    void provinceTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        Province provinceBack = getProvinceRandomSampleGenerator();

        document.setProvince(provinceBack);
        assertThat(document.getProvince()).isEqualTo(provinceBack);

        document.province(null);
        assertThat(document.getProvince()).isNull();
    }

    @Test
    void districtTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        District districtBack = getDistrictRandomSampleGenerator();

        document.setDistrict(districtBack);
        assertThat(document.getDistrict()).isEqualTo(districtBack);

        document.district(null);
        assertThat(document.getDistrict()).isNull();
    }

    @Test
    void wardTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        Ward wardBack = getWardRandomSampleGenerator();

        document.setWard(wardBack);
        assertThat(document.getWard()).isEqualTo(wardBack);

        document.ward(null);
        assertThat(document.getWard()).isNull();
    }

    @Test
    void productionProvinceTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        Province provinceBack = getProvinceRandomSampleGenerator();

        document.setProductionProvince(provinceBack);
        assertThat(document.getProductionProvince()).isEqualTo(provinceBack);

        document.productionProvince(null);
        assertThat(document.getProductionProvince()).isNull();
    }

    @Test
    void productionDistrictTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        District districtBack = getDistrictRandomSampleGenerator();

        document.setProductionDistrict(districtBack);
        assertThat(document.getProductionDistrict()).isEqualTo(districtBack);

        document.productionDistrict(null);
        assertThat(document.getProductionDistrict()).isNull();
    }

    @Test
    void productionWardTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        Ward wardBack = getWardRandomSampleGenerator();

        document.setProductionWard(wardBack);
        assertThat(document.getProductionWard()).isEqualTo(wardBack);

        document.productionWard(null);
        assertThat(document.getProductionWard()).isNull();
    }

    @Test
    void stepStatusTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        StepStatus stepStatusBack = getStepStatusRandomSampleGenerator();

        document.setStepStatus(stepStatusBack);
        assertThat(document.getStepStatus()).isEqualTo(stepStatusBack);

        document.stepStatus(null);
        assertThat(document.getStepStatus()).isNull();
    }

    @Test
    void userInDocumentsTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        UserInDocument userInDocumentBack = getUserInDocumentRandomSampleGenerator();

        document.addUserInDocuments(userInDocumentBack);
        assertThat(document.getUserInDocuments()).containsOnly(userInDocumentBack);
        assertThat(userInDocumentBack.getDocument()).isEqualTo(document);

        document.removeUserInDocuments(userInDocumentBack);
        assertThat(document.getUserInDocuments()).doesNotContain(userInDocumentBack);
        assertThat(userInDocumentBack.getDocument()).isNull();

        document.userInDocuments(new HashSet<>(Set.of(userInDocumentBack)));
        assertThat(document.getUserInDocuments()).containsOnly(userInDocumentBack);
        assertThat(userInDocumentBack.getDocument()).isEqualTo(document);

        document.setUserInDocuments(new HashSet<>());
        assertThat(document.getUserInDocuments()).doesNotContain(userInDocumentBack);
        assertThat(userInDocumentBack.getDocument()).isNull();
    }

    @Test
    void drugPrecursorListTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        DocumentDrugPrecursor documentDrugPrecursorBack = getDocumentDrugPrecursorRandomSampleGenerator();

        document.addDrugPrecursorList(documentDrugPrecursorBack);
        assertThat(document.getDrugPrecursorLists()).containsOnly(documentDrugPrecursorBack);
        assertThat(documentDrugPrecursorBack.getDocument()).isEqualTo(document);

        document.removeDrugPrecursorList(documentDrugPrecursorBack);
        assertThat(document.getDrugPrecursorLists()).doesNotContain(documentDrugPrecursorBack);
        assertThat(documentDrugPrecursorBack.getDocument()).isNull();

        document.drugPrecursorLists(new HashSet<>(Set.of(documentDrugPrecursorBack)));
        assertThat(document.getDrugPrecursorLists()).containsOnly(documentDrugPrecursorBack);
        assertThat(documentDrugPrecursorBack.getDocument()).isEqualTo(document);

        document.setDrugPrecursorLists(new HashSet<>());
        assertThat(document.getDrugPrecursorLists()).doesNotContain(documentDrugPrecursorBack);
        assertThat(documentDrugPrecursorBack.getDocument()).isNull();
    }

    @Test
    void docAttachmentListTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        DocumentAttachment documentAttachmentBack = getDocumentAttachmentRandomSampleGenerator();

        document.addDocAttachmentList(documentAttachmentBack);
        assertThat(document.getDocAttachmentLists()).containsOnly(documentAttachmentBack);
        assertThat(documentAttachmentBack.getDocument()).isEqualTo(document);

        document.removeDocAttachmentList(documentAttachmentBack);
        assertThat(document.getDocAttachmentLists()).doesNotContain(documentAttachmentBack);
        assertThat(documentAttachmentBack.getDocument()).isNull();

        document.docAttachmentLists(new HashSet<>(Set.of(documentAttachmentBack)));
        assertThat(document.getDocAttachmentLists()).containsOnly(documentAttachmentBack);
        assertThat(documentAttachmentBack.getDocument()).isEqualTo(document);

        document.setDocAttachmentLists(new HashSet<>());
        assertThat(document.getDocAttachmentLists()).doesNotContain(documentAttachmentBack);
        assertThat(documentAttachmentBack.getDocument()).isNull();
    }

    @Test
    void historiesTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        DocumentHistory documentHistoryBack = getDocumentHistoryRandomSampleGenerator();

        document.addHistories(documentHistoryBack);
        assertThat(document.getHistories()).containsOnly(documentHistoryBack);
        assertThat(documentHistoryBack.getDocument()).isEqualTo(document);

        document.removeHistories(documentHistoryBack);
        assertThat(document.getHistories()).doesNotContain(documentHistoryBack);
        assertThat(documentHistoryBack.getDocument()).isNull();

        document.histories(new HashSet<>(Set.of(documentHistoryBack)));
        assertThat(document.getHistories()).containsOnly(documentHistoryBack);
        assertThat(documentHistoryBack.getDocument()).isEqualTo(document);

        document.setHistories(new HashSet<>());
        assertThat(document.getHistories()).doesNotContain(documentHistoryBack);
        assertThat(documentHistoryBack.getDocument()).isNull();
    }

    @Test
    void requestEditDocsTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        RequestEditDoc requestEditDocBack = getRequestEditDocRandomSampleGenerator();

        document.addRequestEditDocs(requestEditDocBack);
        assertThat(document.getRequestEditDocs()).containsOnly(requestEditDocBack);
        assertThat(requestEditDocBack.getDocument()).isEqualTo(document);

        document.removeRequestEditDocs(requestEditDocBack);
        assertThat(document.getRequestEditDocs()).doesNotContain(requestEditDocBack);
        assertThat(requestEditDocBack.getDocument()).isNull();

        document.requestEditDocs(new HashSet<>(Set.of(requestEditDocBack)));
        assertThat(document.getRequestEditDocs()).containsOnly(requestEditDocBack);
        assertThat(requestEditDocBack.getDocument()).isEqualTo(document);

        document.setRequestEditDocs(new HashSet<>());
        assertThat(document.getRequestEditDocs()).doesNotContain(requestEditDocBack);
        assertThat(requestEditDocBack.getDocument()).isNull();
    }

    @Test
    void requestWithdrawDocsTest() throws Exception {
        Document document = getDocumentRandomSampleGenerator();
        RequestWithdrawDoc requestWithdrawDocBack = getRequestWithdrawDocRandomSampleGenerator();

        document.addRequestWithdrawDocs(requestWithdrawDocBack);
        assertThat(document.getRequestWithdrawDocs()).containsOnly(requestWithdrawDocBack);
        assertThat(requestWithdrawDocBack.getDocument()).isEqualTo(document);

        document.removeRequestWithdrawDocs(requestWithdrawDocBack);
        assertThat(document.getRequestWithdrawDocs()).doesNotContain(requestWithdrawDocBack);
        assertThat(requestWithdrawDocBack.getDocument()).isNull();

        document.requestWithdrawDocs(new HashSet<>(Set.of(requestWithdrawDocBack)));
        assertThat(document.getRequestWithdrawDocs()).containsOnly(requestWithdrawDocBack);
        assertThat(requestWithdrawDocBack.getDocument()).isEqualTo(document);

        document.setRequestWithdrawDocs(new HashSet<>());
        assertThat(document.getRequestWithdrawDocs()).doesNotContain(requestWithdrawDocBack);
        assertThat(requestWithdrawDocBack.getDocument()).isNull();
    }
}
