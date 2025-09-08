package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * chứng từ đính kèm
 */
@Entity
@Table(name = "document_attachment")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAttachment implements Serializable {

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
     * stt trong document
     */
    @Column(name = "stt")
    private Integer stt;

    //    /**
    //     * nội dung file dạng Bas64
    //     */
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

    /**
     * tên loại chứng từ đính kèm
     */
    @Size(max = 800)
    @Column(name = "doc_attachment_type_name", length = 800)
    private String docAttachmentTypeName;

    /**
     * mã loại chứng từ đính kèm
     */
    @Column(name = "doc_attachment_type_code")
    private String docAttachmentTypeCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {
            "process",
            "editLicenseProcess",
            "retrieveLicenseProcess",
            "license",
            "borderGateLists",
            "customFormalityLists",
            "vehicleLists",
            "documentType",
            "expert",
            "issuedBy",
            "requestEditLicenseUser",
            "approveEditLicenseUser",
            "requestRetrieveLicenseUser",
            "approveRetrieveLicenseUser",
            "status",
            "nswStatus",
            "province",
            "district",
            "ward",
            "productionProvince",
            "productionDistrict",
            "productionWard",
            "stepStatus",
            "userInDocuments",
            "drugPrecursorLists",
            "docAttachmentLists",
            "docSupportLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY)
    private DocumentAttachmentType docAttachmentType;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentAttachment id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFileName() {
        return this.fileName;
    }

    public DocumentAttachment fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return this.extension;
    }

    public DocumentAttachment extension(String extension) {
        this.setExtension(extension);
        return this;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public Integer getStt() {
        return this.stt;
    }

    public DocumentAttachment stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    //    public String getFileBase64Content() {
    //        return this.fileBase64Content;
    //    }
    //
    //    public DocumentAttachment fileBase64Content(String fileBase64Content) {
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

    public DocumentAttachment idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getLink() {
        return this.link;
    }

    public DocumentAttachment link(String link) {
        this.setLink(link);
        return this;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getDocAttachmentTypeName() {
        return this.docAttachmentTypeName;
    }

    public DocumentAttachment docAttachmentTypeName(String docAttachmentTypeName) {
        this.setDocAttachmentTypeName(docAttachmentTypeName);
        return this;
    }

    public void setDocAttachmentTypeName(String docAttachmentTypeName) {
        this.docAttachmentTypeName = docAttachmentTypeName;
    }

    public String getDocAttachmentTypeCode() {
        return this.docAttachmentTypeCode;
    }

    public DocumentAttachment docAttachmentTypeCode(String docAttachmentTypeCode) {
        this.setDocAttachmentTypeCode(docAttachmentTypeCode);
        return this;
    }

    public void setDocAttachmentTypeCode(String docAttachmentTypeCode) {
        this.docAttachmentTypeCode = docAttachmentTypeCode;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public DocumentAttachment document(Document document) {
        this.setDocument(document);
        return this;
    }

    public DocumentAttachmentType getDocAttachmentType() {
        return this.docAttachmentType;
    }

    public void setDocAttachmentType(DocumentAttachmentType documentAttachmentType) {
        this.docAttachmentType = documentAttachmentType;
    }

    public DocumentAttachment docAttachmentType(DocumentAttachmentType documentAttachmentType) {
        this.setDocAttachmentType(documentAttachmentType);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentAttachment)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentAttachment) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAttachment{" +
            "id=" + getId() +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
            ", stt=" + getStt() +
//            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", link='" + getLink() + "'" +
            ", docAttachmentTypeName='" + getDocAttachmentTypeName() + "'" +
            ", docAttachmentTypeCode='" + getDocAttachmentTypeCode() + "'" +
            "}";
    }
}
