package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * bước quy trình mặc định
 */
@Entity
@Table(name = "step")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Step implements Serializable {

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
     * cờ kiểm tra bước có chức năng từ chối hồ sơ hay không (giao tiếp với NSW)
     */
    @Column(name = "is_refuse_nsw_doc")
    private Boolean isRefuseNswDoc;

    /**
     * cờ kiểm tra bước có chức năng yêu cầu bổ sung thông tin hồ sơ hay không (giao tiếp với NSW)
     */
    @Column(name = "is_request_edit_nsw_doc")
    private Boolean isRequestEditNswDoc;

    /**
     * cờ kiểm tra bước có chức năng tiếp nhận hồ sơ hay không (giao tiếp với NSW)
     */
    @Column(name = "is_receive_nsw_doc")
    private Boolean isReceiveNswDoc;

    /**
     * cờ kiểm tra bước có chức năng cấp giấy phép hay không (giao tiếp với NSW)
     */
    @Column(name = "is_licensing_nsw_doc")
    private Boolean isLicensingNswDoc;

    /**
     * cờ kiểm tra bước có chức năng chỉnh sửa giấy phép hay không (giao tiếp với NSW)
     */
    @Column(name = "is_edit_license_nsw_doc")
    private Boolean isEditLicenseNswDoc;

    /**
     * cờ kiểm tra bước có chức năng thu hồi giấy phép hay không (giao tiếp với NSW)
     */
    @Column(name = "is_retrieve_license_nsw_doc")
    private Boolean isRetrieveLicenseNswDoc;

    /**
     * cờ kiểm tra bước có chức năng từ chối hay không (nội bộ)
     */
    @Column(name = "is_refuse_doc")
    private Boolean isRefuseDoc;

    /**
     * cờ kiểm tra bước có chức năng trả lại hay không (nội bộ)
     */
    @Column(name = "is_give_back_doc")
    private Boolean isGiveBackDoc;

    /**
     * cờ kiểm tra bước có chức năng đồng ý hay không (nội bộ)
     */
    @Column(name = "is_accept_doc")
    private Boolean isAcceptDoc;

    /**
     * cờ kiểm tra bước có chức năng phân công hay không (nội bộ)
     */
    @Column(name = "is_assignment_doc")
    private Boolean isAssignmentDoc;

    /**
     * cờ kiểm tra bước có chức năng ký số hay không (nội bộ)
     */
    @Column(name = "is_signature_doc")
    private Boolean isSignatureDoc;

    /**
     * cờ kiểm tra bước có chức năng xin ý kiến không (nội bộ)
     */
    @Column(name = "is_consult_doc")
    private Boolean isConsultDoc;

    /**
     * cờ kiểm tra bước có chức năng soạn giấy phép không (nội bộ)
     */
    @Column(name = "is_prepare_license_doc")
    private Boolean isPrepareLicenseDoc;

    /**
     * cờ kiểm tra bước có chức năng xem giấy phép hay không (nội bộ)
     */
    @Column(name = "is_view_license_doc")
    private Boolean isViewLicenseDoc;

    /**
     * cờ kiểm tra bước có chức năng từ chối yêu cầu điều chỉnh/thu hồi giấy phép hay không (nội bộ) chỉ có trong quy trình điều chỉnh/thu hồi giấy phép
     */
    @Column(name = "is_refuse_request_er_license_doc")
    private Boolean isRefuseRequestERLicenseDoc;

    /**
     * thời hạn xử lý (null là ko có thời hạn)
     */
    @Column(name = "deadline_time")
    private Double deadlineTime;

    /**
     * cờ đánh dấu bước có phải là bước cuối của quy trình hay không
     */
    @Column(name = "is_final_step")
    private Boolean isFinalStep;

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

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_step__user_in_steps",
        joinColumns = @JoinColumn(name = "step_id"),
        inverseJoinColumns = @JoinColumn(name = "user_in_steps_id")
    )
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private Set<User> userInSteps = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public Step id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Step name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public Step code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Boolean getIsRefuseNswDoc() {
        return this.isRefuseNswDoc;
    }

    public Step isRefuseNswDoc(Boolean isRefuseNswDoc) {
        this.setIsRefuseNswDoc(isRefuseNswDoc);
        return this;
    }

    public void setIsRefuseNswDoc(Boolean isRefuseNswDoc) {
        this.isRefuseNswDoc = isRefuseNswDoc;
    }

    public Boolean getIsRequestEditNswDoc() {
        return this.isRequestEditNswDoc;
    }

    public Step isRequestEditNswDoc(Boolean isRequestEditNswDoc) {
        this.setIsRequestEditNswDoc(isRequestEditNswDoc);
        return this;
    }

    public void setIsRequestEditNswDoc(Boolean isRequestEditNswDoc) {
        this.isRequestEditNswDoc = isRequestEditNswDoc;
    }

    public Boolean getIsReceiveNswDoc() {
        return this.isReceiveNswDoc;
    }

    public Step isReceiveNswDoc(Boolean isReceiveNswDoc) {
        this.setIsReceiveNswDoc(isReceiveNswDoc);
        return this;
    }

    public void setIsReceiveNswDoc(Boolean isReceiveNswDoc) {
        this.isReceiveNswDoc = isReceiveNswDoc;
    }

    public Boolean getIsLicensingNswDoc() {
        return this.isLicensingNswDoc;
    }

    public Step isLicensingNswDoc(Boolean isLicensingNswDoc) {
        this.setIsLicensingNswDoc(isLicensingNswDoc);
        return this;
    }

    public void setIsLicensingNswDoc(Boolean isLicensingNswDoc) {
        this.isLicensingNswDoc = isLicensingNswDoc;
    }

    public Boolean getIsEditLicenseNswDoc() {
        return this.isEditLicenseNswDoc;
    }

    public Step isEditLicenseNswDoc(Boolean isEditLicenseNswDoc) {
        this.setIsEditLicenseNswDoc(isEditLicenseNswDoc);
        return this;
    }

    public void setIsEditLicenseNswDoc(Boolean isEditLicenseNswDoc) {
        this.isEditLicenseNswDoc = isEditLicenseNswDoc;
    }

    public Boolean getIsRetrieveLicenseNswDoc() {
        return this.isRetrieveLicenseNswDoc;
    }

    public Step isRetrieveLicenseNswDoc(Boolean isRetrieveLicenseNswDoc) {
        this.setIsRetrieveLicenseNswDoc(isRetrieveLicenseNswDoc);
        return this;
    }

    public void setIsRetrieveLicenseNswDoc(Boolean isRetrieveLicenseNswDoc) {
        this.isRetrieveLicenseNswDoc = isRetrieveLicenseNswDoc;
    }

    public Boolean getIsRefuseDoc() {
        return this.isRefuseDoc;
    }

    public Step isRefuseDoc(Boolean isRefuseDoc) {
        this.setIsRefuseDoc(isRefuseDoc);
        return this;
    }

    public void setIsRefuseDoc(Boolean isRefuseDoc) {
        this.isRefuseDoc = isRefuseDoc;
    }

    public Boolean getIsGiveBackDoc() {
        return this.isGiveBackDoc;
    }

    public Step isGiveBackDoc(Boolean isGiveBackDoc) {
        this.setIsGiveBackDoc(isGiveBackDoc);
        return this;
    }

    public void setIsGiveBackDoc(Boolean isGiveBackDoc) {
        this.isGiveBackDoc = isGiveBackDoc;
    }

    public Boolean getIsAcceptDoc() {
        return this.isAcceptDoc;
    }

    public Step isAcceptDoc(Boolean isAcceptDoc) {
        this.setIsAcceptDoc(isAcceptDoc);
        return this;
    }

    public void setIsAcceptDoc(Boolean isAcceptDoc) {
        this.isAcceptDoc = isAcceptDoc;
    }

    public Boolean getIsAssignmentDoc() {
        return this.isAssignmentDoc;
    }

    public Step isAssignmentDoc(Boolean isAssignmentDoc) {
        this.setIsAssignmentDoc(isAssignmentDoc);
        return this;
    }

    public void setIsAssignmentDoc(Boolean isAssignmentDoc) {
        this.isAssignmentDoc = isAssignmentDoc;
    }

    public Boolean getIsSignatureDoc() {
        return this.isSignatureDoc;
    }

    public Step isSignatureDoc(Boolean isSignatureDoc) {
        this.setIsSignatureDoc(isSignatureDoc);
        return this;
    }

    public void setIsSignatureDoc(Boolean isSignatureDoc) {
        this.isSignatureDoc = isSignatureDoc;
    }

    public Boolean getIsConsultDoc() {
        return this.isConsultDoc;
    }

    public Step isConsultDoc(Boolean isConsultDoc) {
        this.setIsConsultDoc(isConsultDoc);
        return this;
    }

    public void setIsConsultDoc(Boolean isConsultDoc) {
        this.isConsultDoc = isConsultDoc;
    }

    public Boolean getIsPrepareLicenseDoc() {
        return this.isPrepareLicenseDoc;
    }

    public Step isPrepareLicenseDoc(Boolean isPrepareLicenseDoc) {
        this.setIsPrepareLicenseDoc(isPrepareLicenseDoc);
        return this;
    }

    public void setIsPrepareLicenseDoc(Boolean isPrepareLicenseDoc) {
        this.isPrepareLicenseDoc = isPrepareLicenseDoc;
    }

    public Boolean getIsViewLicenseDoc() {
        return this.isViewLicenseDoc;
    }

    public Step isViewLicenseDoc(Boolean isViewLicenseDoc) {
        this.setIsViewLicenseDoc(isViewLicenseDoc);
        return this;
    }

    public void setIsViewLicenseDoc(Boolean isViewLicenseDoc) {
        this.isViewLicenseDoc = isViewLicenseDoc;
    }

    public Boolean getIsRefuseRequestERLicenseDoc() {
        return this.isRefuseRequestERLicenseDoc;
    }

    public Step isRefuseRequestERLicenseDoc(Boolean isRefuseRequestERLicenseDoc) {
        this.setIsRefuseRequestERLicenseDoc(isRefuseRequestERLicenseDoc);
        return this;
    }

    public void setIsRefuseRequestERLicenseDoc(Boolean isRefuseRequestERLicenseDoc) {
        this.isRefuseRequestERLicenseDoc = isRefuseRequestERLicenseDoc;
    }

    public Double getDeadlineTime() {
        return this.deadlineTime;
    }

    public Step deadlineTime(Double deadlineTime) {
        this.setDeadlineTime(deadlineTime);
        return this;
    }

    public void setDeadlineTime(Double deadlineTime) {
        this.deadlineTime = deadlineTime;
    }

    public Boolean getIsFinalStep() {
        return this.isFinalStep;
    }

    public Step isFinalStep(Boolean isFinalStep) {
        this.setIsFinalStep(isFinalStep);
        return this;
    }

    public void setIsFinalStep(Boolean isFinalStep) {
        this.isFinalStep = isFinalStep;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public Step createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public Step createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Step modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public Step modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public Step isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public Step deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public Step deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public Step isActivated(Boolean isActivated) {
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

    public Step created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public Step modified(User user) {
        this.setModified(user);
        return this;
    }

    public User getDeleted() {
        return this.deleted;
    }

    public void setDeleted(User user) {
        this.deleted = user;
    }

    public Step deleted(User user) {
        this.setDeleted(user);
        return this;
    }

    public Set<User> getUserInSteps() {
        return this.userInSteps;
    }

    public void setUserInSteps(Set<User> users) {
        this.userInSteps = users;
    }

    public Step userInSteps(Set<User> users) {
        this.setUserInSteps(users);
        return this;
    }

    public Step addUserInSteps(User user) {
        this.userInSteps.add(user);
        return this;
    }

    public Step removeUserInSteps(User user) {
        this.userInSteps.remove(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Step)) {
            return false;
        }
        return getId() != null && getId().equals(((Step) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Step{" +
            "id=" + getId() +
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
            "}";
    }
}
