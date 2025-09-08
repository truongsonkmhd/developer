package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentBorderGate} entity.
 */
@FieldNameConstants
@Schema(description = "danh sách cửa khẩu trong Document")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentBorderGateDTO implements Serializable {

    private UUID id;

    @Schema(description = "số thứ tự (1,2,3,...) trên hồ sơ")
    private Integer stt;

    @Schema(description = "tên cửa khẩu")
    private String name;

    @Schema(description = "mã cửa khẩu")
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
        if (!(o instanceof DocumentBorderGateDTO)) {
            return false;
        }

        DocumentBorderGateDTO documentBorderGateDTO = (DocumentBorderGateDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentBorderGateDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentBorderGateDTO{" +
            "id='" + getId() + "'" +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", document=" + getDocument() +
            "}";
    }
}
