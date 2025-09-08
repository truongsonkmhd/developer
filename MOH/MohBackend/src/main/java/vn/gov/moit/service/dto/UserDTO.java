package vn.gov.moit.service.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.UserTypeEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.User} entity.
 */
@Schema(description = "thông tin user")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserDTO implements Serializable {

    private UUID id;

    @NotBlank(message = "Username không được để trống")
    @Size(max = 255, message = "Username không được vượt quá 50 ký tự")
    private String userName;

//    private String password;

    @Size(max = 255, message = "Họ và tên không được vượt quá 100 ký tự")
    private String fullName;

    @Email(message = "Email không hợp lệ")
    @Size(max = 255, message = "Email không được vượt quá 100 ký tự")
    private String email;

    @Size(max = 255, message = "Số điện thoại không được vượt quá 20 ký tự")
    private String phoneNumber;

    private String avatar;

    @Size(max = 255, message = "Tên tổ chức không được vượt quá 100 ký tự")
    private String organizationName;

    @Size(max = 255, message = "Mã tổ chức không được vượt quá 50 ký tự")
    private String organizationCode;

    private Instant createdDate;

    @Size(max = 255, message = "Tên người tạo không được vượt quá 50 ký tự")
    private String createdName;

    private Instant modifiedDate;

    @Size(max = 255, message = "Tên người chỉnh sửa không được vượt quá 50 ký tự")
    private String modifiedName;

    private Boolean isDeleted = false;

    private Instant deletedDate;

    @Size(max = 255, message = "Tên người xóa không được vượt quá 50 ký tự")
    private String deletedName;

    private Boolean isActivated = true;

//    private String refreshToken;

//    private Instant refreshTokenExpirationTime;


    // không trả ra nên bỏ khỏi DTO
//    private UserTypeEnum userType;
//
    // không trả ra nên bỏ khỏi DTO
//    @Size(max = 8888)
//    @Schema(description = "thông tin user trên AD (dạng JSON)")
//    private String adUserInfo;

    private OrganizationDTO organization;

    private RankDTO rank;

    private Set<UserGroupDTO> userGroups = new HashSet<>();

    private Set<RoleDTO> roles = new HashSet<>();

    private Set<StepDTO> steps = new HashSet<>();

    private Set<StepInProcessDTO> stepInProcesses = new HashSet<>();

    // Constructor không tham số
    public UserDTO() {
    }

    // Constructor có tham số
    @JsonCreator
    public UserDTO(
        @JsonProperty("id") UUID id,
        @JsonProperty("userName") String userName,
        @JsonProperty("password") String password,
        @JsonProperty("fullName") String fullName,
        @JsonProperty("email") String email,
        @JsonProperty("phoneNumber") String phoneNumber,
        @JsonProperty("avatar") String avatar,
        @JsonProperty("organizationName") String organizationName,
        @JsonProperty("organizationCode") String organizationCode,
        @JsonProperty("createdDate") Instant createdDate,
        @JsonProperty("createdName") String createdName,
        @JsonProperty("modifiedDate") Instant modifiedDate,
        @JsonProperty("modifiedName") String modifiedName,
        @JsonProperty("isDeleted") Boolean isDeleted,
        @JsonProperty("deletedDate") Instant deletedDate,
        @JsonProperty("deletedName") String deletedName,
        @JsonProperty("isActivated") Boolean isActivated,
//        @JsonProperty("refreshToken") String refreshToken,
//        @JsonProperty("refreshTokenExpirationTime") Instant refreshTokenExpirationTime,
        @JsonProperty("roles") Set<RoleDTO> roles,
        @JsonProperty("organization") OrganizationDTO organization,
        @JsonProperty("userGroups") Set<UserGroupDTO> userGroups,
        @JsonProperty("steps") Set<StepDTO> steps,
        @JsonProperty("stepInProcesses") Set<StepInProcessDTO> stepInProcesses,
        @JsonProperty("stepDocs") Set<StepDocDTO> stepDocs) {
        this.id = id;
        this.userName = userName;
//        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.avatar = avatar;
        this.organizationName = organizationName;
        this.organizationCode = organizationCode;
        this.createdDate = createdDate;
        this.createdName = createdName;
        this.modifiedDate = modifiedDate;
        this.modifiedName = modifiedName;
        this.isDeleted = isDeleted;
        this.deletedDate = deletedDate;
        this.deletedName = deletedName;
        this.isActivated = isActivated;
//        this.refreshToken = refreshToken;
//        this.refreshTokenExpirationTime = refreshTokenExpirationTime;
        this.roles = roles;
        this.organization = organization;
        this.userGroups = userGroups;
        this.steps = steps;
        this.stepInProcesses = stepInProcesses;
        this.stepDocs = stepDocs;
    }

    private Set<StepDocDTO> stepDocs = new HashSet<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

//    public String getPassword() {
//        return password;
//    }
//
//    public void setPassword(String password) {
//        this.password = password;
//    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getOrganizationCode() {
        return organizationCode;
    }

    public void setOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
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

//    public String getRefreshToken() {
//        return refreshToken;
//    }
//
//    public void setRefreshToken(String refreshToken) {
//        this.refreshToken = refreshToken;
//    }
//
//    public Instant getRefreshTokenExpirationTime() {
//        return refreshTokenExpirationTime;
//    }
//
//    public void setRefreshTokenExpirationTime(Instant refreshTokenExpirationTime) {
//        this.refreshTokenExpirationTime = refreshTokenExpirationTime;
//    }
//    public UserTypeEnum getUserType() {
//        return userType;
//    }
//
//    public void setUserType(UserTypeEnum userType) {
//        this.userType = userType;
//    }
//
//    public String getAdUserInfo() {
//        return adUserInfo;
//    }
//
//    public void setAdUserInfo(String adUserInfo) {
//        this.adUserInfo = adUserInfo;
//    }

    public OrganizationDTO getOrganization() {
        return organization;
    }

    public void setOrganization(OrganizationDTO organization) {
        this.organization = organization;
    }

    public RankDTO getRank() {
        return rank;
    }

    public void setRank(RankDTO rank) {
        this.rank = rank;
    }

    public Set<UserGroupDTO> getUserGroups() {
        return userGroups;
    }

    public void setUserGroups(Set<UserGroupDTO> userGroups) {
        this.userGroups = userGroups;
    }

    public Set<RoleDTO> getRoles() {
        return roles;
    }

    public void setRoles(Set<RoleDTO> roles) {
        this.roles = roles;
    }

    public Set<StepDTO> getSteps() {
        return steps;
    }

    public void setSteps(Set<StepDTO> steps) {
        this.steps = steps;
    }

    public Set<StepInProcessDTO> getStepInProcesses() {
        return stepInProcesses;
    }

    public void setStepInProcesses(Set<StepInProcessDTO> stepInProcesses) {
        this.stepInProcesses = stepInProcesses;
    }

    public Set<StepDocDTO> getStepDocs() {
        return stepDocs;
    }

    public void setStepDocs(Set<StepDocDTO> stepDocs) {
        this.stepDocs = stepDocs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserDTO)) {
            return false;
        }

        UserDTO userDTO = (UserDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserDTO{" +
            "id='" + getId() + "'" +
            ", userName='" + getUserName() + "'" +
//            ", password='" + getPassword() + "'" +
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
//            ", refreshToken='" + getRefreshToken() + "'" +
//            ", refreshTokenExpirationTime='" + getRefreshTokenExpirationTime() + "'" +
//            ", userType='" + getUserType() + "'" +
//            ", adUserInfo='" + getAdUserInfo() + "'" +
            ", organization=" + getOrganization() +
            ", rank=" + getRank() +
            ", userGroups=" + getUserGroups() +
            ", roles=" + getRoles() +
            ", steps=" + getSteps() +
            ", stepInProcesses=" + getStepInProcesses() +
            ", stepDocs=" + getStepDocs() +
            "}";
    }
}
