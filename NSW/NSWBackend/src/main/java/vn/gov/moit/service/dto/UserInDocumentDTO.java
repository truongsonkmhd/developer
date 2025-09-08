package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.UserInDocument} entity.
 */
@Schema(description = "Thông tin User đã từng xử lý hồ sơ")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserInDocumentDTO implements Serializable {

    private UUID id;

    @Schema(description = "nswCode của hồ sơ")
    private String documentNswCode;

    @Schema(description = "code của hồ sơ")
    private String documentCode;

    @Schema(description = "tên User")
    private String userFullName;

    @Schema(description = "mã User")
    private String userCode;

    @Schema(description = "loại quy trình mà User tham gia vào hồ sơ")
    private LoaiQuyTrinhEnum loaiQuyTrinh;

    @Schema(description = "thời gian User tham gia vào hồ sơ")
    private Instant joinTime;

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

    public LoaiQuyTrinhEnum getLoaiQuyTrinh() {
        return loaiQuyTrinh;
    }

    public void setLoaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.loaiQuyTrinh = loaiQuyTrinh;
    }

    public Instant getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(Instant joinTime) {
        this.joinTime = joinTime;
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
        if (!(o instanceof UserInDocumentDTO)) {
            return false;
        }

        UserInDocumentDTO userInDocumentDTO = (UserInDocumentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userInDocumentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserInDocumentDTO{" +
            "id='" + getId() + "'" +
            ", documentNswCode='" + getDocumentNswCode() + "'" +
            ", documentCode='" + getDocumentCode() + "'" +
            ", userFullName='" + getUserFullName() + "'" +
            ", userCode='" + getUserCode() + "'" +
            ", loaiQuyTrinh='" + getLoaiQuyTrinh() + "'" +
            ", joinTime='" + getJoinTime() + "'" +
            ", document=" + getDocument() +
            ", user=" + getUser() +
            "}";
    }
}
