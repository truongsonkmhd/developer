package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * danh sách cửa khẩu trên giấy phép
 */
@Entity
@Table(name = "license_border_gate")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LicenseBorderGate implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * số thứ tự (1,2,3,...) trên giấy phép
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "borderGateLists", "issuedBy", "created", "modified", "drugPrecursorLists", "document" },
        allowSetters = true
    )
    private License licenses;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public LicenseBorderGate id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public LicenseBorderGate stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return this.name;
    }

    public LicenseBorderGate name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public LicenseBorderGate code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public License getLicenses() {
        return this.licenses;
    }

    public void setLicenses(License license) {
        this.licenses = license;
    }

    public LicenseBorderGate licenses(License license) {
        this.setLicenses(license);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LicenseBorderGate)) {
            return false;
        }
        return getId() != null && getId().equals(((LicenseBorderGate) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LicenseBorderGate{" +
            "id=" + getId() +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
