package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.SupportDocument} entity.
 */
@Schema(description = "văn bản tài liệu ứng với Document (vd: công văn tiếp nhận, văn bản xin lỗi, giấy hẹn trả kết quả, ...)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportDocumentDTO implements Serializable {

    private UUID id;

    @Schema(description = "tên tài liệu")
    private String name;

    @Schema(description = "mã tài liệu")
    private String code;

    @Schema(description = "tên biểu mẫu")
    private String templateName;

    @Size(max = 50)
    @Schema(description = "mã biểu mẫu")
    private String templateCode;

    @Schema(description = "nội dung html form")
    @Lob
    private String htmlContent;

    @Schema(description = "dữ liệu của form lưu dạng JSON")
    @Lob
    private String value;

    //    @Schema(description = "nội dung file dạng Bas64")
    //    @Lob
    //    private String fileBase64Content;

    @Schema(description = "id trên hệ thống fileServer")
    private UUID idInFileServer;

    @Schema(description = "tên file")
    private String fileName;

    @Schema(description = "đuôi file")
    private String extension;

    @Schema(description = "đường dẫn file")
    private String link;

    @Schema(description = "cờ đánh dấu đây là tài liệu chính hay không (tài liệu chính thì cần ký)")
    private Boolean isMainSupportDoc;

    @Size(max = 500)
    @Schema(description = "lý do sửa")
    private String reasonEdit;

    private Instant createdDate;

    private String createdName;

    private Instant modifiedDate;

    private String modifiedName;

    private DocumentDTO document;

    private UserDTO created;

    private UserDTO modified;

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

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public String getHtmlContent() {
        return htmlContent;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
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

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Boolean getIsMainSupportDoc() {
        return isMainSupportDoc;
    }

    public void setIsMainSupportDoc(Boolean isMainSupportDoc) {
        this.isMainSupportDoc = isMainSupportDoc;
    }

    public String getReasonEdit() {
        return reasonEdit;
    }

    public void setReasonEdit(String reasonEdit) {
        this.reasonEdit = reasonEdit;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return createdName;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return modifiedName;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    public UserDTO getCreated() {
        return created;
    }

    public void setCreated(UserDTO created) {
        this.created = created;
    }

    public UserDTO getModified() {
        return modified;
    }

    public void setModified(UserDTO modified) {
        this.modified = modified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportDocumentDTO)) {
            return false;
        }

        SupportDocumentDTO supportDocumentDTO = (SupportDocumentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, supportDocumentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportDocumentDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", templateName='" + getTemplateName() + "'" +
            ", templateCode='" + getTemplateCode() + "'" +
            ", htmlContent='" + getHtmlContent() + "'" +
            ", value='" + getValue() + "'" +
//            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
            ", link='" + getLink() + "'" +
            ", isMainSupportDoc='" + getIsMainSupportDoc() + "'" +
            ", reasonEdit='" + getReasonEdit() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", createdName='" + getCreatedName() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", modifiedName='" + getModifiedName() + "'" +
            ", document=" + getDocument() +
            ", created=" + getCreated() +
            ", modified=" + getModified() +
            "}";
    }
}
