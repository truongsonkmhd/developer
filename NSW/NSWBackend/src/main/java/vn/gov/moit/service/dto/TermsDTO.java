package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.Terms} entity.
 */
@Schema(description = "danh mục điều khoản")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TermsDTO implements Serializable {

    private UUID id;

    @Lob
    private String content;

    @Schema(description = "ghi chú ví dụ thời gian áp dụng, theo nghị định nào, ...")
    private String description;

    @Schema(description = "cờ đánh dấu đã đồng bộ sang NSW và đang sử dụng trên NSW hay không")
    private Boolean isApplyInNSW = false;

    @Schema(description = "tên người bấm đông bộ sang NSW")
    private String syncNSWUserName;

    @Schema(description = "thời gian đồng bộ sang NSW có thời gian đồng nghĩa là đã từng đồng bộ sang NSW rồi")
    private Instant syncNSWTime;

    @Schema(description = "lịch đồng bộ sang NSW")
    private Instant syncNSWScheduleTime;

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

    private UserDTO syncNSWUser;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsApplyInNSW() {
        return isApplyInNSW;
    }

    public void setIsApplyInNSW(Boolean isApplyInNSW) {
        this.isApplyInNSW = isApplyInNSW;
    }

    public String getSyncNSWUserName() {
        return syncNSWUserName;
    }

    public void setSyncNSWUserName(String syncNSWUserName) {
        this.syncNSWUserName = syncNSWUserName;
    }

    public Instant getSyncNSWTime() {
        return syncNSWTime;
    }

    public void setSyncNSWTime(Instant syncNSWTime) {
        this.syncNSWTime = syncNSWTime;
    }

    public Instant getSyncNSWScheduleTime() {
        return syncNSWScheduleTime;
    }

    public void setSyncNSWScheduleTime(Instant syncNSWScheduleTime) {
        this.syncNSWScheduleTime = syncNSWScheduleTime;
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

    public UserDTO getSyncNSWUser() {
        return syncNSWUser;
    }

    public void setSyncNSWUser(UserDTO syncNSWUser) {
        this.syncNSWUser = syncNSWUser;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TermsDTO)) {
            return false;
        }

        TermsDTO termsDTO = (TermsDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, termsDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TermsDTO{" +
            "id='" + getId() + "'" +
            ", content='" + getContent() + "'" +
            ", description='" + getDescription() + "'" +
            ", isApplyInNSW='" + getIsApplyInNSW() + "'" +
            ", syncNSWUserName='" + getSyncNSWUserName() + "'" +
            ", syncNSWTime='" + getSyncNSWTime() + "'" +
            ", syncNSWScheduleTime='" + getSyncNSWScheduleTime() + "'" +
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
            ", syncNSWUser=" + getSyncNSWUser() +
            "}";
    }
}
