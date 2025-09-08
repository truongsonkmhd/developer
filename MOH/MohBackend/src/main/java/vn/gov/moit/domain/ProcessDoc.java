package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

/**
 * quy trình của Hồ Sơ (clone lại Process)
 */
@Entity
@Table(name = "process_doc")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProcessDoc implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * tên quy trình
     */
    @Column(name = "code")
    private String code;

    /**
     * mã quy trình
     */
    @Column(name = "name")
    private String name;

    /**
     * loại quy trình
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_quy_trinh")
    private LoaiQuyTrinhEnum loaiQuyTrinh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private StepStatus initStepStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private StepStatus initNSWWithDrawStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private StepStatus approveNSWWithDrawStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private StepStatus initNSWEditStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private StepStatus approveNSWEditStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private StepStatus recievePaidInfoNswStatus;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_process_doc__user_groups",
        joinColumns = @JoinColumn(name = "process_doc_id"),
        inverseJoinColumns = @JoinColumn(name = "user_groups_id")
    )
    @JsonIgnoreProperties(value = { "created", "modified", "deleted", "users", "processes", "processDocs" }, allowSetters = true)
    private Set<UserGroup> userGroups = new HashSet<>();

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
            "docAttachmentLists",
            "docSupportLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "process")
    private Document document;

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
            "docAttachmentLists",
            "docSupportLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "editLicenseProcess")
    private Document documentEditLicense;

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
            "docAttachmentLists",
            "docSupportLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "retrieveLicenseProcess")
    private Document documentRetrieveLicense;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "processDoc")
    @JsonIgnoreProperties(value = { "defaultUser", "userGroup", "processDoc", "userInStepDocs" }, allowSetters = true)
    private Set<StepDoc> stepDocs = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public ProcessDoc id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public ProcessDoc code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return this.name;
    }

    public ProcessDoc name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LoaiQuyTrinhEnum getLoaiQuyTrinh() {
        return this.loaiQuyTrinh;
    }

    public ProcessDoc loaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.setLoaiQuyTrinh(loaiQuyTrinh);
        return this;
    }

    public void setLoaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.loaiQuyTrinh = loaiQuyTrinh;
    }

    public StepStatus getInitStepStatus() {
        return this.initStepStatus;
    }

    public void setInitStepStatus(StepStatus stepStatus) {
        this.initStepStatus = stepStatus;
    }

    public ProcessDoc initStepStatus(StepStatus stepStatus) {
        this.setInitStepStatus(stepStatus);
        return this;
    }

    public StepStatus getInitNSWWithDrawStatus() {
        return this.initNSWWithDrawStatus;
    }

    public void setInitNSWWithDrawStatus(StepStatus stepStatus) {
        this.initNSWWithDrawStatus = stepStatus;
    }

    public ProcessDoc initNSWWithDrawStatus(StepStatus stepStatus) {
        this.setInitNSWWithDrawStatus(stepStatus);
        return this;
    }

    public StepStatus getApproveNSWWithDrawStatus() {
        return this.approveNSWWithDrawStatus;
    }

    public void setApproveNSWWithDrawStatus(StepStatus stepStatus) {
        this.approveNSWWithDrawStatus = stepStatus;
    }

    public ProcessDoc approveNSWWithDrawStatus(StepStatus stepStatus) {
        this.setApproveNSWWithDrawStatus(stepStatus);
        return this;
    }

    public StepStatus getInitNSWEditStatus() {
        return this.initNSWEditStatus;
    }

    public void setInitNSWEditStatus(StepStatus stepStatus) {
        this.initNSWEditStatus = stepStatus;
    }

    public ProcessDoc initNSWEditStatus(StepStatus stepStatus) {
        this.setInitNSWEditStatus(stepStatus);
        return this;
    }

    public StepStatus getApproveNSWEditStatus() {
        return this.approveNSWEditStatus;
    }

    public void setApproveNSWEditStatus(StepStatus stepStatus) {
        this.approveNSWEditStatus = stepStatus;
    }

    public ProcessDoc approveNSWEditStatus(StepStatus stepStatus) {
        this.setApproveNSWEditStatus(stepStatus);
        return this;
    }

    public StepStatus getRecievePaidInfoNswStatus() {
        return this.recievePaidInfoNswStatus;
    }

    public void setRecievePaidInfoNswStatus(StepStatus stepStatus) {
        this.recievePaidInfoNswStatus = stepStatus;
    }

    public ProcessDoc recievePaidInfoNswStatus(StepStatus stepStatus) {
        this.setRecievePaidInfoNswStatus(stepStatus);
        return this;
    }

    public Set<UserGroup> getUserGroups() {
        return this.userGroups;
    }

    public void setUserGroups(Set<UserGroup> userGroups) {
        this.userGroups = userGroups;
    }

    public ProcessDoc userGroups(Set<UserGroup> userGroups) {
        this.setUserGroups(userGroups);
        return this;
    }

    public ProcessDoc addUserGroups(UserGroup userGroup) {
        this.userGroups.add(userGroup);
        return this;
    }

    public ProcessDoc removeUserGroups(UserGroup userGroup) {
        this.userGroups.remove(userGroup);
        return this;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        if (this.document != null) {
            this.document.setProcess(null);
        }
        if (document != null) {
            document.setProcess(this);
        }
        this.document = document;
    }

    public ProcessDoc document(Document document) {
        this.setDocument(document);
        return this;
    }

    public Document getDocumentEditLicense() {
        return this.documentEditLicense;
    }

    public void setDocumentEditLicense(Document document) {
        if (this.documentEditLicense != null) {
            this.documentEditLicense.setEditLicenseProcess(null);
        }
        if (document != null) {
            document.setEditLicenseProcess(this);
        }
        this.documentEditLicense = document;
    }

    public ProcessDoc documentEditLicense(Document document) {
        this.setDocumentEditLicense(document);
        return this;
    }

    public Document getDocumentRetrieveLicense() {
        return this.documentRetrieveLicense;
    }

    public void setDocumentRetrieveLicense(Document document) {
        if (this.documentRetrieveLicense != null) {
            this.documentRetrieveLicense.setRetrieveLicenseProcess(null);
        }
        if (document != null) {
            document.setRetrieveLicenseProcess(this);
        }
        this.documentRetrieveLicense = document;
    }

    public ProcessDoc documentRetrieveLicense(Document document) {
        this.setDocumentRetrieveLicense(document);
        return this;
    }

    public Set<StepDoc> getStepDocs() {
        return this.stepDocs;
    }

    public void setStepDocs(Set<StepDoc> stepDocs) {
        if (this.stepDocs != null) {
            this.stepDocs.forEach(i -> i.setProcessDoc(null));
        }
        if (stepDocs != null) {
            stepDocs.forEach(i -> i.setProcessDoc(this));
        }
        this.stepDocs = stepDocs;
    }

    public ProcessDoc stepDocs(Set<StepDoc> stepDocs) {
        this.setStepDocs(stepDocs);
        return this;
    }

    public ProcessDoc addStepDocs(StepDoc stepDoc) {
        this.stepDocs.add(stepDoc);
        stepDoc.setProcessDoc(this);
        return this;
    }

    public ProcessDoc removeStepDocs(StepDoc stepDoc) {
        this.stepDocs.remove(stepDoc);
        stepDoc.setProcessDoc(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProcessDoc)) {
            return false;
        }
        return getId() != null && getId().equals(((ProcessDoc) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProcessDoc{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", loaiQuyTrinh='" + getLoaiQuyTrinh() + "'" +
            "}";
    }
}
