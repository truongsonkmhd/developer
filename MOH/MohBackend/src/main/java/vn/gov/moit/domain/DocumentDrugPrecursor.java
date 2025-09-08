package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.LoaiGiayToMuaBanEnum;
import vn.gov.moit.domain.enumeration.TrangThaiTienChatEnum;

/**
 * thông tin hóa chất
 */
@Entity
@Table(name = "document_drug_precursor")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentDrugPrecursor implements Serializable {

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
     * stt trong document
     */
    @Column(name = "stt")
    private Integer stt;

    /**
     * mã CAS
     */
    @Column(name = "cas_code")
    private String casCode;

    /**
     * mã HS
     */
    @Column(name = "hs_code")
    private String hsCode;

    /**
     * mã HS hỗn hợp
     */
    @Column(name = "hs_code_mix")
    private String hsCodeMix;

    /**
     * tên tiếng Việt
     */
    @Column(name = "viet_namese_name")
    private String vietNameseName;

    /**
     * tên tiếng Anh
     */
    @Column(name = "english_name")
    private String englishName;

    /**
     * tên IUPAC (tên khoa học)
     */
    @Column(name = "iupac_name")
    private String iupacName;

    /**
     * tên hàng hóa (tên thương mại)
     */
    @Column(name = "trace_name")
    private String traceName;

    /**
     * công thức hóa học
     */
    @Column(name = "formula_chemical")
    private String formulaChemical;

    /**
     * hàm lượng
     */
    @Column(name = "concentration")
    private String concentration;

    /**
     * hàm lượng thấp nhất
     */
    @Column(name = "concentration_min")
    private Double concentrationMin;

    /**
     * hàm lượng cao nhất
     */
    @Column(name = "concentration_max")
    private Double concentrationMax;

    /**
     * trạng  thái
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "stastus")
    private TrangThaiTienChatEnum stastus;

    /**
     * khối lượng
     */
    @Column(name = "quantity")
    private Double quantity;

    /**
     * khối lượng hải quan
     */
    @Column(name = "custom_quantity")
    private Double customQuantity;

    /**
     * khối lượng còn lại
     */
    @Column(name = "remaining_quantity")
    private Double remainingQuantity;

    /**
     * tên đơn vị tính khối lượng
     */
    @Column(name = "quantity_unit_name")
    private String quantityUnitName;

    /**
     * mã đơn vị tính khối lượng
     */
    @Column(name = "quantity_unit_code")
    private String quantityUnitCode;

    /**
     * mô tả hàng hóa
     */
    @Size(max = 4000)
    @Column(name = "describe", length = 4000)
    private String describe;

    /**
     * tên nước xuất xứ
     */
    @Column(name = "origin_country_name")
    private String originCountryName;

    /**
     * mã nước xuất xứ
     */
    @Column(name = "origin_country_code")
    private String originCountryCode;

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
     * người nhận hàng cuối cùng
     */
    @Column(name = "consignee")
    private String consignee;

    @ManyToOne(fetch = FetchType.LAZY)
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
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY)
    private OriginCountry originCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    private QuantityUnit quantityUnit;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentDrugPrecursor id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public DocumentDrugPrecursor name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public DocumentDrugPrecursor code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getStt() {
        return this.stt;
    }

    public DocumentDrugPrecursor stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getCasCode() {
        return this.casCode;
    }

    public DocumentDrugPrecursor casCode(String casCode) {
        this.setCasCode(casCode);
        return this;
    }

    public void setCasCode(String casCode) {
        this.casCode = casCode;
    }

    public String getHsCode() {
        return this.hsCode;
    }

    public DocumentDrugPrecursor hsCode(String hsCode) {
        this.setHsCode(hsCode);
        return this;
    }

    public void setHsCode(String hsCode) {
        this.hsCode = hsCode;
    }

    public String getHsCodeMix() {
        return this.hsCodeMix;
    }

    public DocumentDrugPrecursor hsCodeMix(String hsCodeMix) {
        this.setHsCodeMix(hsCodeMix);
        return this;
    }

    public void setHsCodeMix(String hsCodeMix) {
        this.hsCodeMix = hsCodeMix;
    }

    public String getVietNameseName() {
        return this.vietNameseName;
    }

    public DocumentDrugPrecursor vietNameseName(String vietNameseName) {
        this.setVietNameseName(vietNameseName);
        return this;
    }

    public void setVietNameseName(String vietNameseName) {
        this.vietNameseName = vietNameseName;
    }

    public String getEnglishName() {
        return this.englishName;
    }

    public DocumentDrugPrecursor englishName(String englishName) {
        this.setEnglishName(englishName);
        return this;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getIupacName() {
        return this.iupacName;
    }

    public DocumentDrugPrecursor iupacName(String iupacName) {
        this.setIupacName(iupacName);
        return this;
    }

    public void setIupacName(String iupacName) {
        this.iupacName = iupacName;
    }

    public String getTraceName() {
        return this.traceName;
    }

    public DocumentDrugPrecursor traceName(String traceName) {
        this.setTraceName(traceName);
        return this;
    }

    public void setTraceName(String traceName) {
        this.traceName = traceName;
    }

    public String getFormulaChemical() {
        return this.formulaChemical;
    }

    public DocumentDrugPrecursor formulaChemical(String formulaChemical) {
        this.setFormulaChemical(formulaChemical);
        return this;
    }

    public void setFormulaChemical(String formulaChemical) {
        this.formulaChemical = formulaChemical;
    }

    public String getConcentration() {
        return this.concentration;
    }

    public DocumentDrugPrecursor concentration(String concentration) {
        this.setConcentration(concentration);
        return this;
    }

    public void setConcentration(String concentration) {
        this.concentration = concentration;
    }

    public Double getConcentrationMin() {
        return this.concentrationMin;
    }

    public DocumentDrugPrecursor concentrationMin(Double concentrationMin) {
        this.setConcentrationMin(concentrationMin);
        return this;
    }

    public void setConcentrationMin(Double concentrationMin) {
        this.concentrationMin = concentrationMin;
    }

    public Double getConcentrationMax() {
        return this.concentrationMax;
    }

    public DocumentDrugPrecursor concentrationMax(Double concentrationMax) {
        this.setConcentrationMax(concentrationMax);
        return this;
    }

    public void setConcentrationMax(Double concentrationMax) {
        this.concentrationMax = concentrationMax;
    }

    public TrangThaiTienChatEnum getStastus() {
        return this.stastus;
    }

    public DocumentDrugPrecursor stastus(TrangThaiTienChatEnum stastus) {
        this.setStastus(stastus);
        return this;
    }

    public void setStastus(TrangThaiTienChatEnum stastus) {
        this.stastus = stastus;
    }

    public Double getQuantity() {
        return this.quantity;
    }

    public DocumentDrugPrecursor quantity(Double quantity) {
        this.setQuantity(quantity);
        return this;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Double getCustomQuantity() {
        return this.customQuantity;
    }

    public DocumentDrugPrecursor customQuantity(Double customQuantity) {
        this.setCustomQuantity(customQuantity);
        return this;
    }

    public void setCustomQuantity(Double customQuantity) {
        this.customQuantity = customQuantity;
    }

    public Double getRemainingQuantity() {
        return this.remainingQuantity;
    }

    public DocumentDrugPrecursor remainingQuantity(Double remainingQuantity) {
        this.setRemainingQuantity(remainingQuantity);
        return this;
    }

    public void setRemainingQuantity(Double remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public String getQuantityUnitName() {
        return this.quantityUnitName;
    }

    public DocumentDrugPrecursor quantityUnitName(String quantityUnitName) {
        this.setQuantityUnitName(quantityUnitName);
        return this;
    }

    public void setQuantityUnitName(String quantityUnitName) {
        this.quantityUnitName = quantityUnitName;
    }

    public String getQuantityUnitCode() {
        return this.quantityUnitCode;
    }

    public DocumentDrugPrecursor quantityUnitCode(String quantityUnitCode) {
        this.setQuantityUnitCode(quantityUnitCode);
        return this;
    }

    public void setQuantityUnitCode(String quantityUnitCode) {
        this.quantityUnitCode = quantityUnitCode;
    }

    public String getDescribe() {
        return this.describe;
    }

    public DocumentDrugPrecursor describe(String describe) {
        this.setDescribe(describe);
        return this;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public String getOriginCountryName() {
        return this.originCountryName;
    }

    public DocumentDrugPrecursor originCountryName(String originCountryName) {
        this.setOriginCountryName(originCountryName);
        return this;
    }

    public void setOriginCountryName(String originCountryName) {
        this.originCountryName = originCountryName;
    }

    public String getOriginCountryCode() {
        return this.originCountryCode;
    }

    public DocumentDrugPrecursor originCountryCode(String originCountryCode) {
        this.setOriginCountryCode(originCountryCode);
        return this;
    }

    public void setOriginCountryCode(String originCountryCode) {
        this.originCountryCode = originCountryCode;
    }

    public LoaiGiayToMuaBanEnum getLoaiGiayToMuaBan() {
        return this.loaiGiayToMuaBan;
    }

    public DocumentDrugPrecursor loaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.setLoaiGiayToMuaBan(loaiGiayToMuaBan);
        return this;
    }

    public void setLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan) {
        this.loaiGiayToMuaBan = loaiGiayToMuaBan;
    }

    public String getSoHuuLoaiGiayToMuaBan() {
        return this.soHuuLoaiGiayToMuaBan;
    }

    public DocumentDrugPrecursor soHuuLoaiGiayToMuaBan(String soHuuLoaiGiayToMuaBan) {
        this.setSoHuuLoaiGiayToMuaBan(soHuuLoaiGiayToMuaBan);
        return this;
    }

    public void setSoHuuLoaiGiayToMuaBan(String soHuuLoaiGiayToMuaBan) {
        this.soHuuLoaiGiayToMuaBan = soHuuLoaiGiayToMuaBan;
    }

    public String getContractNumber() {
        return this.contractNumber;
    }

    public DocumentDrugPrecursor contractNumber(String contractNumber) {
        this.setContractNumber(contractNumber);
        return this;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Instant getContractSignedDate() {
        return this.contractSignedDate;
    }

    public DocumentDrugPrecursor contractSignedDate(Instant contractSignedDate) {
        this.setContractSignedDate(contractSignedDate);
        return this;
    }

    public void setContractSignedDate(Instant contractSignedDate) {
        this.contractSignedDate = contractSignedDate;
    }

    public String getContractCompanyName() {
        return this.contractCompanyName;
    }

    public DocumentDrugPrecursor contractCompanyName(String contractCompanyName) {
        this.setContractCompanyName(contractCompanyName);
        return this;
    }

    public void setContractCompanyName(String contractCompanyName) {
        this.contractCompanyName = contractCompanyName;
    }

    public String getConsignee() {
        return this.consignee;
    }

    public DocumentDrugPrecursor consignee(String consignee) {
        this.setConsignee(consignee);
        return this;
    }

    public void setConsignee(String consignee) {
        this.consignee = consignee;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public DocumentDrugPrecursor document(Document document) {
        this.setDocument(document);
        return this;
    }

    public OriginCountry getOriginCountry() {
        return this.originCountry;
    }

    public void setOriginCountry(OriginCountry originCountry) {
        this.originCountry = originCountry;
    }

    public DocumentDrugPrecursor originCountry(OriginCountry originCountry) {
        this.setOriginCountry(originCountry);
        return this;
    }

    public QuantityUnit getQuantityUnit() {
        return this.quantityUnit;
    }

    public void setQuantityUnit(QuantityUnit quantityUnit) {
        this.quantityUnit = quantityUnit;
    }

    public DocumentDrugPrecursor quantityUnit(QuantityUnit quantityUnit) {
        this.setQuantityUnit(quantityUnit);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentDrugPrecursor)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentDrugPrecursor) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentDrugPrecursor{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", stt=" + getStt() +
            ", casCode='" + getCasCode() + "'" +
            ", hsCode='" + getHsCode() + "'" +
            ", hsCodeMix='" + getHsCodeMix() + "'" +
            ", vietNameseName='" + getVietNameseName() + "'" +
            ", englishName='" + getEnglishName() + "'" +
            ", iupacName='" + getIupacName() + "'" +
            ", traceName='" + getTraceName() + "'" +
            ", formulaChemical='" + getFormulaChemical() + "'" +
            ", concentration='" + getConcentration() + "'" +
            ", concentrationMin=" + getConcentrationMin() +
            ", concentrationMax=" + getConcentrationMax() +
            ", stastus='" + getStastus() + "'" +
            ", quantity=" + getQuantity() +
            ", customQuantity=" + getCustomQuantity() +
            ", remainingQuantity=" + getRemainingQuantity() +
            ", quantityUnitName='" + getQuantityUnitName() + "'" +
            ", quantityUnitCode='" + getQuantityUnitCode() + "'" +
            ", describe='" + getDescribe() + "'" +
            ", originCountryName='" + getOriginCountryName() + "'" +
            ", originCountryCode='" + getOriginCountryCode() + "'" +
            ", loaiGiayToMuaBan='" + getLoaiGiayToMuaBan() + "'" +
            ", soHuuLoaiGiayToMuaBan='" + getSoHuuLoaiGiayToMuaBan() + "'" +
            ", contractNumber='" + getContractNumber() + "'" +
            ", contractSignedDate='" + getContractSignedDate() + "'" +
            ", contractCompanyName='" + getContractCompanyName() + "'" +
            ", consignee='" + getConsignee() + "'" +
            "}";
    }
}
