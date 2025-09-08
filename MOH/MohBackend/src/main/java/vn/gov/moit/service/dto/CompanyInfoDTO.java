package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.CompanyInfo} entity.
 */
@Schema(description = "danh mục thông tin doanh nghiệp")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CompanyInfoDTO implements Serializable {

    private UUID id;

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

    private ProvinceDTO province;

    private DistrictDTO district;

    private WardDTO ward;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompanyInfoDTO)) {
            return false;
        }

        CompanyInfoDTO companyInfoDTO = (CompanyInfoDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, companyInfoDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CompanyInfoDTO{" +
            "id='" + getId() + "'" +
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
            ", province=" + getProvince() +
            ", district=" + getDistrict() +
            ", ward=" + getWard() +
            "}";
    }
}
