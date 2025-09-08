package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.SupportDocumentSign} entity.
 */
@Schema(description = "Thông tin ký văn bản tài liệu đính kèm")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportDocumentSignDTO implements Serializable {

    private UUID id;

    @Schema(description = "cờ đánh dấu là đã văn bản đã được ký hay chưa")
    private Boolean isSign = false;

    @Schema(description = "thời gian ký")
    private Instant signTime;

    private SupportDocumentDTO supportDocument;

    private UserDTO user;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Boolean getIsSign() {
        return isSign;
    }

    public void setIsSign(Boolean isSign) {
        this.isSign = isSign;
    }

    public Instant getSignTime() {
        return signTime;
    }

    public void setSignTime(Instant signTime) {
        this.signTime = signTime;
    }

    public SupportDocumentDTO getSupportDocument() {
        return supportDocument;
    }

    public void setSupportDocument(SupportDocumentDTO supportDocument) {
        this.supportDocument = supportDocument;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportDocumentSignDTO)) {
            return false;
        }

        SupportDocumentSignDTO supportDocumentSignDTO = (SupportDocumentSignDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, supportDocumentSignDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportDocumentSignDTO{" +
            "id='" + getId() + "'" +
            ", isSign='" + getIsSign() + "'" +
            ", signTime='" + getSignTime() + "'" +
            ", supportDocument=" + getSupportDocument() +
            ", user=" + getUser() +
            "}";
    }
}
