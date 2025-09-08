package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * thông tin chia sẻ hồ sơ
 */
@Entity
@Table(name = "user_document_shared")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserDocumentShared implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * nswCode của hồ sơ
     */
    @Column(name = "document_nsw_code")
    private String documentNswCode;

    /**
     * code của hồ sơ
     */
    @Column(name = "document_code")
    private String documentCode;

    /**
     * tên User
     */
    @Column(name = "user_full_name")
    private String userFullName;

    /**
     * mã User
     */
    @Column(name = "user_code")
    private String userCode;

    /**
     * thời gian được chia sẻ
     */
    @Column(name = "share_time")
    private Instant shareTime;

    @ManyToOne(fetch = FetchType.LAZY)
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
            "userShareds",
            "drugPrecursorLists",
            "docAttachmentLists",
            "docSupportLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
            "documentContent",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User user;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public UserDocumentShared id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getDocumentNswCode() {
        return this.documentNswCode;
    }

    public UserDocumentShared documentNswCode(String documentNswCode) {
        this.setDocumentNswCode(documentNswCode);
        return this;
    }

    public void setDocumentNswCode(String documentNswCode) {
        this.documentNswCode = documentNswCode;
    }

    public String getDocumentCode() {
        return this.documentCode;
    }

    public UserDocumentShared documentCode(String documentCode) {
        this.setDocumentCode(documentCode);
        return this;
    }

    public void setDocumentCode(String documentCode) {
        this.documentCode = documentCode;
    }

    public String getUserFullName() {
        return this.userFullName;
    }

    public UserDocumentShared userFullName(String userFullName) {
        this.setUserFullName(userFullName);
        return this;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserCode() {
        return this.userCode;
    }

    public UserDocumentShared userCode(String userCode) {
        this.setUserCode(userCode);
        return this;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public Instant getShareTime() {
        return this.shareTime;
    }

    public UserDocumentShared shareTime(Instant shareTime) {
        this.setShareTime(shareTime);
        return this;
    }

    public void setShareTime(Instant shareTime) {
        this.shareTime = shareTime;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public UserDocumentShared document(Document document) {
        this.setDocument(document);
        return this;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public UserDocumentShared user(User user) {
        this.setUser(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserDocumentShared)) {
            return false;
        }
        return getId() != null && getId().equals(((UserDocumentShared) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserDocumentShared{" +
            "id=" + getId() +
            ", documentNswCode='" + getDocumentNswCode() + "'" +
            ", documentCode='" + getDocumentCode() + "'" +
            ", userFullName='" + getUserFullName() + "'" +
            ", userCode='" + getUserCode() + "'" +
            ", shareTime='" + getShareTime() + "'" +
            "}";
    }
}
