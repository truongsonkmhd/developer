package vn.gov.moit.service.dto.custom.request.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.moit.domain.enumeration.TrangThaiTienChatEnum;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.UserDTO;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DrugPrecursorSearchDto {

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

    @Schema(description = "mô tả hàng hóa")
    private String describe;

    @Schema(description = "địa chỉ của doanh nghiệp")
    private String address;

    @Schema(description = "mã tỉnh thành địa chỉ trụ sở chính của doanh nghiệp")
    private String provinceCode;

    @Schema(description = "mã quận huyện địa chỉ trụ sở chính của doanh nghiệp")
    private String districtCode;

    @Schema(description = "mã phường xã địa chỉ trụ sở chính của doanh nghiệp")
    private String wardCode;

    @Schema(description = "tên nước xuất xứ")
    private String originCountryName;

    @Schema(description = "mã nước xuất xứ")
    private String originCountryCode;

    private OriginCountryDTO originCountry;

    private Instant createdDate;

    private String createdName;

    private Instant modifiedDate;

    private String modifiedName;

    private Boolean isDeleted;

    private Instant deletedDate;

    private String deletedName;

    private Boolean isActivated;

    private UserSearchDto created;

    private UserSearchDto modified;

    private UserSearchDto deleted;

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

    public OriginCountryDTO getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(OriginCountryDTO originCountry) {
        this.originCountry = originCountry;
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

    public UserSearchDto getCreated() {
        return created;
    }

    public void setCreated(UserSearchDto created) {
        this.created = created;
    }

    public UserSearchDto getModified() {
        return modified;
    }

    public void setModified(UserSearchDto modified) {
        this.modified = modified;
    }

    public UserSearchDto getDeleted() {
        return deleted;
    }

    public void setDeleted(UserSearchDto deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DrugPrecursorSearchDto)) {
            return false;
        }

        DrugPrecursorSearchDto drugPrecursorDTO = (DrugPrecursorSearchDto) o;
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
        return "DrugPrecursorSearchDto{" +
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
            ", originCountry=" + getOriginCountry() +
            "}";
    }
}
