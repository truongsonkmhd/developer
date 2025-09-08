package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.ConfigBindingLicenseTypeEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.ConfigBindingTemplate} entity.
 */
@Schema(description = "bảng thông tin config binding dữ liệu vào template")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ConfigBindingTemplateDTO implements Serializable {

    private UUID id;

    @Schema(description = "ký hiệu trong file word")
    private String symbol;

    @Size(max = 8888)
    @Schema(
        description = "đường dẫn đến dữ liệu (VD: document.nswCode): theo format: entityName.fieldName[_format dữ liệu (vd: Instant: document.receive_DD)].fieldName"
    )
    private String dataLink;

    @Size(max = 50)
    @Schema(description = "mã loại biểu mẫu văn bản (đánh dấu config này là cho loại biểu mẫu văn bản nào)")
    private String templateCode;

    @Schema(description = "loại dữ liệu binding")
    private ConfigBindingLicenseTypeEnum configBindingLicenseType;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getDataLink() {
        return dataLink;
    }

    public void setDataLink(String dataLink) {
        this.dataLink = dataLink;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public ConfigBindingLicenseTypeEnum getConfigBindingLicenseType() {
        return configBindingLicenseType;
    }

    public void setConfigBindingLicenseType(ConfigBindingLicenseTypeEnum configBindingLicenseType) {
        this.configBindingLicenseType = configBindingLicenseType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConfigBindingTemplateDTO)) {
            return false;
        }

        ConfigBindingTemplateDTO configBindingTemplateDTO = (ConfigBindingTemplateDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, configBindingTemplateDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ConfigBindingTemplateDTO{" +
            "id='" + getId() + "'" +
            ", symbol='" + getSymbol() + "'" +
            ", dataLink='" + getDataLink() + "'" +
            ", templateCode='" + getTemplateCode() + "'" +
            ", configBindingLicenseType='" + getConfigBindingLicenseType() + "'" +
            "}";
    }
}
