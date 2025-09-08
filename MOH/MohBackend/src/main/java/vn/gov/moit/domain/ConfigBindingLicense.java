package vn.gov.moit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.ConfigBindingLicenseTypeEnum;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;

/**
 * cấu hình tham số binding dữ liệu vào giấy phép
 */
@Entity
@Table(name = "config_binding_license")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ConfigBindingLicense implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * ký hiệu trong file word
     */
    @Column(name = "symbol")
    private String symbol;

    /**
     * đường dẫn đến dữ liệu (VD: document.nswCode): theo format: entityName.fieldName[_format dữ liệu (vd: Instant: document.receive_DD)].fieldName
     */
    @Size(max = 8888)
    @Column(name = "data_link", length = 8888)
    private String dataLink;

    /**
     * hình thức hồ sơ(đang coi là loại giấy phép: xuất khẩu/nhập khẩu)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "hinh_thuc_ho_so")
    private HinhThucHoSoEnum hinhThucHoSo;

    /**
     * loại dữ liệu binding
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "config_binding_license_type")
    private ConfigBindingLicenseTypeEnum configBindingLicenseType;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public ConfigBindingLicense id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSymbol() {
        return this.symbol;
    }

    public ConfigBindingLicense symbol(String symbol) {
        this.setSymbol(symbol);
        return this;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getDataLink() {
        return this.dataLink;
    }

    public ConfigBindingLicense dataLink(String dataLink) {
        this.setDataLink(dataLink);
        return this;
    }

    public void setDataLink(String dataLink) {
        this.dataLink = dataLink;
    }

    public HinhThucHoSoEnum getHinhThucHoSo() {
        return this.hinhThucHoSo;
    }

    public ConfigBindingLicense hinhThucHoSo(HinhThucHoSoEnum hinhThucHoSo) {
        this.setHinhThucHoSo(hinhThucHoSo);
        return this;
    }

    public void setHinhThucHoSo(HinhThucHoSoEnum hinhThucHoSo) {
        this.hinhThucHoSo = hinhThucHoSo;
    }

    public ConfigBindingLicenseTypeEnum getConfigBindingLicenseType() {
        return this.configBindingLicenseType;
    }

    public ConfigBindingLicense configBindingLicenseType(ConfigBindingLicenseTypeEnum configBindingLicenseType) {
        this.setConfigBindingLicenseType(configBindingLicenseType);
        return this;
    }

    public void setConfigBindingLicenseType(ConfigBindingLicenseTypeEnum configBindingLicenseType) {
        this.configBindingLicenseType = configBindingLicenseType;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConfigBindingLicense)) {
            return false;
        }
        return getId() != null && getId().equals(((ConfigBindingLicense) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ConfigBindingLicense{" +
            "id=" + getId() +
            ", symbol='" + getSymbol() + "'" +
            ", dataLink='" + getDataLink() + "'" +
            ", hinhThucHoSo='" + getHinhThucHoSo() + "'" +
            ", configBindingLicenseType='" + getConfigBindingLicenseType() + "'" +
            "}";
    }
}
