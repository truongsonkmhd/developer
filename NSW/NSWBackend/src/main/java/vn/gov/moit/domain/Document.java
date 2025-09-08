package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;
import vn.gov.moit.domain.enumeration.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * thông tin hồ sơ
 */
@Entity
@Table(name = "document")
@Data
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Document implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    @Column(name = "nsw_code", unique = true)
    private String nswCode;

    /**
     * thời gian tiếp nhận hồ sơ
     */
    @Column(name = "receive_time")
    private Instant receiveTime;

    /**
     * thời gian lưu hồ sơ lần đầu
     */
    @Column(name = "last_modified_time")
    private Instant lastModifiedTime;

    @Column(name = "status_name")
    private String statusName;

    @Column(name = "status_code")
    private String statusCode;

    /**
     * id trạng thái cũ
     */
    @Column(name = "old_status_id")
    private UUID oldStatusId;

    @Column(name = "nsw_status_name")
    private String nswStatusName;

    @Column(name = "nsw_status_code")
    private String nswStatusCode;

    /**
     * id trạng thái NSW cũ
     */
    @Column(name = "old_nsw_status_id")
    private UUID oldNswStatusId;

    @Column(name = "document_type_code")
    private String documentTypeCode;

    @Column(name = "document_type_name")
    private String documentTypeName;

    /**
     * tên trạng thái theo bước
     */
    @Column(name = "step_status_name")
    private String stepStatusName;

    /**
     * tên trạng thái cũ theo bước
     */
    @Column(name = "old_step_status_id")
    private UUID oldStepStatusId;

    /**
     * tên bước đang xử lý
     */
    @Column(name = "processing_step_doc_name")
    private String processingStepDocName;

    /**
     * id bước đang xử lý
     */
    @Column(name = "processing_step_doc_id")
    private UUID processingStepDocId;

    /**
     * id đang bước xử lý cũ (dùng trong TH chuyển luồng xử lý từ quy trình xử lý sang sác quy trình điều chỉnh/thu hồi giấy phép)
     */
    @Column(name = "old_step_doc_id")
    private UUID oldStepDocId;

    /**
     * tên người đang xử lý
     */
    @Column(name = "processer_name")
    private String processerName;

    /**
     * id người đang xử lý
     */
    @Column(name = "processer_id")
    private UUID processerId;

    /**
     * mã số thuế
     */
    @Column(name = "tax_code")
    private String taxCode;

    /**
     * tên doanh nghiệp / đơn vị
     */
    @Column(name = "company_name")
    private String companyName;

    /**
     * tên doanh nghiệp / đơn vị
     */
    @Column(name = "company_name_symbol")
    private String companyNameSymbol;
    /**
     * mã số doanh nghiệp
     */
    @Column(name = "company_code")
    private String companyCode;

    /**
     * địa chỉ
     */
    @Column(name = "address")
    private String address;

    /**
     * số điện thoại danh nghiệp
     */
    @Column(name = "company_phone_number")
    private String companyPhoneNumber;

    /**
     * fax doanh nghiệp
     */
    @Column(name = "company_fax")
    private String companyFax;

    /**
     * email doanh nghiệp
     */
    @Column(name = "company_email")
    private String companyEmail;

    /**
     * mã tỉnh thành địa chỉ trụ sở chính
     */
    @Column(name = "province_code")
    private String provinceCode;

    /**
     * tên tỉnh thành địa chỉ trụ sở chính
     */
    @Column(name = "province_name")
    private String provinceName;

    /**
     * mã quận huyện địa chỉ trụ sở chính
     */
    @Column(name = "district_code")
    private String districtCode;

    /**
     * tên quận huyện địa chỉ trụ sở chính
     */
    @Column(name = "district_name")
    private String districtName;

    /**
     * mã phường xã địa chỉ trụ sở chính
     */
    @Column(name = "ward_code")
    private String wardCode;

    /**
     * tên phưỡng xã địa chỉ trụ sở chính
     */
    @Column(name = "ward_name")
    private String wardName;

    /**
     * tên người đại diện
     */
    @Column(name = "representative_name")
    private String representativeName;

    /**
     * tên người liên hệ
     */
    @Column(name = "contact_name")
    private String contactName;

    /**
     * email người liên hệ
     */
    @Column(name = "contact_email")
    private String contactEmail;

    /**
     * số điện thoại người liên hệ
     */
    @Column(name = "contact_phone_number")
    private String contactPhoneNumber;

    /**
     * số giấy chứng nhận đăng ký kinh doanh
     */
    @Column(name = "cert_bussiness_registry_number")
    private String certBussinessRegistryNumber;

    /**
     * nơi cấp giấy chứng nhận đăng ký kinh doanh
     */
    @Column(name = "cert_bussiness_registry_issued_by")
    private String certBussinessRegistryIssuedBy;

    /**
     * ngày cấp giấy chứng nhận đăng ký kinh doanh
     */
    @Column(name = "cert_bussiness_registry_issued_date")
    private Instant certBussinessRegistryIssuedDate;

    /**
     * loại hình
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_hinh")
    private LoaiHinhEnum loaiHinh;

    /**
     * địa chỉ cơ sở sản xuất
     */
    @Column(name = "production_address")
    private String productionAddress;

    /**
     * số điện thoại sản xuất
     */
    @Column(name = "production_phone_number")
    private String productionPhoneNumber;

    /**
     * fax sản xuất
     */
    @Column(name = "production_fax")
    private String productionFax;

    /**
     * email sản xuất
     */
    @Column(name = "production_email")
    private String productionEmail;

    /**
     * mã tỉnh thành địa chỉ cơ sở sản xuất
     */
    @Column(name = "production_province_code")
    private String productionProvinceCode;

    /**
     * tên tỉnh thành địa chỉ cơ sở sản xuất
     */
    @Column(name = "production_province_name")
    private String productionProvinceName;

    /**
     * mã quận huyện địa chỉ cơ sở sản xuất
     */
    @Column(name = "production_district_code")
    private String productionDistrictCode;

    /**
     * tên quận huyện địa chỉ cơ sở sản xuất
     */
    @Column(name = "production_district_name")
    private String productionDistrictName;

    /**
     * mã phường xã địa chỉ cơ sở sản xuất
     */
    @Column(name = "production_ward_code")
    private String productionWardCode;

    /**
     * tên phưỡng xã địa chỉ cơ sở sản xuất
     */
    @Column(name = "production_ward_name")
    private String productionWardName;

    /**
     * mục đích
     */
    @Size(max = 4000)
    @Column(name = "purpose", length = 4000)
    private String purpose;

    /**
     * thời gian xuất nhập khẩu từ
     */
    @Column(name = "im_export_start_date")
    private Instant imExportStartDate;

    /**
     * thời gian xuất nhập khẩu đến
     */
    @Column(name = "im_export_end_date")
    private Instant imExportEndDate;

    /**
     * số lần thực hiện
     */
    @Column(name = "im_export_number_of_times")
    private Integer imExportNumberOfTimes;

    /**
     * hình thức hồ sơ (hồ sơ cấp mới/hồ sơ gia hạn)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "hinh_thuc")
    private HinhThucHoSoEnum hinhThuc;

    /**
     * loại hồ sơ (xuất khẩu/nhập khẩu)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_ho_so")
    private LoaiHoSoEnum loaiHoSo;

    /**
     * loại thủ tục
     */
    @Column(name = "loai_thu_tuc")
    private String loaiThuTuc;

    /**
     * tên thủ tục
     */
    @Column(name = "ten_thu_tuc",length = 500)
    private String tenThuTuc;

    /**
     * số giấy phép đã cấp
     */
    @Column(name = "licensed_number")
    private String licensedNumber;

    /**
     * lý do gia hạn
     */
    @Column(name = "extension_reason")
    private String extensionReason;

    /**
     * loại giấy tờ mua bán
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_giay_to_mua_ban")
    private LoaiGiayToMuaBanEnum loaiGiayToMuaBan;

    /**
     * sở hữu loaiGiayToMuaBan trong hồ sơ (Là chữ “của” nếu là hóa đơn, là chữ “ký với” nếu là hợp đồng/ thỏa thuận mua bán/ đơn đặt hàng)
     */
    @Column(name = "so_huu_loai_giay_to_mua_ban")
    private String soHuuLoaiGiayToMuaBan;

    /**
     * số hợp đồng, hóa đơn, thỏa thuận, ...
     */
    @Column(name = "contract_number")
    private String contractNumber;

    /**
     * ngày hợp đồng, hóa đơn, thỏa thuận mua bán, ...
     */
    @Column(name = "contract_signed_date")
    private Instant contractSignedDate;

    /**
     * công ty xuất nhập khẩu
     */
    @Column(name = "contract_company_name")
    private String contractCompanyName;

    /**
     * hạn trả kết quả của hồ sơ (tính toán từ khi nhận được hồ sơ và cấu hình 'thời hạn trả hồ sơ' trong DocumentType)
     */
    @Column(name = "process_deadline_time")
    private Instant processDeadlineTime;

    /**
     * thời gian hoàn thành xử lý
     */
    @Column(name = "completed_time")
    private Instant completedTime;

    /**
     * cờ đánh dấu hồ sơ đã hoàn thành hay chưa
     */
    @Column(name = "is_completed")
    private Boolean isCompleted;

    /**
     * cờ đánh dấu hồ sơ đã cấp phép hay chưa
     */
    @Column(name = "is_licensed")
    private Boolean isLicensed;

    /**
     * cờ đánh dấu hồ sơ đã điều chỉnh giấy phép chưa
     */
    @Column(name = "is_edit_license")
    private Boolean isEditLicense;

    /**
     * cờ đánh dấu hồ sơ có đang yêu cầu điều chỉnh giấy phép hay không
     */
    @Column(name = "is_processing_edit_license")
    private Boolean isProcessingEditLicense;

    /**
     * tên người gửi yêu cầu điều chỉnh giấy phép
     */
    @Column(name = "request_edit_license_user_name")
    private String requestEditLicenseUserName;

    /**
     * mã người gửi yêu cầu điều chỉnh giấy phép
     */
    @Column(name = "request_edit_license_user_code")
    private String requestEditLicenseUserCode;

    /**
     * thời gian yêu cầu điều chỉnh giấy phép
     */
    @Column(name = "request_edit_license_time")
    private Instant requestEditLicenseTime;

    /**
     * tên người duyệt yêu cầu điều chỉnh giấy phép
     */
    @Column(name = "approve_edit_license_user_name")
    private String approveEditLicenseUserName;

    /**
     * mã người duyệt yêu cầu điều chỉnh giấy phép
     */
    @Column(name = "approve_edit_license_user_code")
    private String approveEditLicenseUserCode;

    /**
     * thời gian duyệt yêu cầu điều chỉnh giấy phép
     */
    @Column(name = "approve_edit_license_time")
    private Instant approveEditLicenseTime;

    /**
     * cờ đánh dấu hồ sơ hồ sơ đã thu hồi giấy phép hay chưa
     */
    @Column(name = "is_retrieve_license")
    private Boolean isRetrieveLicense;

    /**
     * cờ đánh dấu hồ sơ có đang yêu cầu thu hồi giấy phép hay không
     */
    @Column(name = "is_processing_retrieve_license")
    private Boolean isProcessingRetrieveLicense;

    /**
     * tên người gửi yêu cầu thu hồi giấy phép
     */
    @Column(name = "request_retrieve_license_user_name")
    private String requestRetrieveLicenseUserName;

    /**
     * mã người gửi yêu cầu thu hồi giấy phép
     */
    @Column(name = "request_retrieve_license_user_code")
    private String requestRetrieveLicenseUserCode;

    /**
     * thời gian yêu cầu thu hồi giấy phép
     */
    @Column(name = "request_retrieve_license_time")
    private Instant requestRetrieveLicenseTime;

    /**
     * tên người gửi yêu cầu thu hồi giấy phép
     */
    @Column(name = "approve_retrieve_license_user_name")
    private String approveRetrieveLicenseUserName;

    /**
     * mã người gửi yêu cầu thu hồi giấy phép
     */
    @Column(name = "approve_retrieve_license_user_code")
    private String approveRetrieveLicenseUserCode;

    /**
     * thời gian duyệt yêu cầu thu hồi giấy phép
     */
    @Column(name = "approve_retrieve_license_time")
    private Instant approveRetrieveLicenseTime;

    /**
     * cờ đánh dấu hồ cơ có đang có yêu cầu chỉnh sửa từ DN hay không
     */
    @Column(name = "is_nsw_request_edit")
    private Boolean isNswRequestEdit;

    /**
     * cờ đánh dấu hồ sơ có đang có yêu cầu xin rút từ DN hay không
     */
    @Column(name = "is_nsw_withdraw")
    private Boolean isNswWithdraw;

    /**
     * số thứ tự của bước hiện tại
     */
    @Column(name = "step_stt")
    private Integer stepStt;

    /**
     * trạng thái gửi C04(BCA)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_send_cvc_04")
    private StatusSendCVC04Enum statusSendCVC04;

    /**
     * lý do xử lý của C04(BCA)
     */
    @Column(name = "reason_cvc_04")
    private String reasonCVC04;

    /**
     * cờ đánh dấu đã in kết quả(giấy phép) gửi C04(BCA) chưa
     */
    @Column(name = "is_send_gpc_04")
    private Boolean isSendGPC04;

    /**
     * số công văn gửi C04(BCA)
     */
    @Column(name = "dispatch_number_cvc_04")
    private String dispatchNumberCVC04;

    /**
     * nội dung điều khoản cam kết của doanh nghiệp
     */
    @Lob
    @Column(name = "terms_content")
    private String termsContent;

    /**
     * tên chuyên viên xử lý
     */
    @Column(name = "expert_name")
    private String expertName;

    /**
     * mã chuyên viên xử lý
     */
    @Column(name = "expert_code")
    private String expertCode;

    /**
     * ngày xử lý(ngày tiếp nhận / từ chối hồ sơ)
     */
    @Column(name = "expert_process_date")
    private Instant expertProcessDate;

    /**
     * tên người cấp phép
     */
    @Column(name = "issued_by_name")
    private String issuedByName;

    /**
     * mã người cấp phép
     */
    @Column(name = "issued_by_code")
    private String issuedByCode;

    /**
     * ngày cấp phép(ngày cấp giấy phép)
     */
    @Column(name = "issued_date")
    private Instant issuedDate;

    /**
     * thời gian tác động lần gần nhất
     */
    @Column(name = "modified_date")
    private Instant modifiedDate;

    /**
     * tên người ký
     */
    @Column(name = "signer")
    private String signer;

    /**
     * chức vụ người ký
     */
    @Column(name = "signer_position")
    private String signerPosition;

    /**
     * địa điểm ký
     */
    @Column(name = "sign_place")
    private String signPlace;

    /**
     * ngày ký
     */
    @Column(name = "sign_date")
    private Instant signDate;

    /**
     * id chữ ký trên hệ thống fileServer
     */
    @Column(name = "signature_id_in_file_server")
    private UUID signatureIdInFileServer;

    @JsonIgnoreProperties(
        value = {
            "initStepStatus",
            "initNSWWithDrawStatus",
            "approveNSWWithDrawStatus",
            "initNSWEditStatus",
            "approveNSWEditStatus",
            "userGroups",
            "document",
            "documentEditLicense",
            "documentRetrieveLicense",
            "stepDocs",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private ProcessDoc process;

    @JsonIgnoreProperties(
        value = {
            "initStepStatus",
            "initNSWWithDrawStatus",
            "approveNSWWithDrawStatus",
            "initNSWEditStatus",
            "approveNSWEditStatus",
            "userGroups",
            "document",
            "documentEditLicense",
            "documentRetrieveLicense",
            "stepDocs",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private ProcessDoc editLicenseProcess;

    @JsonIgnoreProperties(
        value = {
            "initStepStatus",
            "initNSWWithDrawStatus",
            "approveNSWWithDrawStatus",
            "initNSWEditStatus",
            "approveNSWEditStatus",
            "userGroups",
            "document",
            "documentEditLicense",
            "documentRetrieveLicense",
            "stepDocs",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private ProcessDoc retrieveLicenseProcess;

    @JsonIgnoreProperties(
        value = { "borderGateLists", "issuedBy", "created", "modified", "drugPrecursorLists", "document" },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private License license;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document" }, allowSetters = true)
    private Set<DocumentBorderGate> borderGateLists = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document" }, allowSetters = true)
    private Set<DocumentCustomFormality> customFormalityLists = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document" }, allowSetters = true)
    private Set<DocumentVehicle> vehicleLists = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "created", "modified", "deleted", "process", "editLicenseProcess", "retrieveLicenseProcess" },
        allowSetters = true
    )
    private DocumentType documentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User expert;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User issuedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User requestEditLicenseUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User approveEditLicenseUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User requestRetrieveLicenseUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User approveRetrieveLicenseUser;

    @ManyToOne(fetch = FetchType.LAZY)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    private NswStatus nswStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "districts" }, allowSetters = true)
    private Province province;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "province", "wards" }, allowSetters = true)
    private District district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "district" }, allowSetters = true)
    private Ward ward;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "districts" }, allowSetters = true)
    private Province productionProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "province", "wards" }, allowSetters = true)
    private District productionDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "district" }, allowSetters = true)
    private Ward productionWard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "created", "modified", "deleted" }, allowSetters = true)
    private StepStatus stepStatus;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document", "user" }, allowSetters = true)
    private Set<UserInDocument> userInDocuments = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document", "originCountry", "quantityUnit" }, allowSetters = true)
    private Set<DocumentDrugPrecursor> drugPrecursorLists = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document", "docAttachmentType" }, allowSetters = true)
    private Set<DocumentAttachment> docAttachmentLists = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document", "processor", "documentAttachmentHistories" }, allowSetters = true)
    private Set<DocumentHistory> histories = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document", "processor" }, allowSetters = true)
    private Set<RequestEditDoc> requestEditDocs = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "document")
    @JsonIgnoreProperties(value = { "document", "processor" }, allowSetters = true)
    private Set<RequestWithdrawDoc> requestWithdrawDocs = new HashSet<>();

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("document")
    private Set<RequestEditLicense> requestEditLicenses;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("document")
    private Set<RequestRetrieveLicense> requestRetrieveLicenses;

    public Document loaiThuTuc(String loaiThuTuc) {
        this.setLoaiThuTuc(loaiThuTuc);
        return this;
    }

    public Document companyCode(String companyCode) {
        this.setCompanyCode(companyCode);
        return this;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public Document id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Document name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public Document code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNswCode() {
        return this.nswCode;
    }

    public Document nswCode(String nswCode) {
        this.setNswCode(nswCode);
        return this;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public Instant getReceiveTime() {
        return this.receiveTime;
    }

    public Document receiveTime(Instant receiveTime) {
        this.setReceiveTime(receiveTime);
        return this;
    }

    public void setReceiveTime(Instant receiveTime) {
        this.receiveTime = receiveTime;
    }

    public Instant getLastModifiedTime() {
        return this.lastModifiedTime;
    }

    public Document lastModifiedTime(Instant lastModifiedTime) {
        this.setLastModifiedTime(lastModifiedTime);
        return this;
    }

    public void setLastModifiedTime(Instant lastModifiedTime) {
        this.lastModifiedTime = lastModifiedTime;
    }

    public String getStatusName() {
        return this.statusName;
    }

    public Document statusName(String statusName) {
        this.setStatusName(statusName);
        return this;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public String getStatusCode() {
        return this.statusCode;
    }

    public Document statusCode(String statusCode) {
        this.setStatusCode(statusCode);
        return this;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public UUID getOldStatusId() {
        return this.oldStatusId;
    }

    public Document oldStatusId(UUID oldStatusId) {
        this.setOldStatusId(oldStatusId);
        return this;
    }

    public void setOldStatusId(UUID oldStatusId) {
        this.oldStatusId = oldStatusId;
    }

    public String getNswStatusName() {
        return this.nswStatusName;
    }

    public Document nswStatusName(String nswStatusName) {
        this.setNswStatusName(nswStatusName);
        return this;
    }

    public void setNswStatusName(String nswStatusName) {
        this.nswStatusName = nswStatusName;
    }

    public String getNswStatusCode() {
        return this.nswStatusCode;
    }

    public Document nswStatusCode(String nswStatusCode) {
        this.setNswStatusCode(nswStatusCode);
        return this;
    }

    public void setNswStatusCode(String nswStatusCode) {
        this.nswStatusCode = nswStatusCode;
    }

    public UUID getOldNswStatusId() {
        return this.oldNswStatusId;
    }

    public Document oldNswStatusId(UUID oldNswStatusId) {
        this.setOldNswStatusId(oldNswStatusId);
        return this;
    }

    public void setOldNswStatusId(UUID oldNswStatusId) {
        this.oldNswStatusId = oldNswStatusId;
    }

    public String getDocumentTypeCode() {
        return this.documentTypeCode;
    }

    public Document documentTypeCode(String documentTypeCode) {
        this.setDocumentTypeCode(documentTypeCode);
        return this;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public String getDocumentTypeName() {
        return this.documentTypeName;
    }

    public Document documentTypeName(String documentTypeName) {
        this.setDocumentTypeName(documentTypeName);
        return this;
    }

    public void setDocumentTypeName(String documentTypeName) {
        this.documentTypeName = documentTypeName;
    }

    public String getStepStatusName() {
        return this.stepStatusName;
    }

    public Document stepStatusName(String stepStatusName) {
        this.setStepStatusName(stepStatusName);
        return this;
    }

    public void setStepStatusName(String stepStatusName) {
        this.stepStatusName = stepStatusName;
    }

    public UUID getOldStepStatusId() {
        return this.oldStepStatusId;
    }

    public Document oldStepStatusId(UUID oldStepStatusId) {
        this.setOldStepStatusId(oldStepStatusId);
        return this;
    }

    public void setOldStepStatusId(UUID oldStepStatusId) {
        this.oldStepStatusId = oldStepStatusId;
    }

    public String getProcessingStepDocName() {
        return this.processingStepDocName;
    }

    public Document processingStepDocName(String processingStepDocName) {
        this.setProcessingStepDocName(processingStepDocName);
        return this;
    }

    public void setProcessingStepDocName(String processingStepDocName) {
        this.processingStepDocName = processingStepDocName;
    }

    public UUID getProcessingStepDocId() {
        return this.processingStepDocId;
    }

    public Document processingStepDocId(UUID processingStepDocId) {
        this.setProcessingStepDocId(processingStepDocId);
        return this;
    }

    public void setProcessingStepDocId(UUID processingStepDocId) {
        this.processingStepDocId = processingStepDocId;
    }

    public UUID getOldStepDocId() {
        return this.oldStepDocId;
    }

    public Document oldStepDocId(UUID oldStepDocId) {
        this.setOldStepDocId(oldStepDocId);
        return this;
    }

    public void setOldStepDocId(UUID oldStepDocId) {
        this.oldStepDocId = oldStepDocId;
    }

    public String getProcesserName() {
        return this.processerName;
    }

    public Document processerName(String processerName) {
        this.setProcesserName(processerName);
        return this;
    }

    public void setProcesserName(String processerName) {
        this.processerName = processerName;
    }

    public UUID getProcesserId() {
        return this.processerId;
    }

    public Document processerId(UUID processerId) {
        this.setProcesserId(processerId);
        return this;
    }

    public void setProcesserId(UUID processerId) {
        this.processerId = processerId;
    }

    public String getTaxCode() {
        return this.taxCode;
    }

    public Document taxCode(String taxCode) {
        this.setTaxCode(taxCode);
        return this;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Document companyName(String companyName) {
        this.setCompanyName(companyName);
        return this;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getAddress() {
        return this.address;
    }

    public Document address(String address) {
        this.setAddress(address);
        return this;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCompanyPhoneNumber() {
        return this.companyPhoneNumber;
    }

    public Document companyPhoneNumber(String companyPhoneNumber) {
        this.setCompanyPhoneNumber(companyPhoneNumber);
        return this;
    }

    public void setCompanyPhoneNumber(String companyPhoneNumber) {
        this.companyPhoneNumber = companyPhoneNumber;
    }

    public String getCompanyFax() {
        return this.companyFax;
    }

    public Document companyFax(String companyFax) {
        this.setCompanyFax(companyFax);
        return this;
    }

    public void setCompanyFax(String companyFax) {
        this.companyFax = companyFax;
    }

    public String getCompanyEmail() {
        return this.companyEmail;
    }

    public Document companyEmail(String companyEmail) {
        this.setCompanyEmail(companyEmail);
        return this;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getProvinceCode() {
        return this.provinceCode;
    }

    public Document provinceCode(String provinceCode) {
        this.setProvinceCode(provinceCode);
        return this;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getProvinceName() {
        return this.provinceName;
    }

    public Document provinceName(String provinceName) {
        this.setProvinceName(provinceName);
        return this;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getDistrictCode() {
        return this.districtCode;
    }

    public Document districtCode(String districtCode) {
        this.setDistrictCode(districtCode);
        return this;
    }

    public void setDistrictCode(String districtCode) {
        this.districtCode = districtCode;
    }

    public String getDistrictName() {
        return this.districtName;
    }

    public Document districtName(String districtName) {
        this.setDistrictName(districtName);
        return this;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }

    public String getWardCode() {
        return this.wardCode;
    }

    public Document wardCode(String wardCode) {
        this.setWardCode(wardCode);
        return this;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public String getWardName() {
        return this.wardName;
    }

    public Document wardName(String wardName) {
        this.setWardName(wardName);
        return this;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getRepresentativeName() {
        return this.representativeName;
    }

    public Document representativeName(String representativeName) {
        this.setRepresentativeName(representativeName);
        return this;
    }

    public void setRepresentativeName(String representativeName) {
        this.representativeName = representativeName;
    }

    public String getContactName() {
        return this.contactName;
    }

    public Document contactName(String contactName) {
        this.setContactName(contactName);
        return this;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactEmail() {
        return this.contactEmail;
    }

    public Document contactEmail(String contactEmail) {
        this.setContactEmail(contactEmail);
        return this;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhoneNumber() {
        return this.contactPhoneNumber;
    }

    public Document contactPhoneNumber(String contactPhoneNumber) {
        this.setContactPhoneNumber(contactPhoneNumber);
        return this;
    }

    public void setContactPhoneNumber(String contactPhoneNumber) {
        this.contactPhoneNumber = contactPhoneNumber;
    }

    public String getCertBussinessRegistryNumber() {
        return this.certBussinessRegistryNumber;
    }

    public Document certBussinessRegistryNumber(String certBussinessRegistryNumber) {
        this.setCertBussinessRegistryNumber(certBussinessRegistryNumber);
        return this;
    }

    public void setCertBussinessRegistryNumber(String certBussinessRegistryNumber) {
        this.certBussinessRegistryNumber = certBussinessRegistryNumber;
    }

    public String getCertBussinessRegistryIssuedBy() {
        return this.certBussinessRegistryIssuedBy;
    }

    public Document certBussinessRegistryIssuedBy(String certBussinessRegistryIssuedBy) {
        this.setCertBussinessRegistryIssuedBy(certBussinessRegistryIssuedBy);
        return this;
    }

    public void setCertBussinessRegistryIssuedBy(String certBussinessRegistryIssuedBy) {
        this.certBussinessRegistryIssuedBy = certBussinessRegistryIssuedBy;
    }

    public Instant getCertBussinessRegistryIssuedDate() {
        return this.certBussinessRegistryIssuedDate;
    }

    public Document certBussinessRegistryIssuedDate(Instant certBussinessRegistryIssuedDate) {
        this.setCertBussinessRegistryIssuedDate(certBussinessRegistryIssuedDate);
        return this;
    }

    public void setCertBussinessRegistryIssuedDate(Instant certBussinessRegistryIssuedDate) {
        this.certBussinessRegistryIssuedDate = certBussinessRegistryIssuedDate;
    }

    public LoaiHinhEnum getLoaiHinh() {
        return this.loaiHinh;
    }

    public Document loaiHinh(LoaiHinhEnum loaiHinh) {
        this.setLoaiHinh(loaiHinh);
        return this;
    }

    public void setLoaiHinh(LoaiHinhEnum loaiHinh) {
        this.loaiHinh = loaiHinh;
    }

    public String getProductionAddress() {
        return this.productionAddress;
    }

    public Document productionAddress(String productionAddress) {
        this.setProductionAddress(productionAddress);
        return this;
    }

    public void setProductionAddress(String productionAddress) {
        this.productionAddress = productionAddress;
    }

    public String getProductionPhoneNumber() {
        return this.productionPhoneNumber;
    }

    public Document productionPhoneNumber(String productionPhoneNumber) {
        this.setProductionPhoneNumber(productionPhoneNumber);
        return this;
    }

    public void setProductionPhoneNumber(String productionPhoneNumber) {
        this.productionPhoneNumber = productionPhoneNumber;
    }

    public String getProductionFax() {
        return this.productionFax;
    }

    public Document productionFax(String productionFax) {
        this.setProductionFax(productionFax);
        return this;
    }

    public void setProductionFax(String productionFax) {
        this.productionFax = productionFax;
    }

    public String getProductionEmail() {
        return this.productionEmail;
    }

    public Document productionEmail(String productionEmail) {
        this.setProductionEmail(productionEmail);
        return this;
    }

    public void setProductionEmail(String productionEmail) {
        this.productionEmail = productionEmail;
    }

    public String getProductionProvinceCode() {
        return this.productionProvinceCode;
    }

    public Document productionProvinceCode(String productionProvinceCode) {
        this.setProductionProvinceCode(productionProvinceCode);
        return this;
    }

    public void setProductionProvinceCode(String productionProvinceCode) {
        this.productionProvinceCode = productionProvinceCode;
    }

    public String getProductionProvinceName() {
        return this.productionProvinceName;
    }

    public Document productionProvinceName(String productionProvinceName) {
        this.setProductionProvinceName(productionProvinceName);
        return this;
    }

    public void setProductionProvinceName(String productionProvinceName) {
        this.productionProvinceName = productionProvinceName;
    }

    public String getProductionDistrictCode() {
        return this.productionDistrictCode;
    }

    public Document productionDistrictCode(String productionDistrictCode) {
        this.setProductionDistrictCode(productionDistrictCode);
        return this;
    }

    public void setProductionDistrictCode(String productionDistrictCode) {
        this.productionDistrictCode = productionDistrictCode;
    }

    public String getProductionDistrictName() {
        return this.productionDistrictName;
    }

    public Document productionDistrictName(String productionDistrictName) {
        this.setProductionDistrictName(productionDistrictName);
        return this;
    }

    public void setProductionDistrictName(String productionDistrictName) {
        this.productionDistrictName = productionDistrictName;
    }

    public String getProductionWardCode() {
        return this.productionWardCode;
    }

    public Document productionWardCode(String productionWardCode) {
        this.setProductionWardCode(productionWardCode);
        return this;
    }

    public void setProductionWardCode(String productionWardCode) {
        this.productionWardCode = productionWardCode;
    }

    public String getProductionWardName() {
        return this.productionWardName;
    }

    public Document productionWardName(String productionWardName) {
        this.setProductionWardName(productionWardName);
        return this;
    }

    public void setProductionWardName(String productionWardName) {
        this.productionWardName = productionWardName;
    }

    public String getPurpose() {
        return this.purpose;
    }

    public Document purpose(String purpose) {
        this.setPurpose(purpose);
        return this;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Instant getImExportStartDate() {
        return this.imExportStartDate;
    }

    public Document imExportStartDate(Instant imExportStartDate) {
        this.setImExportStartDate(imExportStartDate);
        return this;
    }

    public void setImExportStartDate(Instant imExportStartDate) {
        this.imExportStartDate = imExportStartDate;
    }

    public Instant getImExportEndDate() {
        return this.imExportEndDate;
    }

    public Document imExportEndDate(Instant imExportEndDate) {
        this.setImExportEndDate(imExportEndDate);
        return this;
    }

    public void setImExportEndDate(Instant imExportEndDate) {
        this.imExportEndDate = imExportEndDate;
    }

    public Integer getImExportNumberOfTimes() {
        return this.imExportNumberOfTimes;
    }

    public Document imExportNumberOfTimes(Integer imExportNumberOfTimes) {
        this.setImExportNumberOfTimes(imExportNumberOfTimes);
        return this;
    }

    public void setImExportNumberOfTimes(Integer imExportNumberOfTimes) {
        this.imExportNumberOfTimes = imExportNumberOfTimes;
    }

    public HinhThucHoSoEnum getHinhThuc() {
        return this.hinhThuc;
    }

    public Document hinhThuc(HinhThucHoSoEnum hinhThuc) {
        this.setHinhThuc(hinhThuc);
        return this;
    }

    public void setHinhThuc(HinhThucHoSoEnum hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public LoaiHoSoEnum getLoaiHoSo() {
        return this.loaiHoSo;
    }

    public Document loaiHoSo(LoaiHoSoEnum loaiHoSo) {
        this.setLoaiHoSo(loaiHoSo);
        return this;
    }

    public void setLoaiHoSo(LoaiHoSoEnum loaiHoSo) {
        this.loaiHoSo = loaiHoSo;
    }

    public String getLicensedNumber() {
        return this.licensedNumber;
    }

    public Document licensedNumber(String licensedNumber) {
        this.setLicensedNumber(licensedNumber);
        return this;
    }

    public void setLicensedNumber(String licensedNumber) {
        this.licensedNumber = licensedNumber;
    }

    public String getExtensionReason() {
        return this.extensionReason;
    }

    public Document extensionReason(String extensionReason) {
        this.setExtensionReason(extensionReason);
        return this;
    }

    public void setExtensionReason(String extensionReason) {
        this.extensionReason = extensionReason;
    }

    public LoaiGiayToMuaBanEnum getLoaiGiayToMuaBan() {
        return this.loaiGiayToMuaBan;
    }

    public Document loaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.setLoaiGiayToMuaBan(loaiGiayToMuaBan);
        return this;
    }

    public void setLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.loaiGiayToMuaBan = loaiGiayToMuaBan;
    }

    public String getSoHuuLoaiGiayToMuaBan() {
        return this.soHuuLoaiGiayToMuaBan;
    }

    public Document soHuuLoaiGiayToMuaBan(String soHuuLoaiGiayToMuaBan) {
        this.setSoHuuLoaiGiayToMuaBan(soHuuLoaiGiayToMuaBan);
        return this;
    }

    public void setSoHuuLoaiGiayToMuaBan(String soHuuLoaiGiayToMuaBan) {
        this.soHuuLoaiGiayToMuaBan = soHuuLoaiGiayToMuaBan;
    }

    public String getContractNumber() {
        return this.contractNumber;
    }

    public Document contractNumber(String contractNumber) {
        this.setContractNumber(contractNumber);
        return this;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Instant getContractSignedDate() {
        return this.contractSignedDate;
    }

    public Document contractSignedDate(Instant contractSignedDate) {
        this.setContractSignedDate(contractSignedDate);
        return this;
    }

    public void setContractSignedDate(Instant contractSignedDate) {
        this.contractSignedDate = contractSignedDate;
    }

    public String getContractCompanyName() {
        return this.contractCompanyName;
    }

    public Document contractCompanyName(String contractCompanyName) {
        this.setContractCompanyName(contractCompanyName);
        return this;
    }

    public void setContractCompanyName(String contractCompanyName) {
        this.contractCompanyName = contractCompanyName;
    }

    public Instant getProcessDeadlineTime() {
        return this.processDeadlineTime;
    }

    public Document processDeadlineTime(Instant processDeadlineTime) {
        this.setProcessDeadlineTime(processDeadlineTime);
        return this;
    }

    public void setProcessDeadlineTime(Instant processDeadlineTime) {
        this.processDeadlineTime = processDeadlineTime;
    }

    public Instant getCompletedTime() {
        return this.completedTime;
    }

    public Document completedTime(Instant completedTime) {
        this.setCompletedTime(completedTime);
        return this;
    }

    public void setCompletedTime(Instant completedTime) {
        this.completedTime = completedTime;
    }

    public Boolean getIsCompleted() {
        return this.isCompleted;
    }

    public Document isCompleted(Boolean isCompleted) {
        this.setIsCompleted(isCompleted);
        return this;
    }

    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public Boolean getIsLicensed() {
        return this.isLicensed;
    }

    public Document isLicensed(Boolean isLicensed) {
        this.setIsLicensed(isLicensed);
        return this;
    }

    public void setIsLicensed(Boolean isLicensed) {
        this.isLicensed = isLicensed;
    }

    public Boolean getIsEditLicense() {
        return this.isEditLicense;
    }

    public Document isEditLicense(Boolean isEditLicense) {
        this.setIsEditLicense(isEditLicense);
        return this;
    }

    public void setIsEditLicense(Boolean isEditLicense) {
        this.isEditLicense = isEditLicense;
    }

    public Boolean getIsProcessingEditLicense() {
        return this.isProcessingEditLicense;
    }

    public Document isProcessingEditLicense(Boolean isProcessingEditLicense) {
        this.setIsProcessingEditLicense(isProcessingEditLicense);
        return this;
    }

    public void setIsProcessingEditLicense(Boolean isProcessingEditLicense) {
        this.isProcessingEditLicense = isProcessingEditLicense;
    }

    public String getRequestEditLicenseUserName() {
        return this.requestEditLicenseUserName;
    }

    public Document requestEditLicenseUserName(String requestEditLicenseUserName) {
        this.setRequestEditLicenseUserName(requestEditLicenseUserName);
        return this;
    }

    public void setRequestEditLicenseUserName(String requestEditLicenseUserName) {
        this.requestEditLicenseUserName = requestEditLicenseUserName;
    }

    public String getRequestEditLicenseUserCode() {
        return this.requestEditLicenseUserCode;
    }

    public Document requestEditLicenseUserCode(String requestEditLicenseUserCode) {
        this.setRequestEditLicenseUserCode(requestEditLicenseUserCode);
        return this;
    }

    public void setRequestEditLicenseUserCode(String requestEditLicenseUserCode) {
        this.requestEditLicenseUserCode = requestEditLicenseUserCode;
    }

    public Instant getRequestEditLicenseTime() {
        return this.requestEditLicenseTime;
    }

    public Document requestEditLicenseTime(Instant requestEditLicenseTime) {
        this.setRequestEditLicenseTime(requestEditLicenseTime);
        return this;
    }

    public void setRequestEditLicenseTime(Instant requestEditLicenseTime) {
        this.requestEditLicenseTime = requestEditLicenseTime;
    }

    public String getApproveEditLicenseUserName() {
        return this.approveEditLicenseUserName;
    }

    public Document approveEditLicenseUserName(String approveEditLicenseUserName) {
        this.setApproveEditLicenseUserName(approveEditLicenseUserName);
        return this;
    }

    public void setApproveEditLicenseUserName(String approveEditLicenseUserName) {
        this.approveEditLicenseUserName = approveEditLicenseUserName;
    }

    public String getApproveEditLicenseUserCode() {
        return this.approveEditLicenseUserCode;
    }

    public Document approveEditLicenseUserCode(String approveEditLicenseUserCode) {
        this.setApproveEditLicenseUserCode(approveEditLicenseUserCode);
        return this;
    }

    public void setApproveEditLicenseUserCode(String approveEditLicenseUserCode) {
        this.approveEditLicenseUserCode = approveEditLicenseUserCode;
    }

    public Instant getApproveEditLicenseTime() {
        return this.approveEditLicenseTime;
    }

    public Document approveEditLicenseTime(Instant approveEditLicenseTime) {
        this.setApproveEditLicenseTime(approveEditLicenseTime);
        return this;
    }

    public void setApproveEditLicenseTime(Instant approveEditLicenseTime) {
        this.approveEditLicenseTime = approveEditLicenseTime;
    }

    public Boolean getIsRetrieveLicense() {
        return this.isRetrieveLicense;
    }

    public Document isRetrieveLicense(Boolean isRetrieveLicense) {
        this.setIsRetrieveLicense(isRetrieveLicense);
        return this;
    }

    public void setIsRetrieveLicense(Boolean isRetrieveLicense) {
        this.isRetrieveLicense = isRetrieveLicense;
    }

    public Boolean getIsProcessingRetrieveLicense() {
        return this.isProcessingRetrieveLicense;
    }

    public Document isProcessingRetrieveLicense(Boolean isProcessingRetrieveLicense) {
        this.setIsProcessingRetrieveLicense(isProcessingRetrieveLicense);
        return this;
    }

    public void setIsProcessingRetrieveLicense(Boolean isProcessingRetrieveLicense) {
        this.isProcessingRetrieveLicense = isProcessingRetrieveLicense;
    }

    public String getRequestRetrieveLicenseUserName() {
        return this.requestRetrieveLicenseUserName;
    }

    public Document requestRetrieveLicenseUserName(String requestRetrieveLicenseUserName) {
        this.setRequestRetrieveLicenseUserName(requestRetrieveLicenseUserName);
        return this;
    }

    public void setRequestRetrieveLicenseUserName(String requestRetrieveLicenseUserName) {
        this.requestRetrieveLicenseUserName = requestRetrieveLicenseUserName;
    }

    public String getRequestRetrieveLicenseUserCode() {
        return this.requestRetrieveLicenseUserCode;
    }

    public Document requestRetrieveLicenseUserCode(String requestRetrieveLicenseUserCode) {
        this.setRequestRetrieveLicenseUserCode(requestRetrieveLicenseUserCode);
        return this;
    }

    public void setRequestRetrieveLicenseUserCode(String requestRetrieveLicenseUserCode) {
        this.requestRetrieveLicenseUserCode = requestRetrieveLicenseUserCode;
    }

    public Instant getRequestRetrieveLicenseTime() {
        return this.requestRetrieveLicenseTime;
    }

    public Document requestRetrieveLicenseTime(Instant requestRetrieveLicenseTime) {
        this.setRequestRetrieveLicenseTime(requestRetrieveLicenseTime);
        return this;
    }

    public void setRequestRetrieveLicenseTime(Instant requestRetrieveLicenseTime) {
        this.requestRetrieveLicenseTime = requestRetrieveLicenseTime;
    }

    public String getApproveRetrieveLicenseUserName() {
        return this.approveRetrieveLicenseUserName;
    }

    public Document approveRetrieveLicenseUserName(String approveRetrieveLicenseUserName) {
        this.setApproveRetrieveLicenseUserName(approveRetrieveLicenseUserName);
        return this;
    }

    public void setApproveRetrieveLicenseUserName(String approveRetrieveLicenseUserName) {
        this.approveRetrieveLicenseUserName = approveRetrieveLicenseUserName;
    }

    public String getApproveRetrieveLicenseUserCode() {
        return this.approveRetrieveLicenseUserCode;
    }

    public Document approveRetrieveLicenseUserCode(String approveRetrieveLicenseUserCode) {
        this.setApproveRetrieveLicenseUserCode(approveRetrieveLicenseUserCode);
        return this;
    }

    public void setApproveRetrieveLicenseUserCode(String approveRetrieveLicenseUserCode) {
        this.approveRetrieveLicenseUserCode = approveRetrieveLicenseUserCode;
    }

    public Instant getApproveRetrieveLicenseTime() {
        return this.approveRetrieveLicenseTime;
    }

    public Document approveRetrieveLicenseTime(Instant approveRetrieveLicenseTime) {
        this.setApproveRetrieveLicenseTime(approveRetrieveLicenseTime);
        return this;
    }

    public void setApproveRetrieveLicenseTime(Instant approveRetrieveLicenseTime) {
        this.approveRetrieveLicenseTime = approveRetrieveLicenseTime;
    }

    public Boolean getIsNswRequestEdit() {
        return this.isNswRequestEdit;
    }

    public Document isNswRequestEdit(Boolean isNswRequestEdit) {
        this.setIsNswRequestEdit(isNswRequestEdit);
        return this;
    }

    public void setIsNswRequestEdit(Boolean isNswRequestEdit) {
        this.isNswRequestEdit = isNswRequestEdit;
    }

    public Boolean getIsNswWithdraw() {
        return this.isNswWithdraw;
    }

    public Document isNswWithdraw(Boolean isNswWithdraw) {
        this.setIsNswWithdraw(isNswWithdraw);
        return this;
    }

    public void setIsNswWithdraw(Boolean isNswWithdraw) {
        this.isNswWithdraw = isNswWithdraw;
    }

    public Integer getStepStt() {
        return this.stepStt;
    }

    public Document stepStt(Integer stepStt) {
        this.setStepStt(stepStt);
        return this;
    }

    public void setStepStt(Integer stepStt) {
        this.stepStt = stepStt;
    }

    public StatusSendCVC04Enum getStatusSendCVC04() {
        return this.statusSendCVC04;
    }

    public Document statusSendCVC04(StatusSendCVC04Enum statusSendCVC04) {
        this.setStatusSendCVC04(statusSendCVC04);
        return this;
    }

    public void setStatusSendCVC04(StatusSendCVC04Enum statusSendCVC04) {
        this.statusSendCVC04 = statusSendCVC04;
    }

    public String getReasonCVC04() {
        return this.reasonCVC04;
    }

    public Document reasonCVC04(String reasonCVC04) {
        this.setReasonCVC04(reasonCVC04);
        return this;
    }

    public void setReasonCVC04(String reasonCVC04) {
        this.reasonCVC04 = reasonCVC04;
    }

    public Boolean getIsSendGPC04() {
        return this.isSendGPC04;
    }

    public Document isSendGPC04(Boolean isSendGPC04) {
        this.setIsSendGPC04(isSendGPC04);
        return this;
    }

    public void setIsSendGPC04(Boolean isSendGPC04) {
        this.isSendGPC04 = isSendGPC04;
    }

    public String getDispatchNumberCVC04() {
        return this.dispatchNumberCVC04;
    }

    public Document dispatchNumberCVC04(String dispatchNumberCVC04) {
        this.setDispatchNumberCVC04(dispatchNumberCVC04);
        return this;
    }

    public void setDispatchNumberCVC04(String dispatchNumberCVC04) {
        this.dispatchNumberCVC04 = dispatchNumberCVC04;
    }

    public String getTermsContent() {
        return this.termsContent;
    }

    public Document termsContent(String termsContent) {
        this.setTermsContent(termsContent);
        return this;
    }

    public void setTermsContent(String termsContent) {
        this.termsContent = termsContent;
    }

    public String getExpertName() {
        return this.expertName;
    }

    public Document expertName(String expertName) {
        this.setExpertName(expertName);
        return this;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public String getExpertCode() {
        return this.expertCode;
    }

    public Document expertCode(String expertCode) {
        this.setExpertCode(expertCode);
        return this;
    }

    public void setExpertCode(String expertCode) {
        this.expertCode = expertCode;
    }

    public Instant getExpertProcessDate() {
        return this.expertProcessDate;
    }

    public Document expertProcessDate(Instant expertProcessDate) {
        this.setExpertProcessDate(expertProcessDate);
        return this;
    }

    public void setExpertProcessDate(Instant expertProcessDate) {
        this.expertProcessDate = expertProcessDate;
    }

    public String getIssuedByName() {
        return this.issuedByName;
    }

    public Document issuedByName(String issuedByName) {
        this.setIssuedByName(issuedByName);
        return this;
    }

    public void setIssuedByName(String issuedByName) {
        this.issuedByName = issuedByName;
    }

    public String getIssuedByCode() {
        return this.issuedByCode;
    }

    public Document issuedByCode(String issuedByCode) {
        this.setIssuedByCode(issuedByCode);
        return this;
    }

    public void setIssuedByCode(String issuedByCode) {
        this.issuedByCode = issuedByCode;
    }

    public Instant getIssuedDate() {
        return this.issuedDate;
    }

    public Document issuedDate(Instant issuedDate) {
        this.setIssuedDate(issuedDate);
        return this;
    }

    public void setIssuedDate(Instant issuedDate) {
        this.issuedDate = issuedDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public Document modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public ProcessDoc getProcess() {
        return this.process;
    }

    public void setProcess(ProcessDoc processDoc) {
        this.process = processDoc;
    }

    public Document process(ProcessDoc processDoc) {
        this.setProcess(processDoc);
        return this;
    }

    public ProcessDoc getEditLicenseProcess() {
        return this.editLicenseProcess;
    }

    public void setEditLicenseProcess(ProcessDoc processDoc) {
        this.editLicenseProcess = processDoc;
    }

    public Document editLicenseProcess(ProcessDoc processDoc) {
        this.setEditLicenseProcess(processDoc);
        return this;
    }

    public ProcessDoc getRetrieveLicenseProcess() {
        return this.retrieveLicenseProcess;
    }

    public void setRetrieveLicenseProcess(ProcessDoc processDoc) {
        this.retrieveLicenseProcess = processDoc;
    }

    public Document retrieveLicenseProcess(ProcessDoc processDoc) {
        this.setRetrieveLicenseProcess(processDoc);
        return this;
    }

    public License getLicense() {
        return this.license;
    }

    public void setLicense(License license) {
        this.license = license;
    }

    public Document license(License license) {
        this.setLicense(license);
        return this;
    }

    public Set<DocumentBorderGate> getBorderGateLists() {
        return this.borderGateLists;
    }

    public void setBorderGateLists(Set<DocumentBorderGate> documentBorderGates) {
        if (this.borderGateLists != null) {
            this.borderGateLists.forEach(i -> i.setDocument(null));
        }
        if (documentBorderGates != null) {
            documentBorderGates.forEach(i -> i.setDocument(this));
        }
        this.borderGateLists = documentBorderGates;
    }

    public Document borderGateLists(Set<DocumentBorderGate> documentBorderGates) {
        this.setBorderGateLists(documentBorderGates);
        return this;
    }

    public Document addBorderGateList(DocumentBorderGate documentBorderGate) {
        this.borderGateLists.add(documentBorderGate);
        documentBorderGate.setDocument(this);
        return this;
    }

    public Document removeBorderGateList(DocumentBorderGate documentBorderGate) {
        this.borderGateLists.remove(documentBorderGate);
        documentBorderGate.setDocument(null);
        return this;
    }

    public Set<DocumentCustomFormality> getCustomFormalityLists() {
        return this.customFormalityLists;
    }

    public void setCustomFormalityLists(Set<DocumentCustomFormality> documentCustomFormalities) {
        if (this.customFormalityLists != null) {
            this.customFormalityLists.forEach(i -> i.setDocument(null));
        }
        if (documentCustomFormalities != null) {
            documentCustomFormalities.forEach(i -> i.setDocument(this));
        }
        this.customFormalityLists = documentCustomFormalities;
    }

    public Document customFormalityLists(Set<DocumentCustomFormality> documentCustomFormalities) {
        this.setCustomFormalityLists(documentCustomFormalities);
        return this;
    }

    public Document addCustomFormalityList(DocumentCustomFormality documentCustomFormality) {
        this.customFormalityLists.add(documentCustomFormality);
        documentCustomFormality.setDocument(this);
        return this;
    }

    public Document removeCustomFormalityList(DocumentCustomFormality documentCustomFormality) {
        this.customFormalityLists.remove(documentCustomFormality);
        documentCustomFormality.setDocument(null);
        return this;
    }

    public Set<DocumentVehicle> getVehicleLists() {
        return this.vehicleLists;
    }

    public void setVehicleLists(Set<DocumentVehicle> documentVehicles) {
        if (this.vehicleLists != null) {
            this.vehicleLists.forEach(i -> i.setDocument(null));
        }
        if (documentVehicles != null) {
            documentVehicles.forEach(i -> i.setDocument(this));
        }
        this.vehicleLists = documentVehicles;
    }

    public Document vehicleLists(Set<DocumentVehicle> documentVehicles) {
        this.setVehicleLists(documentVehicles);
        return this;
    }

    public Document addVehicleList(DocumentVehicle documentVehicle) {
        this.vehicleLists.add(documentVehicle);
        documentVehicle.setDocument(this);
        return this;
    }

    public Document removeVehicleList(DocumentVehicle documentVehicle) {
        this.vehicleLists.remove(documentVehicle);
        documentVehicle.setDocument(null);
        return this;
    }

    public DocumentType getDocumentType() {
        return this.documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public Document documentType(DocumentType documentType) {
        this.setDocumentType(documentType);
        return this;
    }

    public User getExpert() {
        return this.expert;
    }

    public void setExpert(User user) {
        this.expert = user;
    }

    public Document expert(User user) {
        this.setExpert(user);
        return this;
    }

    public User getIssuedBy() {
        return this.issuedBy;
    }

    public void setIssuedBy(User user) {
        this.issuedBy = user;
    }

    public Document issuedBy(User user) {
        this.setIssuedBy(user);
        return this;
    }

    public User getRequestEditLicenseUser() {
        return this.requestEditLicenseUser;
    }

    public void setRequestEditLicenseUser(User user) {
        this.requestEditLicenseUser = user;
    }

    public Document requestEditLicenseUser(User user) {
        this.setRequestEditLicenseUser(user);
        return this;
    }

    public User getApproveEditLicenseUser() {
        return this.approveEditLicenseUser;
    }

    public void setApproveEditLicenseUser(User user) {
        this.approveEditLicenseUser = user;
    }

    public Document approveEditLicenseUser(User user) {
        this.setApproveEditLicenseUser(user);
        return this;
    }

    public User getRequestRetrieveLicenseUser() {
        return this.requestRetrieveLicenseUser;
    }

    public void setRequestRetrieveLicenseUser(User user) {
        this.requestRetrieveLicenseUser = user;
    }

    public Document requestRetrieveLicenseUser(User user) {
        this.setRequestRetrieveLicenseUser(user);
        return this;
    }

    public User getApproveRetrieveLicenseUser() {
        return this.approveRetrieveLicenseUser;
    }

    public void setApproveRetrieveLicenseUser(User user) {
        this.approveRetrieveLicenseUser = user;
    }

    public Document approveRetrieveLicenseUser(User user) {
        this.setApproveRetrieveLicenseUser(user);
        return this;
    }

    public Status getStatus() {
        return this.status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Document status(Status status) {
        this.setStatus(status);
        return this;
    }

    public NswStatus getNswStatus() {
        return this.nswStatus;
    }

    public void setNswStatus(NswStatus nswStatus) {
        this.nswStatus = nswStatus;
    }

    public Document nswStatus(NswStatus nswStatus) {
        this.setNswStatus(nswStatus);
        return this;
    }

    public Province getProvince() {
        return this.province;
    }

    public void setProvince(Province province) {
        this.province = province;
    }

    public Document province(Province province) {
        this.setProvince(province);
        return this;
    }

    public District getDistrict() {
        return this.district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public Document district(District district) {
        this.setDistrict(district);
        return this;
    }

    public Ward getWard() {
        return this.ward;
    }

    public void setWard(Ward ward) {
        this.ward = ward;
    }

    public Document ward(Ward ward) {
        this.setWard(ward);
        return this;
    }

    public Province getProductionProvince() {
        return this.productionProvince;
    }

    public void setProductionProvince(Province province) {
        this.productionProvince = province;
    }

    public Document productionProvince(Province province) {
        this.setProductionProvince(province);
        return this;
    }

    public District getProductionDistrict() {
        return this.productionDistrict;
    }

    public void setProductionDistrict(District district) {
        this.productionDistrict = district;
    }

    public Document productionDistrict(District district) {
        this.setProductionDistrict(district);
        return this;
    }

    public Ward getProductionWard() {
        return this.productionWard;
    }

    public void setProductionWard(Ward ward) {
        this.productionWard = ward;
    }

    public Document productionWard(Ward ward) {
        this.setProductionWard(ward);
        return this;
    }

    public StepStatus getStepStatus() {
        return this.stepStatus;
    }

    public void setStepStatus(StepStatus stepStatus) {
        this.stepStatus = stepStatus;
    }

    public Document stepStatus(StepStatus stepStatus) {
        this.setStepStatus(stepStatus);
        return this;
    }

    public Set<UserInDocument> getUserInDocuments() {
        return this.userInDocuments;
    }

    public void setUserInDocuments(Set<UserInDocument> userInDocuments) {
        if (this.userInDocuments != null) {
            this.userInDocuments.forEach(i -> i.setDocument(null));
        }
        if (userInDocuments != null) {
            userInDocuments.forEach(i -> i.setDocument(this));
        }
        this.userInDocuments = userInDocuments;
    }

    public Document userInDocuments(Set<UserInDocument> userInDocuments) {
        this.setUserInDocuments(userInDocuments);
        return this;
    }

    public Document addUserInDocuments(UserInDocument userInDocument) {
        this.userInDocuments.add(userInDocument);
        userInDocument.setDocument(this);
        return this;
    }

    public Document removeUserInDocuments(UserInDocument userInDocument) {
        this.userInDocuments.remove(userInDocument);
        userInDocument.setDocument(null);
        return this;
    }

    public Set<DocumentDrugPrecursor> getDrugPrecursorLists() {
        return this.drugPrecursorLists;
    }

    public void setDrugPrecursorLists(Set<DocumentDrugPrecursor> documentDrugPrecursors) {
        if (this.drugPrecursorLists != null) {
            this.drugPrecursorLists.forEach(i -> i.setDocument(null));
        }
        if (documentDrugPrecursors != null) {
            documentDrugPrecursors.forEach(i -> i.setDocument(this));
        }
        this.drugPrecursorLists = documentDrugPrecursors;
    }

    public Document drugPrecursorLists(Set<DocumentDrugPrecursor> documentDrugPrecursors) {
        this.setDrugPrecursorLists(documentDrugPrecursors);
        return this;
    }

    public Document addDrugPrecursorList(DocumentDrugPrecursor documentDrugPrecursor) {
        this.drugPrecursorLists.add(documentDrugPrecursor);
        documentDrugPrecursor.setDocument(this);
        return this;
    }

    public Document removeDrugPrecursorList(DocumentDrugPrecursor documentDrugPrecursor) {
        this.drugPrecursorLists.remove(documentDrugPrecursor);
        documentDrugPrecursor.setDocument(null);
        return this;
    }

    public Set<DocumentAttachment> getDocAttachmentLists() {
        return this.docAttachmentLists;
    }

    public void setDocAttachmentLists(Set<DocumentAttachment> documentAttachments) {
        if (this.docAttachmentLists != null) {
            this.docAttachmentLists.forEach(i -> i.setDocument(null));
        }
        if (documentAttachments != null) {
            documentAttachments.forEach(i -> i.setDocument(this));
        }
        this.docAttachmentLists = documentAttachments;
    }

    public Document docAttachmentLists(Set<DocumentAttachment> documentAttachments) {
        this.setDocAttachmentLists(documentAttachments);
        return this;
    }

    public Document addDocAttachmentList(DocumentAttachment documentAttachment) {
        this.docAttachmentLists.add(documentAttachment);
        documentAttachment.setDocument(this);
        return this;
    }

    public Document removeDocAttachmentList(DocumentAttachment documentAttachment) {
        this.docAttachmentLists.remove(documentAttachment);
        documentAttachment.setDocument(null);
        return this;
    }

    public Set<DocumentHistory> getHistories() {
        return this.histories;
    }

    public void setHistories(Set<DocumentHistory> documentHistories) {
        if (this.histories != null) {
            this.histories.forEach(i -> i.setDocument(null));
        }
        if (documentHistories != null) {
            documentHistories.forEach(i -> i.setDocument(this));
        }
        this.histories = documentHistories;
    }

    public Document histories(Set<DocumentHistory> documentHistories) {
        this.setHistories(documentHistories);
        return this;
    }

    public Document addHistories(DocumentHistory documentHistory) {
        this.histories.add(documentHistory);
        documentHistory.setDocument(this);
        return this;
    }

    public Document removeHistories(DocumentHistory documentHistory) {
        this.histories.remove(documentHistory);
        documentHistory.setDocument(null);
        return this;
    }

    public Set<RequestEditDoc> getRequestEditDocs() {
        return this.requestEditDocs;
    }

    public void setRequestEditDocs(Set<RequestEditDoc> requestEditDocs) {
        if (this.requestEditDocs != null) {
            this.requestEditDocs.forEach(i -> i.setDocument(null));
        }
        if (requestEditDocs != null) {
            requestEditDocs.forEach(i -> i.setDocument(this));
        }
        this.requestEditDocs = requestEditDocs;
    }

    public Document requestEditDocs(Set<RequestEditDoc> requestEditDocs) {
        this.setRequestEditDocs(requestEditDocs);
        return this;
    }

    public Document addRequestEditDocs(RequestEditDoc requestEditDoc) {
        this.requestEditDocs.add(requestEditDoc);
        requestEditDoc.setDocument(this);
        return this;
    }

    public Document removeRequestEditDocs(RequestEditDoc requestEditDoc) {
        this.requestEditDocs.remove(requestEditDoc);
        requestEditDoc.setDocument(null);
        return this;
    }

    public Set<RequestWithdrawDoc> getRequestWithdrawDocs() {
        return this.requestWithdrawDocs;
    }

    public void setRequestWithdrawDocs(Set<RequestWithdrawDoc> requestWithdrawDocs) {
        if (this.requestWithdrawDocs != null) {
            this.requestWithdrawDocs.forEach(i -> i.setDocument(null));
        }
        if (requestWithdrawDocs != null) {
            requestWithdrawDocs.forEach(i -> i.setDocument(this));
        }
        this.requestWithdrawDocs = requestWithdrawDocs;
    }

    public Document requestWithdrawDocs(Set<RequestWithdrawDoc> requestWithdrawDocs) {
        this.setRequestWithdrawDocs(requestWithdrawDocs);
        return this;
    }

    public Document addRequestWithdrawDocs(RequestWithdrawDoc requestWithdrawDoc) {
        this.requestWithdrawDocs.add(requestWithdrawDoc);
        requestWithdrawDoc.setDocument(this);
        return this;
    }

    public Document removeRequestWithdrawDocs(RequestWithdrawDoc requestWithdrawDoc) {
        this.requestWithdrawDocs.remove(requestWithdrawDoc);
        requestWithdrawDoc.setDocument(null);
        return this;
    }

    public String getLoaiThuTuc() {
        return loaiThuTuc;
    }

    public void setLoaiThuTuc(String loaiThuTuc) {
        this.loaiThuTuc = loaiThuTuc;
    }

    public Document tenThuTuc(String tenThuTuc){
        this.setTenThuTuc(tenThuTuc);
        return this;
    }

    public String getTenThuTuc() {
        return tenThuTuc;
    }

    public void setTenThuTuc(String tenThuTuc) {
        this.tenThuTuc = tenThuTuc;
    }
    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Document)) {
            return false;
        }
        return getId() != null && getId().equals(((Document) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Document{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", nswCode='" + getNswCode() + "'" +
            ", receiveTime='" + getReceiveTime() + "'" +
            ", lastModifiedTime='" + getLastModifiedTime() + "'" +
            ", statusName='" + getStatusName() + "'" +
            ", statusCode='" + getStatusCode() + "'" +
            ", oldStatusId='" + getOldStatusId() + "'" +
            ", nswStatusName='" + getNswStatusName() + "'" +
            ", nswStatusCode='" + getNswStatusCode() + "'" +
            ", oldNswStatusId='" + getOldNswStatusId() + "'" +
            ", documentTypeCode='" + getDocumentTypeCode() + "'" +
            ", documentTypeName='" + getDocumentTypeName() + "'" +
            ", stepStatusName='" + getStepStatusName() + "'" +
            ", oldStepStatusId='" + getOldStepStatusId() + "'" +
            ", processingStepDocName='" + getProcessingStepDocName() + "'" +
            ", processingStepDocId='" + getProcessingStepDocId() + "'" +
            ", oldStepDocId='" + getOldStepDocId() + "'" +
            ", processerName='" + getProcesserName() + "'" +
            ", processerId='" + getProcesserId() + "'" +
            ", taxCode='" + getTaxCode() + "'" +
            ", companyName='" + getCompanyName() + "'" +
            ", address='" + getAddress() + "'" +
            ", companyPhoneNumber='" + getCompanyPhoneNumber() + "'" +
            ", companyFax='" + getCompanyFax() + "'" +
            ", companyEmail='" + getCompanyEmail() + "'" +
            ", provinceCode='" + getProvinceCode() + "'" +
            ", provinceName='" + getProvinceName() + "'" +
            ", districtCode='" + getDistrictCode() + "'" +
            ", districtName='" + getDistrictName() + "'" +
            ", wardCode='" + getWardCode() + "'" +
            ", wardName='" + getWardName() + "'" +
            ", representativeName='" + getRepresentativeName() + "'" +
            ", contactName='" + getContactName() + "'" +
            ", contactEmail='" + getContactEmail() + "'" +
            ", contactPhoneNumber='" + getContactPhoneNumber() + "'" +
            ", certBussinessRegistryNumber='" + getCertBussinessRegistryNumber() + "'" +
            ", certBussinessRegistryIssuedBy='" + getCertBussinessRegistryIssuedBy() + "'" +
            ", certBussinessRegistryIssuedDate='" + getCertBussinessRegistryIssuedDate() + "'" +
            ", loaiHinh='" + getLoaiHinh() + "'" +
            ", productionAddress='" + getProductionAddress() + "'" +
            ", productionPhoneNumber='" + getProductionPhoneNumber() + "'" +
            ", productionFax='" + getProductionFax() + "'" +
            ", productionEmail='" + getProductionEmail() + "'" +
            ", productionProvinceCode='" + getProductionProvinceCode() + "'" +
            ", productionProvinceName='" + getProductionProvinceName() + "'" +
            ", productionDistrictCode='" + getProductionDistrictCode() + "'" +
            ", productionDistrictName='" + getProductionDistrictName() + "'" +
            ", productionWardCode='" + getProductionWardCode() + "'" +
            ", productionWardName='" + getProductionWardName() + "'" +
            ", purpose='" + getPurpose() + "'" +
            ", imExportStartDate='" + getImExportStartDate() + "'" +
            ", imExportEndDate='" + getImExportEndDate() + "'" +
            ", imExportNumberOfTimes=" + getImExportNumberOfTimes() +
            ", hinhThuc='" + getHinhThuc() + "'" +
            ", loaiHoSo='" + getLoaiHoSo() + "'" +
            ", licensedNumber='" + getLicensedNumber() + "'" +
            ", extensionReason='" + getExtensionReason() + "'" +
            ", loaiGiayToMuaBan='" + getLoaiGiayToMuaBan() + "'" +
            ", soHuuLoaiGiayToMuaBan='" + getSoHuuLoaiGiayToMuaBan() + "'" +
            ", contractNumber='" + getContractNumber() + "'" +
            ", contractSignedDate='" + getContractSignedDate() + "'" +
            ", contractCompanyName='" + getContractCompanyName() + "'" +
            ", processDeadlineTime='" + getProcessDeadlineTime() + "'" +
            ", completedTime='" + getCompletedTime() + "'" +
            ", isCompleted='" + getIsCompleted() + "'" +
            ", isLicensed='" + getIsLicensed() + "'" +
            ", isEditLicense='" + getIsEditLicense() + "'" +
            ", isProcessingEditLicense='" + getIsProcessingEditLicense() + "'" +
            ", requestEditLicenseUserName='" + getRequestEditLicenseUserName() + "'" +
            ", requestEditLicenseUserCode='" + getRequestEditLicenseUserCode() + "'" +
            ", requestEditLicenseTime='" + getRequestEditLicenseTime() + "'" +
            ", approveEditLicenseUserName='" + getApproveEditLicenseUserName() + "'" +
            ", approveEditLicenseUserCode='" + getApproveEditLicenseUserCode() + "'" +
            ", approveEditLicenseTime='" + getApproveEditLicenseTime() + "'" +
            ", isRetrieveLicense='" + getIsRetrieveLicense() + "'" +
            ", isProcessingRetrieveLicense='" + getIsProcessingRetrieveLicense() + "'" +
            ", requestRetrieveLicenseUserName='" + getRequestRetrieveLicenseUserName() + "'" +
            ", requestRetrieveLicenseUserCode='" + getRequestRetrieveLicenseUserCode() + "'" +
            ", requestRetrieveLicenseTime='" + getRequestRetrieveLicenseTime() + "'" +
            ", approveRetrieveLicenseUserName='" + getApproveRetrieveLicenseUserName() + "'" +
            ", approveRetrieveLicenseUserCode='" + getApproveRetrieveLicenseUserCode() + "'" +
            ", approveRetrieveLicenseTime='" + getApproveRetrieveLicenseTime() + "'" +
            ", isNswRequestEdit='" + getIsNswRequestEdit() + "'" +
            ", isNswWithdraw='" + getIsNswWithdraw() + "'" +
            ", stepStt=" + getStepStt() +
            ", statusSendCVC04='" + getStatusSendCVC04() + "'" +
            ", reasonCVC04='" + getReasonCVC04() + "'" +
            ", isSendGPC04='" + getIsSendGPC04() + "'" +
            ", dispatchNumberCVC04='" + getDispatchNumberCVC04() + "'" +
            ", termsContent='" + getTermsContent() + "'" +
            ", expertName='" + getExpertName() + "'" +
            ", expertCode='" + getExpertCode() + "'" +
            ", expertProcessDate='" + getExpertProcessDate() + "'" +
            ", issuedByName='" + getIssuedByName() + "'" +
            ", issuedByCode='" + getIssuedByCode() + "'" +
            ", issuedDate='" + getIssuedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }

    public void resetApprovalInfo() {
        this.setId(null);
        this.setName(null);
        this.setCode(null);
        this.setNswCode(null);

        // Thời gian
        this.setReceiveTime(null);
        this.setLastModifiedTime(null);
        this.setProcessDeadlineTime(null);
        this.setCompletedTime(null);
        this.setModifiedDate(null);

        // Trạng thái chung
        this.setStatusName(null);
        this.setStatusCode(null);
        this.setOldStatusId(null);

        // Trạng thái NSW
        this.setNswStatusName(null);
        this.setNswStatusCode(null);
        this.setOldNswStatusId(null);

        // Thông tin loại hồ sơ
        this.setDocumentTypeCode(null);
        this.setDocumentTypeName(null);

        // Trạng thái theo bước
        this.setStepStatusName(null);
        this.setOldStepStatusId(null);
        this.setProcessingStepDocName(null);
        this.setProcessingStepDocId(null);
        this.setOldStepDocId(null);
        this.setStepStt(null);

        // Người xử lý
        this.setProcesserName(null);
        this.setProcesserId(null);

        // Thông tin Doanh nghiệp
        this.setTaxCode(null);
        this.setCompanyName(null);
        this.setCompanyNameSymbol(null);
        this.setCompanyCode(null);
        this.setAddress(null);
        this.setCompanyPhoneNumber(null);
        this.setCompanyFax(null);
        this.setCompanyEmail(null);
        this.setProvinceCode(null);
        this.setProvinceName(null);
        this.setDistrictCode(null);
        this.setDistrictName(null);
        this.setWardCode(null);
        this.setWardName(null);

        // Người đại diện & Liên hệ
        this.setRepresentativeName(null);
        this.setContactName(null);
        this.setContactEmail(null);
        this.setContactPhoneNumber(null);

        // Giấy chứng nhận ĐKKD
        this.setCertBussinessRegistryNumber(null);
        this.setCertBussinessRegistryIssuedBy(null);
        this.setCertBussinessRegistryIssuedDate(null);

        // Thông tin cơ sở sản xuất
        this.setProductionAddress(null);
        this.setProductionPhoneNumber(null);
        this.setProductionFax(null);
        this.setProductionEmail(null);
        this.setProductionProvinceCode(null);
        this.setProductionProvinceName(null);
        this.setProductionDistrictCode(null);
        this.setProductionDistrictName(null);
        this.setProductionWardCode(null);
        this.setProductionWardName(null);

        // Mục đích & Thời gian XNK
        this.setPurpose(null);
        this.setImExportStartDate(null);
        this.setImExportEndDate(null);
        this.setImExportNumberOfTimes(null);

        // Loại hình, hình thức, loại hồ sơ
        this.setLoaiHinh(null);
        this.setHinhThuc(null);
        this.setLoaiHoSo(null);
        this.setLoaiThuTuc(null);
        this.setTenThuTuc(null);

        // Giấy phép
        this.setLicensedNumber(null);
        this.setExtensionReason(null);

        // Hợp đồng
        this.setLoaiGiayToMuaBan(null);
        this.setSoHuuLoaiGiayToMuaBan(null);
        this.setContractNumber(null);
        this.setContractSignedDate(null);
        this.setContractCompanyName(null);

        // Cờ trạng thái (Flags)
        this.setIsCompleted(null);
        this.setIsLicensed(null);

        // Cờ & thông tin điều chỉnh giấy phép
        this.setIsEditLicense(null);
        this.setIsProcessingEditLicense(null);
        this.setRequestEditLicenseUserName(null);
        this.setRequestEditLicenseUserCode(null);
        this.setRequestEditLicenseTime(null);
        this.setApproveEditLicenseUserName(null);
        this.setApproveEditLicenseUserCode(null);
        this.setApproveEditLicenseTime(null);

        // Cờ & thông tin thu hồi giấy phép
        this.setIsRetrieveLicense(null);
        this.setIsProcessingRetrieveLicense(null);
        this.setRequestRetrieveLicenseUserName(null);
        this.setRequestRetrieveLicenseUserCode(null);
        this.setRequestRetrieveLicenseTime(null);
        this.setApproveRetrieveLicenseUserName(null);
        this.setApproveRetrieveLicenseUserCode(null);
        this.setApproveRetrieveLicenseTime(null);

        // Cờ NSW
        this.setIsNswRequestEdit(null);
        this.setIsNswWithdraw(null);

        // Trạng thái gửi C04 (BCA)
        this.setStatusSendCVC04(null);
        this.setReasonCVC04(null);
        this.setIsSendGPC04(null);
        this.setDispatchNumberCVC04(null);

        // Nội dung điều khoản & người xử lý/ký
        this.setTermsContent(null);
        this.setExpertName(null);
        this.setExpertCode(null);
        this.setExpertProcessDate(null);
        this.setIssuedByName(null);
        this.setIssuedByCode(null);
        this.setIssuedDate(null);
        this.setSigner(null);
        this.setSignerPosition(null);
        this.setSignPlace(null);
        this.setSignDate(null);
    }
}
