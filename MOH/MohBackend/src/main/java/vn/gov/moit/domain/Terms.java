package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * danh mục điều khoản
 */
@Entity
@Table(name = "terms")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Terms implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Lob
    @Column(name = "content")
    private String content;

    /**
     * ghi chú ví dụ thời gian áp dụng, theo nghị định nào, ...
     */
    @Column(name = "description")
    private String description;

    /**
     * cờ đánh dấu đã đồng bộ sang NSW và đang sử dụng trên NSW hay không
     */
    @Column(name = "is_apply_in_nsw")
    private Boolean isApplyInNSW;

    /**
     * tên người bấm đông bộ sang NSW
     */
    @Column(name = "sync_nsw_user_name")
    private String syncNSWUserName;

    /**
     * thời gian đồng bộ sang NSW có thời gian đồng nghĩa là đã từng đồng bộ sang NSW rồi
     */
    @Column(name = "sync_nsw_time")
    private Instant syncNSWTime;

    /**
     * lịch đồng bộ sang NSW
     */
    @Column(name = "sync_nsw_schedule_time")
    private Instant syncNSWScheduleTime;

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
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User syncNSWUser;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public Terms id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getContent() {
        return this.content;
    }

    public Terms content(String content) {
        this.setContent(content);
        return this;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDescription() {
        return this.description;
    }

    public Terms description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsApplyInNSW() {
        return this.isApplyInNSW;
    }

    public Terms isApplyInNSW(Boolean isApplyInNSW) {
        this.setIsApplyInNSW(isApplyInNSW);
        return this;
    }

    public void setIsApplyInNSW(Boolean isApplyInNSW) {
        this.isApplyInNSW = isApplyInNSW;
    }

    public String getSyncNSWUserName() {
        return this.syncNSWUserName;
    }

    public Terms syncNSWUserName(String syncNSWUserName) {
        this.setSyncNSWUserName(syncNSWUserName);
        return this;
    }

    public void setSyncNSWUserName(String syncNSWUserName) {
        this.syncNSWUserName = syncNSWUserName;
    }

    public Instant getSyncNSWTime() {
        return this.syncNSWTime;
    }

    public Terms syncNSWTime(Instant syncNSWTime) {
        this.setSyncNSWTime(syncNSWTime);
        return this;
    }

    public void setSyncNSWTime(Instant syncNSWTime) {
        this.syncNSWTime = syncNSWTime;
    }

    public Instant getSyncNSWScheduleTime() {
        return this.syncNSWScheduleTime;
    }

    public Terms syncNSWScheduleTime(Instant syncNSWScheduleTime) {
        this.setSyncNSWScheduleTime(syncNSWScheduleTime);
        return this;
    }

    public void setSyncNSWScheduleTime(Instant syncNSWScheduleTime) {
        this.syncNSWScheduleTime = syncNSWScheduleTime;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Terms createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public Terms createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Terms modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public Terms modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public Terms isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public Terms deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public Terms deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public Terms isActivated(Boolean isActivated) {
        this.setIsActivated(isActivated);
        return this;
    }

    public void setIsActivated(Boolean isActivated) {
        this.isActivated = isActivated;
    }

    public User getCreated() {
        return this.created;
    }

    public void setCreated(User user) {
        this.created = user;
    }

    public Terms created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public Terms modified(User user) {
        this.setModified(user);
        return this;
    }

    public User getDeleted() {
        return this.deleted;
    }

    public void setDeleted(User user) {
        this.deleted = user;
    }

    public Terms deleted(User user) {
        this.setDeleted(user);
        return this;
    }

    public User getSyncNSWUser() {
        return this.syncNSWUser;
    }

    public void setSyncNSWUser(User user) {
        this.syncNSWUser = user;
    }

    public Terms syncNSWUser(User user) {
        this.setSyncNSWUser(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Terms)) {
            return false;
        }
        return getId() != null && getId().equals(((Terms) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Terms{" +
            "id=" + getId() +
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
            "}";
    }
}
