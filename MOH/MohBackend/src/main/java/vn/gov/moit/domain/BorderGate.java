package vn.gov.moit.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * danh mục cửa khẩu
 */
@Entity
@Table(name = "border_gate")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BorderGate implements Serializable {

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
     * tên cửa khẩu
     */
    @Column(name = "name")
    private String name;

    /**
     * mã cửa khẩu
     */
    @Column(name = "code")
    private String code;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public BorderGate id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public BorderGate stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return this.name;
    }

    public BorderGate name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public BorderGate code(String code) {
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
        if (!(o instanceof BorderGate)) {
            return false;
        }
        return getId() != null && getId().equals(((BorderGate) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BorderGate{" +
            "id=" + getId() +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
