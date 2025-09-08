package vn.gov.moit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * bảng danh mục thông tin template các loại văn bản liên quan
 */
@Entity
@Table(name = "template_support_document")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TemplateSupportDocument implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * tên biểu mẫu
     */
    @Column(name = "name")
    private String name;

    /**
     * mã biểu mẫu
     */
    @Size(max = 50)
    @Column(name = "code", length = 50)
    private String code;

    /**
     * mã loại thủ tục
     */
    @Column(name = "document_type_code")
    private String documentTypeCode;

    /**
     * tên loại thủ tục
     */
    @Column(name = "document_type_name")
    private String documentTypeName;

    /**
     * tên file
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * mã file
     */
    @Column(name = "file_code")
    private String fileCode;

    /**
     * đường dẫn file
     */
    @Column(name = "link")
    private String link;

    /**
     * stt dùng để sắp xếp
     */
    @Column(name = "stt")
    private Integer stt;

    /**
     * cờ đánh dấu có cần fill in dữ liệu vào trong file hay không
     */
    @Column(name = "is_fill_in")
    private Boolean isFillIn;

    /**
     * cờ đánh dấu có đang sử dụng hay không
     */
    @Column(name = "is_activated")
    private Boolean isActivated;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public TemplateSupportDocument id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public TemplateSupportDocument name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public TemplateSupportDocument code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDocumentTypeCode() {
        return this.documentTypeCode;
    }

    public TemplateSupportDocument documentTypeCode(String documentTypeCode) {
        this.setDocumentTypeCode(documentTypeCode);
        return this;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public String getDocumentTypeName() {
        return this.documentTypeName;
    }

    public TemplateSupportDocument documentTypeName(String documentTypeName) {
        this.setDocumentTypeName(documentTypeName);
        return this;
    }

    public void setDocumentTypeName(String documentTypeName) {
        this.documentTypeName = documentTypeName;
    }

    public String getFileName() {
        return this.fileName;
    }

    public TemplateSupportDocument fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileCode() {
        return this.fileCode;
    }

    public TemplateSupportDocument fileCode(String fileCode) {
        this.setFileCode(fileCode);
        return this;
    }

    public void setFileCode(String fileCode) {
        this.fileCode = fileCode;
    }

    public String getLink() {
        return this.link;
    }

    public TemplateSupportDocument link(String link) {
        this.setLink(link);
        return this;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Integer getStt() {
        return this.stt;
    }

    public TemplateSupportDocument stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public Boolean getIsFillIn() {
        return this.isFillIn;
    }

    public TemplateSupportDocument isFillIn(Boolean isFillIn) {
        this.setIsFillIn(isFillIn);
        return this;
    }

    public void setIsFillIn(Boolean isFillIn) {
        this.isFillIn = isFillIn;
    }

    public Boolean getIsActivated() {
        return this.isActivated;
    }

    public TemplateSupportDocument isActivated(Boolean isActivated) {
        this.setIsActivated(isActivated);
        return this;
    }

    public void setIsActivated(Boolean isActivated) {
        this.isActivated = isActivated;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TemplateSupportDocument)) {
            return false;
        }
        return getId() != null && getId().equals(((TemplateSupportDocument) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TemplateSupportDocument{" +
            "id=" + getId() +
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
