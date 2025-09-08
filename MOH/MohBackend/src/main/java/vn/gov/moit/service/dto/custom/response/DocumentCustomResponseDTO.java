package vn.gov.moit.service.dto.custom.response;

import io.swagger.v3.oas.annotations.media.Schema;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.domain.enumeration.LoaiGiayToMuaBanEnum;
import vn.gov.moit.domain.enumeration.LoaiHinhEnum;
import vn.gov.moit.domain.enumeration.LoaiHoSoEnum;
import vn.gov.moit.service.dto.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.Document} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentCustomResponseDTO implements Serializable {

    @Schema(description = "thông tin hồ sơ")
    private UUID id;

    private String name;

    private String code;

    private String nswCode;

    @Schema(description = "thời gian tiếp nhận hồ sơ")
    private Instant receiveTime;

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

    @Schema(description = "số hợp đồng, hóa đơn, thỏa thuận, ...")
    private String contractNumber;

    @Schema(description = "ngày hợp đồng, hóa đơn, thỏa thuận mua bán, ...")
    private Instant contractSignedDate;

    @Schema(description = "công ty xuất nhập khẩu")
    private String contractCompanyName;

    @Schema(description = "thời gian hoàn thành xử lý")
    private Instant completedTime;

    @Schema(description = "cờ đánh dấu hồ sơ đã hoàn thành hay chưa")
    private Boolean isCompleted;

    @Schema(description = "cờ đánh dấu hồ sơ đã cấp phép hay chưa")
    private Boolean isLicensed;

    @Schema(description = "cờ đánh dấu hồ sơ đã điều chỉnh giấy phép chưa")
    private Boolean isEditLicense;

    @Schema(description = "cờ đánh dấu hồ sơ hồ sơ đã thu hồi giấy phép hay chưa")
    private Boolean isRetrieveLicense;

    @Schema(description = "cờ đánh dấu hồ cơ có đang có yêu cầu chỉnh sửa từ DN hay không")
    private Boolean isNswRequestEdit;

    @Schema(description = "cờ đánh dấu hồ sơ có đang có yêu cầu xin rút từ DN hay không")
    private Boolean isNswRecall;

    @Schema(description = "số thứ tự của bước hiện tại")
    private Integer stepStt;

    private ProcessDocDTO process;

    private LicenseDTO license;

    private DocumentTypeDTO documentType;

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


    // duowngtora: thêm thông tin người ký công văn gửi C04(BCA)
    /** id người ký công văn gửi cho C04(BCA) */
    private UUID signUserIdExportCVC04;
    /** tên người ký công văn gửi cho C04(BCA) */
    String signNameExportCVC04;
    /** chức danh ký công văn gửi cho C04(BCA) */
    String signRankExportCVC04;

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

    public Boolean getIsRetrieveLicense() {
        return isRetrieveLicense;
    }

    public void setIsRetrieveLicense(Boolean isRetrieveLicense) {
        this.isRetrieveLicense = isRetrieveLicense;
    }

    public Boolean getIsNswRequestEdit() {
        return isNswRequestEdit;
    }

    public void setIsNswRequestEdit(Boolean isNswRequestEdit) {
        this.isNswRequestEdit = isNswRequestEdit;
    }

    public Boolean getIsNswRecall() {
        return isNswRecall;
    }

    public void setIsNswRecall(Boolean isNswRecall) {
        this.isNswRecall = isNswRecall;
    }

    public Integer getStepStt() {
        return stepStt;
    }

    public void setStepStt(Integer stepStt) {
        this.stepStt = stepStt;
    }

    public ProcessDocDTO getProcess() {
        return process;
    }

    public void setProcess(ProcessDocDTO processDoc) {
        this.process = processDoc;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentCustomResponseDTO)) {
            return false;
        }

        DocumentCustomResponseDTO documentDTO = (DocumentCustomResponseDTO) o;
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
        return "DocumentDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", nswCode='" + getNswCode() + "'" +
            ", receiveTime='" + getReceiveTime() + "'" +
            ", statusName='" + getStatusName() + "'" +
            ", statusCode='" + getStatusCode() + "'" +
            ", oldStatusId='" + getOldStatusId() + "'" +
            ", nswStatusName='" + getNswStatusName() + "'" +
            ", nswStatusCode='" + getNswStatusCode() + "'" +
            ", oldNswStatusId='" + getOldNswStatusId() + "'" +
            ", documentTypeCode='" + getDocumentTypeCode() + "'" +
            ", documentTypeName='" + getDocumentTypeName() + "'" +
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
            ", contractNumber='" + getContractNumber() + "'" +
            ", contractSignedDate='" + getContractSignedDate() + "'" +
            ", contractCompanyName='" + getContractCompanyName() + "'" +
            ", completedTime='" + getCompletedTime() + "'" +
            ", isCompleted='" + getIsCompleted() + "'" +
            ", isLicensed='" + getIsLicensed() + "'" +
            ", isEditLicense='" + getIsEditLicense() + "'" +
            ", isRetrieveLicense='" + getIsRetrieveLicense() + "'" +
            ", isNswRequestEdit='" + getIsNswRequestEdit() + "'" +
            ", isNswRecall='" + getIsNswRecall() + "'" +
            ", stepStt=" + getStepStt() +
            ", process=" + getProcess() +
            ", license=" + getLicense() +
            ", documentType=" + getDocumentType() +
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
