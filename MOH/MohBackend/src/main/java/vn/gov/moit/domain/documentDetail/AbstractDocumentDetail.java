package vn.gov.moit.domain.documentDetail;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.FetchType;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import vn.gov.moit.domain.Document;

@Setter
@Getter
@MappedSuperclass
public class AbstractDocumentDetail {

    @OneToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {
            "process",
            "editLicenseProcess",
            "retrieveLicenseProcess",
            "license",
            "borderGateLists",
            "customFormalityLists",
            "vehicleLists",
            "documentType",
            "expert",
            "issuedBy",
            "requestEditLicenseUser",
            "approveEditLicenseUser",
            "requestRetrieveLicenseUser",
            "approveRetrieveLicenseUser",
            "status",
            "nswStatus",
            "province",
            "district",
            "ward",
            "productionProvince",
            "productionDistrict",
            "productionWard",
            "stepStatus",
            "userInDocuments",
            "drugPrecursorLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
        },
        allowSetters = true
    )
    protected Document document;
}
