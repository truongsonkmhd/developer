package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

/**
 * thông tin cấu hình chữ ký số
 */
@Entity
@Table(name = "signature_information")
@NoArgsConstructor
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SignatureInformation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    /**
     * chức danh ký
     */
    @Column(name = "signer_position")
    private String signerPosition;

    /**
     *người ký kết
     */

    @Column(name = "signer")
    private String signer;

    /**
     * chiều rộng của ảnh
     */
    @Column(name = "image_width")
    private Float imageWidth;

    /**
     * chiều cao của ảnh
     */
    @Column(name = "image_height")
    private Float imageHeight;

//    /**
//     * dữ liệu base64 của ảnh
//     */
//    @Lob
//    @Column(name = "image_sign_base_64")
//    private String imageSignBase64;

    /**
     * id trên hệ thống fileServer
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

    /**
     * tên tệp tên
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * đuôi file
     */
    @Column(name = "extension")
    private String extension;

    /**
     * stt trong document
     */
    @Column(name = "stt")
    private Integer stt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {"organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs"},
        allowSetters = true
    )
    private User user;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Float getImageWidth() {
        return this.imageWidth;
    }

    public void setImageWidth(Float imageWidth) {
        this.imageWidth = imageWidth;
    }

    public Float getImageHeight() {
        return this.imageHeight;
    }

    public void setImageHeight(Float imageHeight) {
        this.imageHeight = imageHeight;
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

//    public String getImageSignBase64() {
//        return this.imageSignBase64;
//    }
//
//    public SignatureInformation imageSignBase64(String imageSignBase64) {
//        this.setImageSignBase64(imageSignBase64);
//        return this;
//    }

//    public void setImageSignBase64(String imageSignBase64) {
//        this.imageSignBase64 = imageSignBase64;
//    }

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

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SignatureInformation)) {
            return false;
        }
        return getId() != null && getId().equals(((SignatureInformation) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SignatureInformation{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", imageWidth=" + getImageWidth() +
            ", imageHeight=" + getImageHeight() +
//            ", imageSignBase64='" + getImageSignBase64() + "'" +
            "}";
    }
}
