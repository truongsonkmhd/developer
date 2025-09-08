package vn.gov.moit.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * Danh mục quốc gia xuất xứ tiền chất
 */
@Entity
@Table(name = "origin_country")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OriginCountry implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * số thứ tự (1, 2, 2)
     */
    @Column(name = "stt")
    private Integer stt;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public OriginCountry id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public OriginCountry stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return this.name;
    }

    public OriginCountry name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public OriginCountry code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Boolean getIsDeleted() {
        return this.isDeleted;
    }

    public OriginCountry isDeleted(Boolean isDeleted) {
        this.setIsDeleted(isDeleted);
        return this;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OriginCountry)) {
            return false;
        }
        return getId() != null && getId().equals(((OriginCountry) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OriginCountry{" +
            "id=" + getId() +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", isDeleted='" + getIsDeleted() + "'" +
            "}";
    }
}
