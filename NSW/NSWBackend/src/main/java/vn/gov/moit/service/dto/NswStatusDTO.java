package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.NswStatus} entity.
 */
@Schema(description = "trạng thái hồ sơ NSW")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NswStatusDTO implements Serializable {

    private UUID id;

    @Schema(description = "tên trạng thái NSW")
    private String name;

    @Schema(description = "mã trạng thái NSW")
    private String code;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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
        if (!(o instanceof NswStatusDTO)) {
            return false;
        }

        NswStatusDTO nswStatusDTO = (NswStatusDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, nswStatusDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NswStatusDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
