package vn.gov.moit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * danh mục loại chứng từ đính kèm
 */
@Entity
@Table(name = "document_attachment_type")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentAttachmentType implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * số thứ tự (1,2,3, ...)
     */
    @Column(name = "stt")
    private Integer stt;

    /**
     * tên loại chứng từ đính kèm
     */
    @Size(max = 800)
    @Column(name = "name", length = 800)
    private String name;

    /**
     * mã loại chứng từ đính kèm
     */
    @Column(name = "code")
    private String code;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentAttachmentType id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public DocumentAttachmentType stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return this.name;
    }

    public DocumentAttachmentType name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public DocumentAttachmentType code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentAttachmentType)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentAttachmentType) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentAttachmentType{" +
            "id=" + getId() +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
