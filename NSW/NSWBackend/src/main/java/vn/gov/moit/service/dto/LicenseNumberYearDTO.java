package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.LicenseNumberYear} entity.
 */
@Schema(description = "license number và năm (dùng để reset stt)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LicenseNumberYearDTO implements Serializable {

    private UUID id;

    @Schema(description = "năm")
    private Integer year;

    @Schema(description = "mã thủ tục")
    private String documentTypeCode;

    @Schema(description = "số hiện tại")
    private Long currentNumber;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getDocumentTypeCode() {
        return documentTypeCode;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public Long getCurrentNumber() {
        return currentNumber;
    }

    public void setCurrentNumber(Long currentNumber) {
        this.currentNumber = currentNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LicenseNumberYearDTO)) {
            return false;
        }

        LicenseNumberYearDTO licenseNumberYearDTO = (LicenseNumberYearDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, licenseNumberYearDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LicenseNumberYearDTO{" +
            "id='" + getId() + "'" +
            ", year=" + getYear() +
            ", documentTypeCode='" + getDocumentTypeCode() + "'" +
            ", currentNumber=" + getCurrentNumber() +
            "}";
    }
}
