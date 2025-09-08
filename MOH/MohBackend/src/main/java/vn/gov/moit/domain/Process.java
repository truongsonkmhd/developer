package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

/**
 * quy trình
 */
@Entity
@Table(name = "process")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Process implements Serializable {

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
     * loại quy trình
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_quy_trinh")
    private LoaiQuyTrinhEnum loaiQuyTrinh;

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
        name = "rel_process__user_groups",
        joinColumns = @JoinColumn(name = "process_id"),
        inverseJoinColumns = @JoinColumn(name = "user_groups_id")
    )
    @JsonIgnoreProperties(value = { "created", "modified", "deleted", "users", "processes", "processDocs" }, allowSetters = true)
    private Set<UserGroup> userGroups = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public Process id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Process name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public Process code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LoaiQuyTrinhEnum getLoaiQuyTrinh() {
        return this.loaiQuyTrinh;
    }

    public Process loaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.setLoaiQuyTrinh(loaiQuyTrinh);
        return this;
    }

    public void setLoaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.loaiQuyTrinh = loaiQuyTrinh;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Process createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public Process createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Process modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public Process modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public Process isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public Process deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public Process deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public Process isActivated(Boolean isActivated) {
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

    public Process created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public Process modified(User user) {
        this.setModified(user);
        return this;
    }

    public User getDeleted() {
        return this.deleted;
    }

    public void setDeleted(User user) {
        this.deleted = user;
    }

    public Process deleted(User user) {
        this.setDeleted(user);
        return this;
    }

    public StepStatus getInitStepStatus() {
        return this.initStepStatus;
    }

    public void setInitStepStatus(StepStatus stepStatus) {
        this.initStepStatus = stepStatus;
    }

    public Process initStepStatus(StepStatus stepStatus) {
        this.setInitStepStatus(stepStatus);
        return this;
    }

    public StepStatus getInitNSWWithDrawStatus() {
        return this.initNSWWithDrawStatus;
    }

    public void setInitNSWWithDrawStatus(StepStatus stepStatus) {
        this.initNSWWithDrawStatus = stepStatus;
    }

    public Process initNSWWithDrawStatus(StepStatus stepStatus) {
        this.setInitNSWWithDrawStatus(stepStatus);
        return this;
    }

    public StepStatus getApproveNSWWithDrawStatus() {
        return this.approveNSWWithDrawStatus;
    }

    public void setApproveNSWWithDrawStatus(StepStatus stepStatus) {
        this.approveNSWWithDrawStatus = stepStatus;
    }

    public Process approveNSWWithDrawStatus(StepStatus stepStatus) {
        this.setApproveNSWWithDrawStatus(stepStatus);
        return this;
    }

    public StepStatus getInitNSWEditStatus() {
        return this.initNSWEditStatus;
    }

    public void setInitNSWEditStatus(StepStatus stepStatus) {
        this.initNSWEditStatus = stepStatus;
    }

    public Process initNSWEditStatus(StepStatus stepStatus) {
        this.setInitNSWEditStatus(stepStatus);
        return this;
    }

    public StepStatus getApproveNSWEditStatus() {
        return this.approveNSWEditStatus;
    }

    public void setApproveNSWEditStatus(StepStatus stepStatus) {
        this.approveNSWEditStatus = stepStatus;
    }

    public Process approveNSWEditStatus(StepStatus stepStatus) {
        this.setApproveNSWEditStatus(stepStatus);
        return this;
    }

    public StepStatus getRecievePaidInfoNswStatus() {
        return this.recievePaidInfoNswStatus;
    }

    public void setRecievePaidInfoNswStatus(StepStatus stepStatus) {
        this.recievePaidInfoNswStatus = stepStatus;
    }

    public Process recievePaidInfoNswStatus(StepStatus stepStatus) {
        this.setRecievePaidInfoNswStatus(stepStatus);
        return this;
    }

    public Set<UserGroup> getUserGroups() {
        return this.userGroups;
    }

    public void setUserGroups(Set<UserGroup> userGroups) {
        this.userGroups = userGroups;
    }

    public Process userGroups(Set<UserGroup> userGroups) {
        this.setUserGroups(userGroups);
        return this;
    }

    public Process addUserGroups(UserGroup userGroup) {
        this.userGroups.add(userGroup);
        return this;
    }

    public Process removeUserGroups(UserGroup userGroup) {
        this.userGroups.remove(userGroup);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Process)) {
            return false;
        }
        return getId() != null && getId().equals(((Process) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Process{" +
            "id=" + getId() +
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
            "}";
    }
}
