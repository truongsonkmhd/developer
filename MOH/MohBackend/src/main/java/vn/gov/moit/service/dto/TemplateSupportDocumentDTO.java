package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.TemplateSupportDocument} entity.
 */
@Schema(description = "bảng danh mục thông tin template các loại văn bản liên quan")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TemplateSupportDocumentDTO implements Serializable {

    private UUID id;

    @Schema(description = "tên biểu mẫu")
    private String name;

    @Size(max = 50)
    @Schema(description = "mã biểu mẫu")
    private String code;

    @Schema(description = "mã loại thủ tục")
    private String documentTypeCode;

    @Schema(description = "tên loại thủ tục")
    private String documentTypeName;

    @Schema(description = "tên file")
    private String fileName;

    @Schema(description = "mã file")
    private String fileCode;

    @Schema(description = "đường dẫn file")
    private String link;

    @Schema(description = "stt dùng để sắp xếp")
    private Integer stt;

    @Schema(description = "cờ đánh dấu có cần fill in dữ liệu vào trong file hay không")
    private Boolean isFillIn;

    @Schema(description = "cờ đánh dấu có đang sử dụng hay không")
    private Boolean isActivated;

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

    public String getDocumentTypeCode() {
        return documentTypeCode;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public String getDocumentTypeName() {
        return documentTypeName;
    }

    public void setDocumentTypeName(String documentTypeName) {
        this.documentTypeName = documentTypeName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileCode() {
        return fileCode;
    }

    public void setFileCode(String fileCode) {
        this.fileCode = fileCode;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Integer getStt() {
        return stt;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public Boolean getIsFillIn() {
        return isFillIn;
    }

    public void setIsFillIn(Boolean isFillIn) {
        this.isFillIn = isFillIn;
    }

    public Boolean getIsActivated() {
        return isActivated;
    }

    public void setIsActivated(Boolean isActivated) {
        this.isActivated = isActivated;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TemplateSupportDocumentDTO)) {
            return false;
        }

        TemplateSupportDocumentDTO templateSupportDocumentDTO = (TemplateSupportDocumentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, templateSupportDocumentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TemplateSupportDocumentDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", documentTypeCode='" + getDocumentTypeCode() + "'" +
            ", documentTypeName='" + getDocumentTypeName() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", fileCode='" + getFileCode() + "'" +
            ", link='" + getLink() + "'" +
            ", stt=" + getStt() +
            ", isFillIn='" + getIsFillIn() + "'" +
            ", isActivated='" + getIsActivated() + "'" +
            "}";
    }
}
