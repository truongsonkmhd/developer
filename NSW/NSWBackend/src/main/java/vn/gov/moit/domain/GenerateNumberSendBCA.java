package vn.gov.moit.domain;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.UUID;

/**
 * license number và năm (dùng để reset stt)
 */
@Entity
@Table(name = "generate_number_send_bca")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GenerateNumberSendBCA implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * năm
     */
    @Column(name = "year")
    private Integer year;

    /**
     * mã thủ tục
     */
    @Column(name = "document_type_code")
    private String documentTypeCode;

    /**
     * số hiện tại
     */
    @Column(name = "current_number")
    private Long currentNumber;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public GenerateNumberSendBCA id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getYear() {
        return this.year;
    }

    public GenerateNumberSendBCA year(Integer year) {
        this.setYear(year);
        return this;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getDocumentTypeCode() {
        return this.documentTypeCode;
    }

    public GenerateNumberSendBCA documentTypeCode(String documentTypeCode) {
        this.setDocumentTypeCode(documentTypeCode);
        return this;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public Long getCurrentNumber() {
        return this.currentNumber;
    }

    public GenerateNumberSendBCA currentNumber(Long currentNumber) {
        this.setCurrentNumber(currentNumber);
        return this;
    }

    public void setCurrentNumber(Long currentNumber) {
        this.currentNumber = currentNumber;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GenerateNumberSendBCA)) {
            return false;
        }
        return getId() != null && getId().equals(((GenerateNumberSendBCA) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GenerateNumberYear{" +
            "id=" + getId() +
            ", year=" + getYear() +
            ", documentTypeCode='" + getDocumentTypeCode() + "'" +
            ", currentNumber=" + getCurrentNumber() +
            "}";
    }
}
