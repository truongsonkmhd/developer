package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.TrangThaiTienChatEnum;

/**
 * danh mục tiền chất
 */
@Entity
@Table(name = "drug_precursor")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DrugPrecursor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * số thứ tự (1,2,3,...)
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
     * trạng  thái
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "stastus")
    private TrangThaiTienChatEnum stastus;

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
     * Loại Tiền Chất
     */
    @Column(name = "drug_precursor_type")
    private String drugPrecursorType;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "created_name")
    private String createdName;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @Column(name = "modified_name")
    private String modifiedName;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    @Column(name = "deleted_date")
    private Instant deletedDate;

    @Column(name = "deleted_name")
    private String deletedName;

    @Column(name = "is_activated")
    private Boolean isActivated;

    @ManyToOne(fetch = FetchType.LAZY)
    private OriginCountry originCountry;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User deleted;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DrugPrecursor id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public DrugPrecursor stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getCasCode() {
        return this.casCode;
    }

    public DrugPrecursor casCode(String casCode) {
        this.setCasCode(casCode);
        return this;
    }

    public void setCasCode(String casCode) {
        this.casCode = casCode;
    }

    public String getHsCode() {
        return this.hsCode;
    }

    public DrugPrecursor hsCode(String hsCode) {
        this.setHsCode(hsCode);
        return this;
    }

    public void setHsCode(String hsCode) {
        this.hsCode = hsCode;
    }

    public String getHsCodeMix() {
        return this.hsCodeMix;
    }

    public DrugPrecursor hsCodeMix(String hsCodeMix) {
        this.setHsCodeMix(hsCodeMix);
        return this;
    }

    public void setHsCodeMix(String hsCodeMix) {
        this.hsCodeMix = hsCodeMix;
    }

    public String getVietNameseName() {
        return this.vietNameseName;
    }

    public DrugPrecursor vietNameseName(String vietNameseName) {
        this.setVietNameseName(vietNameseName);
        return this;
    }

    public void setVietNameseName(String vietNameseName) {
        this.vietNameseName = vietNameseName;
    }

    public String getEnglishName() {
        return this.englishName;
    }

    public DrugPrecursor englishName(String englishName) {
        this.setEnglishName(englishName);
        return this;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getIupacName() {
        return this.iupacName;
    }

    public DrugPrecursor iupacName(String iupacName) {
        this.setIupacName(iupacName);
        return this;
    }

    public void setIupacName(String iupacName) {
        this.iupacName = iupacName;
    }

    public String getTraceName() {
        return this.traceName;
    }

    public DrugPrecursor traceName(String traceName) {
        this.setTraceName(traceName);
        return this;
    }

    public void setTraceName(String traceName) {
        this.traceName = traceName;
    }

    public String getFormulaChemical() {
        return this.formulaChemical;
    }

    public DrugPrecursor formulaChemical(String formulaChemical) {
        this.setFormulaChemical(formulaChemical);
        return this;
    }

    public void setFormulaChemical(String formulaChemical) {
        this.formulaChemical = formulaChemical;
    }

    public String getConcentration() {
        return this.concentration;
    }

    public DrugPrecursor concentration(String concentration) {
        this.setConcentration(concentration);
        return this;
    }

    public void setConcentration(String concentration) {
        this.concentration = concentration;
    }

    public TrangThaiTienChatEnum getStastus() {
        return this.stastus;
    }

    public DrugPrecursor stastus(TrangThaiTienChatEnum stastus) {
        this.setStastus(stastus);
        return this;
    }

    public void setStastus(TrangThaiTienChatEnum stastus) {
        this.stastus = stastus;
    }

    public String getDescribe() {
        return this.describe;
    }

    public DrugPrecursor describe(String describe) {
        this.setDescribe(describe);
        return this;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public String getOriginCountryName() {
        return this.originCountryName;
    }

    public DrugPrecursor originCountryName(String originCountryName) {
        this.setOriginCountryName(originCountryName);
        return this;
    }

    public void setOriginCountryName(String originCountryName) {
        this.originCountryName = originCountryName;
    }

    public String getOriginCountryCode() {
        return this.originCountryCode;
    }

    public DrugPrecursor originCountryCode(String originCountryCode) {
        this.setOriginCountryCode(originCountryCode);
        return this;
    }

    public void setOriginCountryCode(String originCountryCode) {
        this.originCountryCode = originCountryCode;
    }

    public String getDrugPrecursorType() {
        return this.drugPrecursorType;
    }

    public DrugPrecursor drugPrecursorType(String drugPrecursorType) {
        this.setDrugPrecursorType(drugPrecursorType);
        return this;
    }

    public void setDrugPrecursorType(String drugPrecursorType) {
        this.drugPrecursorType = drugPrecursorType;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public DrugPrecursor createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public DrugPrecursor createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public DrugPrecursor modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public DrugPrecursor modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public DrugPrecursor isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Instant getDeletedDate() {
        return this.deletedDate;
    }

    public DrugPrecursor deletedDate(Instant deletedDate) {
        this.setDeletedDate(deletedDate);
        return this;
    }

    public void setDeletedDate(Instant deletedDate) {
        this.deletedDate = deletedDate;
    }

    public String getDeletedName() {
        return this.deletedName;
    }

    public DrugPrecursor deletedName(String deletedName) {
        this.setDeletedName(deletedName);
        return this;
    }

    public void setDeletedName(String deletedName) {
        this.deletedName = deletedName;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public DrugPrecursor isActivated(Boolean isActivated) {
        this.setIsActivated(isActivated);
        return this;
    }

    public void setIsActivated(Boolean isActivated) {
        this.isActivated = isActivated;
    }

    public OriginCountry getOriginCountry() {
        return this.originCountry;
    }

    public void setOriginCountry(OriginCountry originCountry) {
        this.originCountry = originCountry;
    }

    public DrugPrecursor originCountry(OriginCountry originCountry) {
        this.setOriginCountry(originCountry);
        return this;
    }

    public User getCreated() {
        return this.created;
    }

    public void setCreated(User user) {
        this.created = user;
    }

    public DrugPrecursor created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public DrugPrecursor modified(User user) {
        this.setModified(user);
        return this;
    }

    public User getDeleted() {
        return this.deleted;
    }

    public void setDeleted(User user) {
        this.deleted = user;
    }

    public DrugPrecursor deleted(User user) {
        this.setDeleted(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DrugPrecursor)) {
            return false;
        }
        return getId() != null && getId().equals(((DrugPrecursor) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DrugPrecursor{" +
            "id=" + getId() +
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
            "}";
    }
}
