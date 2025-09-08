package vn.gov.moit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.ConfigBindingLicenseTypeEnum;

/**
 * bảng thông tin config binding dữ liệu vào template
 */
@Entity
@Table(name = "config_binding_template")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ConfigBindingTemplate implements Serializable {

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
     * mã loại biểu mẫu văn bản (đánh dấu config này là cho loại biểu mẫu văn bản nào)
     */
    @Size(max = 50)
    @Column(name = "template_code", length = 50)
    private String templateCode;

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

    public ConfigBindingTemplate id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSymbol() {
        return this.symbol;
    }

    public ConfigBindingTemplate symbol(String symbol) {
        this.setSymbol(symbol);
        return this;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getDataLink() {
        return this.dataLink;
    }

    public ConfigBindingTemplate dataLink(String dataLink) {
        this.setDataLink(dataLink);
        return this;
    }

    public void setDataLink(String dataLink) {
        this.dataLink = dataLink;
    }

    public String getTemplateCode() {
        return this.templateCode;
    }

    public ConfigBindingTemplate templateCode(String templateCode) {
        this.setTemplateCode(templateCode);
        return this;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public ConfigBindingLicenseTypeEnum getConfigBindingLicenseType() {
        return this.configBindingLicenseType;
    }

    public ConfigBindingTemplate configBindingLicenseType(ConfigBindingLicenseTypeEnum configBindingLicenseType) {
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
        if (!(o instanceof ConfigBindingTemplate)) {
            return false;
        }
        return getId() != null && getId().equals(((ConfigBindingTemplate) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ConfigBindingTemplate{" +
            "id=" + getId() +
            ", symbol='" + getSymbol() + "'" +
            ", dataLink='" + getDataLink() + "'" +
            ", templateCode='" + getTemplateCode() + "'" +
            ", configBindingLicenseType='" + getConfigBindingLicenseType() + "'" +
            "}";
    }
}
