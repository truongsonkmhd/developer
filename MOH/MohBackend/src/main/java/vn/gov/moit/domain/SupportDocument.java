package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * văn bản tài liệu ứng với Document (vd: công văn tiếp nhận, văn bản xin lỗi, giấy hẹn trả kết quả, ...)
 */
@Entity
@Table(name = "support_document")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportDocument implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * tên tài liệu
     */
    @Column(name = "name")
    private String name;

    /**
     * mã tài liệu
     */
    @Column(name = "code")
    private String code;

    /**
     * tên biểu mẫu
     */
    @Column(name = "template_name")
    private String templateName;

    /**
     * mã biểu mẫu
     */
    @Size(max = 50)
    @Column(name = "template_code", length = 50)
    private String templateCode;

    /**
     * nội dung html form
     */
    @Lob
    @Column(name = "html_content")
    private String htmlContent;

    /**
     * dữ liệu của form lưu dạng JSON
     */
    @Lob
    @Column(name = "value")
    private String value;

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
     * tên file
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * đuôi file
     */
    @Column(name = "extension")
    private String extension;

    /**
     * đường dẫn file
     */
    @Column(name = "link")
    private String link;

    /**
     * cờ đánh dấu đây là tài liệu chính hay không (tài liệu chính thì cần ký)
     */
    @Column(name = "is_main_support_doc")
    private Boolean isMainSupportDoc;

    /**
     * lý do sửa
     */
    @Size(max = 500)
    @Column(name = "reason_edit", length = 500)
    private String reasonEdit;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "created_name")
    private String createdName;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @Column(name = "modified_name")
    private String modifiedName;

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
            "documentContent",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User created;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User modified;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "supportDocument")
    @JsonIgnoreProperties(value = { "supportDocument", "user" }, allowSetters = true)
    private Set<SupportDocumentSign> userSigns = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public SupportDocument id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public SupportDocument name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public SupportDocument code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTemplateName() {
        return this.templateName;
    }

    public SupportDocument templateName(String templateName) {
        this.setTemplateName(templateName);
        return this;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getTemplateCode() {
        return this.templateCode;
    }

    public SupportDocument templateCode(String templateCode) {
        this.setTemplateCode(templateCode);
        return this;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public String getHtmlContent() {
        return this.htmlContent;
    }

    public SupportDocument htmlContent(String htmlContent) {
        this.setHtmlContent(htmlContent);
        return this;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }

    public String getValue() {
        return this.value;
    }

    public SupportDocument value(String value) {
        this.setValue(value);
        return this;
    }

    public void setValue(String value) {
        this.value = value;
    }

    //    public String getFileBase64Content() {
    //        return this.fileBase64Content;
    //    }
    //
    //    public SupportDocument fileBase64Content(String fileBase64Content) {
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

    public SupportDocument idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getFileName() {
        return this.fileName;
    }

    public SupportDocument fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return this.extension;
    }

    public SupportDocument extension(String extension) {
        this.setExtension(extension);
        return this;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public String getLink() {
        return this.link;
    }

    public SupportDocument link(String link) {
        this.setLink(link);
        return this;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Boolean getIsMainSupportDoc() {
        return this.isMainSupportDoc;
    }

    public SupportDocument isMainSupportDoc(Boolean isMainSupportDoc) {
        this.setIsMainSupportDoc(isMainSupportDoc);
        return this;
    }

    public void setIsMainSupportDoc(Boolean isMainSupportDoc) {
        this.isMainSupportDoc = isMainSupportDoc;
    }

    public String getReasonEdit() {
        return this.reasonEdit;
    }

    public SupportDocument reasonEdit(String reasonEdit) {
        this.setReasonEdit(reasonEdit);
        return this;
    }

    public void setReasonEdit(String reasonEdit) {
        this.reasonEdit = reasonEdit;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public SupportDocument createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedName() {
        return this.createdName;
    }

    public SupportDocument createdName(String createdName) {
        this.setCreatedName(createdName);
        return this;
    }

    public void setCreatedName(String createdName) {
        this.createdName = createdName;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public SupportDocument modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedName() {
        return this.modifiedName;
    }

    public SupportDocument modifiedName(String modifiedName) {
        this.setModifiedName(modifiedName);
        return this;
    }

    public void setModifiedName(String modifiedName) {
        this.modifiedName = modifiedName;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public SupportDocument document(Document document) {
        this.setDocument(document);
        return this;
    }

    public User getCreated() {
        return this.created;
    }

    public void setCreated(User user) {
        this.created = user;
    }

    public SupportDocument created(User user) {
        this.setCreated(user);
        return this;
    }

    public User getModified() {
        return this.modified;
    }

    public void setModified(User user) {
        this.modified = user;
    }

    public SupportDocument modified(User user) {
        this.setModified(user);
        return this;
    }

    public Set<SupportDocumentSign> getUserSigns() {
        return this.userSigns;
    }

    public void setUserSigns(Set<SupportDocumentSign> supportDocumentSigns) {
        if (this.userSigns != null) {
            this.userSigns.forEach(i -> i.setSupportDocument(null));
        }
        if (supportDocumentSigns != null) {
            supportDocumentSigns.forEach(i -> i.setSupportDocument(this));
        }
        this.userSigns = supportDocumentSigns;
    }

    public SupportDocument userSigns(Set<SupportDocumentSign> supportDocumentSigns) {
        this.setUserSigns(supportDocumentSigns);
        return this;
    }

    public SupportDocument addUserSigns(SupportDocumentSign supportDocumentSign) {
        this.userSigns.add(supportDocumentSign);
        supportDocumentSign.setSupportDocument(this);
        return this;
    }

    public SupportDocument removeUserSigns(SupportDocumentSign supportDocumentSign) {
        this.userSigns.remove(supportDocumentSign);
        supportDocumentSign.setSupportDocument(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportDocument)) {
            return false;
        }
        return getId() != null && getId().equals(((SupportDocument) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportDocument{" +
            "id=" + getId() +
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
            "}";
    }
}
