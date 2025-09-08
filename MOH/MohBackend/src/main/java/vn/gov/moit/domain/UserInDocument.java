package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

/**
 * Thông tin User đã từng xử lý hồ sơ (tất cả các quy trình)
 */
@Entity
@Table(name = "user_in_document")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserInDocument implements Serializable {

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
     * loại quy trình mà User tham gia vào hồ sơ
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_quy_trinh")
    private LoaiQuyTrinhEnum loaiQuyTrinh;

    /**
     * thời gian User tham gia vào hồ sơ
     */
    @Column(name = "join_time")
    private Instant joinTime;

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

    public UserInDocument id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getDocumentNswCode() {
        return this.documentNswCode;
    }

    public UserInDocument documentNswCode(String documentNswCode) {
        this.setDocumentNswCode(documentNswCode);
        return this;
    }

    public void setDocumentNswCode(String documentNswCode) {
        this.documentNswCode = documentNswCode;
    }

    public String getDocumentCode() {
        return this.documentCode;
    }

    public UserInDocument documentCode(String documentCode) {
        this.setDocumentCode(documentCode);
        return this;
    }

    public void setDocumentCode(String documentCode) {
        this.documentCode = documentCode;
    }

    public String getUserFullName() {
        return this.userFullName;
    }

    public UserInDocument userFullName(String userFullName) {
        this.setUserFullName(userFullName);
        return this;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserCode() {
        return this.userCode;
    }

    public UserInDocument userCode(String userCode) {
        this.setUserCode(userCode);
        return this;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public LoaiQuyTrinhEnum getLoaiQuyTrinh() {
        return this.loaiQuyTrinh;
    }

    public UserInDocument loaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.setLoaiQuyTrinh(loaiQuyTrinh);
        return this;
    }

    public void setLoaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.loaiQuyTrinh = loaiQuyTrinh;
    }

    public Instant getJoinTime() {
        return this.joinTime;
    }

    public UserInDocument joinTime(Instant joinTime) {
        this.setJoinTime(joinTime);
        return this;
    }

    public void setJoinTime(Instant joinTime) {
        this.joinTime = joinTime;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public UserInDocument document(Document document) {
        this.setDocument(document);
        return this;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public UserInDocument user(User user) {
        this.setUser(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserInDocument)) {
            return false;
        }
        return getId() != null && getId().equals(((UserInDocument) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserInDocument{" +
            "id=" + getId() +
            ", documentNswCode='" + getDocumentNswCode() + "'" +
            ", documentCode='" + getDocumentCode() + "'" +
            ", userFullName='" + getUserFullName() + "'" +
            ", userCode='" + getUserCode() + "'" +
            ", loaiQuyTrinh='" + getLoaiQuyTrinh() + "'" +
            ", joinTime='" + getJoinTime() + "'" +
            "}";
    }
}
