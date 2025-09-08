package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * danh mục thông tin doanh nghiệp
 */
@Entity
@Table(name = "company_info")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CompanyInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * mã số thuế
     */
    @Column(name = "tax_code", unique = true)
    private String taxCode;

    /**
     * tên doanh nghiệp
     */
    @Column(name = "company_name")
    private String companyName;

    /**
     * địa chỉ
     */
    @Column(name = "address")
    private String address;

    /**
     * số điện thoại danh nghiệp
     */
    @Column(name = "company_phone_number")
    private String companyPhoneNumber;

    /**
     * fax doanh nghiệp
     */
    @Column(name = "company_fax")
    private String companyFax;

    /**
     * email doanh nghiệp
     */
    @Column(name = "company_email")
    private String companyEmail;

    /**
     * mã tỉnh thành địa chỉ trụ sở chính
     */
    @Column(name = "province_code")
    private String provinceCode;

    /**
     * tên tỉnh thành địa chỉ trụ sở chính
     */
    @Column(name = "province_name")
    private String provinceName;

    /**
     * mã quận huyện địa chỉ trụ sở chính
     */
    @Column(name = "district_code")
    private String districtCode;

    /**
     * tên quận huyện địa chỉ trụ sở chính
     */
    @Column(name = "district_name")
    private String districtName;

    /**
     * mã phường xã địa chỉ trụ sở chính
     */
    @Column(name = "ward_code")
    private String wardCode;

    /**
     * tên phưỡng xã địa chỉ trụ sở chính
     */
    @Column(name = "ward_name")
    private String wardName;

    /**
     * tên người đại diện
     */
    @Column(name = "representative_name")
    private String representativeName;

    /**
     * tên người liên hệ
     */
    @Column(name = "contact_name")
    private String contactName;

    /**
     * email người liên hệ
     */
    @Column(name = "contact_email")
    private String contactEmail;

    /**
     * số điện thoại người liên hệ
     */
    @Column(name = "contact_phone_number")
    private String contactPhoneNumber;

    /**
     * số giấy chứng nhận đăng ký kinh doanh
     */
    @Column(name = "cert_bussiness_registry_number")
    private String certBussinessRegistryNumber;

    /**
     * nơi cấp giấy chứng nhận đăng ký kinh doanh
     */
    @Column(name = "cert_bussiness_registry_issued_by")
    private String certBussinessRegistryIssuedBy;

    /**
     * ngày cấp giấy chứng nhận đăng ký kinh doanh
     */
    @Column(name = "cert_bussiness_registry_issued_date")
    private Instant certBussinessRegistryIssuedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "districts" }, allowSetters = true)
    private Province province;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "province", "wards" }, allowSetters = true)
    private District district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "district" }, allowSetters = true)
    private Ward ward;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public CompanyInfo id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTaxCode() {
        return this.taxCode;
    }

    public CompanyInfo taxCode(String taxCode) {
        this.setTaxCode(taxCode);
        return this;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public CompanyInfo companyName(String companyName) {
        this.setCompanyName(companyName);
        return this;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getAddress() {
        return this.address;
    }

    public CompanyInfo address(String address) {
        this.setAddress(address);
        return this;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCompanyPhoneNumber() {
        return this.companyPhoneNumber;
    }

    public CompanyInfo companyPhoneNumber(String companyPhoneNumber) {
        this.setCompanyPhoneNumber(companyPhoneNumber);
        return this;
    }

    public void setCompanyPhoneNumber(String companyPhoneNumber) {
        this.companyPhoneNumber = companyPhoneNumber;
    }

    public String getCompanyFax() {
        return this.companyFax;
    }

    public CompanyInfo companyFax(String companyFax) {
        this.setCompanyFax(companyFax);
        return this;
    }

    public void setCompanyFax(String companyFax) {
        this.companyFax = companyFax;
    }

    public String getCompanyEmail() {
        return this.companyEmail;
    }

    public CompanyInfo companyEmail(String companyEmail) {
        this.setCompanyEmail(companyEmail);
        return this;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getProvinceCode() {
        return this.provinceCode;
    }

    public CompanyInfo provinceCode(String provinceCode) {
        this.setProvinceCode(provinceCode);
        return this;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getProvinceName() {
        return this.provinceName;
    }

    public CompanyInfo provinceName(String provinceName) {
        this.setProvinceName(provinceName);
        return this;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getDistrictCode() {
        return this.districtCode;
    }

    public CompanyInfo districtCode(String districtCode) {
        this.setDistrictCode(districtCode);
        return this;
    }

    public void setDistrictCode(String districtCode) {
        this.districtCode = districtCode;
    }

    public String getDistrictName() {
        return this.districtName;
    }

    public CompanyInfo districtName(String districtName) {
        this.setDistrictName(districtName);
        return this;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }

    public String getWardCode() {
        return this.wardCode;
    }

    public CompanyInfo wardCode(String wardCode) {
        this.setWardCode(wardCode);
        return this;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public String getWardName() {
        return this.wardName;
    }

    public CompanyInfo wardName(String wardName) {
        this.setWardName(wardName);
        return this;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getRepresentativeName() {
        return this.representativeName;
    }

    public CompanyInfo representativeName(String representativeName) {
        this.setRepresentativeName(representativeName);
        return this;
    }

    public void setRepresentativeName(String representativeName) {
        this.representativeName = representativeName;
    }

    public String getContactName() {
        return this.contactName;
    }

    public CompanyInfo contactName(String contactName) {
        this.setContactName(contactName);
        return this;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactEmail() {
        return this.contactEmail;
    }

    public CompanyInfo contactEmail(String contactEmail) {
        this.setContactEmail(contactEmail);
        return this;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhoneNumber() {
        return this.contactPhoneNumber;
    }

    public CompanyInfo contactPhoneNumber(String contactPhoneNumber) {
        this.setContactPhoneNumber(contactPhoneNumber);
        return this;
    }

    public void setContactPhoneNumber(String contactPhoneNumber) {
        this.contactPhoneNumber = contactPhoneNumber;
    }

    public String getCertBussinessRegistryNumber() {
        return this.certBussinessRegistryNumber;
    }

    public CompanyInfo certBussinessRegistryNumber(String certBussinessRegistryNumber) {
        this.setCertBussinessRegistryNumber(certBussinessRegistryNumber);
        return this;
    }

    public void setCertBussinessRegistryNumber(String certBussinessRegistryNumber) {
        this.certBussinessRegistryNumber = certBussinessRegistryNumber;
    }

    public String getCertBussinessRegistryIssuedBy() {
        return this.certBussinessRegistryIssuedBy;
    }

    public CompanyInfo certBussinessRegistryIssuedBy(String certBussinessRegistryIssuedBy) {
        this.setCertBussinessRegistryIssuedBy(certBussinessRegistryIssuedBy);
        return this;
    }

    public void setCertBussinessRegistryIssuedBy(String certBussinessRegistryIssuedBy) {
        this.certBussinessRegistryIssuedBy = certBussinessRegistryIssuedBy;
    }

    public Instant getCertBussinessRegistryIssuedDate() {
        return this.certBussinessRegistryIssuedDate;
    }

    public CompanyInfo certBussinessRegistryIssuedDate(Instant certBussinessRegistryIssuedDate) {
        this.setCertBussinessRegistryIssuedDate(certBussinessRegistryIssuedDate);
        return this;
    }

    public void setCertBussinessRegistryIssuedDate(Instant certBussinessRegistryIssuedDate) {
        this.certBussinessRegistryIssuedDate = certBussinessRegistryIssuedDate;
    }

    public Province getProvince() {
        return this.province;
    }

    public void setProvince(Province province) {
        this.province = province;
    }

    public CompanyInfo province(Province province) {
        this.setProvince(province);
        return this;
    }

    public District getDistrict() {
        return this.district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public CompanyInfo district(District district) {
        this.setDistrict(district);
        return this;
    }

    public Ward getWard() {
        return this.ward;
    }

    public void setWard(Ward ward) {
        this.ward = ward;
    }

    public CompanyInfo ward(Ward ward) {
        this.setWard(ward);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompanyInfo)) {
            return false;
        }
        return getId() != null && getId().equals(((CompanyInfo) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CompanyInfo{" +
            "id=" + getId() +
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
            "}";
    }
}
