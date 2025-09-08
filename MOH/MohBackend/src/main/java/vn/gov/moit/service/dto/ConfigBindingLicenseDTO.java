package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.ConfigBindingLicenseTypeEnum;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.ConfigBindingLicense} entity.
 */
@Schema(description = "cấu hình tham số binding dữ liệu vào giấy phép")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ConfigBindingLicenseDTO implements Serializable {

    private UUID id;

    @Schema(description = "ký hiệu trong file word")
    private String symbol;

    @Size(max = 8888)
    @Schema(
        description = "đường dẫn đến dữ liệu (VD: document.nswCode): theo format: entityName.fieldName[_format dữ liệu (vd: Instant: document.receive_DD)].fieldName"
    )
    private String dataLink;

    @Schema(description = "hình thức hồ sơ(đang coi là loại giấy phép: xuất khẩu/nhập khẩu)")
    private HinhThucHoSoEnum hinhThucHoSo;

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

    public HinhThucHoSoEnum getHinhThucHoSo() {
        return hinhThucHoSo;
    }

    public void setHinhThucHoSo(HinhThucHoSoEnum hinhThucHoSo) {
        this.hinhThucHoSo = hinhThucHoSo;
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
        if (!(o instanceof ConfigBindingLicenseDTO)) {
            return false;
        }

        ConfigBindingLicenseDTO configBindingLicenseDTO = (ConfigBindingLicenseDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, configBindingLicenseDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ConfigBindingLicenseDTO{" +
            "id='" + getId() + "'" +
            ", symbol='" + getSymbol() + "'" +
            ", dataLink='" + getDataLink() + "'" +
            ", hinhThucHoSo='" + getHinhThucHoSo() + "'" +
            ", configBindingLicenseType='" + getConfigBindingLicenseType() + "'" +
            "}";
    }
}
