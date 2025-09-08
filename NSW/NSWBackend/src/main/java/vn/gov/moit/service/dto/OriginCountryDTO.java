package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.OriginCountry} entity.
 */
@Schema(description = "Danh mục quốc gia xuất xứ tiền chất")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OriginCountryDTO implements Serializable {

    private UUID id;

    @Schema(description = "số thứ tự (1, 2, 2)")
    private Integer stt;

    private String name;

    private String code;

    private Boolean isDeleted;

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

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OriginCountryDTO)) {
            return false;
        }

        OriginCountryDTO originCountryDTO = (OriginCountryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, originCountryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OriginCountryDTO{" +
            "id='" + getId() + "'" +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", isDeleted='" + getIsDeleted() + "'" +
            "}";
    }
}
