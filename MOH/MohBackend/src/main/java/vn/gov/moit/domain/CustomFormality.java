package vn.gov.moit.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * danh mục thủ tục hải quan
 */
@Entity
@Table(name = "custom_formality")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CustomFormality implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * số thứ tự (1,2,3,...)
     */
    @Column(name = "stt")
    private Integer stt;

    /**
     * mã thủ tục Hải Quan
     */
    @Column(name = "name")
    private String name;

    /**
     * tên thủ tục Hải Quan
     */
    @Column(name = "code")
    private String code;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public CustomFormality id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public CustomFormality stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return this.name;
    }

    public CustomFormality name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public CustomFormality code(String code) {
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
        if (!(o instanceof CustomFormality)) {
            return false;
        }
        return getId() != null && getId().equals(((CustomFormality) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CustomFormality{" +
            "id=" + getId() +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
