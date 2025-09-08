package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import vn.gov.moit.config.converter.StringListConverter;

/**
 * bước trong quy trình (clone lại dữ liệu của bước)
 */
@Entity
@Table(name = "step_in_process")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StepInProcess implements Serializable {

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
     * số thứ tự của bước trong quy trình
     */
    @Column(name = "stt_in_process")
    private Integer sttInProcess;

    /**
     * cờ kiểm tra bước có chức năng từ chối hồ sơ hay không (giao tiếp với NSW)
     */
    @Column(name = "is_refuse_nsw_doc")
    private Boolean isRefuseNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_refuse_nsw_doc")
    private String statusRefuseNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_refuse_nsw_doc")
    private UUID statusIdRefuseNswDoc;

    /**
     * cờ kiểm tra bước có chức năng yêu cầu bổ sung thông tin hồ sơ hay không (giao tiếp với NSW)
     */
    @Column(name = "is_request_edit_nsw_doc")
    private Boolean isRequestEditNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_request_edit_nsw_doc")
    private String statusRequestEditNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_request_edit_nsw_doc")
    private UUID statusIdRequestEditNswDoc;

    /**
     * tên trạng thái khi NSW sửa bổ sung theo yêu cầu của BCT
     */
    @Column(name = "status_edit_as_required_nsw_doc")
    private String statusEditAsRequiredNswDoc;

    /**
     * id trạng thái khi NSW sửa bổ sung theo yêu cầu của BCT
     */
    @Column(name = "status_id_edit_as_required_nsw_doc")
    private UUID statusIdEditAsRequiredNswDoc;

    /**
     * thứ tự của bước cần quay về khi doanh nghiệp hoàn thành việc bổ sung
     */
    @Column(name = "stt_return_step_after_edit_nsw_doc")
    private Integer sttReturnStepAfterEditNswDoc;

    /**
     * cờ kiểm tra bước có chức năng tiếp nhận hồ sơ hay không (giao tiếp với NSW)
     */
    @Column(name = "is_receive_nsw_doc")
    private Boolean isReceiveNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_receive_nsw_doc")
    private String statusReceiveNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_receive_nsw_doc")
    private UUID statusIdReceiveNswDoc;

    /**
     * cờ kiểm tra bước có chức năng cấp giấy phép hay không (giao tiếp với NSW)
     */
    @Column(name = "is_licensing_nsw_doc")
    private Boolean isLicensingNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_licensing_nsw_doc")
    private String statusLicensingNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_licensing_nsw_doc")
    private UUID statusIdLicensingNswDoc;

    /**
     * cờ kiểm tra bước có chức năng chỉnh sửa giấy phép hay không (giao tiếp với NSW)
     */
    @Column(name = "is_edit_license_nsw_doc")
    private Boolean isEditLicenseNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_edit_license_nsw_doc")
    private String statusEditLicenseNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_edit_license_nsw_doc")
    private UUID statusIdEditLicenseNswDoc;

    /**
     * cờ kiểm tra bước có chức năng thu hồi giấy phép hay không (giao tiếp với NSW)
     */
    @Column(name = "is_retrieve_license_nsw_doc")
    private Boolean isRetrieveLicenseNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_retrieve_license_nsw_doc")
    private String statusRetrieveLicenseNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_retrieve_license_nsw_doc")
    private UUID statusIdRetrieveLicenseNswDoc;

    /**
     * cờ kiểm tra bước có chức năng xác nhận thanh toán thay không (giao tiếp với NSW)
     */
    @Column(name = "is_confirm_payment_nsw_doc")
    private Boolean isConfirmPaymentNswDoc;

    /**
     * tên trạng thái khi bấm nút: xác nhận thanh toán
     */
    @Column(name = "status_confirm_payment_nsw_doc")
    private String statusConfirmPaymentNswDoc;

    /**
     * id trạng thái khi bấm nút: xác nhận thanh toán
     */
    @Column(name = "status_id_confirm_payment_nsw_doc")
    private UUID statusIdConfirmPaymentNswDoc;

    /**
     * tên trạng thái khi bấm nút: không xác nhận thanh toán
     */
    @Column(name = "status_reject_payment_nsw_doc")
    private String statusRejectPaymentNswDoc;

    /**
     * tên trạng thái khi bấm nút: từ chối thanh toán
     */
    @Column(name = "status_id_reject_payment_nsw_doc")
    private UUID statusIdRejectPaymentNswDoc;

    /**
     * cờ kiểm tra bước có chức năng gửi kết quả (giao tiếp với NSW)
     */
    @Column(name = "is_send_result_nsw_doc")
    private Boolean isSendResultNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_send_result_nsw_doc")
    private String statusSendResultNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_send_result_nsw_doc")
    private UUID statusIdSendResultNswDoc;

    /**
     * cờ kiểm tra bước có chức năng từ chối hay không (nội bộ)
     */
    @Column(name = "is_refuse_doc")
    private Boolean isRefuseDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_refuse_doc")
    private String statusRefuseDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_refuse_doc")
    private UUID statusIdRefuseDoc;

    /**
     * cờ kiểm tra bước có chức năng trả lại hay không (nội bộ)
     */
    @Column(name = "is_give_back_doc")
    private Boolean isGiveBackDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_give_back_doc")
    private String statusGiveBackDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_give_back_doc")
    private UUID statusIdGiveBackDoc;

    /**
     * stt bước trở về khi thực hiện trả lại
     */
    @Column(name = "stt_step_give_back_doc")
    private Integer sttStepGiveBackDoc;

    /**
     * cờ kiểm tra bước có chức năng đồng ý hay không (nội bộ)
     */
    @Column(name = "is_accept_doc")
    private Boolean isAcceptDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_accept_doc")
    private String statusAcceptDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_accept_doc")
    private UUID statusIdAcceptDoc;

    /**
     * cờ kiểm tra bước có chức năng phê duyệt hay không (nội bộ) (luồng điều chỉnh/thu hồi kết quả)
     */
    @Column(name = "is_approve_doc")
    private Boolean isApproveDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_approve_doc")
    private String statusApproveDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_approve_doc")
    private UUID statusIdApproveDoc;

    /**
     * cờ kiểm tra bước có chức năng phân công hay không (nội bộ)
     */
    @Column(name = "is_assignment_doc")
    private Boolean isAssignmentDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_assignment_doc")
    private String statusAssignmentDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_assignment_doc")
    private UUID statusIdAssignmentDoc;

    /**
     * cờ kiểm tra bước có chức năng ký số hay không (nội bộ)
     */
    @Column(name = "is_signature_doc")
    private Boolean isSignatureDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_signature_doc")
    private String statusSignatureDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_signature_doc")
    private UUID statusIdSignatureDoc;

    /**
     * cờ kiểm tra bước có chức năng xin ý kiến không (nội bộ)
     */
    @Column(name = "is_consult_doc")
    private Boolean isConsultDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_consult_doc")
    private String statusConsultDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_consult_doc")
    private UUID statusIdConsultDoc;

    /**
     * cờ kiểm tra bước có chức năng soạn giấy phép không (nội bộ)
     */
    @Column(name = "is_prepare_license_doc")
    private Boolean isPrepareLicenseDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_prepare_license_doc")
    private String statusPrepareLicenseDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_prepare_license_doc")
    private UUID statusIdPrepareLicenseDoc;

    /**
     * cờ kiểm tra bước có chức năng xem giấy phép hay không (nội bộ)
     */
    @Column(name = "is_view_license_doc")
    private Boolean isViewLicenseDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_view_license_doc")
    private String statusViewLicenseDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_view_license_doc")
    private UUID statusIdViewLicenseDoc;

    /**
     * cờ kiểm tra bước có chức năng từ chối yêu cầu điều chỉnh/thu hồi giấy phép hay không (nội bộ) chỉ có trong quy trình điều chỉnh/thu hồi giấy phép
     */
    @Column(name = "is_refuse_request_er_license_doc")
    private Boolean isRefuseRequestERLicenseDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_refuse_request_er_license_doc")
    private String statusRefuseRequestERLicenseDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_refuse_request_er_license_doc")
    private UUID statusIdRefuseRequestERLicenseDoc;

    /**
     * cờ kiểm tra xem bước có chức năng tạo văn bản hay không (nội bộ)
     */
    @Column(name = "is_drafting_doc")
    private Boolean isDraftingDoc;

    /**
     * danh sách mã các mẫu văn bản cho phép tạo (lưu dạng JSON, VD: [\"BM-01\", \"BM-02\", \"BM-03\"])
     */
    @Size(max = 500)
    @Column(name = "allow_drafting_doc_codes", length = 500)
    @Convert(converter = StringListConverter.class)
    private List<String> allowDraftingDocCodes;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_drafting_doc")
    private String statusDraftingDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_drafting_doc")
    private UUID statusIdDraftingDoc;

    /**
     * cờ kiểm tra xem bước có chức năng thẩm định hồ sơ hay không
     */
    @Column(name = "is_appraise_doc")
    private Boolean isAppraiseDoc;

    /**
     * tên trạng thái khi thẩm định Đạt
     */
    @Column(name = "status_appraise_doc_pass")
    private String statusAppraiseDocPass;

    /**
     * id trạng thái khi thẩm định Đạt
     */
    @Column(name = "status_id_appraise_doc_pass")
    private UUID statusIdAppraiseDocPass;

    /**
     * tên trạng thái khi thẩm định Không Đạt
     */
    @Column(name = "status_appraise_doc_fail")
    private String statusAppraiseDocFail;

    /**
     * id trạng thái khi thẩm định Không Đạt
     */
    @Column(name = "status_id_appraise_doc_fail")
    private UUID statusIdAppraiseDocFail;

    /**
     * cờ kiểm tra bước có chức năng phê duyệt thẩm xét hay không (nội bộ)
     */
    @Column(name = "is_approve_appraise_doc")
    private Boolean isApproveAppraiseDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_approve_appraise_doc")
    private String statusApproveAppraiseDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_approve_appraise_doc")
    private UUID statusIdApproveAppraiseDoc;

    /**
     * stt bước trở về khi thực hiện trả lại
     */
    @Column(name = "stt_step_approve_appraise_doc")
    private Integer sttStepApproveAppraiseDoc;

    /**
     * cờ kiểm tra xem bước có chức năng chia sẻ hồ sơ hay không (nội bộ)
     */
    @Column(name = "is_share_doc")
    private Boolean isShareDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_share_doc")
    private String statusShareDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_share_doc")
    private UUID statusIdShareDoc;

    /**
     * cờ kiểm tra bước có chức năng kết xuất file công văn gửi cho C04(BCA) hay không
     */
    @Column(name = "is_export_cvc_04")
    private Boolean isExportCVC04;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_export_cvc_04")
    private String statusExportCVC04;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_export_cvc_04")
    private UUID statusIdExportCVC04;

    /**
     * id người ký công văn gửi cho C04(BCA)
     */
    @Column(name = "sign_user_id_export_cvc_04")
    private UUID signUserIdExportCVC04;

    /**
     * tên người ký công văn gửi cho C04(BCA)
     */
    @Column(name = "sign_name_export_cvc_04")
    private String signNameExportCVC04;

    /**
     * chức danh ký công văn gửi cho C04(BCA)
     */
    @Column(name = "sign_rank_export_cvc_04")
    private String signRankExportCVC04;

    /**
     * quyền hạn ký công văn gửi cho C04(BCA)
     */
    @Column(name = "sign_deligate_export_cvc_04")
    private String signDeligateExportCVC04;

    /**
     * cờ kiểm tra bước có chức năng thu hồi hồ sơ hay không (người xử lý bước này có thể thu hồi hồ sơ sau khi xử lý hay không)
     */
    @Column(name = "is_recall_doc")
    private Boolean isRecallDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_recall_doc")
    private String statusRecallDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_recall_doc")
    private UUID statusIdRecallDoc;

    /**
     * cờ kiểm tra xem hồ bước có chức năng xử lý yêu cầu sửa đổi bổ sung hay không (nếu có sẽ có full chức năng 'đồng ý', 'chuyển tiếp', 'từ chối' | nếu ko sẽ có các chức năng 'chuyển tiếp', 'từ chối')
     */
    @Column(name = "is_handle_nsw_request_edit")
    private Boolean isHandleNswRequestEdit;

    /**
     * cờ kiểm tra xem những người ở bước hiện tại có quyền chỉ định lại người xử lý hồ sơ hay không
     */
    @Column(name = "is_delegate_processer")
    private Boolean isDelegateProcesser;

    /**
     * thời hạn xử lý (null là ko có thời hạn)
     */
    @Column(name = "deadline_time")
    private Double deadlineTime;

    /**
     * cờ đánh dấu bước có cấu hình xử lý rẽ nhánh hay không
     */
    @Column(name = "is_has_branching")
    private Boolean isHasBranching;

    /**
     * nếu là bước rẽ nhánh sẽ lưu thêm ID của bước mà bước hiện tại thuộc quy trình rẽ nhánh
     */
    @Column(name = "root_step_id")
    private UUID rootStepId;

    /**
     * nếu là bước rẽ nhánh lưu thông tin là xử lý cho hồ sơ thẩm định false hay pass (true: Hồ Sơ Đạt || False: Hồ Sơ Không Đạt)
     */
    @Column(name = "is_doc_pass")
    private Boolean isDocPass;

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

    /**
     * cờ kiểm tra bước có chức năng yêu cầu khắc phục hồ sơ hay không (giao tiếp với NSW)
     */
    @Column(name = "is_remedy_request_nsw_doc")
    private Boolean isRemedyRequestNswDoc;

    /**
     * tên trạng thái khi bấm nút
     */
    @Column(name = "status_remedy_request_nsw_doc")
    private String statusRemedyRequestNswDoc;

    /**
     * id trạng thái khi bấm nút
     */
    @Column(name = "status_id_remedy_request_nsw_doc")
    private UUID statusIdRemedyRequestNswDoc;

    /**
     * tên trạng thái khi NSW sửa khắc phục theo yêu cầu của BCT
     */
    @Column(name = "status_edit_as_remedy_nsw_doc")
    private String statusEditAsRemedyNswDoc;

    /**
     * id trạng thái khi NSW sửa khắc phục theo yêu cầu của BCT
     */
    @Column(name = "status_id_edit_as_remedy_nsw_doc")
    private UUID statusIdEditAsRemedyNswDoc;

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
    private Process process;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User defaultUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted", "users", "processes", "processDocs" }, allowSetters = true)
    private UserGroup userGroup;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rel_step_in_process__user_in_steps",
        joinColumns = @JoinColumn(name = "step_in_process_id"),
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

    public StepInProcess id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public StepInProcess name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public StepInProcess code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getSttInProcess() {
        return this.sttInProcess;
    }

    public StepInProcess sttInProcess(Integer sttInProcess) {
        this.setSttInProcess(sttInProcess);
        return this;
    }

    public void setSttInProcess(Integer sttInProcess) {
        this.sttInProcess = sttInProcess;
    }

    public Boolean getIsRefuseNswDoc() {
        return this.isRefuseNswDoc;
    }

    public StepInProcess isRefuseNswDoc(Boolean isRefuseNswDoc) {
        this.setIsRefuseNswDoc(isRefuseNswDoc);
        return this;
    }

    public void setIsRefuseNswDoc(Boolean isRefuseNswDoc) {
        this.isRefuseNswDoc = isRefuseNswDoc;
    }

    public String getStatusRefuseNswDoc() {
        return this.statusRefuseNswDoc;
    }

    public StepInProcess statusRefuseNswDoc(String statusRefuseNswDoc) {
        this.setStatusRefuseNswDoc(statusRefuseNswDoc);
        return this;
    }

    public void setStatusRefuseNswDoc(String statusRefuseNswDoc) {
        this.statusRefuseNswDoc = statusRefuseNswDoc;
    }

    public UUID getStatusIdRefuseNswDoc() {
        return this.statusIdRefuseNswDoc;
    }

    public StepInProcess statusIdRefuseNswDoc(UUID statusIdRefuseNswDoc) {
        this.setStatusIdRefuseNswDoc(statusIdRefuseNswDoc);
        return this;
    }

    public void setStatusIdRefuseNswDoc(UUID statusIdRefuseNswDoc) {
        this.statusIdRefuseNswDoc = statusIdRefuseNswDoc;
    }

    public Boolean getIsRequestEditNswDoc() {
        return this.isRequestEditNswDoc;
    }

    public StepInProcess isRequestEditNswDoc(Boolean isRequestEditNswDoc) {
        this.setIsRequestEditNswDoc(isRequestEditNswDoc);
        return this;
    }

    public void setIsRequestEditNswDoc(Boolean isRequestEditNswDoc) {
        this.isRequestEditNswDoc = isRequestEditNswDoc;
    }

    public String getStatusRequestEditNswDoc() {
        return this.statusRequestEditNswDoc;
    }

    public StepInProcess statusRequestEditNswDoc(String statusRequestEditNswDoc) {
        this.setStatusRequestEditNswDoc(statusRequestEditNswDoc);
        return this;
    }

    public void setStatusRequestEditNswDoc(String statusRequestEditNswDoc) {
        this.statusRequestEditNswDoc = statusRequestEditNswDoc;
    }

    public UUID getStatusIdRequestEditNswDoc() {
        return this.statusIdRequestEditNswDoc;
    }

    public StepInProcess statusIdRequestEditNswDoc(UUID statusIdRequestEditNswDoc) {
        this.setStatusIdRequestEditNswDoc(statusIdRequestEditNswDoc);
        return this;
    }

    public void setStatusIdRequestEditNswDoc(UUID statusIdRequestEditNswDoc) {
        this.statusIdRequestEditNswDoc = statusIdRequestEditNswDoc;
    }

    public String getStatusEditAsRequiredNswDoc() {
        return this.statusEditAsRequiredNswDoc;
    }

    public StepInProcess statusEditAsRequiredNswDoc(String statusEditAsRequiredNswDoc) {
        this.setStatusEditAsRequiredNswDoc(statusEditAsRequiredNswDoc);
        return this;
    }

    public void setStatusEditAsRequiredNswDoc(String statusEditAsRequiredNswDoc) {
        this.statusEditAsRequiredNswDoc = statusEditAsRequiredNswDoc;
    }

    public UUID getStatusIdEditAsRequiredNswDoc() {
        return this.statusIdEditAsRequiredNswDoc;
    }

    public StepInProcess statusIdEditAsRequiredNswDoc(UUID statusIdEditAsRequiredNswDoc) {
        this.setStatusIdEditAsRequiredNswDoc(statusIdEditAsRequiredNswDoc);
        return this;
    }

    public void setStatusIdEditAsRequiredNswDoc(UUID statusIdEditAsRequiredNswDoc) {
        this.statusIdEditAsRequiredNswDoc = statusIdEditAsRequiredNswDoc;
    }

    public Integer getSttReturnStepAfterEditNswDoc() {
        return this.sttReturnStepAfterEditNswDoc;
    }

    public StepInProcess sttReturnStepAfterEditNswDoc(Integer sttReturnStepAfterEditNswDoc) {
        this.setSttReturnStepAfterEditNswDoc(sttReturnStepAfterEditNswDoc);
        return this;
    }

    public void setSttReturnStepAfterEditNswDoc(Integer sttReturnStepAfterEditNswDoc) {
        this.sttReturnStepAfterEditNswDoc = sttReturnStepAfterEditNswDoc;
    }

    public Boolean getIsReceiveNswDoc() {
        return this.isReceiveNswDoc;
    }

    public StepInProcess isReceiveNswDoc(Boolean isReceiveNswDoc) {
        this.setIsReceiveNswDoc(isReceiveNswDoc);
        return this;
    }

    public void setIsReceiveNswDoc(Boolean isReceiveNswDoc) {
        this.isReceiveNswDoc = isReceiveNswDoc;
    }

    public String getStatusReceiveNswDoc() {
        return this.statusReceiveNswDoc;
    }

    public StepInProcess statusReceiveNswDoc(String statusReceiveNswDoc) {
        this.setStatusReceiveNswDoc(statusReceiveNswDoc);
        return this;
    }

    public void setStatusReceiveNswDoc(String statusReceiveNswDoc) {
        this.statusReceiveNswDoc = statusReceiveNswDoc;
    }

    public UUID getStatusIdReceiveNswDoc() {
        return this.statusIdReceiveNswDoc;
    }

    public StepInProcess statusIdReceiveNswDoc(UUID statusIdReceiveNswDoc) {
        this.setStatusIdReceiveNswDoc(statusIdReceiveNswDoc);
        return this;
    }

    public void setStatusIdReceiveNswDoc(UUID statusIdReceiveNswDoc) {
        this.statusIdReceiveNswDoc = statusIdReceiveNswDoc;
    }

    public Boolean getIsLicensingNswDoc() {
        return this.isLicensingNswDoc;
    }

    public StepInProcess isLicensingNswDoc(Boolean isLicensingNswDoc) {
        this.setIsLicensingNswDoc(isLicensingNswDoc);
        return this;
    }

    public void setIsLicensingNswDoc(Boolean isLicensingNswDoc) {
        this.isLicensingNswDoc = isLicensingNswDoc;
    }

    public String getStatusLicensingNswDoc() {
        return this.statusLicensingNswDoc;
    }

    public StepInProcess statusLicensingNswDoc(String statusLicensingNswDoc) {
        this.setStatusLicensingNswDoc(statusLicensingNswDoc);
        return this;
    }

    public void setStatusLicensingNswDoc(String statusLicensingNswDoc) {
        this.statusLicensingNswDoc = statusLicensingNswDoc;
    }

    public UUID getStatusIdLicensingNswDoc() {
        return this.statusIdLicensingNswDoc;
    }

    public StepInProcess statusIdLicensingNswDoc(UUID statusIdLicensingNswDoc) {
        this.setStatusIdLicensingNswDoc(statusIdLicensingNswDoc);
        return this;
    }

    public void setStatusIdLicensingNswDoc(UUID statusIdLicensingNswDoc) {
        this.statusIdLicensingNswDoc = statusIdLicensingNswDoc;
    }

    public Boolean getIsEditLicenseNswDoc() {
        return this.isEditLicenseNswDoc;
    }

    public StepInProcess isEditLicenseNswDoc(Boolean isEditLicenseNswDoc) {
        this.setIsEditLicenseNswDoc(isEditLicenseNswDoc);
        return this;
    }

    public void setIsEditLicenseNswDoc(Boolean isEditLicenseNswDoc) {
        this.isEditLicenseNswDoc = isEditLicenseNswDoc;
    }

    public String getStatusEditLicenseNswDoc() {
        return this.statusEditLicenseNswDoc;
    }

    public StepInProcess statusEditLicenseNswDoc(String statusEditLicenseNswDoc) {
        this.setStatusEditLicenseNswDoc(statusEditLicenseNswDoc);
        return this;
    }

    public void setStatusEditLicenseNswDoc(String statusEditLicenseNswDoc) {
        this.statusEditLicenseNswDoc = statusEditLicenseNswDoc;
    }

    public UUID getStatusIdEditLicenseNswDoc() {
        return this.statusIdEditLicenseNswDoc;
    }

    public StepInProcess statusIdEditLicenseNswDoc(UUID statusIdEditLicenseNswDoc) {
        this.setStatusIdEditLicenseNswDoc(statusIdEditLicenseNswDoc);
        return this;
    }

    public void setStatusIdEditLicenseNswDoc(UUID statusIdEditLicenseNswDoc) {
        this.statusIdEditLicenseNswDoc = statusIdEditLicenseNswDoc;
    }

    public Boolean getIsRetrieveLicenseNswDoc() {
        return this.isRetrieveLicenseNswDoc;
    }

    public StepInProcess isRetrieveLicenseNswDoc(Boolean isRetrieveLicenseNswDoc) {
        this.setIsRetrieveLicenseNswDoc(isRetrieveLicenseNswDoc);
        return this;
    }

    public void setIsRetrieveLicenseNswDoc(Boolean isRetrieveLicenseNswDoc) {
        this.isRetrieveLicenseNswDoc = isRetrieveLicenseNswDoc;
    }

    public String getStatusRetrieveLicenseNswDoc() {
        return this.statusRetrieveLicenseNswDoc;
    }

    public StepInProcess statusRetrieveLicenseNswDoc(String statusRetrieveLicenseNswDoc) {
        this.setStatusRetrieveLicenseNswDoc(statusRetrieveLicenseNswDoc);
        return this;
    }

    public void setStatusRetrieveLicenseNswDoc(String statusRetrieveLicenseNswDoc) {
        this.statusRetrieveLicenseNswDoc = statusRetrieveLicenseNswDoc;
    }

    public UUID getStatusIdRetrieveLicenseNswDoc() {
        return this.statusIdRetrieveLicenseNswDoc;
    }

    public StepInProcess statusIdRetrieveLicenseNswDoc(UUID statusIdRetrieveLicenseNswDoc) {
        this.setStatusIdRetrieveLicenseNswDoc(statusIdRetrieveLicenseNswDoc);
        return this;
    }

    public void setStatusIdRetrieveLicenseNswDoc(UUID statusIdRetrieveLicenseNswDoc) {
        this.statusIdRetrieveLicenseNswDoc = statusIdRetrieveLicenseNswDoc;
    }

    public Boolean getIsConfirmPaymentNswDoc() {
        return this.isConfirmPaymentNswDoc;
    }

    public StepInProcess isConfirmPaymentNswDoc(Boolean isConfirmPaymentNswDoc) {
        this.setIsConfirmPaymentNswDoc(isConfirmPaymentNswDoc);
        return this;
    }

    public void setIsConfirmPaymentNswDoc(Boolean isConfirmPaymentNswDoc) {
        this.isConfirmPaymentNswDoc = isConfirmPaymentNswDoc;
    }

    public String getStatusConfirmPaymentNswDoc() {
        return this.statusConfirmPaymentNswDoc;
    }

    public StepInProcess statusConfirmPaymentNswDoc(String statusConfirmPaymentNswDoc) {
        this.setStatusConfirmPaymentNswDoc(statusConfirmPaymentNswDoc);
        return this;
    }

    public void setStatusConfirmPaymentNswDoc(String statusConfirmPaymentNswDoc) {
        this.statusConfirmPaymentNswDoc = statusConfirmPaymentNswDoc;
    }

    public UUID getStatusIdConfirmPaymentNswDoc() {
        return this.statusIdConfirmPaymentNswDoc;
    }

    public StepInProcess statusIdConfirmPaymentNswDoc(UUID statusIdConfirmPaymentNswDoc) {
        this.setStatusIdConfirmPaymentNswDoc(statusIdConfirmPaymentNswDoc);
        return this;
    }

    public void setStatusIdConfirmPaymentNswDoc(UUID statusIdConfirmPaymentNswDoc) {
        this.statusIdConfirmPaymentNswDoc = statusIdConfirmPaymentNswDoc;
    }

    public String getStatusRejectPaymentNswDoc() {
        return this.statusRejectPaymentNswDoc;
    }

    public StepInProcess statusRejectPaymentNswDoc(String statusRejectPaymentNswDoc) {
        this.setStatusRejectPaymentNswDoc(statusRejectPaymentNswDoc);
        return this;
    }

    public void setStatusRejectPaymentNswDoc(String statusRejectPaymentNswDoc) {
        this.statusRejectPaymentNswDoc = statusRejectPaymentNswDoc;
    }

    public UUID getStatusIdRejectPaymentNswDoc() {
        return this.statusIdRejectPaymentNswDoc;
    }

    public StepInProcess statusIdRejectPaymentNswDoc(UUID statusIdRejectPaymentNswDoc) {
        this.setStatusIdRejectPaymentNswDoc(statusIdRejectPaymentNswDoc);
        return this;
    }

    public void setStatusIdRejectPaymentNswDoc(UUID statusIdRejectPaymentNswDoc) {
        this.statusIdRejectPaymentNswDoc = statusIdRejectPaymentNswDoc;
    }

    public Boolean getIsSendResultNswDoc() {
        return this.isSendResultNswDoc;
    }

    public StepInProcess isSendResultNswDoc(Boolean isSendResultNswDoc) {
        this.setIsSendResultNswDoc(isSendResultNswDoc);
        return this;
    }

    public void setIsSendResultNswDoc(Boolean isSendResultNswDoc) {
        this.isSendResultNswDoc = isSendResultNswDoc;
    }

    public String getStatusSendResultNswDoc() {
        return this.statusSendResultNswDoc;
    }

    public StepInProcess statusSendResultNswDoc(String statusSendResultNswDoc) {
        this.setStatusSendResultNswDoc(statusSendResultNswDoc);
        return this;
    }

    public void setStatusSendResultNswDoc(String statusSendResultNswDoc) {
        this.statusSendResultNswDoc = statusSendResultNswDoc;
    }

    public UUID getStatusIdSendResultNswDoc() {
        return this.statusIdSendResultNswDoc;
    }

    public StepInProcess statusIdSendResultNswDoc(UUID statusIdSendResultNswDoc) {
        this.setStatusIdSendResultNswDoc(statusIdSendResultNswDoc);
        return this;
    }

    public void setStatusIdSendResultNswDoc(UUID statusIdSendResultNswDoc) {
        this.statusIdSendResultNswDoc = statusIdSendResultNswDoc;
    }

    public Boolean getIsRefuseDoc() {
        return this.isRefuseDoc;
    }

    public StepInProcess isRefuseDoc(Boolean isRefuseDoc) {
        this.setIsRefuseDoc(isRefuseDoc);
        return this;
    }

    public void setIsRefuseDoc(Boolean isRefuseDoc) {
        this.isRefuseDoc = isRefuseDoc;
    }

    public String getStatusRefuseDoc() {
        return this.statusRefuseDoc;
    }

    public StepInProcess statusRefuseDoc(String statusRefuseDoc) {
        this.setStatusRefuseDoc(statusRefuseDoc);
        return this;
    }

    public void setStatusRefuseDoc(String statusRefuseDoc) {
        this.statusRefuseDoc = statusRefuseDoc;
    }

    public UUID getStatusIdRefuseDoc() {
        return this.statusIdRefuseDoc;
    }

    public StepInProcess statusIdRefuseDoc(UUID statusIdRefuseDoc) {
        this.setStatusIdRefuseDoc(statusIdRefuseDoc);
        return this;
    }

    public void setStatusIdRefuseDoc(UUID statusIdRefuseDoc) {
        this.statusIdRefuseDoc = statusIdRefuseDoc;
    }

    public Boolean getIsGiveBackDoc() {
        return this.isGiveBackDoc;
    }

    public StepInProcess isGiveBackDoc(Boolean isGiveBackDoc) {
        this.setIsGiveBackDoc(isGiveBackDoc);
        return this;
    }

    public void setIsGiveBackDoc(Boolean isGiveBackDoc) {
        this.isGiveBackDoc = isGiveBackDoc;
    }

    public String getStatusGiveBackDoc() {
        return this.statusGiveBackDoc;
    }

    public StepInProcess statusGiveBackDoc(String statusGiveBackDoc) {
        this.setStatusGiveBackDoc(statusGiveBackDoc);
        return this;
    }

    public void setStatusGiveBackDoc(String statusGiveBackDoc) {
        this.statusGiveBackDoc = statusGiveBackDoc;
    }

    public UUID getStatusIdGiveBackDoc() {
        return this.statusIdGiveBackDoc;
    }

    public StepInProcess statusIdGiveBackDoc(UUID statusIdGiveBackDoc) {
        this.setStatusIdGiveBackDoc(statusIdGiveBackDoc);
        return this;
    }

    public void setStatusIdGiveBackDoc(UUID statusIdGiveBackDoc) {
        this.statusIdGiveBackDoc = statusIdGiveBackDoc;
    }

    public Integer getSttStepGiveBackDoc() {
        return this.sttStepGiveBackDoc;
    }

    public StepInProcess sttStepGiveBackDoc(Integer sttStepGiveBackDoc) {
        this.setSttStepGiveBackDoc(sttStepGiveBackDoc);
        return this;
    }

    public void setSttStepGiveBackDoc(Integer sttStepGiveBackDoc) {
        this.sttStepGiveBackDoc = sttStepGiveBackDoc;
    }

    public Boolean getIsAcceptDoc() {
        return this.isAcceptDoc;
    }

    public StepInProcess isAcceptDoc(Boolean isAcceptDoc) {
        this.setIsAcceptDoc(isAcceptDoc);
        return this;
    }

    public void setIsAcceptDoc(Boolean isAcceptDoc) {
        this.isAcceptDoc = isAcceptDoc;
    }

    public String getStatusAcceptDoc() {
        return this.statusAcceptDoc;
    }

    public StepInProcess statusAcceptDoc(String statusAcceptDoc) {
        this.setStatusAcceptDoc(statusAcceptDoc);
        return this;
    }

    public void setStatusAcceptDoc(String statusAcceptDoc) {
        this.statusAcceptDoc = statusAcceptDoc;
    }

    public UUID getStatusIdAcceptDoc() {
        return this.statusIdAcceptDoc;
    }

    public StepInProcess statusIdAcceptDoc(UUID statusIdAcceptDoc) {
        this.setStatusIdAcceptDoc(statusIdAcceptDoc);
        return this;
    }

    public void setStatusIdAcceptDoc(UUID statusIdAcceptDoc) {
        this.statusIdAcceptDoc = statusIdAcceptDoc;
    }

    public Boolean getIsApproveDoc() {
        return this.isApproveDoc;
    }

    public StepInProcess isApproveDoc(Boolean isApproveDoc) {
        this.setIsApproveDoc(isApproveDoc);
        return this;
    }

    public void setIsApproveDoc(Boolean isApproveDoc) {
        this.isApproveDoc = isApproveDoc;
    }

    public String getStatusApproveDoc() {
        return this.statusApproveDoc;
    }

    public StepInProcess statusApproveDoc(String statusApproveDoc) {
        this.setStatusApproveDoc(statusApproveDoc);
        return this;
    }

    public void setStatusApproveDoc(String statusApproveDoc) {
        this.statusApproveDoc = statusApproveDoc;
    }

    public UUID getStatusIdApproveDoc() {
        return this.statusIdApproveDoc;
    }

    public StepInProcess statusIdApproveDoc(UUID statusIdApproveDoc) {
        this.setStatusIdApproveDoc(statusIdApproveDoc);
        return this;
    }

    public void setStatusIdApproveDoc(UUID statusIdApproveDoc) {
        this.statusIdApproveDoc = statusIdApproveDoc;
    }

    public Boolean getIsAssignmentDoc() {
        return this.isAssignmentDoc;
    }

    public StepInProcess isAssignmentDoc(Boolean isAssignmentDoc) {
        this.setIsAssignmentDoc(isAssignmentDoc);
        return this;
    }

    public void setIsAssignmentDoc(Boolean isAssignmentDoc) {
        this.isAssignmentDoc = isAssignmentDoc;
    }

    public String getStatusAssignmentDoc() {
        return this.statusAssignmentDoc;
    }

    public StepInProcess statusAssignmentDoc(String statusAssignmentDoc) {
        this.setStatusAssignmentDoc(statusAssignmentDoc);
        return this;
    }

    public void setStatusAssignmentDoc(String statusAssignmentDoc) {
        this.statusAssignmentDoc = statusAssignmentDoc;
    }

    public UUID getStatusIdAssignmentDoc() {
        return this.statusIdAssignmentDoc;
    }

    public StepInProcess statusIdAssignmentDoc(UUID statusIdAssignmentDoc) {
        this.setStatusIdAssignmentDoc(statusIdAssignmentDoc);
        return this;
    }

    public void setStatusIdAssignmentDoc(UUID statusIdAssignmentDoc) {
        this.statusIdAssignmentDoc = statusIdAssignmentDoc;
    }

    public Boolean getIsSignatureDoc() {
        return this.isSignatureDoc;
    }

    public StepInProcess isSignatureDoc(Boolean isSignatureDoc) {
        this.setIsSignatureDoc(isSignatureDoc);
        return this;
    }

    public void setIsSignatureDoc(Boolean isSignatureDoc) {
        this.isSignatureDoc = isSignatureDoc;
    }

    public String getStatusSignatureDoc() {
        return this.statusSignatureDoc;
    }

    public StepInProcess statusSignatureDoc(String statusSignatureDoc) {
        this.setStatusSignatureDoc(statusSignatureDoc);
        return this;
    }

    public void setStatusSignatureDoc(String statusSignatureDoc) {
        this.statusSignatureDoc = statusSignatureDoc;
    }

    public UUID getStatusIdSignatureDoc() {
        return this.statusIdSignatureDoc;
    }

    public StepInProcess statusIdSignatureDoc(UUID statusIdSignatureDoc) {
        this.setStatusIdSignatureDoc(statusIdSignatureDoc);
        return this;
    }

    public void setStatusIdSignatureDoc(UUID statusIdSignatureDoc) {
        this.statusIdSignatureDoc = statusIdSignatureDoc;
    }

    public Boolean getIsConsultDoc() {
        return this.isConsultDoc;
    }

    public StepInProcess isConsultDoc(Boolean isConsultDoc) {
        this.setIsConsultDoc(isConsultDoc);
        return this;
    }

    public void setIsConsultDoc(Boolean isConsultDoc) {
        this.isConsultDoc = isConsultDoc;
    }

    public String getStatusConsultDoc() {
        return this.statusConsultDoc;
    }

    public StepInProcess statusConsultDoc(String statusConsultDoc) {
        this.setStatusConsultDoc(statusConsultDoc);
        return this;
    }

    public void setStatusConsultDoc(String statusConsultDoc) {
        this.statusConsultDoc = statusConsultDoc;
    }

    public UUID getStatusIdConsultDoc() {
        return this.statusIdConsultDoc;
    }

    public StepInProcess statusIdConsultDoc(UUID statusIdConsultDoc) {
        this.setStatusIdConsultDoc(statusIdConsultDoc);
        return this;
    }

    public void setStatusIdConsultDoc(UUID statusIdConsultDoc) {
        this.statusIdConsultDoc = statusIdConsultDoc;
    }

    public Boolean getIsPrepareLicenseDoc() {
        return this.isPrepareLicenseDoc;
    }

    public StepInProcess isPrepareLicenseDoc(Boolean isPrepareLicenseDoc) {
        this.setIsPrepareLicenseDoc(isPrepareLicenseDoc);
        return this;
    }

    public void setIsPrepareLicenseDoc(Boolean isPrepareLicenseDoc) {
        this.isPrepareLicenseDoc = isPrepareLicenseDoc;
    }

    public String getStatusPrepareLicenseDoc() {
        return this.statusPrepareLicenseDoc;
    }

    public StepInProcess statusPrepareLicenseDoc(String statusPrepareLicenseDoc) {
        this.setStatusPrepareLicenseDoc(statusPrepareLicenseDoc);
        return this;
    }

    public void setStatusPrepareLicenseDoc(String statusPrepareLicenseDoc) {
        this.statusPrepareLicenseDoc = statusPrepareLicenseDoc;
    }

    public UUID getStatusIdPrepareLicenseDoc() {
        return this.statusIdPrepareLicenseDoc;
    }

    public StepInProcess statusIdPrepareLicenseDoc(UUID statusIdPrepareLicenseDoc) {
        this.setStatusIdPrepareLicenseDoc(statusIdPrepareLicenseDoc);
        return this;
    }

    public void setStatusIdPrepareLicenseDoc(UUID statusIdPrepareLicenseDoc) {
        this.statusIdPrepareLicenseDoc = statusIdPrepareLicenseDoc;
    }

    public Boolean getIsViewLicenseDoc() {
        return this.isViewLicenseDoc;
    }

    public StepInProcess isViewLicenseDoc(Boolean isViewLicenseDoc) {
        this.setIsViewLicenseDoc(isViewLicenseDoc);
        return this;
    }

    public void setIsViewLicenseDoc(Boolean isViewLicenseDoc) {
        this.isViewLicenseDoc = isViewLicenseDoc;
    }

    public String getStatusViewLicenseDoc() {
        return this.statusViewLicenseDoc;
    }

    public StepInProcess statusViewLicenseDoc(String statusViewLicenseDoc) {
        this.setStatusViewLicenseDoc(statusViewLicenseDoc);
        return this;
    }

    public void setStatusViewLicenseDoc(String statusViewLicenseDoc) {
        this.statusViewLicenseDoc = statusViewLicenseDoc;
    }

    public UUID getStatusIdViewLicenseDoc() {
        return this.statusIdViewLicenseDoc;
    }

    public StepInProcess statusIdViewLicenseDoc(UUID statusIdViewLicenseDoc) {
        this.setStatusIdViewLicenseDoc(statusIdViewLicenseDoc);
        return this;
    }

    public void setStatusIdViewLicenseDoc(UUID statusIdViewLicenseDoc) {
        this.statusIdViewLicenseDoc = statusIdViewLicenseDoc;
    }

    public Boolean getIsRefuseRequestERLicenseDoc() {
        return this.isRefuseRequestERLicenseDoc;
    }

    public StepInProcess isRefuseRequestERLicenseDoc(Boolean isRefuseRequestERLicenseDoc) {
        this.setIsRefuseRequestERLicenseDoc(isRefuseRequestERLicenseDoc);
        return this;
    }

    public void setIsRefuseRequestERLicenseDoc(Boolean isRefuseRequestERLicenseDoc) {
        this.isRefuseRequestERLicenseDoc = isRefuseRequestERLicenseDoc;
    }

    public String getStatusRefuseRequestERLicenseDoc() {
        return this.statusRefuseRequestERLicenseDoc;
    }

    public StepInProcess statusRefuseRequestERLicenseDoc(String statusRefuseRequestERLicenseDoc) {
        this.setStatusRefuseRequestERLicenseDoc(statusRefuseRequestERLicenseDoc);
        return this;
    }

    public void setStatusRefuseRequestERLicenseDoc(String statusRefuseRequestERLicenseDoc) {
        this.statusRefuseRequestERLicenseDoc = statusRefuseRequestERLicenseDoc;
    }

    public UUID getStatusIdRefuseRequestERLicenseDoc() {
        return this.statusIdRefuseRequestERLicenseDoc;
    }

    public StepInProcess statusIdRefuseRequestERLicenseDoc(UUID statusIdRefuseRequestERLicenseDoc) {
        this.setStatusIdRefuseRequestERLicenseDoc(statusIdRefuseRequestERLicenseDoc);
        return this;
    }

    public void setStatusIdRefuseRequestERLicenseDoc(UUID statusIdRefuseRequestERLicenseDoc) {
        this.statusIdRefuseRequestERLicenseDoc = statusIdRefuseRequestERLicenseDoc;
    }

    public Boolean getIsDraftingDoc() {
        return this.isDraftingDoc;
    }

    public StepInProcess isDraftingDoc(Boolean isDraftingDoc) {
        this.setIsDraftingDoc(isDraftingDoc);
        return this;
    }

    public void setIsDraftingDoc(Boolean isDraftingDoc) {
        this.isDraftingDoc = isDraftingDoc;
    }

    public List<String> getAllowDraftingDocCodes() {
        return this.allowDraftingDocCodes;
    }

    public StepInProcess allowDraftingDocCodes(List<String> allowDraftingDocCodes) {
        this.setAllowDraftingDocCodes(allowDraftingDocCodes);
        return this;
    }

    public void setAllowDraftingDocCodes(List<String> allowDraftingDocCodes) {
        this.allowDraftingDocCodes = allowDraftingDocCodes;
    }

    public String getStatusDraftingDoc() {
        return this.statusDraftingDoc;
    }

    public StepInProcess statusDraftingDoc(String statusDraftingDoc) {
        this.setStatusDraftingDoc(statusDraftingDoc);
        return this;
    }

    public void setStatusDraftingDoc(String statusDraftingDoc) {
        this.statusDraftingDoc = statusDraftingDoc;
    }

    public UUID getStatusIdDraftingDoc() {
        return this.statusIdDraftingDoc;
    }

    public StepInProcess statusIdDraftingDoc(UUID statusIdDraftingDoc) {
        this.setStatusIdDraftingDoc(statusIdDraftingDoc);
        return this;
    }

    public void setStatusIdDraftingDoc(UUID statusIdDraftingDoc) {
        this.statusIdDraftingDoc = statusIdDraftingDoc;
    }

    public Boolean getIsAppraiseDoc() {
        return this.isAppraiseDoc;
    }

    public StepInProcess isAppraiseDoc(Boolean isAppraiseDoc) {
        this.setIsAppraiseDoc(isAppraiseDoc);
        return this;
    }

    public void setIsAppraiseDoc(Boolean isAppraiseDoc) {
        this.isAppraiseDoc = isAppraiseDoc;
    }

    public String getStatusAppraiseDocPass() {
        return this.statusAppraiseDocPass;
    }

    public StepInProcess statusAppraiseDocPass(String statusAppraiseDocPass) {
        this.setStatusAppraiseDocPass(statusAppraiseDocPass);
        return this;
    }

    public void setStatusAppraiseDocPass(String statusAppraiseDocPass) {
        this.statusAppraiseDocPass = statusAppraiseDocPass;
    }

    public UUID getStatusIdAppraiseDocPass() {
        return this.statusIdAppraiseDocPass;
    }

    public StepInProcess statusIdAppraiseDocPass(UUID statusIdAppraiseDocPass) {
        this.setStatusIdAppraiseDocPass(statusIdAppraiseDocPass);
        return this;
    }

    public void setStatusIdAppraiseDocPass(UUID statusIdAppraiseDocPass) {
        this.statusIdAppraiseDocPass = statusIdAppraiseDocPass;
    }

    public String getStatusAppraiseDocFail() {
        return this.statusAppraiseDocFail;
    }

    public StepInProcess statusAppraiseDocFail(String statusAppraiseDocFail) {
        this.setStatusAppraiseDocFail(statusAppraiseDocFail);
        return this;
    }

    public void setStatusAppraiseDocFail(String statusAppraiseDocFail) {
        this.statusAppraiseDocFail = statusAppraiseDocFail;
    }

    public UUID getStatusIdAppraiseDocFail() {
        return this.statusIdAppraiseDocFail;
    }

    public StepInProcess statusIdAppraiseDocFail(UUID statusIdAppraiseDocFail) {
        this.setStatusIdAppraiseDocFail(statusIdAppraiseDocFail);
        return this;
    }

    public void setStatusIdAppraiseDocFail(UUID statusIdAppraiseDocFail) {
        this.statusIdAppraiseDocFail = statusIdAppraiseDocFail;
    }

    public Boolean getIsApproveAppraiseDoc() {
        return this.isApproveAppraiseDoc;
    }

    public StepInProcess isApproveAppraiseDoc(Boolean isApproveAppraiseDoc) {
        this.setIsApproveAppraiseDoc(isApproveAppraiseDoc);
        return this;
    }

    public void setIsApproveAppraiseDoc(Boolean isApproveAppraiseDoc) {
        this.isApproveAppraiseDoc = isApproveAppraiseDoc;
    }

    public String getStatusApproveAppraiseDoc() {
        return this.statusApproveAppraiseDoc;
    }

    public StepInProcess statusApproveAppraiseDoc(String statusApproveAppraiseDoc) {
        this.setStatusApproveAppraiseDoc(statusApproveAppraiseDoc);
        return this;
    }

    public void setStatusApproveAppraiseDoc(String statusApproveAppraiseDoc) {
        this.statusApproveAppraiseDoc = statusApproveAppraiseDoc;
    }

    public UUID getStatusIdApproveAppraiseDoc() {
        return this.statusIdApproveAppraiseDoc;
    }

    public StepInProcess statusIdApproveAppraiseDoc(UUID statusIdApproveAppraiseDoc) {
        this.setStatusIdApproveAppraiseDoc(statusIdApproveAppraiseDoc);
        return this;
    }

    public void setStatusIdApproveAppraiseDoc(UUID statusIdApproveAppraiseDoc) {
        this.statusIdApproveAppraiseDoc = statusIdApproveAppraiseDoc;
    }

    public Integer getSttStepApproveAppraiseDoc() {
        return this.sttStepApproveAppraiseDoc;
    }

    public StepInProcess sttStepApproveAppraiseDoc(Integer sttStepApproveAppraiseDoc) {
        this.setSttStepApproveAppraiseDoc(sttStepApproveAppraiseDoc);
        return this;
    }

    public void setSttStepApproveAppraiseDoc(Integer sttStepApproveAppraiseDoc) {
        this.sttStepApproveAppraiseDoc = sttStepApproveAppraiseDoc;
    }

    public Boolean getIsShareDoc() {
        return this.isShareDoc;
    }

    public StepInProcess isShareDoc(Boolean isShareDoc) {
        this.setIsShareDoc(isShareDoc);
        return this;
    }

    public void setIsShareDoc(Boolean isShareDoc) {
        this.isShareDoc = isShareDoc;
    }

    public String getStatusShareDoc() {
        return this.statusShareDoc;
    }

    public StepInProcess statusShareDoc(String statusShareDoc) {
        this.setStatusShareDoc(statusShareDoc);
        return this;
    }

    public void setStatusShareDoc(String statusShareDoc) {
        this.statusShareDoc = statusShareDoc;
    }

    public UUID getStatusIdShareDoc() {
        return this.statusIdShareDoc;
    }

    public StepInProcess statusIdShareDoc(UUID statusIdShareDoc) {
        this.setStatusIdShareDoc(statusIdShareDoc);
        return this;
    }

    public void setStatusIdShareDoc(UUID statusIdShareDoc) {
        this.statusIdShareDoc = statusIdShareDoc;
    }

    public Boolean getIsExportCVC04() {
        return this.isExportCVC04;
    }

    public StepInProcess isExportCVC04(Boolean isExportCVC04) {
        this.setIsExportCVC04(isExportCVC04);
        return this;
    }

    public void setIsExportCVC04(Boolean isExportCVC04) {
        this.isExportCVC04 = isExportCVC04;
    }

    public String getStatusExportCVC04() {
        return this.statusExportCVC04;
    }

    public StepInProcess statusExportCVC04(String statusExportCVC04) {
        this.setStatusExportCVC04(statusExportCVC04);
        return this;
    }

    public void setStatusExportCVC04(String statusExportCVC04) {
        this.statusExportCVC04 = statusExportCVC04;
    }

    public UUID getStatusIdExportCVC04() {
        return this.statusIdExportCVC04;
    }

    public StepInProcess statusIdExportCVC04(UUID statusIdExportCVC04) {
        this.setStatusIdExportCVC04(statusIdExportCVC04);
        return this;
    }

    public void setStatusIdExportCVC04(UUID statusIdExportCVC04) {
        this.statusIdExportCVC04 = statusIdExportCVC04;
    }

    public UUID getSignUserIdExportCVC04() {
        return this.signUserIdExportCVC04;
    }

    public StepInProcess signUserIdExportCVC04(UUID signUserIdExportCVC04) {
        this.setSignUserIdExportCVC04(signUserIdExportCVC04);
        return this;
    }

    public void setSignUserIdExportCVC04(UUID signUserIdExportCVC04) {
        this.signUserIdExportCVC04 = signUserIdExportCVC04;
    }

    public String getSignNameExportCVC04() {
        return this.signNameExportCVC04;
    }

    public StepInProcess signNameExportCVC04(String signNameExportCVC04) {
        this.setSignNameExportCVC04(signNameExportCVC04);
        return this;
    }

    public void setSignNameExportCVC04(String signNameExportCVC04) {
        this.signNameExportCVC04 = signNameExportCVC04;
    }

    public String getSignRankExportCVC04() {
        return this.signRankExportCVC04;
    }

    public StepInProcess signRankExportCVC04(String signRankExportCVC04) {
        this.setSignRankExportCVC04(signRankExportCVC04);
        return this;
    }

    public void setSignRankExportCVC04(String signRankExportCVC04) {
        this.signRankExportCVC04 = signRankExportCVC04;
    }

    public String getSignDeligateExportCVC04() {
        return this.signDeligateExportCVC04;
    }

    public StepInProcess signDeligateExportCVC04(String signDeligateExportCVC04) {
        this.setSignDeligateExportCVC04(signDeligateExportCVC04);
        return this;
    }

    public void setSignDeligateExportCVC04(String signDeligateExportCVC04) {
        this.signDeligateExportCVC04 = signDeligateExportCVC04;
    }

    public Boolean getIsRecallDoc() {
        return this.isRecallDoc;
    }

    public StepInProcess isRecallDoc(Boolean isRecallDoc) {
        this.setIsRecallDoc(isRecallDoc);
        return this;
    }

    public void setIsRecallDoc(Boolean isRecallDoc) {
        this.isRecallDoc = isRecallDoc;
    }

    public String getStatusRecallDoc() {
        return this.statusRecallDoc;
    }

    public StepInProcess statusRecallDoc(String statusRecallDoc) {
        this.setStatusRecallDoc(statusRecallDoc);
        return this;
    }

    public void setStatusRecallDoc(String statusRecallDoc) {
        this.statusRecallDoc = statusRecallDoc;
    }

    public UUID getStatusIdRecallDoc() {
        return this.statusIdRecallDoc;
    }

    public StepInProcess statusIdRecallDoc(UUID statusIdRecallDoc) {
        this.setStatusIdRecallDoc(statusIdRecallDoc);
        return this;
    }

    public void setStatusIdRecallDoc(UUID statusIdRecallDoc) {
        this.statusIdRecallDoc = statusIdRecallDoc;
    }

    public Boolean getIsHandleNswRequestEdit() {
        return this.isHandleNswRequestEdit;
    }

    public StepInProcess isHandleNswRequestEdit(Boolean isHandleNswRequestEdit) {
        this.setIsHandleNswRequestEdit(isHandleNswRequestEdit);
        return this;
    }

    public void setIsHandleNswRequestEdit(Boolean isHandleNswRequestEdit) {
        this.isHandleNswRequestEdit = isHandleNswRequestEdit;
    }

    public Boolean getIsDelegateProcesser() {
        return this.isDelegateProcesser;
    }

    public StepInProcess isDelegateProcesser(Boolean isDelegateProcesser) {
        this.setIsDelegateProcesser(isDelegateProcesser);
        return this;
    }

    public void setIsDelegateProcesser(Boolean isDelegateProcesser) {
        this.isDelegateProcesser = isDelegateProcesser;
    }

    public Double getDeadlineTime() {
        return this.deadlineTime;
    }

    public StepInProcess deadlineTime(Double deadlineTime) {
        this.setDeadlineTime(deadlineTime);
        return this;
    }

    public void setDeadlineTime(Double deadlineTime) {
        this.deadlineTime = deadlineTime;
    }

    public Boolean getIsHasBranching() {
        return this.isHasBranching;
    }

    public StepInProcess isHasBranching(Boolean isHasBranching) {
        this.setIsHasBranching(isHasBranching);
        return this;
    }

    public void setIsHasBranching(Boolean isHasBranching) {
        this.isHasBranching = isHasBranching;
    }

    public UUID getRootStepId() {
        return this.rootStepId;
    }

    public StepInProcess rootStepId(UUID rootStepId) {
        this.setRootStepId(rootStepId);
        return this;
    }

    public void setRootStepId(UUID rootStepId) {
        this.rootStepId = rootStepId;
    }

    public Boolean getIsDocPass() {
        return this.isDocPass;
    }

    public StepInProcess isDocPass(Boolean isDocPass) {
        this.setIsDocPass(isDocPass);
        return this;
    }

    public void setIsDocPass(Boolean isDocPass) {
        this.isDocPass = isDocPass;
    }

    public Boolean getIsFinalStep() {
        return this.isFinalStep;
    }

    public StepInProcess isFinalStep(Boolean isFinalStep) {
        this.setIsFinalStep(isFinalStep);
        return this;
    }

    public void setIsFinalStep(Boolean isFinalStep) {
        this.isFinalStep = isFinalStep;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public StepInProcess createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public StepInProcess createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public StepInProcess modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public StepInProcess modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public StepInProcess isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public StepInProcess deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public StepInProcess deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public StepInProcess isActivated(Boolean isActivated) {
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

    public StepInProcess created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public StepInProcess modified(User user) {
        this.setModified(user);
        return this;
    }

    public User getDeleted() {
        return this.deleted;
    }

    public void setDeleted(User user) {
        this.deleted = user;
    }

    public StepInProcess deleted(User user) {
        this.setDeleted(user);
        return this;
    }

    public Process getProcess() {
        return this.process;
    }

    public void setProcess(Process process) {
        this.process = process;
    }

    public StepInProcess process(Process process) {
        this.setProcess(process);
        return this;
    }

    public User getDefaultUser() {
        return this.defaultUser;
    }

    public void setDefaultUser(User user) {
        this.defaultUser = user;
    }

    public StepInProcess defaultUser(User user) {
        this.setDefaultUser(user);
        return this;
    }

    public UserGroup getUserGroup() {
        return this.userGroup;
    }

    public void setUserGroup(UserGroup userGroup) {
        this.userGroup = userGroup;
    }

    public StepInProcess userGroup(UserGroup userGroup) {
        this.setUserGroup(userGroup);
        return this;
    }

    public Set<User> getUserInSteps() {
        return this.userInSteps;
    }

    public void setUserInSteps(Set<User> users) {
        this.userInSteps = users;
    }

    public StepInProcess userInSteps(Set<User> users) {
        this.setUserInSteps(users);
        return this;
    }

    public StepInProcess addUserInSteps(User user) {
        this.userInSteps.add(user);
        return this;
    }

    public StepInProcess removeUserInSteps(User user) {
        this.userInSteps.remove(user);
        return this;
    }

    public UUID getStatusIdEditAsRemedyNswDoc() {
        return statusIdEditAsRemedyNswDoc;
    }

    public void setStatusIdEditAsRemedyNswDoc(UUID statusIdEditAsRemedyNswDoc) {
        this.statusIdEditAsRemedyNswDoc = statusIdEditAsRemedyNswDoc;
    }

    public String getStatusEditAsRemedyNswDoc() {
        return statusEditAsRemedyNswDoc;
    }

    public void setStatusEditAsRemedyNswDoc(String statusEditAsRemedyNswDoc) {
        this.statusEditAsRemedyNswDoc = statusEditAsRemedyNswDoc;
    }

    public UUID getStatusIdRemedyRequestNswDoc() {
        return statusIdRemedyRequestNswDoc;
    }

    public void setStatusIdRemedyRequestNswDoc(UUID statusIdRemedyRequestNswDoc) {
        this.statusIdRemedyRequestNswDoc = statusIdRemedyRequestNswDoc;
    }

    public String getStatusRemedyRequestNswDoc() {
        return statusRemedyRequestNswDoc;
    }

    public void setStatusRemedyRequestNswDoc(String statusRemedyRequestNswDoc) {
        this.statusRemedyRequestNswDoc = statusRemedyRequestNswDoc;
    }

    public Boolean getIsRemedyRequestNswDoc() {
        return isRemedyRequestNswDoc;
    }

    public void setIsRemedyRequestNswDoc(Boolean remedyRequestNswDoc) {
        isRemedyRequestNswDoc = remedyRequestNswDoc;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StepInProcess)) {
            return false;
        }
        return getId() != null && getId().equals(((StepInProcess) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StepInProcess{" +
            "id=" + getId() +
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
            ", sttReturnStepAfterEditNswDoc=" + getSttReturnStepAfterEditNswDoc() +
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
            ", isConfirmPaymentNswDoc='" + getIsConfirmPaymentNswDoc() + "'" +
            ", statusConfirmPaymentNswDoc='" + getStatusConfirmPaymentNswDoc() + "'" +
            ", statusIdConfirmPaymentNswDoc='" + getStatusIdConfirmPaymentNswDoc() + "'" +
            ", statusRejectPaymentNswDoc='" + getStatusRejectPaymentNswDoc() + "'" +
            ", statusIdRejectPaymentNswDoc='" + getStatusIdRejectPaymentNswDoc() + "'" +
            ", isSendResultNswDoc='" + getIsSendResultNswDoc() + "'" +
            ", statusSendResultNswDoc='" + getStatusSendResultNswDoc() + "'" +
            ", statusIdSendResultNswDoc='" + getStatusIdSendResultNswDoc() + "'" +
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
            ", isDraftingDoc='" + getIsDraftingDoc() + "'" +
            ", allowDraftingDocCodes='" + getAllowDraftingDocCodes() + "'" +
            ", statusDraftingDoc='" + getStatusDraftingDoc() + "'" +
            ", statusIdDraftingDoc='" + getStatusIdDraftingDoc() + "'" +
            ", isAppraiseDoc='" + getIsAppraiseDoc() + "'" +
            ", statusAppraiseDocPass='" + getStatusAppraiseDocPass() + "'" +
            ", statusIdAppraiseDocPass='" + getStatusIdAppraiseDocPass() + "'" +
            ", statusAppraiseDocFail='" + getStatusAppraiseDocFail() + "'" +
            ", statusIdAppraiseDocFail='" + getStatusIdAppraiseDocFail() + "'" +
            ", isApproveAppraiseDoc='" + getIsApproveAppraiseDoc() + "'" +
            ", statusApproveAppraiseDoc='" + getStatusApproveAppraiseDoc() + "'" +
            ", statusIdApproveAppraiseDoc='" + getStatusIdApproveAppraiseDoc() + "'" +
            ", sttStepApproveAppraiseDoc=" + getSttStepApproveAppraiseDoc() +
            ", isShareDoc='" + getIsShareDoc() + "'" +
            ", statusShareDoc='" + getStatusShareDoc() + "'" +
            ", statusIdShareDoc='" + getStatusIdShareDoc() + "'" +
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
            ", isDelegateProcesser='" + getIsDelegateProcesser() + "'" +
            ", deadlineTime=" + getDeadlineTime() +
            ", isHasBranching='" + getIsHasBranching() + "'" +
            ", rootStepId='" + getRootStepId() + "'" +
            ", isDocPass='" + getIsDocPass() + "'" +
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
