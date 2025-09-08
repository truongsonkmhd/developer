package vn.gov.moit.service.dto.custom.request.ws;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import lombok.experimental.FieldNameConstants;
import vn.gov.moit.domain.enumeration.*;
import vn.gov.moit.service.dto.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@FieldNameConstants
public class WsDocumentDto implements Serializable {

    private String msgType;

    private String msgFunction;

    @Schema(description = "thông tin hồ sơ")
    private UUID id;

    private String name;

    private String code;

    private String nswCode;

    @Schema(description = "thời gian tiếp nhận hồ sơ")
    private Instant receiveTime;

    @Schema(description = "thời gian chỉnh sửa hồ sơ lần cuối")
    private Instant lastModifiedTime;

    private String statusName;

    private String statusCode;

    @Schema(description = "id trạng thái cũ")
    private UUID oldStatusId;

    private String nswStatusName;

    private String nswStatusCode;

    @Schema(description = "id trạng thái NSW cũ")
    private UUID oldNswStatusId;

    private String documentTypeCode;

    private String documentTypeName;

    @Schema(description = "tên trạng thái theo bước")
    private String stepStatusName;

    @Schema(description = "tên trạng thái cũ theo bước")
    private String oldStepStatusName;

    @Schema(description = "mã số thuế")
    private String taxCode;

    @Schema(description = "tên doanh nghiệp")
    private String companyName;

    @Schema(description = "địa chỉ")
    private String address;

    @Schema(description = "số điện thoại danh nghiệp")
    private String companyPhoneNumber;

    @Schema(description = "fax doanh nghiệp")
    private String companyFax;

    @Schema(description = "email doanh nghiệp")
    private String companyEmail;

    @Schema(description = "mã tỉnh thành địa chỉ trụ sở chính")
    private String provinceCode;

    @Schema(description = "tên tỉnh thành địa chỉ trụ sở chính")
    private String provinceName;

    @Schema(description = "mã quận huyện địa chỉ trụ sở chính")
    private String districtCode;

    @Schema(description = "tên quận huyện địa chỉ trụ sở chính")
    private String districtName;

    @Schema(description = "mã phường xã địa chỉ trụ sở chính")
    private String wardCode;

    @Schema(description = "tên phưỡng xã địa chỉ trụ sở chính")
    private String wardName;

    @Schema(description = "tên người đại diện")
    private String representativeName;

    @Schema(description = "tên người liên hệ")
    private String contactName;

    @Schema(description = "email người liên hệ")
    private String contactEmail;

    @Schema(description = "số điện thoại người liên hệ")
    private String contactPhoneNumber;

    @Schema(description = "số giấy chứng nhận đăng ký kinh doanh")
    private String certBussinessRegistryNumber;

    @Schema(description = "nơi cấp giấy chứng nhận đăng ký kinh doanh")
    private String certBussinessRegistryIssuedBy;

    @Schema(description = "ngày cấp giấy chứng nhận đăng ký kinh doanh")
    private Instant certBussinessRegistryIssuedDate;

    @Schema(description = "loại hình")
    private LoaiHinhEnum loaiHinh;

    @Schema(description = "địa chỉ cơ sở sản xuất")
    private String productionAddress;

    @Schema(description = "số điện thoại sản xuất")
    private String productionPhoneNumber;

    @Schema(description = "fax sản xuất")
    private String productionFax;

    @Schema(description = "email sản xuất")
    private String productionEmail;

    @Schema(description = "mã tỉnh thành địa chỉ cơ sở sản xuất")
    private String productionProvinceCode;

    @Schema(description = "tên tỉnh thành địa chỉ cơ sở sản xuất")
    private String productionProvinceName;

    @Schema(description = "mã quận huyện địa chỉ cơ sở sản xuất")
    private String productionDistrictCode;

    @Schema(description = "tên quận huyện địa chỉ cơ sở sản xuất")
    private String productionDistrictName;

    @Schema(description = "mã phường xã địa chỉ cơ sở sản xuất")
    private String productionWardCode;

    @Schema(description = "tên phưỡng xã địa chỉ cơ sở sản xuất")
    private String productionWardName;

    @Schema(description = "mục đích")
    private String purpose;

    @Schema(description = "thời gian xuất nhập khẩu từ")
    private Instant imExportStartDate;

    @Schema(description = "thời gian xuất nhập khẩu đến")
    private Instant imExportEndDate;

    @Schema(description = "số lần thực hiện")
    private Integer imExportNumberOfTimes;

    @Schema(description = "hình thức hồ sơ (hồ sơ cấp mới/hồ sơ gia hạn)")
    private HinhThucHoSoEnum hinhThuc;

    @Schema(description = "loại hồ sơ (xuất khẩu/nhập khẩu)")
    private LoaiHoSoEnum loaiHoSo;

    @Schema(description = "số giấy phép đã cấp")
    private String licensedNumber;

    @Schema(description = "lý do gia hạn")
    private String extensionReason;

    @Schema(description = "loại giấy tờ mua bán")
    private LoaiGiayToMuaBanEnum loaiGiayToMuaBan;

    @Schema(description = "nội dung điều khoản cam kết của doanh nghiệp")
    private String termsContent;

    @Schema(
        description = "sở hữu loaiGiayToMuaBan trong hồ sơ (Là chữ “của” nếu là hóa đơn, là chữ “ký với” nếu là hợp đồng/ thỏa thuận mua bán/ đơn đặt hàng)"
    )
    private String soHuuLoaiGiayToMuaBan;


    @Schema(description = "số hợp đồng, hóa đơn, thỏa thuận, ...")
    private String contractNumber;

    @Schema(description = "ngày hợp đồng, hóa đơn, thỏa thuận mua bán, ...")
    private Instant contractSignedDate;

    @Schema(description = "công ty xuất nhập khẩu")
    private String contractCompanyName;

    @Schema(
        description = "hạn trả kết quả của hồ sơ (tính toán từ khi nhận được hồ sơ và cấu hình 'thời hạn trả hồ sơ' trong DocumentType)"
    )
    private Instant processDeadlineTime;

    @Schema(description = "thời gian hoàn thành xử lý")
    private Instant completedTime;

    @Schema(description = "cờ đánh dấu hồ sơ đã hoàn thành hay chưa")
    private Boolean isCompleted;

    @Schema(description = "cờ đánh dấu hồ sơ đã cấp phép hay chưa")
    private Boolean isLicensed;

    @Schema(description = "cờ đánh dấu hồ sơ đã điều chỉnh giấy phép chưa")
    private Boolean isEditLicense;

    @Schema(description = "cờ đánh dấu hồ sơ có đang yêu cầu điều chỉnh giấy phép hay không")
    private Boolean isProcessingEditLicense;

    @Schema(description = "tên người gửi yêu cầu điều chỉnh giấy phép")
    private String requestEditLicenseUserName;

    @Schema(description = "mã người gửi yêu cầu điều chỉnh giấy phép")
    private String requestEditLicenseUserCode;

    @Schema(description = "thời gian yêu cầu điều chỉnh giấy phép")
    private Instant requestEditLicenseTime;

    @Schema(description = "tên người duyệt yêu cầu điều chỉnh giấy phép")
    private String approveEditLicenseUserName;

    @Schema(description = "mã người duyệt yêu cầu điều chỉnh giấy phép")
    private String approveEditLicenseUserCode;

    @Schema(description = "thời gian duyệt yêu cầu điều chỉnh giấy phép")
    private Instant approveEditLicenseTime;

    @Schema(description = "cờ đánh dấu hồ sơ hồ sơ đã thu hồi giấy phép hay chưa")
    private Boolean isRetrieveLicense;

    @Schema(description = "cờ đánh dấu hồ sơ có đang yêu cầu thu hồi giấy phép hay không")
    private Boolean isProcessingRetrieveLicense;

    @Schema(description = "tên người gửi yêu cầu thu hồi giấy phép")
    private String requestRetrieveLicenseUserName;

    @Schema(description = "mã người gửi yêu cầu thu hồi giấy phép")
    private String requestRetrieveLicenseUserCode;

    @Schema(description = "thời gian yêu cầu thu hồi giấy phép")
    private Instant requestRetrieveLicenseTime;

    @Schema(description = "tên người gửi yêu cầu thu hồi giấy phép")
    private String approveRetrieveLicenseUserName;

    @Schema(description = "mã người gửi yêu cầu thu hồi giấy phép")
    private String approveRetrieveLicenseUserCode;

    @Schema(description = "thời gian duyệt yêu cầu thu hồi giấy phép")
    private Instant approveRetrieveLicenseTime;

    @Schema(description = "cờ đánh dấu hồ cơ có đang có yêu cầu chỉnh sửa từ DN hay không")
    private Boolean isNswRequestEdit;

    @Schema(description = "cờ đánh dấu hồ sơ có đang có yêu cầu xin rút từ DN hay không")
    private Boolean isNswWithdraw;

    @Schema(description = "số thứ tự của bước hiện tại")
    private Integer stepStt;

    @Schema(description = "trạng thái gửi C04(BCA)")
    private StatusSendCVC04Enum statusSendCVC04;

    @Schema(description = "lý do xử lý của C04(BCA)")
    private String reasonCVC04;

    @Schema(description = "cờ đánh dấu đã in kết quả(giấy phép) gửi C04(BCA) chưa")
    private Boolean isSendGPC04;

    @Schema(description = "số công văn gửi C04(BCA)")
    private String dispatchNumberCVC04;

    @Schema(description = "tên chuyên viên xử lý")
    private String expertName;

    @Schema(description = "mã chuyên viên xử lý")
    private String expertCode;

    @Schema(description = "ngày xử lý(ngày tiếp nhận / từ chối hồ sơ)")
    private Instant expertProcessDate;

    @Schema(description = "tên người cấp phép")
    private String issuedByName;

    @Schema(description = "mã người cấp phép")
    private String issuedByCode;

    @Schema(description = "ngày cấp phép(ngày cấp giấy phép)")
    private Instant issuedDate;

    @Schema(description = "thời gian tác động lần gần nhất")
    private Instant modifiedDate;

    private ProcessDocDTO process;

    private ProcessDocDTO editLicenseProcess;

    private ProcessDocDTO retrieveLicenseProcess;

    private LicenseDTO license;

    private DocumentTypeDTO documentType;

    private UserDTO expert;

    private UserDTO issuedBy;

    private UserDTO requestEditLicenseUser;

    private UserDTO approveEditLicenseUser;

    private UserDTO requestRetrieveLicenseUser;

    private UserDTO approveRetrieveLicenseUser;

    private StatusDTO status;

    private NswStatusDTO nswStatus;

    private ProvinceDTO province;

    private DistrictDTO district;

    private WardDTO ward;

    private ProvinceDTO productionProvince;

    private DistrictDTO productionDistrict;

    private WardDTO productionWard;

    private List<DocumentBorderGateDTO> borderGateLists = new ArrayList<>();

    private List<DocumentCustomFormalityDTO> customFormalityLists = new ArrayList<>();

    private List<DocumentVehicleDTO> vehicleLists = new ArrayList<>();

    private List<DocumentDrugPrecursorDTO> drugPrecursorLists = new ArrayList<>();

    private List<DocumentAttachmentDTO> documentAttachmentLists = new ArrayList<>();


    public WsDocumentDto() {
    }

    public WsDocumentDto(String msgType, String msgFunction, UUID id, String name, String code, String nswCode, Instant receiveTime, Instant lastModifiedTime, String statusName, String statusCode, UUID oldStatusId, String nswStatusName, String nswStatusCode, UUID oldNswStatusId, String documentTypeCode, String documentTypeName, String stepStatusName, String oldStepStatusName, String taxCode, String companyName, String address, String companyPhoneNumber, String companyFax, String companyEmail, String provinceCode, String provinceName, String districtCode, String districtName, String wardCode, String wardName, String representativeName, String contactName, String contactEmail, String contactPhoneNumber, String certBussinessRegistryNumber, String certBussinessRegistryIssuedBy, Instant certBussinessRegistryIssuedDate, LoaiHinhEnum loaiHinh, String productionAddress, String productionPhoneNumber, String productionFax, String productionEmail, String productionProvinceCode, String productionProvinceName, String productionDistrictCode, String productionDistrictName, String productionWardCode, String productionWardName, String purpose, Instant imExportStartDate, Instant imExportEndDate, Integer imExportNumberOfTimes, HinhThucHoSoEnum hinhThuc, LoaiHoSoEnum loaiHoSo, String licensedNumber, String extensionReason, LoaiGiayToMuaBanEnum loaiGiayToMuaBan, String soHuuLoaiGiayToMuaBan, String contractNumber, Instant contractSignedDate, String contractCompanyName, Instant processDeadlineTime, Instant completedTime, Boolean isCompleted, Boolean isLicensed, Boolean isEditLicense, Boolean isProcessingEditLicense, String requestEditLicenseUserName, String requestEditLicenseUserCode, Instant requestEditLicenseTime, String approveEditLicenseUserName, String approveEditLicenseUserCode, Instant approveEditLicenseTime, Boolean isRetrieveLicense, Boolean isProcessingRetrieveLicense, String requestRetrieveLicenseUserName, String requestRetrieveLicenseUserCode, Instant requestRetrieveLicenseTime, String approveRetrieveLicenseUserName, String approveRetrieveLicenseUserCode, Instant approveRetrieveLicenseTime, Boolean isNswRequestEdit, Boolean isNswWithdraw, Integer stepStt, StatusSendCVC04Enum statusSendCVC04, String reasonCVC04, Boolean isSendGPC04, String dispatchNumberCVC04, String expertName, String expertCode, Instant expertProcessDate, String issuedByName, String issuedByCode, Instant issuedDate, Instant modifiedDate, ProcessDocDTO process, ProcessDocDTO editLicenseProcess, ProcessDocDTO retrieveLicenseProcess, LicenseDTO license, DocumentTypeDTO documentType, UserDTO expert, UserDTO issuedBy, UserDTO requestEditLicenseUser, UserDTO approveEditLicenseUser, UserDTO requestRetrieveLicenseUser, UserDTO approveRetrieveLicenseUser, StatusDTO status, NswStatusDTO nswStatus, ProvinceDTO province, DistrictDTO district, WardDTO ward, ProvinceDTO productionProvince, DistrictDTO productionDistrict, WardDTO productionWard, List<DocumentBorderGateDTO> borderGateLists, List<DocumentCustomFormalityDTO> customFormalityLists, List<DocumentVehicleDTO> vehicleLists, List<DocumentDrugPrecursorDTO> drugPrecursorLists, List<DocumentAttachmentDTO> documentAttachmentLists) {
        this.msgType = msgType;
        this.msgFunction = msgFunction;
        this.id = id;
        this.name = name;
        this.code = code;
        this.nswCode = nswCode;
        this.receiveTime = receiveTime;
        this.lastModifiedTime = lastModifiedTime;
        this.statusName = statusName;
        this.statusCode = statusCode;
        this.oldStatusId = oldStatusId;
        this.nswStatusName = nswStatusName;
        this.nswStatusCode = nswStatusCode;
        this.oldNswStatusId = oldNswStatusId;
        this.documentTypeCode = documentTypeCode;
        this.documentTypeName = documentTypeName;
        this.stepStatusName = stepStatusName;
        this.oldStepStatusName = oldStepStatusName;
        this.taxCode = taxCode;
        this.companyName = companyName;
        this.address = address;
        this.companyPhoneNumber = companyPhoneNumber;
        this.companyFax = companyFax;
        this.companyEmail = companyEmail;
        this.provinceCode = provinceCode;
        this.provinceName = provinceName;
        this.districtCode = districtCode;
        this.districtName = districtName;
        this.wardCode = wardCode;
        this.wardName = wardName;
        this.representativeName = representativeName;
        this.contactName = contactName;
        this.contactEmail = contactEmail;
        this.contactPhoneNumber = contactPhoneNumber;
        this.certBussinessRegistryNumber = certBussinessRegistryNumber;
        this.certBussinessRegistryIssuedBy = certBussinessRegistryIssuedBy;
        this.certBussinessRegistryIssuedDate = certBussinessRegistryIssuedDate;
        this.loaiHinh = loaiHinh;
        this.productionAddress = productionAddress;
        this.productionPhoneNumber = productionPhoneNumber;
        this.productionFax = productionFax;
        this.productionEmail = productionEmail;
        this.productionProvinceCode = productionProvinceCode;
        this.productionProvinceName = productionProvinceName;
        this.productionDistrictCode = productionDistrictCode;
        this.productionDistrictName = productionDistrictName;
        this.productionWardCode = productionWardCode;
        this.productionWardName = productionWardName;
        this.purpose = purpose;
        this.imExportStartDate = imExportStartDate;
        this.imExportEndDate = imExportEndDate;
        this.imExportNumberOfTimes = imExportNumberOfTimes;
        this.hinhThuc = hinhThuc;
        this.loaiHoSo = loaiHoSo;
        this.licensedNumber = licensedNumber;
        this.extensionReason = extensionReason;
        this.loaiGiayToMuaBan = loaiGiayToMuaBan;
        this.soHuuLoaiGiayToMuaBan = soHuuLoaiGiayToMuaBan;
        this.contractNumber = contractNumber;
        this.contractSignedDate = contractSignedDate;
        this.contractCompanyName = contractCompanyName;
        this.processDeadlineTime = processDeadlineTime;
        this.completedTime = completedTime;
        this.isCompleted = isCompleted;
        this.isLicensed = isLicensed;
        this.isEditLicense = isEditLicense;
        this.isProcessingEditLicense = isProcessingEditLicense;
        this.requestEditLicenseUserName = requestEditLicenseUserName;
        this.requestEditLicenseUserCode = requestEditLicenseUserCode;
        this.requestEditLicenseTime = requestEditLicenseTime;
        this.approveEditLicenseUserName = approveEditLicenseUserName;
        this.approveEditLicenseUserCode = approveEditLicenseUserCode;
        this.approveEditLicenseTime = approveEditLicenseTime;
        this.isRetrieveLicense = isRetrieveLicense;
        this.isProcessingRetrieveLicense = isProcessingRetrieveLicense;
        this.requestRetrieveLicenseUserName = requestRetrieveLicenseUserName;
        this.requestRetrieveLicenseUserCode = requestRetrieveLicenseUserCode;
        this.requestRetrieveLicenseTime = requestRetrieveLicenseTime;
        this.approveRetrieveLicenseUserName = approveRetrieveLicenseUserName;
        this.approveRetrieveLicenseUserCode = approveRetrieveLicenseUserCode;
        this.approveRetrieveLicenseTime = approveRetrieveLicenseTime;
        this.isNswRequestEdit = isNswRequestEdit;
        this.isNswWithdraw = isNswWithdraw;
        this.stepStt = stepStt;
        this.statusSendCVC04 = statusSendCVC04;
        this.reasonCVC04 = reasonCVC04;
        this.isSendGPC04 = isSendGPC04;
        this.dispatchNumberCVC04 = dispatchNumberCVC04;
        this.expertName = expertName;
        this.expertCode = expertCode;
        this.expertProcessDate = expertProcessDate;
        this.issuedByName = issuedByName;
        this.issuedByCode = issuedByCode;
        this.issuedDate = issuedDate;
        this.modifiedDate = modifiedDate;
        this.process = process;
        this.editLicenseProcess = editLicenseProcess;
        this.retrieveLicenseProcess = retrieveLicenseProcess;
        this.license = license;
        this.documentType = documentType;
        this.expert = expert;
        this.issuedBy = issuedBy;
        this.requestEditLicenseUser = requestEditLicenseUser;
        this.approveEditLicenseUser = approveEditLicenseUser;
        this.requestRetrieveLicenseUser = requestRetrieveLicenseUser;
        this.approveRetrieveLicenseUser = approveRetrieveLicenseUser;
        this.status = status;
        this.nswStatus = nswStatus;
        this.province = province;
        this.district = district;
        this.ward = ward;
        this.productionProvince = productionProvince;
        this.productionDistrict = productionDistrict;
        this.productionWard = productionWard;
        this.borderGateLists = borderGateLists;
        this.customFormalityLists = customFormalityLists;
        this.vehicleLists = vehicleLists;
        this.drugPrecursorLists = drugPrecursorLists;
        this.documentAttachmentLists = documentAttachmentLists;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getMsgFunction() {
        return msgFunction;
    }

    public void setMsgFunction(String msgFunction) {
        this.msgFunction = msgFunction;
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

    public String getNswCode() {
        return nswCode;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public Instant getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(Instant receiveTime) {
        this.receiveTime = receiveTime;
    }

    public Instant getLastModifiedTime() {
        return lastModifiedTime;
    }

    public void setLastModifiedTime(Instant lastModifiedTime) {
        this.lastModifiedTime = lastModifiedTime;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public UUID getOldStatusId() {
        return oldStatusId;
    }

    public void setOldStatusId(UUID oldStatusId) {
        this.oldStatusId = oldStatusId;
    }

    public String getNswStatusName() {
        return nswStatusName;
    }

    public void setNswStatusName(String nswStatusName) {
        this.nswStatusName = nswStatusName;
    }

    public String getNswStatusCode() {
        return nswStatusCode;
    }

    public void setNswStatusCode(String nswStatusCode) {
        this.nswStatusCode = nswStatusCode;
    }

    public UUID getOldNswStatusId() {
        return oldNswStatusId;
    }

    public void setOldNswStatusId(UUID oldNswStatusId) {
        this.oldNswStatusId = oldNswStatusId;
    }

    public String getDocumentTypeCode() {
        return documentTypeCode;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public String getDocumentTypeName() {
        return documentTypeName;
    }

    public void setDocumentTypeName(String documentTypeName) {
        this.documentTypeName = documentTypeName;
    }

    public String getStepStatusName() {
        return stepStatusName;
    }

    public void setStepStatusName(String stepStatusName) {
        this.stepStatusName = stepStatusName;
    }

    public String getOldStepStatusName() {
        return oldStepStatusName;
    }

    public void setOldStepStatusName(String oldStepStatusName) {
        this.oldStepStatusName = oldStepStatusName;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public String getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getDistrictCode() {
        return districtCode;
    }

    public void setDistrictCode(String districtCode) {
        this.districtCode = districtCode;
    }

    public String getDistrictName() {
        return districtName;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }

    public String getWardCode() {
        return wardCode;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getRepresentativeName() {
        return representativeName;
    }

    public void setRepresentativeName(String representativeName) {
        this.representativeName = representativeName;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhoneNumber() {
        return contactPhoneNumber;
    }

    public void setContactPhoneNumber(String contactPhoneNumber) {
        this.contactPhoneNumber = contactPhoneNumber;
    }

    public String getCertBussinessRegistryNumber() {
        return certBussinessRegistryNumber;
    }

    public void setCertBussinessRegistryNumber(String certBussinessRegistryNumber) {
        this.certBussinessRegistryNumber = certBussinessRegistryNumber;
    }

    public String getCertBussinessRegistryIssuedBy() {
        return certBussinessRegistryIssuedBy;
    }

    public void setCertBussinessRegistryIssuedBy(String certBussinessRegistryIssuedBy) {
        this.certBussinessRegistryIssuedBy = certBussinessRegistryIssuedBy;
    }

    public Instant getCertBussinessRegistryIssuedDate() {
        return certBussinessRegistryIssuedDate;
    }

    public void setCertBussinessRegistryIssuedDate(Instant certBussinessRegistryIssuedDate) {
        this.certBussinessRegistryIssuedDate = certBussinessRegistryIssuedDate;
    }

    public LoaiHinhEnum getLoaiHinh() {
        return loaiHinh;
    }

    public void setLoaiHinh(LoaiHinhEnum loaiHinh) {
        this.loaiHinh = loaiHinh;
    }

    public String getProductionAddress() {
        return productionAddress;
    }

    public void setProductionAddress(String productionAddress) {
        this.productionAddress = productionAddress;
    }

    public String getProductionPhoneNumber() {
        return productionPhoneNumber;
    }

    public void setProductionPhoneNumber(String productionPhoneNumber) {
        this.productionPhoneNumber = productionPhoneNumber;
    }

    public String getProductionFax() {
        return productionFax;
    }

    public void setProductionFax(String productionFax) {
        this.productionFax = productionFax;
    }

    public String getProductionEmail() {
        return productionEmail;
    }

    public void setProductionEmail(String productionEmail) {
        this.productionEmail = productionEmail;
    }

    public String getProductionProvinceCode() {
        return productionProvinceCode;
    }

    public void setProductionProvinceCode(String productionProvinceCode) {
        this.productionProvinceCode = productionProvinceCode;
    }

    public String getProductionProvinceName() {
        return productionProvinceName;
    }

    public void setProductionProvinceName(String productionProvinceName) {
        this.productionProvinceName = productionProvinceName;
    }

    public String getProductionDistrictCode() {
        return productionDistrictCode;
    }

    public void setProductionDistrictCode(String productionDistrictCode) {
        this.productionDistrictCode = productionDistrictCode;
    }

    public String getProductionDistrictName() {
        return productionDistrictName;
    }

    public void setProductionDistrictName(String productionDistrictName) {
        this.productionDistrictName = productionDistrictName;
    }

    public String getProductionWardCode() {
        return productionWardCode;
    }

    public void setProductionWardCode(String productionWardCode) {
        this.productionWardCode = productionWardCode;
    }

    public String getProductionWardName() {
        return productionWardName;
    }

    public void setProductionWardName(String productionWardName) {
        this.productionWardName = productionWardName;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Instant getImExportStartDate() {
        return imExportStartDate;
    }

    public void setImExportStartDate(Instant imExportStartDate) {
        this.imExportStartDate = imExportStartDate;
    }

    public Instant getImExportEndDate() {
        return imExportEndDate;
    }

    public void setImExportEndDate(Instant imExportEndDate) {
        this.imExportEndDate = imExportEndDate;
    }

    public Integer getImExportNumberOfTimes() {
        return imExportNumberOfTimes;
    }

    public void setImExportNumberOfTimes(Integer imExportNumberOfTimes) {
        this.imExportNumberOfTimes = imExportNumberOfTimes;
    }

    public HinhThucHoSoEnum getHinhThuc() {
        return hinhThuc;
    }

    public void setHinhThuc(HinhThucHoSoEnum hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public LoaiHoSoEnum getLoaiHoSo() {
        return loaiHoSo;
    }

    public void setLoaiHoSo(LoaiHoSoEnum loaiHoSo) {
        this.loaiHoSo = loaiHoSo;
    }

    public String getLicensedNumber() {
        return licensedNumber;
    }

    public void setLicensedNumber(String licensedNumber) {
        this.licensedNumber = licensedNumber;
    }

    public String getExtensionReason() {
        return extensionReason;
    }

    public void setExtensionReason(String extensionReason) {
        this.extensionReason = extensionReason;
    }

    public LoaiGiayToMuaBanEnum getLoaiGiayToMuaBan() {
        return loaiGiayToMuaBan;
    }

    public void setLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.loaiGiayToMuaBan = loaiGiayToMuaBan;
    }

    public String getTermsContent() {
        return termsContent;
    }

    public void setTermsContent(String termsContent) {
        this.termsContent = termsContent;
    }

    public String getSoHuuLoaiGiayToMuaBan() {
        return soHuuLoaiGiayToMuaBan;
    }

    public void setSoHuuLoaiGiayToMuaBan(String soHuuLoaiGiayToMuaBan) {
        this.soHuuLoaiGiayToMuaBan = soHuuLoaiGiayToMuaBan;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Instant getContractSignedDate() {
        return contractSignedDate;
    }

    public void setContractSignedDate(Instant contractSignedDate) {
        this.contractSignedDate = contractSignedDate;
    }

    public String getContractCompanyName() {
        return contractCompanyName;
    }

    public void setContractCompanyName(String contractCompanyName) {
        this.contractCompanyName = contractCompanyName;
    }

    public Instant getProcessDeadlineTime() {
        return processDeadlineTime;
    }

    public void setProcessDeadlineTime(Instant processDeadlineTime) {
        this.processDeadlineTime = processDeadlineTime;
    }

    public Instant getCompletedTime() {
        return completedTime;
    }

    public void setCompletedTime(Instant completedTime) {
        this.completedTime = completedTime;
    }

    public Boolean getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public Boolean getIsLicensed() {
        return isLicensed;
    }

    public void setIsLicensed(Boolean isLicensed) {
        this.isLicensed = isLicensed;
    }

    public Boolean getIsEditLicense() {
        return isEditLicense;
    }

    public void setIsEditLicense(Boolean isEditLicense) {
        this.isEditLicense = isEditLicense;
    }

    public Boolean getIsProcessingEditLicense() {
        return isProcessingEditLicense;
    }

    public void setIsProcessingEditLicense(Boolean isProcessingEditLicense) {
        this.isProcessingEditLicense = isProcessingEditLicense;
    }

    public String getRequestEditLicenseUserName() {
        return requestEditLicenseUserName;
    }

    public void setRequestEditLicenseUserName(String requestEditLicenseUserName) {
        this.requestEditLicenseUserName = requestEditLicenseUserName;
    }

    public String getRequestEditLicenseUserCode() {
        return requestEditLicenseUserCode;
    }

    public void setRequestEditLicenseUserCode(String requestEditLicenseUserCode) {
        this.requestEditLicenseUserCode = requestEditLicenseUserCode;
    }

    public Instant getRequestEditLicenseTime() {
        return requestEditLicenseTime;
    }

    public void setRequestEditLicenseTime(Instant requestEditLicenseTime) {
        this.requestEditLicenseTime = requestEditLicenseTime;
    }

    public String getApproveEditLicenseUserName() {
        return approveEditLicenseUserName;
    }

    public void setApproveEditLicenseUserName(String approveEditLicenseUserName) {
        this.approveEditLicenseUserName = approveEditLicenseUserName;
    }

    public String getApproveEditLicenseUserCode() {
        return approveEditLicenseUserCode;
    }

    public void setApproveEditLicenseUserCode(String approveEditLicenseUserCode) {
        this.approveEditLicenseUserCode = approveEditLicenseUserCode;
    }

    public Instant getApproveEditLicenseTime() {
        return approveEditLicenseTime;
    }

    public void setApproveEditLicenseTime(Instant approveEditLicenseTime) {
        this.approveEditLicenseTime = approveEditLicenseTime;
    }

    public Boolean getIsRetrieveLicense() {
        return isRetrieveLicense;
    }

    public void setIsRetrieveLicense(Boolean isRetrieveLicense) {
        this.isRetrieveLicense = isRetrieveLicense;
    }

    public Boolean getIsProcessingRetrieveLicense() {
        return isProcessingRetrieveLicense;
    }

    public void setIsProcessingRetrieveLicense(Boolean isProcessingRetrieveLicense) {
        this.isProcessingRetrieveLicense = isProcessingRetrieveLicense;
    }

    public String getRequestRetrieveLicenseUserName() {
        return requestRetrieveLicenseUserName;
    }

    public void setRequestRetrieveLicenseUserName(String requestRetrieveLicenseUserName) {
        this.requestRetrieveLicenseUserName = requestRetrieveLicenseUserName;
    }

    public String getRequestRetrieveLicenseUserCode() {
        return requestRetrieveLicenseUserCode;
    }

    public void setRequestRetrieveLicenseUserCode(String requestRetrieveLicenseUserCode) {
        this.requestRetrieveLicenseUserCode = requestRetrieveLicenseUserCode;
    }

    public Instant getRequestRetrieveLicenseTime() {
        return requestRetrieveLicenseTime;
    }

    public void setRequestRetrieveLicenseTime(Instant requestRetrieveLicenseTime) {
        this.requestRetrieveLicenseTime = requestRetrieveLicenseTime;
    }

    public String getApproveRetrieveLicenseUserName() {
        return approveRetrieveLicenseUserName;
    }

    public void setApproveRetrieveLicenseUserName(String approveRetrieveLicenseUserName) {
        this.approveRetrieveLicenseUserName = approveRetrieveLicenseUserName;
    }

    public String getApproveRetrieveLicenseUserCode() {
        return approveRetrieveLicenseUserCode;
    }

    public void setApproveRetrieveLicenseUserCode(String approveRetrieveLicenseUserCode) {
        this.approveRetrieveLicenseUserCode = approveRetrieveLicenseUserCode;
    }

    public Instant getApproveRetrieveLicenseTime() {
        return approveRetrieveLicenseTime;
    }

    public void setApproveRetrieveLicenseTime(Instant approveRetrieveLicenseTime) {
        this.approveRetrieveLicenseTime = approveRetrieveLicenseTime;
    }

    public Boolean getIsNswRequestEdit() {
        return isNswRequestEdit;
    }

    public void setIsNswRequestEdit(Boolean isNswRequestEdit) {
        this.isNswRequestEdit = isNswRequestEdit;
    }

    public Boolean getIsNswWithdraw() {
        return isNswWithdraw;
    }

    public void setIsNswWithdraw(Boolean isNswWithdraw) {
        this.isNswWithdraw = isNswWithdraw;
    }

    public Integer getStepStt() {
        return stepStt;
    }

    public void setStepStt(Integer stepStt) {
        this.stepStt = stepStt;
    }

    public StatusSendCVC04Enum getStatusSendCVC04() {
        return statusSendCVC04;
    }

    public void setStatusSendCVC04(StatusSendCVC04Enum statusSendCVC04) {
        this.statusSendCVC04 = statusSendCVC04;
    }

    public String getReasonCVC04() {
        return reasonCVC04;
    }

    public void setReasonCVC04(String reasonCVC04) {
        this.reasonCVC04 = reasonCVC04;
    }

    public Boolean getIsSendGPC04() {
        return isSendGPC04;
    }

    public void setIsSendGPC04(Boolean isSendGPC04) {
        this.isSendGPC04 = isSendGPC04;
    }

    public String getDispatchNumberCVC04() {
        return dispatchNumberCVC04;
    }

    public void setDispatchNumberCVC04(String dispatchNumberCVC04) {
        this.dispatchNumberCVC04 = dispatchNumberCVC04;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public String getExpertCode() {
        return expertCode;
    }

    public void setExpertCode(String expertCode) {
        this.expertCode = expertCode;
    }

    public Instant getExpertProcessDate() {
        return expertProcessDate;
    }

    public void setExpertProcessDate(Instant expertProcessDate) {
        this.expertProcessDate = expertProcessDate;
    }

    public String getIssuedByName() {
        return issuedByName;
    }

    public void setIssuedByName(String issuedByName) {
        this.issuedByName = issuedByName;
    }

    public String getIssuedByCode() {
        return issuedByCode;
    }

    public void setIssuedByCode(String issuedByCode) {
        this.issuedByCode = issuedByCode;
    }

    public Instant getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(Instant issuedDate) {
        this.issuedDate = issuedDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public ProcessDocDTO getProcess() {
        return process;
    }

    public void setProcess(ProcessDocDTO process) {
        this.process = process;
    }

    public ProcessDocDTO getEditLicenseProcess() {
        return editLicenseProcess;
    }

    public void setEditLicenseProcess(ProcessDocDTO editLicenseProcess) {
        this.editLicenseProcess = editLicenseProcess;
    }

    public ProcessDocDTO getRetrieveLicenseProcess() {
        return retrieveLicenseProcess;
    }

    public void setRetrieveLicenseProcess(ProcessDocDTO retrieveLicenseProcess) {
        this.retrieveLicenseProcess = retrieveLicenseProcess;
    }

    public LicenseDTO getLicense() {
        return license;
    }

    public void setLicense(LicenseDTO license) {
        this.license = license;
    }

    public DocumentTypeDTO getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentTypeDTO documentType) {
        this.documentType = documentType;
    }

    public UserDTO getExpert() {
        return expert;
    }

    public void setExpert(UserDTO expert) {
        this.expert = expert;
    }

    public UserDTO getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(UserDTO issuedBy) {
        this.issuedBy = issuedBy;
    }

    public UserDTO getRequestEditLicenseUser() {
        return requestEditLicenseUser;
    }

    public void setRequestEditLicenseUser(UserDTO requestEditLicenseUser) {
        this.requestEditLicenseUser = requestEditLicenseUser;
    }

    public UserDTO getApproveEditLicenseUser() {
        return approveEditLicenseUser;
    }

    public void setApproveEditLicenseUser(UserDTO approveEditLicenseUser) {
        this.approveEditLicenseUser = approveEditLicenseUser;
    }

    public UserDTO getRequestRetrieveLicenseUser() {
        return requestRetrieveLicenseUser;
    }

    public void setRequestRetrieveLicenseUser(UserDTO requestRetrieveLicenseUser) {
        this.requestRetrieveLicenseUser = requestRetrieveLicenseUser;
    }

    public UserDTO getApproveRetrieveLicenseUser() {
        return approveRetrieveLicenseUser;
    }

    public void setApproveRetrieveLicenseUser(UserDTO approveRetrieveLicenseUser) {
        this.approveRetrieveLicenseUser = approveRetrieveLicenseUser;
    }

    public StatusDTO getStatus() {
        return status;
    }

    public void setStatus(StatusDTO status) {
        this.status = status;
    }

    public NswStatusDTO getNswStatus() {
        return nswStatus;
    }

    public void setNswStatus(NswStatusDTO nswStatus) {
        this.nswStatus = nswStatus;
    }

    public ProvinceDTO getProvince() {
        return province;
    }

    public void setProvince(ProvinceDTO province) {
        this.province = province;
    }

    public DistrictDTO getDistrict() {
        return district;
    }

    public void setDistrict(DistrictDTO district) {
        this.district = district;
    }

    public WardDTO getWard() {
        return ward;
    }

    public void setWard(WardDTO ward) {
        this.ward = ward;
    }

    public ProvinceDTO getProductionProvince() {
        return productionProvince;
    }

    public void setProductionProvince(ProvinceDTO productionProvince) {
        this.productionProvince = productionProvince;
    }

    public DistrictDTO getProductionDistrict() {
        return productionDistrict;
    }

    public void setProductionDistrict(DistrictDTO productionDistrict) {
        this.productionDistrict = productionDistrict;
    }

    public WardDTO getProductionWard() {
        return productionWard;
    }

    public void setProductionWard(WardDTO productionWard) {
        this.productionWard = productionWard;
    }

    public List<DocumentBorderGateDTO> getBorderGateLists() {
        return borderGateLists;
    }

    public void setBorderGateLists(List<DocumentBorderGateDTO> borderGateLists) {
        this.borderGateLists = borderGateLists;
    }

    public List<DocumentCustomFormalityDTO> getCustomFormalityLists() {
        return customFormalityLists;
    }

    public void setCustomFormalityLists(List<DocumentCustomFormalityDTO> customFormalityLists) {
        this.customFormalityLists = customFormalityLists;
    }

    public List<DocumentVehicleDTO> getVehicleLists() {
        return vehicleLists;
    }

    public void setVehicleLists(List<DocumentVehicleDTO> vehicleLists) {
        this.vehicleLists = vehicleLists;
    }

    public List<DocumentDrugPrecursorDTO> getDrugPrecursorLists() {
        return drugPrecursorLists;
    }

    public void setDrugPrecursorLists(List<DocumentDrugPrecursorDTO> drugPrecursorLists) {
        this.drugPrecursorLists = drugPrecursorLists;
    }

    public List<DocumentAttachmentDTO> getDocumentAttachmentLists() {
        return documentAttachmentLists;
    }

    public void setDocumentAttachmentLists(List<DocumentAttachmentDTO> documentAttachmentLists) {
        this.documentAttachmentLists = documentAttachmentLists;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WsDocumentDto)) {
            return false;
        }

        WsDocumentDto documentDTO = (WsDocumentDto) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WsDocumentDto{" +
            "msgType='" + getMsgType() + "'" +
            ", msgFunction='" + getMsgFunction() + "'" +
            ", id='" + getId() + "'" +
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
            ", oldStepStatusName='" + getOldStepStatusName() + "'" +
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
            ", expertName='" + getExpertName() + "'" +
            ", expertCode='" + getExpertCode() + "'" +
            ", expertProcessDate='" + getExpertProcessDate() + "'" +
            ", issuedByName='" + getIssuedByName() + "'" +
            ", issuedByCode='" + getIssuedByCode() + "'" +
            ", issuedDate='" + getIssuedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", process=" + getProcess() +
            ", editLicenseProcess=" + getEditLicenseProcess() +
            ", retrieveLicenseProcess=" + getRetrieveLicenseProcess() +
            ", license=" + getLicense() +
            ", documentType=" + getDocumentType() +
            ", expert=" + getExpert() +
            ", issuedBy=" + getIssuedBy() +
            ", requestEditLicenseUser=" + getRequestEditLicenseUser() +
            ", approveEditLicenseUser=" + getApproveEditLicenseUser() +
            ", requestRetrieveLicenseUser=" + getRequestRetrieveLicenseUser() +
            ", approveRetrieveLicenseUser=" + getApproveRetrieveLicenseUser() +
            ", status=" + getStatus() +
            ", nswStatus=" + getNswStatus() +
            ", province=" + getProvince() +
            ", district=" + getDistrict() +
            ", ward=" + getWard() +
            ", productionProvince=" + getProductionProvince() +
            ", productionDistrict=" + getProductionDistrict() +
            ", productionWard=" + getProductionWard() +
            "}";
    }
}
