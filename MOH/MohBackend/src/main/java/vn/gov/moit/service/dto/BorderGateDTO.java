package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.BorderGate} entity.
 */
@Schema(description = "danh mục cửa khẩu")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BorderGateDTO implements Serializable {

    private UUID id;

    @Schema(description = "số thứ tự (1,2,3,...)")
    private Integer stt;

    @Schema(description = "tên cửa khẩu")
    private String name;

    @Schema(description = "mã cửa khẩu")
    private String code;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BorderGateDTO)) {
            return false;
        }

        BorderGateDTO borderGateDTO = (BorderGateDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, borderGateDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BorderGateDTO{" +
            "id='" + getId() + "'" +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
