package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * danh sách file đính kèm nội bộ (file thêm vào khi xử lý hồ sơ)
 */
@Entity
@Table(name = "document_attachment_history")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAttachmentHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * tên tệp tên
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * đuôi file
     */
    @Column(name = "extension")
    private String extension;

    /**
     * nội dung file dạng Bas64
     */
//    @Lob
//    @Column(name = "file_base_64_content")
//    private String fileBase64Content;

    /**
     * id trên hệ thống fileServer
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

    /**
     * đường dẫn file
     */
    @Column(name = "link")
    private String link;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "document", "processor", "documentAttachmentHistories" }, allowSetters = true)
    private DocumentHistory documentHistory;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentAttachmentHistory id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFileName() {
        return this.fileName;
    }

    public DocumentAttachmentHistory fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return this.extension;
    }

    public DocumentAttachmentHistory extension(String extension) {
        this.setExtension(extension);
        return this;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

//    public String getFileBase64Content() {
//        return this.fileBase64Content;
//    }
//
//    public DocumentAttachmentHistory fileBase64Content(String fileBase64Content) {
//        this.setFileBase64Content(fileBase64Content);
//        return this;
//    }
//
//    public void setFileBase64Content(String fileBase64Content) {
//        this.fileBase64Content = fileBase64Content;
//    }

    public UUID getIdInFileServer() {
        return this.idInFileServer;
    }

    public DocumentAttachmentHistory idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getLink() {
        return this.link;
    }

    public DocumentAttachmentHistory link(String link) {
        this.setLink(link);
        return this;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public DocumentHistory getDocumentHistory() {
        return this.documentHistory;
    }

    public void setDocumentHistory(DocumentHistory documentHistory) {
        this.documentHistory = documentHistory;
    }

    public DocumentAttachmentHistory documentHistory(DocumentHistory documentHistory) {
        this.setDocumentHistory(documentHistory);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentAttachmentHistory)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentAttachmentHistory) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAttachmentHistory{" +
            "id=" + getId() +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
//            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", link='" + getLink() + "'" +
            "}";
    }
}
