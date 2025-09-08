package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.Process} entity.
 */
@Schema(description = "quy trình")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProcessDTO implements Serializable {

    private UUID id;

    private String name;

    private String code;

    @Schema(description = "loại quy trình")
    private LoaiQuyTrinhEnum loaiQuyTrinh;

    private Instant createdDate;

    private String createdName;

    private Instant modifiedDate;

    private String modifiedName;

    private Boolean isDeleted = false;

    private Instant deletedDate;

    private String deletedName;

    private Boolean isActivated = true;

    private UserDTO created;

    private UserDTO modified;

    private UserDTO deleted;

    private StepStatusDTO initStepStatus;
    private StepStatusDTO initNSWWithDrawStatus;

    private StepStatusDTO approveNSWWithDrawStatus;

    private StepStatusDTO initNSWEditStatus;

    private StepStatusDTO approveNSWEditStatus;

    private StepStatusDTO recievePaidInfoNswStatus;
    private Set<UserGroupDTO> userGroupList = new HashSet<>();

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

    public LoaiQuyTrinhEnum getLoaiQuyTrinh() {
        return loaiQuyTrinh;
    }

    public void setLoaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.loaiQuyTrinh = loaiQuyTrinh;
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

    public StepStatusDTO getInitStepStatus() {
        return initStepStatus;
    }

    public void setInitStepStatus(StepStatusDTO initStepStatus) {
        this.initStepStatus = initStepStatus;
    }

    public StepStatusDTO getInitNSWWithDrawStatus() {
        return initNSWWithDrawStatus;
    }

    public void setInitNSWWithDrawStatus(StepStatusDTO initNSWWithDrawStatus) {
        this.initNSWWithDrawStatus = initNSWWithDrawStatus;
    }

    public StepStatusDTO getApproveNSWWithDrawStatus() {
        return approveNSWWithDrawStatus;
    }

    public void setApproveNSWWithDrawStatus(StepStatusDTO approveNSWWithDrawStatus) {
        this.approveNSWWithDrawStatus = approveNSWWithDrawStatus;
    }

    public StepStatusDTO getInitNSWEditStatus() {
        return initNSWEditStatus;
    }

    public void setInitNSWEditStatus(StepStatusDTO initNSWEditStatus) {
        this.initNSWEditStatus = initNSWEditStatus;
    }

    public StepStatusDTO getApproveNSWEditStatus() {
        return approveNSWEditStatus;
    }

    public void setApproveNSWEditStatus(StepStatusDTO approveNSWEditStatus) {
        this.approveNSWEditStatus = approveNSWEditStatus;
    }

    public StepStatusDTO getRecievePaidInfoNswStatus() {
        return recievePaidInfoNswStatus;
    }

    public void setRecievePaidInfoNswStatus(StepStatusDTO recievePaidInfoNswStatus) {
        this.recievePaidInfoNswStatus = recievePaidInfoNswStatus;
    }

    public Set<UserGroupDTO> getUserGroupList() {
        return userGroupList;
    }

    public void setUserGroupList(Set<UserGroupDTO> userGroupList) {
        this.userGroupList = userGroupList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProcessDTO)) {
            return false;
        }

        ProcessDTO processDTO = (ProcessDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, processDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProcessDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", loaiQuyTrinh='" + getLoaiQuyTrinh() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", createdName='" + getCreatedName() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", modifiedName='" + getModifiedName() + "'" +
            ", isDeleted='" + getIsDeleted() + "'" +
            ", deletedDate='" + getDeletedDate() + "'" +
            ", deletedName='" + getDeletedName() + "'" +
            ", isActivated='" + getIsActivated() + "'" +
            ", created=" + getCreated() +
            ", modified=" + getModified() +
            ", deleted=" + getDeleted() +
            ", initStepStatus=" + getInitStepStatus() +
            ", initNSWWithDrawStatus=" + getInitNSWWithDrawStatus() +
            ", approveNSWWithDrawStatus=" + getApproveNSWWithDrawStatus() +
            ", initNSWEditStatus=" + getInitNSWEditStatus() +
            ", approveNSWEditStatus=" + getApproveNSWEditStatus() +
            ", userGroups=" + getUserGroupList() +
            "}";
    }
}
