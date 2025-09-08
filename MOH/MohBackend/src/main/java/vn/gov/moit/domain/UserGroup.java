package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * nhóm người dùng
 */
@Entity
@Table(name = "user_group")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserGroup implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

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

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userGroups")
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private Set<User> users = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userGroups")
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
    private Set<Process> processes = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userGroups")
    @JsonIgnoreProperties(
        value = {
            "initStepStatus",
            "initNSWWithDrawStatus",
            "approveNSWWithDrawStatus",
            "initNSWEditStatus",
            "approveNSWEditStatus",
            "recievePaidInfoNswStatus",
            "userGroups",
            "document",
            "documentEditLicense",
            "documentRetrieveLicense",
            "stepDocs",
        },
        allowSetters = true
    )
    private Set<ProcessDoc> processDocs = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public UserGroup id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public UserGroup name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public UserGroup code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public UserGroup createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public UserGroup createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public UserGroup modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public UserGroup modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public UserGroup isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public UserGroup deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public UserGroup deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public UserGroup isActivated(Boolean isActivated) {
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

    public UserGroup created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public UserGroup modified(User user) {
        this.setModified(user);
        return this;
    }

    public User getDeleted() {
        return this.deleted;
    }

    public void setDeleted(User user) {
        this.deleted = user;
    }

    public UserGroup deleted(User user) {
        this.setDeleted(user);
        return this;
    }

    public Set<User> getUsers() {
        return this.users;
    }

    public void setUsers(Set<User> users) {
        if (this.users != null) {
            this.users.forEach(i -> i.removeUserGroups(this));
        }
        if (users != null) {
            users.forEach(i -> i.addUserGroups(this));
        }
        this.users = users;
    }

    public UserGroup users(Set<User> users) {
        this.setUsers(users);
        return this;
    }

    public UserGroup addUsers(User user) {
        this.users.add(user);
        user.getUserGroups().add(this);
        return this;
    }

    public UserGroup removeUsers(User user) {
        this.users.remove(user);
        user.getUserGroups().remove(this);
        return this;
    }

    public Set<Process> getProcesses() {
        return this.processes;
    }

    public void setProcesses(Set<Process> processes) {
        if (this.processes != null) {
            this.processes.forEach(i -> i.removeUserGroups(this));
        }
        if (processes != null) {
            processes.forEach(i -> i.addUserGroups(this));
        }
        this.processes = processes;
    }

    public UserGroup processes(Set<Process> processes) {
        this.setProcesses(processes);
        return this;
    }

    public UserGroup addProcess(Process process) {
        this.processes.add(process);
        process.getUserGroups().add(this);
        return this;
    }

    public UserGroup removeProcess(Process process) {
        this.processes.remove(process);
        process.getUserGroups().remove(this);
        return this;
    }

    public Set<ProcessDoc> getProcessDocs() {
        return this.processDocs;
    }

    public void setProcessDocs(Set<ProcessDoc> processDocs) {
        if (this.processDocs != null) {
            this.processDocs.forEach(i -> i.removeUserGroups(this));
        }
        if (processDocs != null) {
            processDocs.forEach(i -> i.addUserGroups(this));
        }
        this.processDocs = processDocs;
    }

    public UserGroup processDocs(Set<ProcessDoc> processDocs) {
        this.setProcessDocs(processDocs);
        return this;
    }

    public UserGroup addProcessDoc(ProcessDoc processDoc) {
        this.processDocs.add(processDoc);
        processDoc.getUserGroups().add(this);
        return this;
    }

    public UserGroup removeProcessDoc(ProcessDoc processDoc) {
        this.processDocs.remove(processDoc);
        processDoc.getUserGroups().remove(this);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserGroup)) {
            return false;
        }
        return getId() != null && getId().equals(((UserGroup) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserGroup{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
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
