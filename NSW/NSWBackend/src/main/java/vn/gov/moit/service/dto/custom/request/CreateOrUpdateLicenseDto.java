package vn.gov.moit.service.dto.custom.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import lombok.experimental.FieldNameConstants;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.domain.enumeration.LoaiGiayToMuaBanEnum;
import vn.gov.moit.domain.enumeration.LoaiHinhEnum;
import vn.gov.moit.domain.enumeration.LoaiHoSoEnum;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
import vn.gov.moit.service.dto.UserDTO;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

/**
 * A DTO for the {@link vn.gov.moit.domain.License} entity.
 */
@Schema(description = "giấy phép")
@FieldNameConstants
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CreateOrUpdateLicenseDto implements Serializable {

    private UUID id;

    private String name;

    private String code;

    @Schema(description = "phiên bản giấy phép")
    private Integer version;

    @Schema(description = "ngày cấp")
    private Instant issuedDate;

    @Schema(description = "tên cơ quan cấp")
    private String issuedByName;

    @Schema(description = "tên cơ quan chủ quản")
    private String governingBodyName;

    @Schema(description = "ngày ký")
    private Instant signDate;

    @Schema(description = "tên người ký")
    private String signName;

    @Schema(description = "ngày có hiệu lực")
    private Instant effectiveDate;

    @Schema(description = "ngày hết hiệu lực")
    private Instant expiryDate;

    @Schema(description = "số giấp phép")
    private String licenseNumber;

    @Schema(description = "id trên hệ thống FileServer")
    private UUID idInFileServer;

    @Schema(description = "tên tệp tin giấy phép")
    private String licenseFileName;

    @Schema(description = "nội dung tệp tin giấy phép")
    @Lob
    private String licenseFileContent;

    @Schema(description = "loại hình")
    private LoaiHinhEnum loaiHinh;

    @Schema(description = "mục đích")
    private String purpose;

    @Schema(description = "phương tiện và điều kiện vận chuyển")
    private String transportationInfo;

    @Schema(description = "thời gian bắt đầu xuất/nhập khẩu")
    private Instant imExportStartDate;

    @Schema(description = "thời gian kết thúc xuất/nhập khẩu")
    private Instant imExportEndDate;

    @Schema(description = "số lần thực hiện")
    private Integer imExportNumberOfTimes;

    @Schema(description = "thời gian và số lần nhập khẩu")
    private String imExportDateAndNumberOfTimes;

    @Schema(description = "hình thức")
    private HinhThucHoSoEnum hinhThuc;

    @Schema(description = "loại hồ sơ")
    private LoaiHoSoEnum loaiHoSo;

    @Schema(description = "loại giấy tờ mua bán")
    private LoaiGiayToMuaBanEnum loaiGiayToMuaBan;

    @Schema(
        description = "sở hữu loaiGiayToMuaBan trong giấy phép (Là chữ “của” nếu là hóa đơn, là chữ “ký với” nếu là hợp đồng/ thỏa thuận mua bán/ đơn đặt hàng)"
    )
    private String soHuuLoaiGiayToMuaBan;

    @Schema(description = "số hợp đồng, hóa đơn, thỏa thuận, ...")
    private String contractNumber;

    @Schema(description = "ngày hợp đồng, hóa đơn, thỏa thuận mua bán, ...")
    private Instant contractSignedDate;

    @Schema(description = "công ty xuất nhập khẩu")
    private String contractCompanyName;

    @Schema(description = "text quyền hạn ký (Text ký thay)")
    private String textDeligateSign;

    @Schema(description = "text chức danh ký")
    private String textRankSign;

    @Schema(description = "địa chỉ của doanh nghiệp")
    private String address;

    @Schema(description = "mã tỉnh thành địa chỉ trụ sở chính của doanh nghiệp")
    private String provinceCode;

    @Schema(description = "mã quận huyện địa chỉ trụ sở chính của doanh nghiệp")
    private String districtCode;

    @Schema(description = "mã phường xã địa chỉ trụ sở chính của doanh nghiệp")
    private String wardCode;

    @Schema(description = "mã số thuế doanh nghiệp")
    private String taxCode;

    @Schema(description = "cờ đánh dấu giấy phép đã gửi đến NSW chưa")
    private Boolean isSendLicense = false;

    @Schema(description = "cờ đánh dấu giấy đã điều chỉnh chưa")
    private Boolean isEditLicense = false;

    @Schema(description = "cờ đánh dấu giấy phép đã thu hồi chưa")
    private Boolean isRetrieveLicense = false;

    @Schema(description = "ngày soạn giấy phép")
    private Instant createdDate;

    @Schema(description = "tên người soạn giấy phép")
    private String createdName;

    @Schema(description = "thời gian sửa giấy phép lần gần nhất")
    private Instant modifiedDate;
    private DocumentDTO document;

    @Schema(description = "tên người gần nhất sửa giấy phép")
    private String modifiedName;
    private UserDTO issuedBy;

	private UserDTO created;

    private UserDTO modified;

    private List<LicenseBorderGateDTO> borderGateLists = new ArrayList<>();

    private List<LicenseDrugPrecursorDTO> drugPrecursorLists = new ArrayList<>();


    /** lý do điều chỉnh giấy phép: gửi lên trong TH sửa */
    private String reasonEdit;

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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Instant getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(Instant issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getIssuedByName() {
        return issuedByName;
    }

    public void setIssuedByName(String issuedByName) {
        this.issuedByName = issuedByName;
    }

    public String getGoverningBodyName() {
        return governingBodyName;
    }

    public void setGoverningBodyName(String governingBodyName) {
        this.governingBodyName = governingBodyName;
    }

    public Instant getSignDate() {
        return signDate;
    }

    public void setSignDate(Instant signDate) {
        this.signDate = signDate;
    }

    public String getSignName() {
        return signName;
    }

    public void setSignName(String signName) {
        this.signName = signName;
    }

    public Instant getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(Instant effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public Instant getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Instant expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getLicenseFileName() {
        return licenseFileName;
    }

    public void setLicenseFileName(String licenseFileName) {
        this.licenseFileName = licenseFileName;
    }

    public String getLicenseFileContent() {
        return licenseFileContent;
    }

    public void setLicenseFileContent(String licenseFileContent) {
        this.licenseFileContent = licenseFileContent;
    }

    public LoaiHinhEnum getLoaiHinh() {
        return loaiHinh;
    }

    public void setLoaiHinh(LoaiHinhEnum loaiHinh) {
        this.loaiHinh = loaiHinh;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getTransportationInfo() {
        return transportationInfo;
    }

    public void setTransportationInfo(String transportationInfo) {
        this.transportationInfo = transportationInfo;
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

    public String getImExportDateAndNumberOfTimes() {
        return imExportDateAndNumberOfTimes;
    }

    public void setImExportDateAndNumberOfTimes(String imExportDateAndNumberOfTimes) {
        this.imExportDateAndNumberOfTimes = imExportDateAndNumberOfTimes;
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


    public LoaiGiayToMuaBanEnum getLoaiGiayToMuaBan() {
        return loaiGiayToMuaBan;
    }

    public void setLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.loaiGiayToMuaBan = loaiGiayToMuaBan;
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

    public String getTextDeligateSign() {
        return textDeligateSign;
    }

    public void setTextDeligateSign(String textDeligateSign) {
        this.textDeligateSign = textDeligateSign;
    }

    public String getTextRankSign() {
        return textRankSign;
    }

    public void setTextRankSign(String textRankSign) {
        this.textRankSign = textRankSign;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getDistrictCode() {
        return districtCode;
    }

    public void setDistrictCode(String districtCode) {
        this.districtCode = districtCode;
    }

    public String getWardCode() {
        return wardCode;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public String getTaxCode() {
        return taxCode;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public Boolean getIsSendLicense() {
        return isSendLicense;
    }

    public void setIsSendLicense(Boolean isSendLicense) {
        this.isSendLicense = isSendLicense;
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

    public String getModifiedName() {
        return modifiedName;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }
    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    public UserDTO getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(UserDTO issuedBy) {
        this.issuedBy = issuedBy;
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


    public List<LicenseBorderGateDTO> getBorderGateLists() {
        return borderGateLists;
    }

    public void setBorderGateLists(List<LicenseBorderGateDTO> borderGateLists) {
        this.borderGateLists = borderGateLists;
    }

    public List<LicenseDrugPrecursorDTO> getDrugPrecursorLists() {
        return drugPrecursorLists;
    }

    public void setDrugPrecursorLists(List<LicenseDrugPrecursorDTO> drugPrecursorLists) {
        this.drugPrecursorLists = drugPrecursorLists;
    }

    public String getReasonEdit() {
        return reasonEdit;
    }

    public void setReasonEdit(String reasonEdit) {
        this.reasonEdit = reasonEdit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CreateOrUpdateLicenseDto)) {
            return false;
        }

        CreateOrUpdateLicenseDto licenseDTO = (CreateOrUpdateLicenseDto) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, licenseDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CreateOrUpdateLicenseDto{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", version=" + getVersion() +
            ", issuedDate='" + getIssuedDate() + "'" +
            ", issuedByName='" + getIssuedByName() + "'" +
            ", governingBodyName='" + getGoverningBodyName() + "'" +
            ", signDate='" + getSignDate() + "'" +
            ", signName='" + getSignName() + "'" +
            ", effectiveDate='" + getEffectiveDate() + "'" +
            ", expiryDate='" + getExpiryDate() + "'" +
            ", licenseNumber='" + getLicenseNumber() + "'" +
            ", licenseFileName='" + getLicenseFileName() + "'" +
            ", licenseFileContent='" + getLicenseFileContent() + "'" +
            ", loaiHinh='" + getLoaiHinh() + "'" +
            ", purpose='" + getPurpose() + "'" +
            ", transportationInfo='" + getTransportationInfo() + "'" +
            ", imExportStartDate='" + getImExportStartDate() + "'" +
            ", imExportEndDate='" + getImExportEndDate() + "'" +
            ", imExportNumberOfTimes=" + getImExportNumberOfTimes() +
            ", imExportDateAndNumberOfTimes='" + getImExportDateAndNumberOfTimes() + "'" +
            ", hinhThuc='" + getHinhThuc() + "'" +
            ", loaiHoSo='" + getLoaiHoSo() + "'" +
            ", isSendLicense='" + getIsSendLicense() + "'" +
            ", isEditLicense='" + getIsEditLicense() + "'" +
            ", isRetrieveLicense='" + getIsRetrieveLicense() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", createdName='" + getCreatedName() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", modifiedName='" + getModifiedName() + "'" +
            ", issuedBy=" + getIssuedBy() +
            ", created=" + getCreated() +
            ", modified=" + getModified() +
            ", document=" + getDocument() +
            ", issuedBy=" + getIssuedBy() +
            ", borderGateLists=" + getBorderGateLists() +
            ", drugPrecursorList=" + getDrugPrecursorLists() +
            "}";
    }
}
