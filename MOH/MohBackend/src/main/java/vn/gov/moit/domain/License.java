package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.domain.enumeration.LoaiGiayToMuaBanEnum;
import vn.gov.moit.domain.enumeration.LoaiHinhEnum;
import vn.gov.moit.domain.enumeration.LoaiHoSoEnum;

/**
 * giấy phép
 */
@Entity
@Table(name = "license")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class License implements Serializable {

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
     * phiên bản giấy phép
     */
    @Column(name = "version")
    private Integer version;

    /**
     * ngày cấp
     */
    @Column(name = "issued_date")
    private Instant issuedDate;

    /**
     * tên cơ quan cấp
     */
    @Column(name = "issued_by_name")
    private String issuedByName;

    /**
     * tên cơ quan chủ quản
     */
    @Column(name = "governing_body_name")
    private String governingBodyName;

    /**
     * ngày ký
     */
    @Column(name = "sign_date")
    private Instant signDate;

    /**
     * tên người ký
     */
    @Column(name = "sign_name")
    private String signName;

    /**
     * ngày có hiệu lực
     */
    @Column(name = "effective_date")
    private Instant effectiveDate;

    /**
     * ngày hết hiệu lực
     */
    @Column(name = "expiry_date")
    private Instant expiryDate;

    /**
     * số giấp phép
     */
    @Column(name = "license_number")
    private String licenseNumber;

    /**
     * id trên hệ thống FileServer
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

    /**
     * tên tệp tin giấy phép
     */
    @Column(name = "license_file_name")
    private String licenseFileName;

    //    /**
    //     * nội dung tệp tin giấy phép
    //     */
    //    @Lob
    //    @Column(name = "license_file_content")
    //    private String licenseFileContent;

    /**
     * loại hình
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_hinh")
    private LoaiHinhEnum loaiHinh;

    /**
     * mục đích
     */
    @Size(max = 4000)
    @Column(name = "purpose", length = 4000)
    private String purpose;

    /**
     * phương tiện và điều kiện vận chuyển
     */
    @Column(name = "transportation_info")
    private String transportationInfo;

    /**
     * thời gian bắt đầu xuất/nhập khẩu
     */
    @Column(name = "im_export_start_date")
    private Instant imExportStartDate;

    /**
     * thời gian kết thúc xuất/nhập khẩu
     */
    @Column(name = "im_export_end_date")
    private Instant imExportEndDate;

    /**
     * số lần thực hiện
     */
    @Column(name = "im_export_number_of_times")
    private Integer imExportNumberOfTimes;

    /**
     * thời gian và số lần nhập khẩu
     */
    @Column(name = "im_export_date_and_number_of_times")
    private String imExportDateAndNumberOfTimes;

    /**
     * hình thức
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "hinh_thuc")
    private HinhThucHoSoEnum hinhThuc;

    /**
     * loại hồ sơ
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_ho_so")
    private LoaiHoSoEnum loaiHoSo;

    /**
     * loại giấy tờ mua bán
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_giay_to_mua_ban")
    private LoaiGiayToMuaBanEnum loaiGiayToMuaBan;

    /**
     * sở hữu loaiGiayToMuaBan trong giấy phép (Là chữ “của” nếu là hóa đơn, là chữ “ký với” nếu là hợp đồng/ thỏa thuận mua bán/ đơn đặt hàng)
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
     * text quyền hạn ký (Text ký thay)
     */
    @Column(name = "text_deligate_sign")
    private String textDeligateSign;

    /**
     * text chức danh ký
     */
    @Column(name = "text_rank_sign")
    private String textRankSign;

    /**
     * địa chỉ của doanh nghiệp
     */
    @Column(name = "address")
    private String address;

    /**
     * mã tỉnh thành địa chỉ trụ sở chính của doanh nghiệp
     */
    @Column(name = "province_code")
    private String provinceCode;

    /**
     * mã quận huyện địa chỉ trụ sở chính của doanh nghiệp
     */
    @Column(name = "district_code")
    private String districtCode;

    /**
     * mã phường xã địa chỉ trụ sở chính của doanh nghiệp
     */
    @Column(name = "ward_code")
    private String wardCode;

    /**
     * mã số thuế doanh nghiệp
     */
    @Column(name = "tax_code")
    private String taxCode;

    /**
     * cờ đánh dấu giấy phép đã gửi đến NSW chưa
     */
    @Column(name = "is_send_license")
    private Boolean isSendLicense;

    /**
     * cờ đánh dấu giấy đã điều chỉnh chưa
     */
    @Column(name = "is_edit_license")
    private Boolean isEditLicense;

    /**
     * cờ đánh dấu giấy phép đã thu hồi chưa
     */
    @Column(name = "is_retrieve_license")
    private Boolean isRetrieveLicense;

    /**
     * ngày soạn giấy phép
     */
    @Column(name = "created_date")
    private Instant createdDate;

    /**
     * tên người soạn giấy phép
     */
    @Column(name = "created_name")
    private String createdName;

    /**
     * thời gian sửa giấy phép lần gần nhất
     */
    @Column(name = "modified_date")
    private Instant modifiedDate;

    /**
     * tên người gần nhất sửa giấy phép
     */
    @Column(name = "modified_name")
    private String modifiedName;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "licenses")
    @JsonIgnoreProperties(value = { "licenses" }, allowSetters = true)
    private Set<LicenseBorderGate> borderGateLists = new HashSet<>();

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
    private User created;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User modified;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "license")
    @JsonIgnoreProperties(value = { "license", "quantityUnit", "originCountry" }, allowSetters = true)
    private Set<LicenseDrugPrecursor> drugPrecursorLists = new HashSet<>();

    @JsonIgnoreProperties(
        value = {
            "process",
            "editLicenseProcess",
            "retrieveLicenseProcess",
            "license",
            "borderGateLists",
            "customFormalityLists",
            "vehicleLists",
            "documentType",
            "expert",
            "issuedBy",
            "requestEditLicenseUser",
            "approveEditLicenseUser",
            "requestRetrieveLicenseUser",
            "approveRetrieveLicenseUser",
            "status",
            "nswStatus",
            "province",
            "district",
            "ward",
            "productionProvince",
            "productionDistrict",
            "productionWard",
            "stepStatus",
            "userInDocuments",
            "drugPrecursorLists",
            "docAttachmentLists",
            "docSupportLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "license")
    private Document document;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public License id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public License name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public License code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getVersion() {
        return this.version;
    }

    public License version(Integer version) {
        this.setVersion(version);
        return this;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Instant getIssuedDate() {
        return this.issuedDate;
    }

    public License issuedDate(Instant issuedDate) {
        this.setIssuedDate(issuedDate);
        return this;
    }

    public void setIssuedDate(Instant issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getIssuedByName() {
        return this.issuedByName;
    }

    public License issuedByName(String issuedByName) {
        this.setIssuedByName(issuedByName);
        return this;
    }

    public void setIssuedByName(String issuedByName) {
        this.issuedByName = issuedByName;
    }

    public String getGoverningBodyName() {
        return this.governingBodyName;
    }

    public License governingBodyName(String governingBodyName) {
        this.setGoverningBodyName(governingBodyName);
        return this;
    }

    public void setGoverningBodyName(String governingBodyName) {
        this.governingBodyName = governingBodyName;
    }

    public Instant getSignDate() {
        return this.signDate;
    }

    public License signDate(Instant signDate) {
        this.setSignDate(signDate);
        return this;
    }

    public void setSignDate(Instant signDate) {
        this.signDate = signDate;
    }

    public String getSignName() {
        return this.signName;
    }

    public License signName(String signName) {
        this.setSignName(signName);
        return this;
    }

    public void setSignName(String signName) {
        this.signName = signName;
    }

    public Instant getEffectiveDate() {
        return this.effectiveDate;
    }

    public License effectiveDate(Instant effectiveDate) {
        this.setEffectiveDate(effectiveDate);
        return this;
    }

    public void setEffectiveDate(Instant effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public Instant getExpiryDate() {
        return this.expiryDate;
    }

    public License expiryDate(Instant expiryDate) {
        this.setExpiryDate(expiryDate);
        return this;
    }

    public void setExpiryDate(Instant expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getLicenseNumber() {
        return this.licenseNumber;
    }

    public License licenseNumber(String licenseNumber) {
        this.setLicenseNumber(licenseNumber);
        return this;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public UUID getIdInFileServer() {
        return this.idInFileServer;
    }

    public License idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getLicenseFileName() {
        return this.licenseFileName;
    }

    public License licenseFileName(String licenseFileName) {
        this.setLicenseFileName(licenseFileName);
        return this;
    }

    public void setLicenseFileName(String licenseFileName) {
        this.licenseFileName = licenseFileName;
    }

    //
    //    public String getLicenseFileContent() {
    //        return this.licenseFileContent;
    //    }
    //
    //    public License licenseFileContent(String licenseFileContent) {
    //        this.setLicenseFileContent(licenseFileContent);
    //        return this;
    //    }
    //
    //    public void setLicenseFileContent(String licenseFileContent) {
    //        this.licenseFileContent = licenseFileContent;
    //    }

    public LoaiHinhEnum getLoaiHinh() {
        return this.loaiHinh;
    }

    public License loaiHinh(LoaiHinhEnum loaiHinh) {
        this.setLoaiHinh(loaiHinh);
        return this;
    }

    public void setLoaiHinh(LoaiHinhEnum loaiHinh) {
        this.loaiHinh = loaiHinh;
    }

    public String getPurpose() {
        return this.purpose;
    }

    public License purpose(String purpose) {
        this.setPurpose(purpose);
        return this;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getTransportationInfo() {
        return this.transportationInfo;
    }

    public License transportationInfo(String transportationInfo) {
        this.setTransportationInfo(transportationInfo);
        return this;
    }

    public void setTransportationInfo(String transportationInfo) {
        this.transportationInfo = transportationInfo;
    }

    public Instant getImExportStartDate() {
        return this.imExportStartDate;
    }

    public License imExportStartDate(Instant imExportStartDate) {
        this.setImExportStartDate(imExportStartDate);
        return this;
    }

    public void setImExportStartDate(Instant imExportStartDate) {
        this.imExportStartDate = imExportStartDate;
    }

    public Instant getImExportEndDate() {
        return this.imExportEndDate;
    }

    public License imExportEndDate(Instant imExportEndDate) {
        this.setImExportEndDate(imExportEndDate);
        return this;
    }

    public void setImExportEndDate(Instant imExportEndDate) {
        this.imExportEndDate = imExportEndDate;
    }

    public Integer getImExportNumberOfTimes() {
        return this.imExportNumberOfTimes;
    }

    public License imExportNumberOfTimes(Integer imExportNumberOfTimes) {
        this.setImExportNumberOfTimes(imExportNumberOfTimes);
        return this;
    }

    public void setImExportNumberOfTimes(Integer imExportNumberOfTimes) {
        this.imExportNumberOfTimes = imExportNumberOfTimes;
    }

    public String getImExportDateAndNumberOfTimes() {
        return this.imExportDateAndNumberOfTimes;
    }

    public License imExportDateAndNumberOfTimes(String imExportDateAndNumberOfTimes) {
        this.setImExportDateAndNumberOfTimes(imExportDateAndNumberOfTimes);
        return this;
    }

    public void setImExportDateAndNumberOfTimes(String imExportDateAndNumberOfTimes) {
        this.imExportDateAndNumberOfTimes = imExportDateAndNumberOfTimes;
    }

    public HinhThucHoSoEnum getHinhThuc() {
        return this.hinhThuc;
    }

    public License hinhThuc(HinhThucHoSoEnum hinhThuc) {
        this.setHinhThuc(hinhThuc);
        return this;
    }

    public void setHinhThuc(HinhThucHoSoEnum hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public LoaiHoSoEnum getLoaiHoSo() {
        return this.loaiHoSo;
    }

    public License loaiHoSo(LoaiHoSoEnum loaiHoSo) {
        this.setLoaiHoSo(loaiHoSo);
        return this;
    }

    public void setLoaiHoSo(LoaiHoSoEnum loaiHoSo) {
        this.loaiHoSo = loaiHoSo;
    }

    public LoaiGiayToMuaBanEnum getLoaiGiayToMuaBan() {
        return this.loaiGiayToMuaBan;
    }

    public License loaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.setLoaiGiayToMuaBan(loaiGiayToMuaBan);
        return this;
    }

    public void setLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.loaiGiayToMuaBan = loaiGiayToMuaBan;
    }

    public String getSoHuuLoaiGiayToMuaBan() {
        return this.soHuuLoaiGiayToMuaBan;
    }

    public License soHuuLoaiGiayToMuaBan(String soHuuLoaiGiayToMuaBan) {
        this.setSoHuuLoaiGiayToMuaBan(soHuuLoaiGiayToMuaBan);
        return this;
    }

    public void setSoHuuLoaiGiayToMuaBan(String soHuuLoaiGiayToMuaBan) {
        this.soHuuLoaiGiayToMuaBan = soHuuLoaiGiayToMuaBan;
    }

    public String getContractNumber() {
        return this.contractNumber;
    }

    public License contractNumber(String contractNumber) {
        this.setContractNumber(contractNumber);
        return this;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Instant getContractSignedDate() {
        return this.contractSignedDate;
    }

    public License contractSignedDate(Instant contractSignedDate) {
        this.setContractSignedDate(contractSignedDate);
        return this;
    }

    public void setContractSignedDate(Instant contractSignedDate) {
        this.contractSignedDate = contractSignedDate;
    }

    public String getContractCompanyName() {
        return this.contractCompanyName;
    }

    public License contractCompanyName(String contractCompanyName) {
        this.setContractCompanyName(contractCompanyName);
        return this;
    }

    public void setContractCompanyName(String contractCompanyName) {
        this.contractCompanyName = contractCompanyName;
    }

    public String getTextDeligateSign() {
        return this.textDeligateSign;
    }

    public License textDeligateSign(String textDeligateSign) {
        this.setTextDeligateSign(textDeligateSign);
        return this;
    }

    public void setTextDeligateSign(String textDeligateSign) {
        this.textDeligateSign = textDeligateSign;
    }

    public String getTextRankSign() {
        return this.textRankSign;
    }

    public License textRankSign(String textRankSign) {
        this.setTextRankSign(textRankSign);
        return this;
    }

    public void setTextRankSign(String textRankSign) {
        this.textRankSign = textRankSign;
    }

    public String getAddress() {
        return this.address;
    }

    public License address(String address) {
        this.setAddress(address);
        return this;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getProvinceCode() {
        return this.provinceCode;
    }

    public License provinceCode(String provinceCode) {
        this.setProvinceCode(provinceCode);
        return this;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getDistrictCode() {
        return this.districtCode;
    }

    public License districtCode(String districtCode) {
        this.setDistrictCode(districtCode);
        return this;
    }

    public void setDistrictCode(String districtCode) {
        this.districtCode = districtCode;
    }

    public String getWardCode() {
        return this.wardCode;
    }

    public License wardCode(String wardCode) {
        this.setWardCode(wardCode);
        return this;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public String getTaxCode() {
        return this.taxCode;
    }

    public License taxCode(String taxCode) {
        this.setTaxCode(taxCode);
        return this;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public Boolean getIsSendLicense() {
        return this.isSendLicense;
    }

    public License isSendLicense(Boolean isSendLicense) {
        this.setIsSendLicense(isSendLicense);
        return this;
    }

    public void setIsSendLicense(Boolean isSendLicense) {
        this.isSendLicense = isSendLicense;
    }

    public Boolean getIsEditLicense() {
        return this.isEditLicense;
    }

    public License isEditLicense(Boolean isEditLicense) {
        this.setIsEditLicense(isEditLicense);
        return this;
    }

    public void setIsEditLicense(Boolean isEditLicense) {
        this.isEditLicense = isEditLicense;
    }

    public Boolean getIsRetrieveLicense() {
        return this.isRetrieveLicense;
    }

    public License isRetrieveLicense(Boolean isRetrieveLicense) {
        this.setIsRetrieveLicense(isRetrieveLicense);
        return this;
    }

    public void setIsRetrieveLicense(Boolean isRetrieveLicense) {
        this.isRetrieveLicense = isRetrieveLicense;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public License createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public License createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public License modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public License modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Set<LicenseBorderGate> getBorderGateLists() {
        return this.borderGateLists;
    }

    public void setBorderGateLists(Set<LicenseBorderGate> licenseBorderGates) {
        if (this.borderGateLists != null) {
            this.borderGateLists.forEach(i -> i.setLicenses(null));
        }
        if (licenseBorderGates != null) {
            licenseBorderGates.forEach(i -> i.setLicenses(this));
        }
        this.borderGateLists = licenseBorderGates;
    }

    public License borderGateLists(Set<LicenseBorderGate> licenseBorderGates) {
        this.setBorderGateLists(licenseBorderGates);
        return this;
    }

    public License addBorderGateList(LicenseBorderGate licenseBorderGate) {
        this.borderGateLists.add(licenseBorderGate);
        licenseBorderGate.setLicenses(this);
        return this;
    }

    public License removeBorderGateList(LicenseBorderGate licenseBorderGate) {
        this.borderGateLists.remove(licenseBorderGate);
        licenseBorderGate.setLicenses(null);
        return this;
    }

    public User getIssuedBy() {
        return this.issuedBy;
    }

    public void setIssuedBy(User user) {
        this.issuedBy = user;
    }

    public License issuedBy(User user) {
        this.setIssuedBy(user);
        return this;
    }

    public User getCreated() {
        return this.created;
    }

    public void setCreated(User user) {
        this.created = user;
    }

    public License created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public License modified(User user) {
        this.setModified(user);
        return this;
    }

    public Set<LicenseDrugPrecursor> getDrugPrecursorLists() {
        return this.drugPrecursorLists;
    }

    public void setDrugPrecursorLists(Set<LicenseDrugPrecursor> licenseDrugPrecursors) {
        if (this.drugPrecursorLists != null) {
            this.drugPrecursorLists.forEach(i -> i.setLicense(null));
        }
        if (licenseDrugPrecursors != null) {
            licenseDrugPrecursors.forEach(i -> i.setLicense(this));
        }
        this.drugPrecursorLists = licenseDrugPrecursors;
    }

    public License drugPrecursorLists(Set<LicenseDrugPrecursor> licenseDrugPrecursors) {
        this.setDrugPrecursorLists(licenseDrugPrecursors);
        return this;
    }

    public License addDrugPrecursorList(LicenseDrugPrecursor licenseDrugPrecursor) {
        this.drugPrecursorLists.add(licenseDrugPrecursor);
        licenseDrugPrecursor.setLicense(this);
        return this;
    }

    public License removeDrugPrecursorList(LicenseDrugPrecursor licenseDrugPrecursor) {
        this.drugPrecursorLists.remove(licenseDrugPrecursor);
        licenseDrugPrecursor.setLicense(null);
        return this;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        if (this.document != null) {
            this.document.setLicense(null);
        }
        if (document != null) {
            document.setLicense(this);
        }
        this.document = document;
    }

    public License document(Document document) {
        this.setDocument(document);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof License)) {
            return false;
        }
        return getId() != null && getId().equals(((License) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "License{" +
            "id=" + getId() +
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
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", licenseFileName='" + getLicenseFileName() + "'" +
//            ", licenseFileContent='" + getLicenseFileContent() + "'" +
            ", loaiHinh='" + getLoaiHinh() + "'" +
            ", purpose='" + getPurpose() + "'" +
            ", transportationInfo='" + getTransportationInfo() + "'" +
            ", imExportStartDate='" + getImExportStartDate() + "'" +
            ", imExportEndDate='" + getImExportEndDate() + "'" +
            ", imExportNumberOfTimes=" + getImExportNumberOfTimes() +
            ", imExportDateAndNumberOfTimes='" + getImExportDateAndNumberOfTimes() + "'" +
            ", hinhThuc='" + getHinhThuc() + "'" +
            ", loaiHoSo='" + getLoaiHoSo() + "'" +
            ", loaiGiayToMuaBan='" + getLoaiGiayToMuaBan() + "'" +
            ", soHuuLoaiGiayToMuaBan='" + getSoHuuLoaiGiayToMuaBan() + "'" +
            ", contractNumber='" + getContractNumber() + "'" +
            ", contractSignedDate='" + getContractSignedDate() + "'" +
            ", contractCompanyName='" + getContractCompanyName() + "'" +
            ", textDeligateSign='" + getTextDeligateSign() + "'" +
            ", textRankSign='" + getTextRankSign() + "'" +
            ", address='" + getAddress() + "'" +
            ", provinceCode='" + getProvinceCode() + "'" +
            ", districtCode='" + getDistrictCode() + "'" +
            ", wardCode='" + getWardCode() + "'" +
            ", taxCode='" + getTaxCode() + "'" +
            ", isSendLicense='" + getIsSendLicense() + "'" +
            ", isEditLicense='" + getIsEditLicense() + "'" +
            ", isRetrieveLicense='" + getIsRetrieveLicense() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", createdName='" + getCreatedName() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", modifiedName='" + getModifiedName() + "'" +
            "}";
    }
}
