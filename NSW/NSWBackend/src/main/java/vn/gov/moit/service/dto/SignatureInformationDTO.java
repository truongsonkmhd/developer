package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.SignatureInformation} entity.
 */
@Schema(description = "thông tin cấu hình chữ ký số")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SignatureInformationDTO implements Serializable {

    private UUID id;

    private String name;

    private String code;

    private String signerPosition;

    private String signer;


    @Schema(description = "chiều rộng của ảnh")
    private Float imageWidth;

    @Schema(description = "chiều cao của ảnh")
    private Float imageHeight;

    @Schema(description = "dữ liệu base64 của ảnh")
    @Lob
    private String imageSignBase64;

    private UUID idInFileServer;
    private String fileName;
    private String extension;
    private Integer stt;
    private UserDTO user;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Float getImageWidth() {
        return imageWidth;
    }

    public void setImageWidth(Float imageWidth) {
        this.imageWidth = imageWidth;
    }

    public Float getImageHeight() {
        return imageHeight;
    }

    public void setImageHeight(Float imageHeight) {
        this.imageHeight = imageHeight;
    }

    public String getImageSignBase64() {
        return imageSignBase64;
    }

    public void setImageSignBase64(String imageSignBase64) {
        this.imageSignBase64 = imageSignBase64;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public String getSignerPosition() {
        return signerPosition;
    }

    public void setSignerPosition(String signerPosition) {
        this.signerPosition = signerPosition;
    }

    public String getSigner() {
        return signer;
    }

    public void setSigner(String signer) {
        this.signer = signer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SignatureInformationDTO)) {
            return false;
        }

        SignatureInformationDTO signatureInformationDTO = (SignatureInformationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, signatureInformationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SignatureInformationDTO{" +
            "id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", imageWidth=" + getImageWidth() +
            ", imageHeight=" + getImageHeight() +
//            ", imageSignBase64='" + getImageSignBase64() + "'" +
            ", user=" + getUser() +
            "}";
    }

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public Integer getStt() {
        return stt;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }
}
