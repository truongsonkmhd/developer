package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * danh mục tỉnh thành phố
 */
@Entity
@Table(name = "province")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Province implements Serializable {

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
     * tên tỉnh thành phố
     */
    @Column(name = "name")
    private String name;

    /**
     * mã tỉnh thành phố
     */
    @Column(name = "code")
    private String code;

//    @OneToMany(fetch = FetchType.LAZY, mappedBy = "province")
//    @JsonIgnoreProperties(value = { "province", "wards" }, allowSetters = true)
//    private Set<District> districts = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public Province id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public Province stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return this.name;
    }

    public Province name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public Province code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }
//
//    public Set<District> getDistricts() {
//        return this.districts;
//    }
//
//    public void setDistricts(Set<District> districts) {
//        if (this.districts != null) {
//            this.districts.forEach(i -> i.setProvince(null));
//        }
//        if (districts != null) {
//            districts.forEach(i -> i.setProvince(this));
//        }
//        this.districts = districts;
//    }
//
//    public Province districts(Set<District> districts) {
//        this.setDistricts(districts);
//        return this;
//    }
//
//    public Province addDistricts(District district) {
//        this.districts.add(district);
//        district.setProvince(this);
//        return this;
//    }
//
//    public Province removeDistricts(District district) {
//        this.districts.remove(district);
//        district.setProvince(null);
//        return this;
//    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Province)) {
            return false;
        }
        return getId() != null && getId().equals(((Province) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Province{" +
            "id=" + getId() +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            "}";
    }
}
