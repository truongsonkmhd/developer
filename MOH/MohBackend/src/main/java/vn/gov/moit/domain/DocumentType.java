package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * loại hồ sơ phân biệt các thủ tục
 */
@Entity
@Table(name = "document_type")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentType implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    /**
     * tên quy trình xử lý hồ sơ
     */
    @Column(name = "process_name")
    private String processName;

    /**
     * mã quy trình xử lý hồ sơ
     */
    @Column(name = "process_code")
    private String processCode;

    /**
     * thời gian cho phép để xử lý 1 hồ sơ thuộc loại hồ sơ (tính theo ngày)
     */
    @Column(name = "document_processing_time")
    private Double documentProcessingTime;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "created_name")
    private String createdName;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @Column(name = "modified_name")
    private String modifiedName;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    @Column(name = "deleted_date")
    private Instant deletedDate;

    @Column(name = "deleted_name")
    private String deletedName;

    @Column(name = "is_activated")
    private Boolean isActivated;

    @JsonIgnoreProperties(value = { "documentType" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private BankInfomation bankInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User created;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User modified;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User deleted;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {
            "created",
            "modified",
            "deleted",
            "initStepStatus",
            "initNSWWithDrawStatus",
            "approveNSWWithDrawStatus",
            "initNSWEditStatus",
            "approveNSWEditStatus",
            "recievePaidInfoNswStatus",
            "userGroups",
        },
        allowSetters = true
    )
    private Process process;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {
            "created",
            "modified",
            "deleted",
            "initStepStatus",
            "initNSWWithDrawStatus",
            "approveNSWWithDrawStatus",
            "initNSWEditStatus",
            "approveNSWEditStatus",
            "recievePaidInfoNswStatus",
            "userGroups",
        },
        allowSetters = true
    )
    private Process editLicenseProcess;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {
            "created",
            "modified",
            "deleted",
            "initStepStatus",
            "initNSWWithDrawStatus",
            "approveNSWWithDrawStatus",
            "initNSWEditStatus",
            "approveNSWEditStatus",
            "recievePaidInfoNswStatus",
            "userGroups",
        },
        allowSetters = true
    )
    private Process retrieveLicenseProcess;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentType id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public DocumentType name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public DocumentType code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getProcessName() {
        return this.processName;
    }

    public DocumentType processName(String processName) {
        this.setProcessName(processName);
        return this;
    }

    public void setProcessName(String processName) {
        this.processName = processName;
    }

    public String getProcessCode() {
        return this.processCode;
    }

    public DocumentType processCode(String processCode) {
        this.setProcessCode(processCode);
        return this;
    }

    public void setProcessCode(String processCode) {
        this.processCode = processCode;
    }

    public Double getDocumentProcessingTime() {
        return this.documentProcessingTime;
    }

    public DocumentType documentProcessingTime(Double documentProcessingTime) {
        this.setDocumentProcessingTime(documentProcessingTime);
        return this;
    }

    public void setDocumentProcessingTime(Double documentProcessingTime) {
        this.documentProcessingTime = documentProcessingTime;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public DocumentType createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public DocumentType createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public DocumentType modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public DocumentType modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public DocumentType isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public DocumentType deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public DocumentType deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public DocumentType isActivated(Boolean isActivated) {
        this.setIsActivated(isActivated);
        return this;
    }

    public void setIsActivated(Boolean isActivated) {
        this.isActivated = isActivated;
    }

    public BankInfomation getBankInfo() {
        return this.bankInfo;
    }

    public void setBankInfo(BankInfomation bankInfomation) {
        this.bankInfo = bankInfomation;
    }

    public DocumentType bankInfo(BankInfomation bankInfomation) {
        this.setBankInfo(bankInfomation);
        return this;
    }

    public User getCreated() {
        return this.created;
    }

    public void setCreated(User user) {
        this.created = user;
    }

    public DocumentType created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public DocumentType modified(User user) {
        this.setModified(user);
        return this;
    }

    public User getDeleted() {
        return this.deleted;
    }

    public void setDeleted(User user) {
        this.deleted = user;
    }

    public DocumentType deleted(User user) {
        this.setDeleted(user);
        return this;
    }

    public Process getProcess() {
        return this.process;
    }

    public void setProcess(Process process) {
        this.process = process;
    }

    public DocumentType process(Process process) {
        this.setProcess(process);
        return this;
    }

    public Process getEditLicenseProcess() {
        return this.editLicenseProcess;
    }

    public void setEditLicenseProcess(Process process) {
        this.editLicenseProcess = process;
    }

    public DocumentType editLicenseProcess(Process process) {
        this.setEditLicenseProcess(process);
        return this;
    }

    public Process getRetrieveLicenseProcess() {
        return this.retrieveLicenseProcess;
    }

    public void setRetrieveLicenseProcess(Process process) {
        this.retrieveLicenseProcess = process;
    }

    public DocumentType retrieveLicenseProcess(Process process) {
        this.setRetrieveLicenseProcess(process);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentType)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentType) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentType{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", processName='" + getProcessName() + "'" +
            ", processCode='" + getProcessCode() + "'" +
            ", documentProcessingTime=" + getDocumentProcessingTime() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", createdName='" + getCreatedName() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", modifiedName='" + getModifiedName() + "'" +
            ", isDeleted='" + getIsDeleted() + "'" +
            ", deletedDate='" + getDeletedDate() + "'" +
            ", deletedName='" + getDeletedName() + "'" +
            ", isActivated='" + getIsActivated() + "'" +
            "}";
    }
}
