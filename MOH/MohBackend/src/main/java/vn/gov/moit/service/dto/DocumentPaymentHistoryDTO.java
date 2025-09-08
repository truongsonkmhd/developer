package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentPaymentHistory} entity.
 */
@Schema(description = "thông tin lịch sử thanh toán")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentPaymentHistoryDTO implements Serializable {

    private UUID id;

    @Schema(description = "tên người/cơ quan thực hiện")
    private String actionName;

    @Size(max = 500)
    @Schema(description = "lý do")
    private String reason;

    @Schema(description = "thời gian thực hiện")
    private Instant actionTime;

    @Schema(description = "tên file")
    private String fileName;

    @Size(max = 50)
    @Schema(description = "đuôi file")
    private String extension;

    @Schema(description = "thông tin file đính kèm (id trên file server)")
    private UUID idInFileServer;

    @Schema(description = "cờ đánh dấu đây là lịch sử được tạo bởi thao tác của NSW hay không")
    private Boolean isNSW;

    private DocumentPaymentInfoDTO documentPaymentInfo;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getActionName() {
        return actionName;
    }

    public void setActionName(String actionName) {
        this.actionName = actionName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getActionTime() {
        return actionTime;
    }

    public void setActionTime(Instant actionTime) {
        this.actionTime = actionTime;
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

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public Boolean getIsNSW() {
        return isNSW;
    }

    public void setIsNSW(Boolean isNSW) {
        this.isNSW = isNSW;
    }

    public DocumentPaymentInfoDTO getDocumentPaymentInfo() {
        return documentPaymentInfo;
    }

    public void setDocumentPaymentInfo(DocumentPaymentInfoDTO documentPaymentInfo) {
        this.documentPaymentInfo = documentPaymentInfo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentPaymentHistoryDTO)) {
            return false;
        }

        DocumentPaymentHistoryDTO documentPaymentHistoryDTO = (DocumentPaymentHistoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentPaymentHistoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentPaymentHistoryDTO{" +
            "id='" + getId() + "'" +
            ", actionName='" + getActionName() + "'" +
            ", reason='" + getReason() + "'" +
            ", actionTime='" + getActionTime() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", isNSW='" + getIsNSW() + "'" +
            ", documentPaymentInfo=" + getDocumentPaymentInfo() +
            "}";
    }
}
