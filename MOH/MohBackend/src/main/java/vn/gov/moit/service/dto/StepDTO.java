package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.Step} entity.
 */
@Schema(description = "bước quy trình mặc định")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StepDTO implements Serializable {

    private UUID id;

    private String name;

    private String code;

    @Schema(description = "cờ kiểm tra bước có chức năng từ chối hồ sơ hay không (giao tiếp với NSW)")
    private Boolean isRefuseNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng yêu cầu bổ sung thông tin hồ sơ hay không (giao tiếp với NSW)")
    private Boolean isRequestEditNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng tiếp nhận hồ sơ hay không (giao tiếp với NSW)")
    private Boolean isReceiveNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng cấp giấy phép hay không (giao tiếp với NSW)")
    private Boolean isLicensingNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng chỉnh sửa giấy phép hay không (giao tiếp với NSW)")
    private Boolean isEditLicenseNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng thu hồi giấy phép hay không (giao tiếp với NSW)")
    private Boolean isRetrieveLicenseNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng từ chối hay không (nội bộ)")
    private Boolean isRefuseDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng trả lại hay không (nội bộ)")
    private Boolean isGiveBackDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng đồng ý hay không (nội bộ)")
    private Boolean isAcceptDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng phân công hay không (nội bộ)")
    private Boolean isAssignmentDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng ký số hay không (nội bộ)")
    private Boolean isSignatureDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng xin ý kiến không (nội bộ)")
    private Boolean isConsultDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng soạn giấy phép không (nội bộ)")
    private Boolean isPrepareLicenseDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng xem giấy phép hay không (nội bộ)")
    private Boolean isViewLicenseDoc;

    @Schema(
        description = "cờ kiểm tra bước có chức năng từ chối yêu cầu điều chỉnh/thu hồi giấy phép hay không (nội bộ) chỉ có trong quy trình điều chỉnh/thu hồi giấy phép"
    )
    private Boolean isRefuseRequestERLicenseDoc;

    @Schema(description = "thời hạn xử lý (null là ko có thời hạn)")
    private Double deadlineTime;

    @Schema(description = "cờ đánh dấu bước có phải là bước cuối của quy trình hay không")
    private Boolean isFinalStep = false;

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

    private Set<UserDTO> userInSteps = new HashSet<>();

    private Boolean isRemedyRequestNswDoc;

    public Boolean getRemedyRequestNswDoc() {
        return isRemedyRequestNswDoc;
    }

    public void setRemedyRequestNswDoc(Boolean remedyRequestNswDoc) {
        isRemedyRequestNswDoc = remedyRequestNswDoc;
    }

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

    public Boolean getIsRefuseNswDoc() {
        return isRefuseNswDoc;
    }

    public void setIsRefuseNswDoc(Boolean isRefuseNswDoc) {
        this.isRefuseNswDoc = isRefuseNswDoc;
    }

    public Boolean getIsRequestEditNswDoc() {
        return isRequestEditNswDoc;
    }

    public void setIsRequestEditNswDoc(Boolean isRequestEditNswDoc) {
        this.isRequestEditNswDoc = isRequestEditNswDoc;
    }

    public Boolean getIsReceiveNswDoc() {
        return isReceiveNswDoc;
    }

    public void setIsReceiveNswDoc(Boolean isReceiveNswDoc) {
        this.isReceiveNswDoc = isReceiveNswDoc;
    }

    public Boolean getIsLicensingNswDoc() {
        return isLicensingNswDoc;
    }

    public void setIsLicensingNswDoc(Boolean isLicensingNswDoc) {
        this.isLicensingNswDoc = isLicensingNswDoc;
    }

    public Boolean getIsEditLicenseNswDoc() {
        return isEditLicenseNswDoc;
    }

    public void setIsEditLicenseNswDoc(Boolean isEditLicenseNswDoc) {
        this.isEditLicenseNswDoc = isEditLicenseNswDoc;
    }

    public Boolean getIsRetrieveLicenseNswDoc() {
        return isRetrieveLicenseNswDoc;
    }

    public void setIsRetrieveLicenseNswDoc(Boolean isRetrieveLicenseNswDoc) {
        this.isRetrieveLicenseNswDoc = isRetrieveLicenseNswDoc;
    }

    public Boolean getIsRefuseDoc() {
        return isRefuseDoc;
    }

    public void setIsRefuseDoc(Boolean isRefuseDoc) {
        this.isRefuseDoc = isRefuseDoc;
    }

    public Boolean getIsGiveBackDoc() {
        return isGiveBackDoc;
    }

    public void setIsGiveBackDoc(Boolean isGiveBackDoc) {
        this.isGiveBackDoc = isGiveBackDoc;
    }

    public Boolean getIsAcceptDoc() {
        return isAcceptDoc;
    }

    public void setIsAcceptDoc(Boolean isAcceptDoc) {
        this.isAcceptDoc = isAcceptDoc;
    }

    public Boolean getIsAssignmentDoc() {
        return isAssignmentDoc;
    }

    public void setIsAssignmentDoc(Boolean isAssignmentDoc) {
        this.isAssignmentDoc = isAssignmentDoc;
    }

    public Boolean getIsSignatureDoc() {
        return isSignatureDoc;
    }

    public void setIsSignatureDoc(Boolean isSignatureDoc) {
        this.isSignatureDoc = isSignatureDoc;
    }

    public Boolean getIsConsultDoc() {
        return isConsultDoc;
    }

    public void setIsConsultDoc(Boolean isConsultDoc) {
        this.isConsultDoc = isConsultDoc;
    }

    public Boolean getIsPrepareLicenseDoc() {
        return isPrepareLicenseDoc;
    }

    public void setIsPrepareLicenseDoc(Boolean isPrepareLicenseDoc) {
        this.isPrepareLicenseDoc = isPrepareLicenseDoc;
    }

    public Boolean getIsViewLicenseDoc() {
        return isViewLicenseDoc;
    }

    public void setIsViewLicenseDoc(Boolean isViewLicenseDoc) {
        this.isViewLicenseDoc = isViewLicenseDoc;
    }

    public Boolean getIsRefuseRequestERLicenseDoc() {
        return isRefuseRequestERLicenseDoc;
    }

    public void setIsRefuseRequestERLicenseDoc(Boolean isRefuseRequestERLicenseDoc) {
        this.isRefuseRequestERLicenseDoc = isRefuseRequestERLicenseDoc;
    }

    public Double getDeadlineTime() {
        return deadlineTime;
    }

    public void setDeadlineTime(Double deadlineTime) {
        this.deadlineTime = deadlineTime;
    }

    public Boolean getIsFinalStep() {
        return isFinalStep;
    }

    public void setIsFinalStep(Boolean isFinalStep) {
        this.isFinalStep = isFinalStep;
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

    public Set<UserDTO> getUserInSteps() {
        return userInSteps;
    }

    public void setUserInSteps(Set<UserDTO> userInSteps) {
        this.userInSteps = userInSteps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StepDTO)) {
            return false;
        }

        StepDTO stepDTO = (StepDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, stepDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StepDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", isRefuseNswDoc='" + getIsRefuseNswDoc() + "'" +
            ", isRequestEditNswDoc='" + getIsRequestEditNswDoc() + "'" +
            ", isReceiveNswDoc='" + getIsReceiveNswDoc() + "'" +
            ", isLicensingNswDoc='" + getIsLicensingNswDoc() + "'" +
            ", isEditLicenseNswDoc='" + getIsEditLicenseNswDoc() + "'" +
            ", isRetrieveLicenseNswDoc='" + getIsRetrieveLicenseNswDoc() + "'" +
            ", isRefuseDoc='" + getIsRefuseDoc() + "'" +
            ", isGiveBackDoc='" + getIsGiveBackDoc() + "'" +
            ", isAcceptDoc='" + getIsAcceptDoc() + "'" +
            ", isAssignmentDoc='" + getIsAssignmentDoc() + "'" +
            ", isSignatureDoc='" + getIsSignatureDoc() + "'" +
            ", isConsultDoc='" + getIsConsultDoc() + "'" +
            ", isPrepareLicenseDoc='" + getIsPrepareLicenseDoc() + "'" +
            ", isViewLicenseDoc='" + getIsViewLicenseDoc() + "'" +
            ", isRefuseRequestERLicenseDoc='" + getIsRefuseRequestERLicenseDoc() + "'" +
            ", deadlineTime=" + getDeadlineTime() +
            ", isFinalStep='" + getIsFinalStep() + "'" +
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
            ", userInSteps=" + getUserInSteps() +
            "}";
    }
}
