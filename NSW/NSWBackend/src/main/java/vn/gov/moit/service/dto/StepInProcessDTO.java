package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.StepInProcess} entity.
 */
@Schema(description = "bước trong quy trình (clone lại dữ liệu của bước)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StepInProcessDTO implements Serializable {

    private UUID id;

    private String name;

    private String code;

    @Schema(description = "số thứ tự của bước trong quy trình")
    private Integer sttInProcess;

    @Schema(description = "cờ kiểm tra bước có chức năng từ chối hồ sơ hay không (giao tiếp với NSW)")
    private Boolean isRefuseNswDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusRefuseNswDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdRefuseNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng yêu cầu bổ sung thông tin hồ sơ hay không (giao tiếp với NSW)")
    private Boolean isRequestEditNswDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusRequestEditNswDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdRequestEditNswDoc;

    @Schema(description = "tên trạng thái khi NSW sửa bổ sung theo yêu cầu của BCT")
    private String statusEditAsRequiredNswDoc;

    @Schema(description = "id trạng thái khi NSW sửa bổ sung theo yêu cầu của BCT")
    private UUID statusIdEditAsRequiredNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng tiếp nhận hồ sơ hay không (giao tiếp với NSW)")
    private Boolean isReceiveNswDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusReceiveNswDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdReceiveNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng cấp giấy phép hay không (giao tiếp với NSW)")
    private Boolean isLicensingNswDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusLicensingNswDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdLicensingNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng chỉnh sửa giấy phép hay không (giao tiếp với NSW)")
    private Boolean isEditLicenseNswDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusEditLicenseNswDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdEditLicenseNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng thu hồi giấy phép hay không (giao tiếp với NSW)")
    private Boolean isRetrieveLicenseNswDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusRetrieveLicenseNswDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdRetrieveLicenseNswDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng từ chối hay không (nội bộ)")
    private Boolean isRefuseDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusRefuseDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdRefuseDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng trả lại hay không (nội bộ)")
    private Boolean isGiveBackDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusGiveBackDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdGiveBackDoc;

    @Schema(description = "stt bước trở về khi thực hiện trả lại")
    private Integer sttStepGiveBackDoc;
    @Schema(description = "cờ kiểm tra bước có chức năng đồng ý hay không (nội bộ)")
    private Boolean isAcceptDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusAcceptDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdAcceptDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng phê duyệt hay không (nội bộ) (luồng điều chỉnh/thu hồi kết quả)")
    private Boolean isApproveDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusApproveDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdApproveDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng phân công hay không (nội bộ)")
    private Boolean isAssignmentDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusAssignmentDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdAssignmentDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng ký số hay không (nội bộ)")
    private Boolean isSignatureDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusSignatureDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdSignatureDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng xin ý kiến không (nội bộ)")
    private Boolean isConsultDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusConsultDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdConsultDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng soạn giấy phép không (nội bộ)")
    private Boolean isPrepareLicenseDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusPrepareLicenseDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdPrepareLicenseDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng xem giấy phép hay không (nội bộ)")
    private Boolean isViewLicenseDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusViewLicenseDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdViewLicenseDoc;

    @Schema(
        description = "cờ kiểm tra bước có chức năng từ chối yêu cầu điều chỉnh/thu hồi giấy phép hay không (nội bộ) chỉ có trong quy trình điều chỉnh/thu hồi giấy phép"
    )
    private Boolean isRefuseRequestERLicenseDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusRefuseRequestERLicenseDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdRefuseRequestERLicenseDoc;

    @Schema(description = "cờ kiểm tra bước có chức năng kết xuất file công văn gửi cho C04(BCA) hay không")
    private Boolean isExportCVC04 = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusExportCVC04;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdExportCVC04;

    @Schema(description = "id người ký công văn gửi cho C04(BCA)")
    private UUID signUserIdExportCVC04;

    @Schema(description = "tên người ký công văn gửi cho C04(BCA)")
    private String signNameExportCVC04;

    @Schema(description = "chức danh ký công văn gửi cho C04(BCA)")
    private String signRankExportCVC04;

    @Schema(description = "quyền hạn ký công văn gửi cho C04(BCA)")
    private String signDeligateExportCVC04;

    @Schema(
        description = "cờ kiểm tra bước có chức năng thu hồi hồ sơ hay không (người xử lý bước này có thể thu hồi hồ sơ sau khi xử lý hay không)"
    )
    private Boolean isRecallDoc = false;

    @Schema(description = "tên trạng thái khi bấm nút")
    private String statusRecallDoc;

    @Schema(description = "id trạng thái khi bấm nút")
    private UUID statusIdRecallDoc;

    @Schema(
        description = "cờ kiểm tra xem hồ bước có chức năng xử lý yêu cầu sửa đổi bổ sung hay không (nếu có sẽ có full chức năng 'đồng ý', 'chuyển tiếp', 'từ chối' | nếu ko sẽ có các chức năng 'chuyển tiếp', 'từ chối')"
    )
    private Boolean isHandleNswRequestEdit = false;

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

    private ProcessDTO process;

    private UserDTO defaultUser;

    private UserGroupDTO userGroup;

    private Set<UserDTO> userInSteps = new HashSet<>();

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

    public Integer getSttInProcess() {
        return sttInProcess;
    }

    public void setSttInProcess(Integer sttInProcess) {
        this.sttInProcess = sttInProcess;
    }

    public Boolean getIsRefuseNswDoc() {
        return isRefuseNswDoc;
    }

    public void setIsRefuseNswDoc(Boolean isRefuseNswDoc) {
        this.isRefuseNswDoc = isRefuseNswDoc;
    }

    public String getStatusRefuseNswDoc() {
        return statusRefuseNswDoc;
    }

    public void setStatusRefuseNswDoc(String statusRefuseNswDoc) {
        this.statusRefuseNswDoc = statusRefuseNswDoc;
    }

    public UUID getStatusIdRefuseNswDoc() {
        return statusIdRefuseNswDoc;
    }

    public void setStatusIdRefuseNswDoc(UUID statusIdRefuseNswDoc) {
        this.statusIdRefuseNswDoc = statusIdRefuseNswDoc;
    }

    public Boolean getIsRequestEditNswDoc() {
        return isRequestEditNswDoc;
    }

    public void setIsRequestEditNswDoc(Boolean isRequestEditNswDoc) {
        this.isRequestEditNswDoc = isRequestEditNswDoc;
    }

    public String getStatusRequestEditNswDoc() {
        return statusRequestEditNswDoc;
    }

    public void setStatusRequestEditNswDoc(String statusRequestEditNswDoc) {
        this.statusRequestEditNswDoc = statusRequestEditNswDoc;
    }

    public UUID getStatusIdRequestEditNswDoc() {
        return statusIdRequestEditNswDoc;
    }

    public void setStatusIdRequestEditNswDoc(UUID statusIdRequestEditNswDoc) {
        this.statusIdRequestEditNswDoc = statusIdRequestEditNswDoc;
    }

    public String getStatusEditAsRequiredNswDoc() {
        return statusEditAsRequiredNswDoc;
    }

    public void setStatusEditAsRequiredNswDoc(String statusEditAsRequiredNswDoc) {
        this.statusEditAsRequiredNswDoc = statusEditAsRequiredNswDoc;
    }

    public UUID getStatusIdEditAsRequiredNswDoc() {
        return statusIdEditAsRequiredNswDoc;
    }

    public void setStatusIdEditAsRequiredNswDoc(UUID statusIdEditAsRequiredNswDoc) {
        this.statusIdEditAsRequiredNswDoc = statusIdEditAsRequiredNswDoc;
    }

    public Boolean getIsReceiveNswDoc() {
        return isReceiveNswDoc;
    }

    public void setIsReceiveNswDoc(Boolean isReceiveNswDoc) {
        this.isReceiveNswDoc = isReceiveNswDoc;
    }

    public String getStatusReceiveNswDoc() {
        return statusReceiveNswDoc;
    }

    public void setStatusReceiveNswDoc(String statusReceiveNswDoc) {
        this.statusReceiveNswDoc = statusReceiveNswDoc;
    }

    public UUID getStatusIdReceiveNswDoc() {
        return statusIdReceiveNswDoc;
    }

    public void setStatusIdReceiveNswDoc(UUID statusIdReceiveNswDoc) {
        this.statusIdReceiveNswDoc = statusIdReceiveNswDoc;
    }

    public Boolean getIsLicensingNswDoc() {
        return isLicensingNswDoc;
    }

    public void setIsLicensingNswDoc(Boolean isLicensingNswDoc) {
        this.isLicensingNswDoc = isLicensingNswDoc;
    }

    public String getStatusLicensingNswDoc() {
        return statusLicensingNswDoc;
    }

    public void setStatusLicensingNswDoc(String statusLicensingNswDoc) {
        this.statusLicensingNswDoc = statusLicensingNswDoc;
    }

    public UUID getStatusIdLicensingNswDoc() {
        return statusIdLicensingNswDoc;
    }

    public void setStatusIdLicensingNswDoc(UUID statusIdLicensingNswDoc) {
        this.statusIdLicensingNswDoc = statusIdLicensingNswDoc;
    }

    public Boolean getIsEditLicenseNswDoc() {
        return isEditLicenseNswDoc;
    }

    public void setIsEditLicenseNswDoc(Boolean isEditLicenseNswDoc) {
        this.isEditLicenseNswDoc = isEditLicenseNswDoc;
    }

    public String getStatusEditLicenseNswDoc() {
        return statusEditLicenseNswDoc;
    }

    public void setStatusEditLicenseNswDoc(String statusEditLicenseNswDoc) {
        this.statusEditLicenseNswDoc = statusEditLicenseNswDoc;
    }

    public UUID getStatusIdEditLicenseNswDoc() {
        return statusIdEditLicenseNswDoc;
    }

    public void setStatusIdEditLicenseNswDoc(UUID statusIdEditLicenseNswDoc) {
        this.statusIdEditLicenseNswDoc = statusIdEditLicenseNswDoc;
    }

    public Boolean getIsRetrieveLicenseNswDoc() {
        return isRetrieveLicenseNswDoc;
    }

    public void setIsRetrieveLicenseNswDoc(Boolean isRetrieveLicenseNswDoc) {
        this.isRetrieveLicenseNswDoc = isRetrieveLicenseNswDoc;
    }

    public String getStatusRetrieveLicenseNswDoc() {
        return statusRetrieveLicenseNswDoc;
    }

    public void setStatusRetrieveLicenseNswDoc(String statusRetrieveLicenseNswDoc) {
        this.statusRetrieveLicenseNswDoc = statusRetrieveLicenseNswDoc;
    }

    public UUID getStatusIdRetrieveLicenseNswDoc() {
        return statusIdRetrieveLicenseNswDoc;
    }

    public void setStatusIdRetrieveLicenseNswDoc(UUID statusIdRetrieveLicenseNswDoc) {
        this.statusIdRetrieveLicenseNswDoc = statusIdRetrieveLicenseNswDoc;
    }

    public Boolean getIsRefuseDoc() {
        return isRefuseDoc;
    }

    public void setIsRefuseDoc(Boolean isRefuseDoc) {
        this.isRefuseDoc = isRefuseDoc;
    }

    public String getStatusRefuseDoc() {
        return statusRefuseDoc;
    }

    public void setStatusRefuseDoc(String statusRefuseDoc) {
        this.statusRefuseDoc = statusRefuseDoc;
    }

    public UUID getStatusIdRefuseDoc() {
        return statusIdRefuseDoc;
    }

    public void setStatusIdRefuseDoc(UUID statusIdRefuseDoc) {
        this.statusIdRefuseDoc = statusIdRefuseDoc;
    }

    public Boolean getIsGiveBackDoc() {
        return isGiveBackDoc;
    }

    public void setIsGiveBackDoc(Boolean isGiveBackDoc) {
        this.isGiveBackDoc = isGiveBackDoc;
    }

    public String getStatusGiveBackDoc() {
        return statusGiveBackDoc;
    }

    public void setStatusGiveBackDoc(String statusGiveBackDoc) {
        this.statusGiveBackDoc = statusGiveBackDoc;
    }

    public UUID getStatusIdGiveBackDoc() {
        return statusIdGiveBackDoc;
    }

    public void setStatusIdGiveBackDoc(UUID statusIdGiveBackDoc) {
        this.statusIdGiveBackDoc = statusIdGiveBackDoc;
    }

    public Integer getSttStepGiveBackDoc() {
        return sttStepGiveBackDoc;
    }

    public void setSttStepGiveBackDoc(Integer sttStepGiveBackDoc) {
        this.sttStepGiveBackDoc = sttStepGiveBackDoc;
    }

    public Boolean getIsAcceptDoc() {
        return isAcceptDoc;
    }

    public void setIsAcceptDoc(Boolean isAcceptDoc) {
        this.isAcceptDoc = isAcceptDoc;
    }

    public String getStatusAcceptDoc() {
        return statusAcceptDoc;
    }

    public void setStatusAcceptDoc(String statusAcceptDoc) {
        this.statusAcceptDoc = statusAcceptDoc;
    }

    public UUID getStatusIdAcceptDoc() {
        return statusIdAcceptDoc;
    }

    public void setStatusIdAcceptDoc(UUID statusIdAcceptDoc) {
        this.statusIdAcceptDoc = statusIdAcceptDoc;
    }

    public Boolean getIsApproveDoc() {
        return isApproveDoc;
    }

    public void setIsApproveDoc(Boolean isApproveDoc) {
        this.isApproveDoc = isApproveDoc;
    }

    public String getStatusApproveDoc() {
        return statusApproveDoc;
    }

    public void setStatusApproveDoc(String statusApproveDoc) {
        this.statusApproveDoc = statusApproveDoc;
    }

    public UUID getStatusIdApproveDoc() {
        return statusIdApproveDoc;
    }

    public void setStatusIdApproveDoc(UUID statusIdApproveDoc) {
        this.statusIdApproveDoc = statusIdApproveDoc;
    }

    public Boolean getIsAssignmentDoc() {
        return isAssignmentDoc;
    }

    public void setIsAssignmentDoc(Boolean isAssignmentDoc) {
        this.isAssignmentDoc = isAssignmentDoc;
    }

    public String getStatusAssignmentDoc() {
        return statusAssignmentDoc;
    }

    public void setStatusAssignmentDoc(String statusAssignmentDoc) {
        this.statusAssignmentDoc = statusAssignmentDoc;
    }

    public UUID getStatusIdAssignmentDoc() {
        return statusIdAssignmentDoc;
    }

    public void setStatusIdAssignmentDoc(UUID statusIdAssignmentDoc) {
        this.statusIdAssignmentDoc = statusIdAssignmentDoc;
    }

    public Boolean getIsSignatureDoc() {
        return isSignatureDoc;
    }

    public void setIsSignatureDoc(Boolean isSignatureDoc) {
        this.isSignatureDoc = isSignatureDoc;
    }

    public String getStatusSignatureDoc() {
        return statusSignatureDoc;
    }

    public void setStatusSignatureDoc(String statusSignatureDoc) {
        this.statusSignatureDoc = statusSignatureDoc;
    }

    public UUID getStatusIdSignatureDoc() {
        return statusIdSignatureDoc;
    }

    public void setStatusIdSignatureDoc(UUID statusIdSignatureDoc) {
        this.statusIdSignatureDoc = statusIdSignatureDoc;
    }

    public Boolean getIsConsultDoc() {
        return isConsultDoc;
    }

    public void setIsConsultDoc(Boolean isConsultDoc) {
        this.isConsultDoc = isConsultDoc;
    }

    public String getStatusConsultDoc() {
        return statusConsultDoc;
    }

    public void setStatusConsultDoc(String statusConsultDoc) {
        this.statusConsultDoc = statusConsultDoc;
    }

    public UUID getStatusIdConsultDoc() {
        return statusIdConsultDoc;
    }

    public void setStatusIdConsultDoc(UUID statusIdConsultDoc) {
        this.statusIdConsultDoc = statusIdConsultDoc;
    }

    public Boolean getIsPrepareLicenseDoc() {
        return isPrepareLicenseDoc;
    }

    public void setIsPrepareLicenseDoc(Boolean isPrepareLicenseDoc) {
        this.isPrepareLicenseDoc = isPrepareLicenseDoc;
    }

    public String getStatusPrepareLicenseDoc() {
        return statusPrepareLicenseDoc;
    }

    public void setStatusPrepareLicenseDoc(String statusPrepareLicenseDoc) {
        this.statusPrepareLicenseDoc = statusPrepareLicenseDoc;
    }

    public UUID getStatusIdPrepareLicenseDoc() {
        return statusIdPrepareLicenseDoc;
    }

    public void setStatusIdPrepareLicenseDoc(UUID statusIdPrepareLicenseDoc) {
        this.statusIdPrepareLicenseDoc = statusIdPrepareLicenseDoc;
    }

    public Boolean getIsViewLicenseDoc() {
        return isViewLicenseDoc;
    }

    public void setIsViewLicenseDoc(Boolean isViewLicenseDoc) {
        this.isViewLicenseDoc = isViewLicenseDoc;
    }

    public String getStatusViewLicenseDoc() {
        return statusViewLicenseDoc;
    }

    public void setStatusViewLicenseDoc(String statusViewLicenseDoc) {
        this.statusViewLicenseDoc = statusViewLicenseDoc;
    }

    public UUID getStatusIdViewLicenseDoc() {
        return statusIdViewLicenseDoc;
    }

    public void setStatusIdViewLicenseDoc(UUID statusIdViewLicenseDoc) {
        this.statusIdViewLicenseDoc = statusIdViewLicenseDoc;
    }

    public Boolean getIsRefuseRequestERLicenseDoc() {
        return isRefuseRequestERLicenseDoc;
    }

    public void setIsRefuseRequestERLicenseDoc(Boolean isRefuseRequestERLicenseDoc) {
        this.isRefuseRequestERLicenseDoc = isRefuseRequestERLicenseDoc;
    }

    public String getStatusRefuseRequestERLicenseDoc() {
        return statusRefuseRequestERLicenseDoc;
    }

    public void setStatusRefuseRequestERLicenseDoc(String statusRefuseRequestERLicenseDoc) {
        this.statusRefuseRequestERLicenseDoc = statusRefuseRequestERLicenseDoc;
    }

    public UUID getStatusIdRefuseRequestERLicenseDoc() {
        return statusIdRefuseRequestERLicenseDoc;
    }

    public void setStatusIdRefuseRequestERLicenseDoc(UUID statusIdRefuseRequestERLicenseDoc) {
        this.statusIdRefuseRequestERLicenseDoc = statusIdRefuseRequestERLicenseDoc;
    }

    public Boolean getIsExportCVC04() {
        return isExportCVC04;
    }

    public void setIsExportCVC04(Boolean isExportCVC04) {
        this.isExportCVC04 = isExportCVC04;
    }

    public String getStatusExportCVC04() {
        return statusExportCVC04;
    }

    public void setStatusExportCVC04(String statusExportCVC04) {
        this.statusExportCVC04 = statusExportCVC04;
    }

    public UUID getStatusIdExportCVC04() {
        return statusIdExportCVC04;
    }

    public void setStatusIdExportCVC04(UUID statusIdExportCVC04) {
        this.statusIdExportCVC04 = statusIdExportCVC04;
    }

    public UUID getSignUserIdExportCVC04() {
        return signUserIdExportCVC04;
    }

    public void setSignUserIdExportCVC04(UUID signUserIdExportCVC04) {
        this.signUserIdExportCVC04 = signUserIdExportCVC04;
    }

    public String getSignNameExportCVC04() {
        return signNameExportCVC04;
    }

    public void setSignNameExportCVC04(String signNameExportCVC04) {
        this.signNameExportCVC04 = signNameExportCVC04;
    }

    public String getSignRankExportCVC04() {
        return signRankExportCVC04;
    }

    public void setSignRankExportCVC04(String signRankExportCVC04) {
        this.signRankExportCVC04 = signRankExportCVC04;
    }

    public String getSignDeligateExportCVC04() {
        return signDeligateExportCVC04;
    }

    public void setSignDeligateExportCVC04(String signDeligateExportCVC04) {
        this.signDeligateExportCVC04 = signDeligateExportCVC04;
    }

    public Boolean getIsRecallDoc() {
        return isRecallDoc;
    }

    public void setIsRecallDoc(Boolean isRecallDoc) {
        this.isRecallDoc = isRecallDoc;
    }

    public String getStatusRecallDoc() {
        return statusRecallDoc;
    }

    public void setStatusRecallDoc(String statusRecallDoc) {
        this.statusRecallDoc = statusRecallDoc;
    }

    public UUID getStatusIdRecallDoc() {
        return statusIdRecallDoc;
    }

    public void setStatusIdRecallDoc(UUID statusIdRecallDoc) {
        this.statusIdRecallDoc = statusIdRecallDoc;
    }

    public Boolean getIsHandleNswRequestEdit() {
        return isHandleNswRequestEdit;
    }

    public void setIsHandleNswRequestEdit(Boolean isHandleNswRequestEdit) {
        this.isHandleNswRequestEdit = isHandleNswRequestEdit;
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

    public ProcessDTO getProcess() {
        return process;
    }

    public void setProcess(ProcessDTO process) {
        this.process = process;
    }

    public UserDTO getDefaultUser() {
        return defaultUser;
    }

    public void setDefaultUser(UserDTO defaultUser) {
        this.defaultUser = defaultUser;
    }

    public UserGroupDTO getUserGroup() {
        return userGroup;
    }

    public void setUserGroup(UserGroupDTO userGroup) {
        this.userGroup = userGroup;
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
        if (!(o instanceof StepInProcessDTO)) {
            return false;
        }

        StepInProcessDTO stepInProcessDTO = (StepInProcessDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, stepInProcessDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StepInProcessDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", sttInProcess=" + getSttInProcess() +
            ", isRefuseNswDoc='" + getIsRefuseNswDoc() + "'" +
            ", statusRefuseNswDoc='" + getStatusRefuseNswDoc() + "'" +
            ", statusIdRefuseNswDoc='" + getStatusIdRefuseNswDoc() + "'" +
            ", isRequestEditNswDoc='" + getIsRequestEditNswDoc() + "'" +
            ", statusRequestEditNswDoc='" + getStatusRequestEditNswDoc() + "'" +
            ", statusIdRequestEditNswDoc='" + getStatusIdRequestEditNswDoc() + "'" +
            ", statusEditAsRequiredNswDoc='" + getStatusEditAsRequiredNswDoc() + "'" +
            ", statusIdEditAsRequiredNswDoc='" + getStatusIdEditAsRequiredNswDoc() + "'" +
            ", isReceiveNswDoc='" + getIsReceiveNswDoc() + "'" +
            ", statusReceiveNswDoc='" + getStatusReceiveNswDoc() + "'" +
            ", statusIdReceiveNswDoc='" + getStatusIdReceiveNswDoc() + "'" +
            ", isLicensingNswDoc='" + getIsLicensingNswDoc() + "'" +
            ", statusLicensingNswDoc='" + getStatusLicensingNswDoc() + "'" +
            ", statusIdLicensingNswDoc='" + getStatusIdLicensingNswDoc() + "'" +
            ", isEditLicenseNswDoc='" + getIsEditLicenseNswDoc() + "'" +
            ", statusEditLicenseNswDoc='" + getStatusEditLicenseNswDoc() + "'" +
            ", statusIdEditLicenseNswDoc='" + getStatusIdEditLicenseNswDoc() + "'" +
            ", isRetrieveLicenseNswDoc='" + getIsRetrieveLicenseNswDoc() + "'" +
            ", statusRetrieveLicenseNswDoc='" + getStatusRetrieveLicenseNswDoc() + "'" +
            ", statusIdRetrieveLicenseNswDoc='" + getStatusIdRetrieveLicenseNswDoc() + "'" +
            ", isRefuseDoc='" + getIsRefuseDoc() + "'" +
            ", statusRefuseDoc='" + getStatusRefuseDoc() + "'" +
            ", statusIdRefuseDoc='" + getStatusIdRefuseDoc() + "'" +
            ", isGiveBackDoc='" + getIsGiveBackDoc() + "'" +
            ", statusGiveBackDoc='" + getStatusGiveBackDoc() + "'" +
            ", statusIdGiveBackDoc='" + getStatusIdGiveBackDoc() + "'" +
            ", sttStepGiveBackDoc=" + getSttStepGiveBackDoc() +
            ", isAcceptDoc='" + getIsAcceptDoc() + "'" +
            ", statusAcceptDoc='" + getStatusAcceptDoc() + "'" +
            ", statusIdAcceptDoc='" + getStatusIdAcceptDoc() + "'" +
            ", isApproveDoc='" + getIsApproveDoc() + "'" +
            ", statusApproveDoc='" + getStatusApproveDoc() + "'" +
            ", statusIdApproveDoc='" + getStatusIdApproveDoc() + "'" +
            ", isAssignmentDoc='" + getIsAssignmentDoc() + "'" +
            ", statusAssignmentDoc='" + getStatusAssignmentDoc() + "'" +
            ", statusIdAssignmentDoc='" + getStatusIdAssignmentDoc() + "'" +
            ", isSignatureDoc='" + getIsSignatureDoc() + "'" +
            ", statusSignatureDoc='" + getStatusSignatureDoc() + "'" +
            ", statusIdSignatureDoc='" + getStatusIdSignatureDoc() + "'" +
            ", isConsultDoc='" + getIsConsultDoc() + "'" +
            ", statusConsultDoc='" + getStatusConsultDoc() + "'" +
            ", statusIdConsultDoc='" + getStatusIdConsultDoc() + "'" +
            ", isPrepareLicenseDoc='" + getIsPrepareLicenseDoc() + "'" +
            ", statusPrepareLicenseDoc='" + getStatusPrepareLicenseDoc() + "'" +
            ", statusIdPrepareLicenseDoc='" + getStatusIdPrepareLicenseDoc() + "'" +
            ", isViewLicenseDoc='" + getIsViewLicenseDoc() + "'" +
            ", statusViewLicenseDoc='" + getStatusViewLicenseDoc() + "'" +
            ", statusIdViewLicenseDoc='" + getStatusIdViewLicenseDoc() + "'" +
            ", isRefuseRequestERLicenseDoc='" + getIsRefuseRequestERLicenseDoc() + "'" +
            ", statusRefuseRequestERLicenseDoc='" + getStatusRefuseRequestERLicenseDoc() + "'" +
            ", statusIdRefuseRequestERLicenseDoc='" + getStatusIdRefuseRequestERLicenseDoc() + "'" +
            ", isExportCVC04='" + getIsExportCVC04() + "'" +
            ", statusExportCVC04='" + getStatusExportCVC04() + "'" +
            ", statusIdExportCVC04='" + getStatusIdExportCVC04() + "'" +
            ", signUserIdExportCVC04='" + getSignUserIdExportCVC04() + "'" +
            ", signNameExportCVC04='" + getSignNameExportCVC04() + "'" +
            ", signRankExportCVC04='" + getSignRankExportCVC04() + "'" +
            ", signDeligateExportCVC04='" + getSignDeligateExportCVC04() + "'" +
            ", isRecallDoc='" + getIsRecallDoc() + "'" +
            ", statusRecallDoc='" + getStatusRecallDoc() + "'" +
            ", statusIdRecallDoc='" + getStatusIdRecallDoc() + "'" +
            ", isHandleNswRequestEdit='" + getIsHandleNswRequestEdit() + "'" +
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
            ", process=" + getProcess() +
            ", defaultUser=" + getDefaultUser() +
            ", userGroup=" + getUserGroup() +
            ", userInSteps=" + getUserInSteps() +
            "}";
    }
}
