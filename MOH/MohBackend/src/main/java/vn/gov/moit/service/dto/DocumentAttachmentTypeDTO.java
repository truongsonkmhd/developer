package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentAttachmentType} entity.
 */
@Schema(description = "danh mục loại chứng từ đính kèm")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAttachmentTypeDTO implements Serializable {

    private UUID id;

    @Schema(description = "số thứ tự (1,2,3, ...)")
    private Integer stt;

    @Size(max = 800)
    @Schema(description = "tên loại chứng từ đính kèm")
    private String name;

    @Schema(description = "mã loại chứng từ đính kèm")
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
        if (!(o instanceof DocumentAttachmentTypeDTO)) {
            return false;
        }

        DocumentAttachmentTypeDTO documentAttachmentTypeDTO = (DocumentAttachmentTypeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentAttachmentTypeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAttachmentTypeDTO{" +
            "id='" + getId() + "'" +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
