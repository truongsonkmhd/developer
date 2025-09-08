package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Size;
import vn.gov.moit.domain.enumeration.UserTypeEnum;

/**
 * thông tin user
 */
@Entity
@Table(name = "jhi_user")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Column(name = "user_name", unique = true)
    private String userName;

    @Column(name = "password")
    private String password;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "email")
    private String email;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "tax_code")
    private String taxCode;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "company_code")
    private String companyCode;

    @Column(name = "organization_name")
    private String organizationName;

    @Column(name = "organization_code")
    private String organizationCode;

    @Column(name = "company_phone_number")
    private String companyPhoneNumber;

    @Column(name = "company_fax")
    private String companyFax;

    @Column(name = "company_email")
    private String companyEmail;

    @Column(name = "company_address")
    private String companyAddress;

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

    @Column(name = "refresh_token")
    private String refreshToken;

    @Column(name = "refresh_token_expiration_time")
    private Instant refreshTokenExpirationTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserTypeEnum userType;

    /**
     * thông tin user trên AD (dạng JSON)
     */
    @Size(max = 8888)
    @Column(name = "ad_user_info", length = 8888)
    private String adUserInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private Rank rank;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_jhi_user__user_groups",
        joinColumns = @JoinColumn(name = "jhi_user_id"),
        inverseJoinColumns = @JoinColumn(name = "user_groups_id")
    )
    @JsonIgnoreProperties(value = { "created", "modified", "deleted", "users", "processes", "processDocs" }, allowSetters = true)
    private Set<UserGroup> userGroups = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_jhi_user__roles",
        joinColumns = @JoinColumn(name = "jhi_user_id"),
        inverseJoinColumns = @JoinColumn(name = "roles_id")
    )
    @JsonIgnoreProperties(value = { "created", "modified", "deleted", "users" }, allowSetters = true)
    private Set<Role> roles = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userInSteps")
    @JsonIgnoreProperties(value = { "created", "modified", "deleted", "userInSteps" }, allowSetters = true)
    private Set<Step> steps = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userInSteps")
    @JsonIgnoreProperties(
        value = { "created", "modified", "deleted", "process", "defaultUser", "userGroup", "userInSteps" },
        allowSetters = true
    )
    private Set<StepInProcess> stepInProcesses = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "userInStepDocs")
    @JsonIgnoreProperties(value = { "defaultUser", "userGroup", "processDoc", "userInStepDocs" }, allowSetters = true)
    private Set<StepDoc> stepDocs = new HashSet<>();

    @OneToMany(mappedBy = "processor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("processor")
    private Set<EditLicenseProcessHistory> processEditHistories;

    @OneToMany(mappedBy = "processor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("processor")
    private Set<RetrieveLicenseProcessHistory> processRetrieveHistories;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "districts" }, allowSetters = true)
    private Province province;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "district" }, allowSetters = true)
    private Ward ward;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public User id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUserName() {
        return this.userName;
    }

    public User userName(String userName) {
        this.setUserName(userName);
        return this;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return this.password;
    }

    public User password(String password) {
        this.setPassword(password);
        return this;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return this.fullName;
    }

    public User fullName(String fullName) {
        this.setFullName(fullName);
        return this;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return this.email;
    }

    public User email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public User phoneNumber(String phoneNumber) {
        this.setPhoneNumber(phoneNumber);
        return this;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAvatar() {
        return this.avatar;
    }

    public User avatar(String avatar) {
        this.setAvatar(avatar);
        return this;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getOrganizationName() {
        return this.organizationName;
    }

    public User organizationName(String organizationName) {
        this.setOrganizationName(organizationName);
        return this;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getOrganizationCode() {
        return this.organizationCode;
    }

    public User organizationCode(String organizationCode) {
        this.setOrganizationCode(organizationCode);
        return this;
    }

    public void setOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public User createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public User createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public User modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public User modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public User isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public User deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public User deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public User isActivated(Boolean isActivated) {
        this.setIsActivated(isActivated);
        return this;
    }

    public void setIsActivated(Boolean isActivated) {
        this.isActivated = isActivated;
    }

    public String getRefreshToken() {
        return this.refreshToken;
    }

    public User refreshToken(String refreshToken) {
        this.setRefreshToken(refreshToken);
        return this;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Instant getRefreshTokenExpirationTime() {
        return this.refreshTokenExpirationTime;
    }

    public User refreshTokenExpirationTime(Instant refreshTokenExpirationTime) {
        this.setRefreshTokenExpirationTime(refreshTokenExpirationTime);
        return this;
    }

    public void setRefreshTokenExpirationTime(Instant refreshTokenExpirationTime) {
        this.refreshTokenExpirationTime = refreshTokenExpirationTime;
    }

    public UserTypeEnum getUserType() {
        return this.userType;
    }

    public User userType(UserTypeEnum userType) {
        this.setUserType(userType);
        return this;
    }

    public void setUserType(UserTypeEnum userType) {
        this.userType = userType;
    }

    public String getAdUserInfo() {
        return this.adUserInfo;
    }

    public User adUserInfo(String adUserInfo) {
        this.setAdUserInfo(adUserInfo);
        return this;
    }

    public void setAdUserInfo(String adUserInfo) {
        this.adUserInfo = adUserInfo;
    }

    public Organization getOrganization() {
        return this.organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public User organization(Organization organization) {
        this.setOrganization(organization);
        return this;
    }

    public Rank getRank() {
        return this.rank;
    }

    public void setRank(Rank rank) {
        this.rank = rank;
    }

    public User rank(Rank rank) {
        this.setRank(rank);
        return this;
    }

    public Set<UserGroup> getUserGroups() {
        return this.userGroups;
    }

    public void setUserGroups(Set<UserGroup> userGroups) {
        this.userGroups = userGroups;
    }

    public User userGroups(Set<UserGroup> userGroups) {
        this.setUserGroups(userGroups);
        return this;
    }

    public User addUserGroups(UserGroup userGroup) {
        this.userGroups.add(userGroup);
        return this;
    }

    public User removeUserGroups(UserGroup userGroup) {
        this.userGroups.remove(userGroup);
        return this;
    }

    public Set<Role> getRoles() {
        return this.roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public User roles(Set<Role> roles) {
        this.setRoles(roles);
        return this;
    }

    public User addRoles(Role role) {
        this.roles.add(role);
        return this;
    }

    public User removeRoles(Role role) {
        this.roles.remove(role);
        return this;
    }

    public Set<Step> getSteps() {
        return this.steps;
    }

    public void setSteps(Set<Step> steps) {
        if (this.steps != null) {
            this.steps.forEach(i -> i.removeUserInSteps(this));
        }
        if (steps != null) {
            steps.forEach(i -> i.addUserInSteps(this));
        }
        this.steps = steps;
    }

    public User steps(Set<Step> steps) {
        this.setSteps(steps);
        return this;
    }

    public User addSteps(Step step) {
        this.steps.add(step);
        step.getUserInSteps().add(this);
        return this;
    }

    public User removeSteps(Step step) {
        this.steps.remove(step);
        step.getUserInSteps().remove(this);
        return this;
    }

    public Set<StepInProcess> getStepInProcesses() {
        return this.stepInProcesses;
    }

    public void setStepInProcesses(Set<StepInProcess> stepInProcesses) {
        if (this.stepInProcesses != null) {
            this.stepInProcesses.forEach(i -> i.removeUserInSteps(this));
        }
        if (stepInProcesses != null) {
            stepInProcesses.forEach(i -> i.addUserInSteps(this));
        }
        this.stepInProcesses = stepInProcesses;
    }

    public User stepInProcesses(Set<StepInProcess> stepInProcesses) {
        this.setStepInProcesses(stepInProcesses);
        return this;
    }

    public User addStepInProcesses(StepInProcess stepInProcess) {
        this.stepInProcesses.add(stepInProcess);
        stepInProcess.getUserInSteps().add(this);
        return this;
    }

    public User removeStepInProcesses(StepInProcess stepInProcess) {
        this.stepInProcesses.remove(stepInProcess);
        stepInProcess.getUserInSteps().remove(this);
        return this;
    }

    public Set<StepDoc> getStepDocs() {
        return this.stepDocs;
    }

    public void setStepDocs(Set<StepDoc> stepDocs) {
        if (this.stepDocs != null) {
            this.stepDocs.forEach(i -> i.removeUserInStepDocs(this));
        }
        if (stepDocs != null) {
            stepDocs.forEach(i -> i.addUserInStepDocs(this));
        }
        this.stepDocs = stepDocs;
    }

    public User stepDocs(Set<StepDoc> stepDocs) {
        this.setStepDocs(stepDocs);
        return this;
    }

    public User addStepDocs(StepDoc stepDoc) {
        this.stepDocs.add(stepDoc);
        stepDoc.getUserInStepDocs().add(this);
        return this;
    }

    public User removeStepDocs(StepDoc stepDoc) {
        this.stepDocs.remove(stepDoc);
        stepDoc.getUserInStepDocs().remove(this);
        return this;
    }

    public String getTaxCode() {
        return taxCode;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyPhoneNumber() {
        return companyPhoneNumber;
    }

    public void setCompanyPhoneNumber(String companyPhoneNumber) {
        this.companyPhoneNumber = companyPhoneNumber;
    }

    public String getCompanyFax() {
        return companyFax;
    }

    public void setCompanyFax(String companyFax) {
        this.companyFax = companyFax;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String address) {
        this.companyAddress = address;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    public Boolean getActivated() {
        return isActivated;
    }

    public void setActivated(Boolean activated) {
        isActivated = activated;
    }

    public Set<EditLicenseProcessHistory> getProcessEditHistories() {
        return processEditHistories;
    }

    public void setProcessEditHistories(Set<EditLicenseProcessHistory> processEditHistories) {
        this.processEditHistories = processEditHistories;
    }

    public Set<RetrieveLicenseProcessHistory> getProcessRetrieveHistories() {
        return processRetrieveHistories;
    }

    public void setProcessRetrieveHistories(Set<RetrieveLicenseProcessHistory> processRetrieveHistories) {
        this.processRetrieveHistories = processRetrieveHistories;
    }

    public Province getProvince() {
        return province;
    }

    public void setProvince(Province province) {
        this.province = province;
    }

    public Ward getWard() {
        return ward;
    }

    public void setWard(Ward ward) {
        this.ward = ward;
    }


    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User)) {
            return false;
        }
        return getId() != null && getId().equals(((User) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "User{" +
            "id=" + getId() +
            ", userName='" + getUserName() + "'" +
            ", password='" + getPassword() + "'" +
            ", fullName='" + getFullName() + "'" +
            ", email='" + getEmail() + "'" +
            ", phoneNumber='" + getPhoneNumber() + "'" +
            ", avatar='" + getAvatar() + "'" +
            ", organizationName='" + getOrganizationName() + "'" +
            ", organizationCode='" + getOrganizationCode() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", createdName='" + getCreatedName() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", modifiedName='" + getModifiedName() + "'" +
            ", isDeleted='" + getIsDeleted() + "'" +
            ", deletedDate='" + getDeletedDate() + "'" +
            ", deletedName='" + getDeletedName() + "'" +
            ", isActivated='" + getIsActivated() + "'" +
            ", refreshToken='" + getRefreshToken() + "'" +
            ", refreshTokenExpirationTime='" + getRefreshTokenExpirationTime() + "'" +
            ", userType='" + getUserType() + "'" +
            ", adUserInfo='" + getAdUserInfo() + "'" +
            "}";
    }
}
