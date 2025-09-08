package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.LoaiGiayToMuaBanEnum;
import lombok.experimental.FieldNameConstants;
import vn.gov.moit.domain.enumeration.TrangThaiTienChatEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentDrugPrecursor} entity.
 */
@FieldNameConstants
@Schema(description = "thông tin hóa chất")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentDrugPrecursorDTO implements Serializable {

    private UUID id;

    private String name;

    private String code;

    @Schema(description = "stt trong document")
    private Integer stt;

    @Schema(description = "mã CAS")
    private String casCode;

    @Schema(description = "mã HS")
    private String hsCode;

    @Schema(description = "mã HS hỗn hợp")
    private String hsCodeMix;

    @Schema(description = "tên tiếng Việt")
    private String vietNameseName;

    @Schema(description = "tên tiếng Anh")
    private String englishName;

    @Schema(description = "tên IUPAC (tên khoa học)")
    private String iupacName;

    @Schema(description = "tên hàng hóa (tên thương mại)")
    private String traceName;

    @Schema(description = "công thức hóa học")
    private String formulaChemical;

    @Schema(description = "hàm lượng")
    private String concentration;

    @Schema(description = "hàm lượng thấp nhất")
    private Double concentrationMin;

    @Schema(description = "hàm lượng cao nhất")
    private Double concentrationMax;

    @Schema(description = "trạng  thái")
    private TrangThaiTienChatEnum stastus;

    @Schema(description = "khối lượng")
    private Double quantity;

    @Schema(description = "khối lượng hải quan")
    private Double customQuantity;

    @Schema(description = "khối lượng còn lại")
    private Double remainingQuantity;

    @Schema(description = "tên đơn vị tính khối lượng")
    private String quantityUnitName;

    @Schema(description = "mã đơn vị tính khối lượng")
    private String quantityUnitCode;

    @Size(max = 4000)
    @Schema(description = "mô tả hàng hóa")
    private String describe;

    @Schema(description = "tên nước xuất xứ")
    private String originCountryName;

    @Schema(description = "mã nước xuất xứ")
    private String originCountryCode;

    @Schema(description = "loại giấy tờ mua bán")
    private LoaiGiayToMuaBanEnum loaiGiayToMuaBan;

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

    @Schema(description = "người nhận hàng cuối cùng")
    private String consignee;

    private DocumentDTO document;

    private OriginCountryDTO originCountry;

    private QuantityUnitDTO quantityUnit;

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

    public Integer getStt() {
        return stt;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getCasCode() {
        return casCode;
    }

    public void setCasCode(String casCode) {
        this.casCode = casCode;
    }

    public String getHsCode() {
        return hsCode;
    }

    public void setHsCode(String hsCode) {
        this.hsCode = hsCode;
    }

    public String getHsCodeMix() {
        return hsCodeMix;
    }

    public void setHsCodeMix(String hsCodeMix) {
        this.hsCodeMix = hsCodeMix;
    }

    public String getVietNameseName() {
        return vietNameseName;
    }

    public void setVietNameseName(String vietNameseName) {
        this.vietNameseName = vietNameseName;
    }

    public String getEnglishName() {
        return englishName;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getIupacName() {
        return iupacName;
    }

    public void setIupacName(String iupacName) {
        this.iupacName = iupacName;
    }

    public String getTraceName() {
        return traceName;
    }

    public void setTraceName(String traceName) {
        this.traceName = traceName;
    }

    public String getFormulaChemical() {
        return formulaChemical;
    }

    public void setFormulaChemical(String formulaChemical) {
        this.formulaChemical = formulaChemical;
    }

    public String getConcentration() {
        return concentration;
    }

    public void setConcentration(String concentration) {
        this.concentration = concentration;
    }

    public Double getConcentrationMin() {
        return concentrationMin;
    }

    public void setConcentrationMin(Double concentrationMin) {
        this.concentrationMin = concentrationMin;
    }

    public Double getConcentrationMax() {
        return concentrationMax;
    }

    public void setConcentrationMax(Double concentrationMax) {
        this.concentrationMax = concentrationMax;
    }

    public TrangThaiTienChatEnum getStastus() {
        return stastus;
    }

    public void setStastus(TrangThaiTienChatEnum stastus) {
        this.stastus = stastus;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Double getCustomQuantity() {
        return customQuantity;
    }

    public void setCustomQuantity(Double customQuantity) {
        this.customQuantity = customQuantity;
    }

    public Double getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(Double remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public String getQuantityUnitName() {
        return quantityUnitName;
    }

    public void setQuantityUnitName(String quantityUnitName) {
        this.quantityUnitName = quantityUnitName;
    }

    public String getQuantityUnitCode() {
        return quantityUnitCode;
    }

    public void setQuantityUnitCode(String quantityUnitCode) {
        this.quantityUnitCode = quantityUnitCode;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public String getOriginCountryName() {
        return originCountryName;
    }

    public void setOriginCountryName(String originCountryName) {
        this.originCountryName = originCountryName;
    }

    public String getOriginCountryCode() {
        return originCountryCode;
    }

    public void setOriginCountryCode(String originCountryCode) {
        this.originCountryCode = originCountryCode;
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

    public String getConsignee() {
        return consignee;
    }

    public void setConsignee(String consignee) {
        this.consignee = consignee;
    }

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    public OriginCountryDTO getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(OriginCountryDTO originCountry) {
        this.originCountry = originCountry;
    }

    public QuantityUnitDTO getQuantityUnit() {
        return quantityUnit;
    }

    public void setQuantityUnit(QuantityUnitDTO quantityUnit) {
        this.quantityUnit = quantityUnit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentDrugPrecursorDTO)) {
            return false;
        }

        DocumentDrugPrecursorDTO documentDrugPrecursorDTO = (DocumentDrugPrecursorDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentDrugPrecursorDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentDrugPrecursorDTO{" +
            "id='" + getId() + "'" +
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
            ", document=" + getDocument() +
            ", originCountry=" + getOriginCountry() +
            ", quantityUnit=" + getQuantityUnit() +
            "}";
    }
}
