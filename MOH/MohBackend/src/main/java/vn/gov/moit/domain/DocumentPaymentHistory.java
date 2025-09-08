package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * thông tin lịch sử thanh toán
 */
@Entity
@Table(name = "document_payment_history")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentPaymentHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * tên người/cơ quan thực hiện
     */
    @Column(name = "action_name")
    private String actionName;

    /**
     * lý do
     */
    @Size(max = 500)
    @Column(name = "reason", length = 500)
    private String reason;

    /**
     * thời gian thực hiện
     */
    @Column(name = "action_time")
    private Instant actionTime;

    /**
     * tên file
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * đuôi file
     */
    @Size(max = 50)
    @Column(name = "extension", length = 50)
    private String extension;

    /**
     * thông tin file đính kèm (id trên file server)
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

    /**
     * cờ đánh dấu đây là lịch sử được tạo bởi thao tác của NSW hay không
     */
    @Column(name = "is_nsw")
    private Boolean isNSW;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "document", "documentPaymentHistoryLists" }, allowSetters = true)
    private DocumentPaymentInfo documentPaymentInfo;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentPaymentHistory id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getActionName() {
        return this.actionName;
    }

    public DocumentPaymentHistory actionName(String actionName) {
        this.setActionName(actionName);
        return this;
    }

    public void setActionName(String actionName) {
        this.actionName = actionName;
    }

    public String getReason() {
        return this.reason;
    }

    public DocumentPaymentHistory reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getActionTime() {
        return this.actionTime;
    }

    public DocumentPaymentHistory actionTime(Instant actionTime) {
        this.setActionTime(actionTime);
        return this;
    }

    public void setActionTime(Instant actionTime) {
        this.actionTime = actionTime;
    }

    public String getFileName() {
        return this.fileName;
    }

    public DocumentPaymentHistory fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return this.extension;
    }

    public DocumentPaymentHistory extension(String extension) {
        this.setExtension(extension);
        return this;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public UUID getIdInFileServer() {
        return this.idInFileServer;
    }

    public DocumentPaymentHistory idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public Boolean getIsNSW() {
        return this.isNSW;
    }

    public DocumentPaymentHistory isNSW(Boolean isNSW) {
        this.setIsNSW(isNSW);
        return this;
    }

    public void setIsNSW(Boolean isNSW) {
        this.isNSW = isNSW;
    }

    public DocumentPaymentInfo getDocumentPaymentInfo() {
        return this.documentPaymentInfo;
    }

    public void setDocumentPaymentInfo(DocumentPaymentInfo documentPaymentInfo) {
        this.documentPaymentInfo = documentPaymentInfo;
    }

    public DocumentPaymentHistory documentPaymentInfo(DocumentPaymentInfo documentPaymentInfo) {
        this.setDocumentPaymentInfo(documentPaymentInfo);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentPaymentHistory)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentPaymentHistory) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentPaymentHistory{" +
            "id=" + getId() +
            ", actionName='" + getActionName() + "'" +
            ", reason='" + getReason() + "'" +
            ", actionTime='" + getActionTime() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", isNSW='" + getIsNSW() + "'" +
            "}";
    }
}
