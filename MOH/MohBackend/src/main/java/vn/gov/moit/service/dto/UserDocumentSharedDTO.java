package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.UserDocumentShared} entity.
 */
@Schema(description = "thông tin chia sẻ hồ sơ")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserDocumentSharedDTO implements Serializable {

    private UUID id;

    @Schema(description = "nswCode của hồ sơ")
    private String documentNswCode;

    @Schema(description = "code của hồ sơ")
    private String documentCode;

    @Schema(description = "tên User")
    private String userFullName;

    @Schema(description = "mã User")
    private String userCode;

    @Schema(description = "thời gian được chia sẻ")
    private Instant shareTime;

    private DocumentDTO document;

    private UserDTO user;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getDocumentNswCode() {
        return documentNswCode;
    }

    public void setDocumentNswCode(String documentNswCode) {
        this.documentNswCode = documentNswCode;
    }

    public String getDocumentCode() {
        return documentCode;
    }

    public void setDocumentCode(String documentCode) {
        this.documentCode = documentCode;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public Instant getShareTime() {
        return shareTime;
    }

    public void setShareTime(Instant shareTime) {
        this.shareTime = shareTime;
    }

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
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
        if (!(o instanceof UserDocumentSharedDTO)) {
            return false;
        }

        UserDocumentSharedDTO userDocumentSharedDTO = (UserDocumentSharedDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userDocumentSharedDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserDocumentSharedDTO{" +
            "id='" + getId() + "'" +
            ", documentNswCode='" + getDocumentNswCode() + "'" +
            ", documentCode='" + getDocumentCode() + "'" +
            ", userFullName='" + getUserFullName() + "'" +
            ", userCode='" + getUserCode() + "'" +
            ", shareTime='" + getShareTime() + "'" +
            ", document=" + getDocument() +
            ", user=" + getUser() +
            "}";
    }
}
