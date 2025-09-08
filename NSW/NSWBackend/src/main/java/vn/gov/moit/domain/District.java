package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * danh mục quận huyện
 */
@Entity
@Table(name = "district")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class District implements Serializable {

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

    /**
     * mã tỉnh thành phố
     */
    @Column(name = "province_code")
    private String provinceCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = {}, allowSetters = true)
    private Province province;

//    @OneToMany(fetch = FetchType.LAZY, mappedBy = "district")
//    @JsonIgnoreProperties(value = { "district" }, allowSetters = true)
//    private Set<Ward> wards = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public District id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getStt() {
        return this.stt;
    }

    public District stt(Integer stt) {
        this.setStt(stt);
        return this;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return this.name;
    }

    public District name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public District code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getProvinceCode() {
        return this.provinceCode;
    }

    public District provinceCode(String provinceCode) {
        this.setProvinceCode(provinceCode);
        return this;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public Province getProvince() {
        return this.province;
    }

    public void setProvince(Province province) {
        this.province = province;
    }

    public District province(Province province) {
        this.setProvince(province);
        return this;
    }

//    public Set<Province> getProvinces() {
//        return this.province;
//    }

//    public void setProvinces(Set<Province> provinces) {
//        if (this.province != null) {
//            this.province.forEach(i -> i.setProvince(null));
//        }
//        if (wards != null) {
//            wards.forEach(i -> i.setProvince(this));
//        }
//        this.wards = wards;
//    }
//
//    public District wards(Set<Ward> wards) {
//        this.setWards(wards);
//        return this;
//    }
//
//    public District addWards(Ward ward) {
//        this.wards.add(ward);
//        ward.setDistrict(this);
//        return this;
//    }
//
//    public District removeWards(Ward ward) {
//        this.wards.remove(ward);
//        ward.setDistrict(null);
//        return this;
//    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof District)) {
            return false;
        }
        return getId() != null && getId().equals(((District) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "District{" +
            "id=" + getId() +
            ", stt=" + getStt() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", provinceCode='" + getProvinceCode() + "'" +
            "}";
    }
}
