package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.Ward} entity.
 */
@Schema(description = "danh mục phường xã")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class WardDTO implements Serializable {

    private UUID id;

    @Schema(description = "số thứ tự (1,2,3, ...)")
    private Integer stt;

    @Schema(description = "tên tỉnh phường xã")
    private String name;

    @Schema(description = "mã tỉnh phường xã")
    private String code;

    @Schema(description = "mã quận huyện")
    private String districtCode;

    private String provinceCode;

    private ProvinceDTO province;

    private DistrictDTO district;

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

    public String getDistrictCode() {
        return districtCode;
    }

    public void setDistrictCode(String districtCode) {
        this.districtCode = districtCode;
    }

    public DistrictDTO getDistrict() {
        return district;
    }

    public void setDistrict(DistrictDTO district) {
        this.district = district;
    }

    public String getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WardDTO)) {
            return false;
        }

        WardDTO wardDTO = (WardDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, wardDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "WardDTO{" +
            "id='" + getId() + "'" +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", districtCode='" + getDistrictCode() + "'" +
            ", district=" + getDistrict() +
            "}";
    }

    public ProvinceDTO getProvince() {
        return province;
    }

    public void setProvince(ProvinceDTO province) {
        this.province = province;
    }
}
