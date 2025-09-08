package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentAttachmentHistory} entity.
 */
@Schema(description = "danh sách file đính kèm nội bộ (file thêm vào khi xử lý hồ sơ)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAttachmentHistoryDTO implements Serializable {

    private UUID id;

    @Schema(description = "tên tệp tên")
    private String fileName;

    @Schema(description = "đuôi file")
    private String extension;

    @Schema(description = "nội dung file dạng Bas64")
    private String fileBase64Content;

    @Schema(description = "id trên hệ thống fileServer")
    private UUID idInFileServer;

    @Schema(description = "đường dẫn file")
    private String link;

    private DocumentHistoryDTO documentHistory;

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

//    public String getFileBase64Content() {
//        return fileBase64Content;
//    }
//
//    public void setFileBase64Content(String fileBase64Content) {
//        this.fileBase64Content = fileBase64Content;
//    }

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

    public String getFileBase64Content() {
        return fileBase64Content;
    }

    public void setFileBase64Content(String fileBase64Content) {
        this.fileBase64Content = fileBase64Content;
    }

    public DocumentHistoryDTO getDocumentHistory() {
        return documentHistory;
    }

    public void setDocumentHistory(DocumentHistoryDTO documentHistory) {
        this.documentHistory = documentHistory;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentAttachmentHistoryDTO)) {
            return false;
        }

        DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO = (DocumentAttachmentHistoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentAttachmentHistoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAttachmentHistoryDTO{" +
            "id='" + getId() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
//            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", link='" + getLink() + "'" +
            ", documentHistory=" + getDocumentHistory() +
            "}";
    }
}
