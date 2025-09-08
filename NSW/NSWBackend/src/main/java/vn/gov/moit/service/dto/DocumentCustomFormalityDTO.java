package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentCustomFormality} entity.
 */
@FieldNameConstants
@Schema(description = "danh sách thủ tục hải quan trong Document")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentCustomFormalityDTO implements Serializable {

    private UUID id;

    @Schema(description = "số thứ tự (1,2,3,...) trên hồ sơ")
    private Integer stt;

    @Schema(description = "mã thủ tục Hải Quan")
    private String name;

    @Schema(description = "tên thủ tục Hải Quan")
    private String code;

    private DocumentDTO document;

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

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentCustomFormalityDTO)) {
            return false;
        }

        DocumentCustomFormalityDTO documentCustomFormalityDTO = (DocumentCustomFormalityDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentCustomFormalityDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentCustomFormalityDTO{" +
            "id='" + getId() + "'" +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", document=" + getDocument() +
            "}";
    }
}
