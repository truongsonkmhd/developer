package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.TrangThaiTienChatEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.DrugPrecursor} entity.
 */
@Schema(description = "danh mục tiền chất")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DrugPrecursorDTO implements Serializable {

    private UUID id;

    @Schema(description = "số thứ tự (1,2,3,...)")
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

    @Schema(description = "trạng  thái")
    private TrangThaiTienChatEnum stastus;

    @Size(max = 4000)
    @Schema(description = "mô tả hàng hóa")
    private String describe;

    @Schema(description = "tên nước xuất xứ")
    private String originCountryName;

    @Schema(description = "mã nước xuất xứ")
    private String originCountryCode;

    @Schema(description = "Loại Tiền Chất")
    private String drugPrecursorType;

    private Instant createdDate;

    private String createdName;

    private Instant modifiedDate;

    private String modifiedName;

    private Boolean isDeleted;

    private Instant deletedDate;

    private String deletedName;

    private Boolean isActivated;

    private OriginCountryDTO originCountry;

    private UserDTO created;

    private UserDTO modified;

    private UserDTO deleted;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public TrangThaiTienChatEnum getStastus() {
        return stastus;
    }

    public void setStastus(TrangThaiTienChatEnum stastus) {
        this.stastus = stastus;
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

    public String getDrugPrecursorType() {
        return drugPrecursorType;
    }

    public void setDrugPrecursorType(String drugPrecursorType) {
        this.drugPrecursorType = drugPrecursorType;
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

    public OriginCountryDTO getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(OriginCountryDTO originCountry) {
        this.originCountry = originCountry;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DrugPrecursorDTO)) {
            return false;
        }

        DrugPrecursorDTO drugPrecursorDTO = (DrugPrecursorDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, drugPrecursorDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DrugPrecursorDTO{" +
            "id='" + getId() + "'" +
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
            ", stastus='" + getStastus() + "'" +
            ", describe='" + getDescribe() + "'" +
            ", originCountryName='" + getOriginCountryName() + "'" +
            ", originCountryCode='" + getOriginCountryCode() + "'" +
            ", drugPrecursorType='" + getDrugPrecursorType() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", createdName='" + getCreatedName() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", modifiedName='" + getModifiedName() + "'" +
            ", isDeleted='" + getIsDeleted() + "'" +
            ", deletedDate='" + getDeletedDate() + "'" +
            ", deletedName='" + getDeletedName() + "'" +
            ", isActivated='" + getIsActivated() + "'" +
            ", originCountry=" + getOriginCountry() +
            ", created=" + getCreated() +
            ", modified=" + getModified() +
            ", deleted=" + getDeleted() +
            "}";
    }
}
