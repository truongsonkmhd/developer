package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import lombok.experimental.FieldNameConstants;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentAttachment} entity.
 */
@FieldNameConstants
@Schema(description = "chứng từ đính kèm")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAttachmentDTO implements Serializable {

    private UUID id;

    @Schema(description = "tên tệp tên")
    private String fileName;

    @Schema(description = "đuôi file")
    private String extension;

    @Schema(description = "stt trong document")
    private Integer stt;

    @Schema(description = "nội dung file dạng Bas64")
    @Lob
    private String fileBase64Content;

    @Schema(description = "id trên hệ thống fileServer")
    private UUID idInFileServer;

    @Schema(description = "đường dẫn file")
    private String link;

    @Size(max = 800)
    @Schema(description = "tên loại chứng từ đính kèm")
    private String docAttachmentTypeName;

    @Schema(description = "mã loại chứng từ đính kèm")
    private String docAttachmentTypeCode;

    private DocumentDTO document;

    private DocumentAttachmentTypeDTO docAttachmentType;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public Integer getStt() {
        return stt;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getFileBase64Content() {
        return fileBase64Content;
    }

    public void setFileBase64Content(String fileBase64Content) {
        this.fileBase64Content = fileBase64Content;
    }

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getDocAttachmentTypeName() {
        return docAttachmentTypeName;
    }

    public void setDocAttachmentTypeName(String docAttachmentTypeName) {
        this.docAttachmentTypeName = docAttachmentTypeName;
    }

    public String getDocAttachmentTypeCode() {
        return docAttachmentTypeCode;
    }

    public void setDocAttachmentTypeCode(String docAttachmentTypeCode) {
        this.docAttachmentTypeCode = docAttachmentTypeCode;
    }

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    public DocumentAttachmentTypeDTO getDocAttachmentType() {
        return docAttachmentType;
    }

    public void setDocAttachmentType(DocumentAttachmentTypeDTO docAttachmentType) {
        this.docAttachmentType = docAttachmentType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentAttachmentDTO)) {
            return false;
        }

        DocumentAttachmentDTO documentAttachmentDTO = (DocumentAttachmentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentAttachmentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAttachmentDTO{" +
            "id='" + getId() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
            ", stt=" + getStt() +
//            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", link='" + getLink() + "'" +
            ", docAttachmentTypeName='" + getDocAttachmentTypeName() + "'" +
            ", docAttachmentTypeCode='" + getDocAttachmentTypeCode() + "'" +
            ", document=" + getDocument() +
            ", docAttachmentType=" + getDocAttachmentType() +
            "}";
    }
}
