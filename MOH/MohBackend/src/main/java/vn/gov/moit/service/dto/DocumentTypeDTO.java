package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentType} entity.
 */
@Schema(description = "loại hồ sơ phân biệt các thủ tục")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentTypeDTO implements Serializable {

    private UUID id;

    private String name;

    private String code;

    @Schema(description = "tên quy trình xử lý hồ sơ")
    private String processName;

    @Schema(description = "mã quy trình xử lý hồ sơ")
    private String processCode;

    @Schema(description = "thời gian cho phép để xử lý 1 hồ sơ thuộc loại hồ sơ (tính theo ngày)")
    private Double documentProcessingTime;

    private Instant createdDate;

    private String createdName;

    private Instant modifiedDate;

    private String modifiedName;

    private Boolean isDeleted = false;

    private Instant deletedDate;

    private String deletedName;

    private Boolean isActivated = true;

    private BankInfomationDTO bankInfo;

    private UserDTO created;

    private UserDTO modified;

    private UserDTO deleted;

    private ProcessDTO process;

    private ProcessDTO editLicenseProcess;

    private ProcessDTO retrieveLicenseProcess;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getProcessName() {
        return processName;
    }

    public void setProcessName(String processName) {
        this.processName = processName;
    }

    public String getProcessCode() {
        return processCode;
    }

    public void setProcessCode(String processCode) {
        this.processCode = processCode;
    }

    public Double getDocumentProcessingTime() {
        return documentProcessingTime;
    }

    public void setDocumentProcessingTime(Double documentProcessingTime) {
        this.documentProcessingTime = documentProcessingTime;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return createdName;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return modifiedName;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return deletedDate;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return deletedName;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return isActivated;
    }

    public void setIsActivated(Boolean isActivated) {
        this.isActivated = isActivated;
    }

    public BankInfomationDTO getBankInfo() {
        return bankInfo;
    }

    public void setBankInfo(BankInfomationDTO bankInfo) {
        this.bankInfo = bankInfo;
    }

    public UserDTO getCreated() {
        return created;
    }

    public void setCreated(UserDTO created) {
        this.created = created;
    }

    public UserDTO getModified() {
        return modified;
    }

    public void setModified(UserDTO modified) {
        this.modified = modified;
    }

    public UserDTO getDeleted() {
        return deleted;
    }

    public void setDeleted(UserDTO deleted) {
        this.deleted = deleted;
    }

    public ProcessDTO getProcess() {
        return process;
    }

    public void setProcess(ProcessDTO process) {
        this.process = process;
    }

    public ProcessDTO getEditLicenseProcess() {
        return editLicenseProcess;
    }

    public void setEditLicenseProcess(ProcessDTO editLicenseProcess) {
        this.editLicenseProcess = editLicenseProcess;
    }

    public ProcessDTO getRetrieveLicenseProcess() {
        return retrieveLicenseProcess;
    }

    public void setRetrieveLicenseProcess(ProcessDTO retrieveLicenseProcess) {
        this.retrieveLicenseProcess = retrieveLicenseProcess;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentTypeDTO)) {
            return false;
        }

        DocumentTypeDTO documentTypeDTO = (DocumentTypeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentTypeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentTypeDTO{" +
            "id='" + getId() + "'" +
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
            ", bankInfo=" + getBankInfo() +
            ", created=" + getCreated() +
            ", modified=" + getModified() +
            ", deleted=" + getDeleted() +
            ", process=" + getProcess() +
            ", editLicenseProcess=" + getEditLicenseProcess() +
            ", retrieveLicenseProcess=" + getRetrieveLicenseProcess() +
            "}";
    }
}
