package vn.gov.moit.service.dto.custom.request.search;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.domain.enumeration.LoaiGiayToMuaBanEnum;
import vn.gov.moit.domain.enumeration.LoaiHinhEnum;
import vn.gov.moit.domain.enumeration.LoaiHoSoEnum;
import vn.gov.moit.service.dto.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.Document} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentSearchDto implements Serializable {

    @Schema(description = "Thông tin hồ sơ")
    private UUID id;

//    @Size(max = 255, message = "Tên không được quá 100 ký tự")
    @Schema(description = "Tên hồ sơ")
    private String name;

//    @Size(max = 255, message = "Mã không được quá 50 ký tự")
    @Schema(description = "Mã hồ sơ")
    private String code;

//    @Size(max = 255, message = "Mã NSW không được quá 50 ký tự")
    @Schema(description = "Mã NSW hồ sơ")
    private String nswCode;

    @Schema(description = "Thời gian tiếp nhận hồ sơ")
    private Instant receiveTime;

    @Schema(description = "Thời gian kết thúc tiếp nhận hồ sơ")
    private Instant receiveTime_End;

    @Schema(description = "Thời gian chỉnh sửa hồ sơ lần cuối")
    private Instant lastModifiedTime;

    @Schema(description = "Thời gian kết thúc chỉnh sửa hồ sơ lần cuối")
    private Instant lastModifiedTime_End;

//    @Size(max = 255, message = "Tên trạng thái không được quá 100 ký tự")
    @Schema(description = "Tên trạng thái")
    private String statusName;

//    @Size(max = 255, message = "Mã trạng thái không được quá 50 ký tự")
    @Schema(description = "Mã trạng thái")
    private String statusCode;

    @Schema(description = "ID trạng thái cũ")
    private UUID oldStatusId;

//    @Size(max = 255, message = "Tên trạng thái NSW không được quá 100 ký tự")
    @Schema(description = "Tên trạng thái NSW")
    private String nswStatusName;

//    @Size(max = 255, message = "Mã trạng thái NSW không được quá 50 ký tự")
    @Schema(description = "Mã trạng thái NSW")
    private String nswStatusCode;

    @Schema(description = "ID trạng thái NSW cũ")
    private UUID oldNswStatusId;

//    @Size(max = 255, message = "Mã loại hồ sơ không được quá 50 ký tự")
    @Schema(description = "Mã loại hồ sơ")
    private String documentTypeCode;

//    @Size(max = 255, message = "Tên loại hồ sơ không được quá 100 ký tự")
    @Schema(description = "Tên loại hồ sơ")
    private String documentTypeName;

//    @Pattern(regexp = "^[0-9]{10}$", message = "Mã số thuế phải gồm 10 chữ số")
    @Schema(description = "Mã số thuế")
    private String taxCode;

//    @Size(max = 255, message = "Tên doanh nghiệp không được quá 255 ký tự")
    @Schema(description = "Tên doanh nghiệp")
    private String companyName;

//    @Size(max = 255, message = "Địa chỉ không được quá 255 ký tự")
    @Schema(description = "Địa chỉ")
    private String address;

//    @Pattern(regexp = "^[0-9]{10,15}$", message = "Số điện thoại doanh nghiệp phải từ 10 đến 15 chữ số")
    @Schema(description = "Số điện thoại doanh nghiệp")
    private String companyPhoneNumber;

//    @Size(max = 255, message = "Số fax doanh nghiệp không được quá 20 ký tự")
    @Schema(description = "Fax doanh nghiệp")
    private String companyFax;

//    @Email(message = "Email doanh nghiệp không hợp lệ")
    @Schema(description = "Email doanh nghiệp")
    private String companyEmail;

//    @Size(max = 255, message = "Mã tỉnh thành không được quá 10 ký tự")
    @Schema(description = "Mã tỉnh thành địa chỉ trụ sở chính")
    private String provinceCode;

//    @Size(max = 255, message = "Tên tỉnh thành không được quá 100 ký tự")
    @Schema(description = "Tên tỉnh thành địa chỉ trụ sở chính")
    private String provinceName;

//    @Size(max = 255, message = "Mã quận huyện không được quá 10 ký tự")
    @Schema(description = "Mã quận huyện địa chỉ trụ sở chính")
    private String districtCode;

//    @Size(max = 255, message = "Tên quận huyện không được quá 100 ký tự")
    @Schema(description = "Tên quận huyện địa chỉ trụ sở chính")
    private String districtName;

//    @Size(max = 255, message = "Mã phường xã không được quá 10 ký tự")
    @Schema(description = "Mã phường xã địa chỉ trụ sở chính")
    private String wardCode;

//    @Size(max = 255, message = "Tên phường xã không được quá 100 ký tự")
    @Schema(description = "Tên phường xã địa chỉ trụ sở chính")
    private String wardName;

//    @Size(max = 255, message = "Tên người đại diện không được quá 100 ký tự")
    @Schema(description = "Tên người đại diện")
    private String representativeName;

//    @Size(max = 255, message = "Tên người liên hệ không được quá 100 ký tự")
    @Schema(description = "Tên người liên hệ")
    private String contactName;

//    @Email(message = "Email người liên hệ không hợp lệ")
    @Schema(description = "Email người liên hệ")
    private String contactEmail;

//    @Pattern(regexp = "^[0-9]{10,15}$", message = "Số điện thoại người liên hệ phải từ 10 đến 15 chữ số")
    @Schema(description = "Số điện thoại người liên hệ")
    private String contactPhoneNumber;

//    @Size(max = 255, message = "Số giấy chứng nhận đăng ký kinh doanh không được quá 50 ký tự")
    @Schema(description = "Số giấy chứng nhận đăng ký kinh doanh")
    private String certBussinessRegistryNumber;

//    @Size(max = 255, message = "Nơi cấp giấy chứng nhận đăng ký kinh doanh không được quá 100 ký tự")
    @Schema(description = "Nơi cấp giấy chứng nhận đăng ký kinh doanh")
    private String certBussinessRegistryIssuedBy;

    @Schema(description = "Ngày cấp giấy chứng nhận đăng ký kinh doanh")
    private Instant certBussinessRegistryIssuedDate;

    @Schema(description = "Ngày kết thúc cấp giấy chứng nhận đăng ký kinh doanh")
    private Instant certBussinessRegistryIssuedDate_End;

    @Schema(description = "Ngày cấp giấy chứng nhận đăng ký kinh doanh")
    private Instant issuedDate_Start;

    @Schema(description = "Ngày kết thúc cấp giấy chứng nhận đăng ký kinh doanh")
    private Instant issuedDate_End;

    @Schema(description = "Loại hình")
    private LoaiHinhEnum loaiHinh;

//    @Size(max = 255, message = "Địa chỉ cơ sở sản xuất không được quá 255 ký tự")
    @Schema(description = "Địa chỉ cơ sở sản xuất")
    private String productionAddress;

//    @Pattern(regexp = "^[0-9]{10,15}$", message = "Số điện thoại sản xuất phải từ 10 đến 15 chữ số")
    @Schema(description = "Số điện thoại sản xuất")
    private String productionPhoneNumber;

//    @Size(max = 255, message = "Số fax sản xuất không được quá 20 ký tự")
    @Schema(description = "Fax sản xuất")
    private String productionFax;

//    @Email(message = "Email sản xuất không hợp lệ")
    @Schema(description = "Email sản xuất")
    private String productionEmail;

//    @Size(max = 255, message = "Mã tỉnh thành địa chỉ cơ sở sản xuất không được quá 10 ký tự")
    @Schema(description = "Mã tỉnh thành địa chỉ cơ sở sản xuất")
    private String productionProvinceCode;

//    @Size(max = 255, message = "Tên tỉnh thành địa chỉ cơ sở sản xuất không được quá 100 ký tự")
    @Schema(description = "Tên tỉnh thành địa chỉ cơ sở sản xuất")
    private String productionProvinceName;

//    @Size(max = 255, message = "Mã quận huyện địa chỉ cơ sở sản xuất không được quá 10 ký tự")
    @Schema(description = "Mã quận huyện địa chỉ cơ sở sản xuất")
    private String productionDistrictCode;

//    @Size(max = 255, message = "Tên quận huyện địa chỉ cơ sở sản xuất không được quá 100 ký tự")
    @Schema(description = "Tên quận huyện địa chỉ cơ sở sản xuất")
    private String productionDistrictName;

//    @Size(max = 255, message = "Mã phường xã địa chỉ cơ sở sản xuất không được quá 10 ký tự")
    @Schema(description = "Mã phường xã địa chỉ cơ sở sản xuất")
    private String productionWardCode;

//    @Size(max = 255, message = "Tên phường xã địa chỉ cơ sở sản xuất không được quá 100 ký tự")
    @Schema(description = "Tên phường xã địa chỉ cơ sở sản xuất")
    private String productionWardName;

//    @Size(max = 255, message = "Mục đích không được quá 255 ký tự")
    @Schema(description = "Mục đích")
    private String purpose;

    @Schema(description = "Thời gian xuất nhập khẩu từ")
    private Instant imExportStartDate;

    @Schema(description = "Thời gian kết thúc xuất nhập khẩu từ")
    private Instant imExportStartDate_End;

    @Schema(description = "Thời gian xuất nhập khẩu đến")
    private Instant imExportEndDate;

    @Schema(description = "Thời gian kết thúc xuất nhập khẩu đến")
    private Instant imExportEndDate_End;

//    @Min(value = 0, message = "Số lần thực hiện không được nhỏ hơn 0")
    @Schema(description = "Số lần thực hiện")
    private Integer imExportNumberOfTimes;

    @Schema(description = "Hình thức hồ sơ (hồ sơ cấp mới/hồ sơ gia hạn)")
    private HinhThucHoSoEnum hinhThuc;

    @Schema(description = "Loại hồ sơ (xuất khẩu/nhập khẩu)")
    private LoaiHoSoEnum loaiHoSo;

//    @Size(max = 255, message = "Số giấy phép đã cấp không được quá 50 ký tự")
    @Schema(description = "Số giấy phép đã cấp")
    private String licensedNumber;

//    @Size(max = 255, message = "Lý do gia hạn không được quá 255 ký tự")
    @Schema(description = "Lý do gia hạn")
    private String extensionReason;

    @Schema(description = "Loại giấy tờ mua bán")
    private LoaiGiayToMuaBanEnum loaiGiayToMuaBan;

//    @Size(max = 255, message = "Số hợp đồng không được quá 50 ký tự")
    @Schema(description = "Số hợp đồng, hóa đơn, thỏa thuận, ...")
    private String contractNumber;

    @Schema(description = "Ngày hợp đồng, hóa đơn, thỏa thuận mua bán, ...")
    private Instant contractSignedDate;

    @Schema(description = "Ngày kết thúc hợp đồng, hóa đơn, thỏa thuận mua bán, ...")
    private Instant contractSignedDate_End;

//    @Size(max = 255, message = "Tên công ty xuất nhập khẩu không được quá 100 ký tự")
    @Schema(description = "Công ty xuất nhập khẩu")
    private String contractCompanyName;

    @Schema(description = "Thời gian hoàn thành xử lý")
    private Instant completedTime;

    @Schema(description = "Thời gian kết thúc hoàn thành xử lý")
    private Instant completedTime_End;

    @Schema(description = "Cờ đánh dấu hồ sơ đã hoàn thành hay chưa")
    private Boolean isCompleted;

    @Schema(description = "Cờ đánh dấu hồ sơ đã cấp phép hay chưa")
    private Boolean isLicensed;

    @Schema(description = "Cờ đánh dấu hồ sơ đã điều chỉnh giấy phép chưa")
    private Boolean isEditLicense;

    @Schema(description = "Cờ đánh dấu hồ sơ đã thu hồi giấy phép hay chưa")
    private Boolean isRetrieveLicense;

    @Schema(description = "Cờ đánh dấu hồ sơ có đang có yêu cầu chỉnh sửa từ DN hay không")
    private Boolean isNswRequestEdit;

    @Schema(description = "Cờ đánh dấu hồ sơ có đang có yêu cầu xin rút từ DN hay không")
    private Boolean isNswWithdraw;

//    @Min(value = 1, message = "Số thứ tự bước hiện tại phải lớn hơn hoặc bằng 1")
    @Schema(description = "Số thứ tự của bước hiện tại")
    private Integer stepStt;

    @Schema(description = "tên trạng thái theo bước")
    private String stepStatusName;

    @Schema(description = "tên trạng thái cũ theo bước")
    private UUID oldStepStatusId;

    @Schema(description = "tên bước đang xử lý")
    private String processingStepDocName;

    @Schema(description = "id bước đang xử lý")
    private UUID processingStepDocId;

    private ProcessDocDTO processDoc;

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

    private StepStatusDTO stepStatus;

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

    public Instant getIssuedDate_Start() {
        return issuedDate_Start;
    }

    public void setIssuedDate_Start(Instant issuedDate) {
        this.issuedDate_Start = issuedDate;
    }

    public Instant getIssuedDate_End() {
        return issuedDate_End;
    }

    public void setIssuedDate_End(Instant issuedDate_End) {
        this.issuedDate_End = issuedDate_End;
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


    public String getStepStatusName() {
        return stepStatusName;
    }

    public void setStepStatusName(String stepStatusName) {
        this.stepStatusName = stepStatusName;
    }

    public UUID getOldStepStatusId() {
        return oldStepStatusId;
    }

    public void setOldStepStatusId(UUID oldStepStatusId) {
        this.oldStepStatusId = oldStepStatusId;
    }

    public String getProcessingStepDocName() {
        return processingStepDocName;
    }

    public void setProcessingStepDocName(String processingStepDocName) {
        this.processingStepDocName = processingStepDocName;
    }

    public UUID getProcessingStepDocId() {
        return processingStepDocId;
    }

    public void setProcessingStepDocId(UUID processingStepDocId) {
        this.processingStepDocId = processingStepDocId;
    }

    public ProcessDocDTO getProcessDoc() {
        return processDoc;
    }

    public void setProcessDoc(ProcessDocDTO processDoc) {
        this.processDoc = processDoc;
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

    public StepStatusDTO getStepStatus() {
        return stepStatus;
    }

    public void setStepStatus(StepStatusDTO stepStatus) {
        this.stepStatus = stepStatus;
    }

    public Instant getReceiveTime_End() {
        return receiveTime_End;
    }

    public void setReceiveTime_End(Instant receiveTime_End) {
        this.receiveTime_End = receiveTime_End;
    }

    public Instant getLastModifiedTime_End() {
        return lastModifiedTime_End;
    }

    public void setLastModifiedTime_End(Instant lastModifiedTime_End) {
        this.lastModifiedTime_End = lastModifiedTime_End;
    }

    public Instant getCertBussinessRegistryIssuedDate_End() {
        return certBussinessRegistryIssuedDate_End;
    }

    public void setCertBussinessRegistryIssuedDate_End(Instant certBussinessRegistryIssuedDate_End) {
        this.certBussinessRegistryIssuedDate_End = certBussinessRegistryIssuedDate_End;
    }

    public Instant getImExportStartDate_End() {
        return imExportStartDate_End;
    }

    public void setImExportStartDate_End(Instant imExportStartDate_End) {
        this.imExportStartDate_End = imExportStartDate_End;
    }

    public Instant getImExportEndDate_End() {
        return imExportEndDate_End;
    }

    public void setImExportEndDate_End(Instant imExportEndDate_End) {
        this.imExportEndDate_End = imExportEndDate_End;
    }

    public Instant getContractSignedDate_End() {
        return contractSignedDate_End;
    }

    public void setContractSignedDate_End(Instant contractSignedDate_End) {
        this.contractSignedDate_End = contractSignedDate_End;
    }

    public Instant getCompletedTime_End() {
        return completedTime_End;
    }

    public void setCompletedTime_End(Instant completedTime_End) {
        this.completedTime_End = completedTime_End;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentSearchDto)) {
            return false;
        }

        DocumentSearchDto documentDTO = (DocumentSearchDto) o;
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
        return "DocumentSearchDTO{" +
            "id='" + getId() + "'" +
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
            ", isNswWithdraw='" + getIsNswWithdraw() + "'" +
            ", stepStt=" + getStepStt() +
            ", processDoc=" + getProcessDoc() +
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
