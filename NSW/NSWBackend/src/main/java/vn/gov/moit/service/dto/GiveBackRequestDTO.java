package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.GiveBackRequest} entity.
 */
@Schema(description = "phiếu trình")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiveBackRequestDTO implements Serializable {

    private UUID id;

    @Schema(description = "lý do")
    private String reason;

    @Schema(description = "thời gian gửi phiếu trình")
    private Instant sendDate;

    @Schema(description = "tên người gửi phiếu trình")
    private String senderName;

    @Schema(description = "mã người gửi phiếu trình")
    private String senderCode;

    @Schema(description = "thời gian xử lý phiếu trình")
    private Instant processDate;

    @Schema(description = "tên người xử lý phiếu trình")
    private String processerName;

    @Schema(description = "mã người xử lý phiếu trình")
    private String processerCode;

    @Schema(description = "đuôi file")
    private String extension;

    @Schema(description = "Tên file gốc khi tải lên")
    private String originalFileName;

//    @Schema(description = "nội dung file dạng Bas64")
//    @Lob
//    private String fileBase64Content;

    @Schema(description = "id trên hệ thống fileServer")
    private UUID idInFileServer;

    @Schema(description = "đường dẫn file")
    private String link;

    private GiveBackRequestStatusEnum status;

    private DocumentDTO document;

    private UserDTO sender;

    private UserDTO processer;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getSendDate() {
        return sendDate;
    }

    public void setSendDate(Instant sendDate) {
        this.sendDate = sendDate;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderCode() {
        return senderCode;
    }

    public void setSenderCode(String senderCode) {
        this.senderCode = senderCode;
    }

    public Instant getProcessDate() {
        return processDate;
    }

    public void setProcessDate(Instant processDate) {
        this.processDate = processDate;
    }

    public String getProcesserName() {
        return processerName;
    }

    public void setProcesserName(String processerName) {
        this.processerName = processerName;
    }

    public String getProcesserCode() {
        return processerCode;
    }

    public void setProcesserCode(String processerCode) {
        this.processerCode = processerCode;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

//    public String getFileBase64Content() {
//        return fileBase64Content;
//    }
//
//    public void setFileBase64Content(String fileBase64Content) {
//        this.fileBase64Content = fileBase64Content;
//    }


    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public GiveBackRequestStatusEnum getStatus() {
        return status;
    }

    public void setStatus(GiveBackRequestStatusEnum status) {
        this.status = status;
    }

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    public UserDTO getSender() {
        return sender;
    }

    public void setSender(UserDTO sender) {
        this.sender = sender;
    }

    public UserDTO getProcesser() {
        return processer;
    }

    public void setProcesser(UserDTO processer) {
        this.processer = processer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiveBackRequestDTO)) {
            return false;
        }

        GiveBackRequestDTO giveBackRequestDTO = (GiveBackRequestDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, giveBackRequestDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiveBackRequestDTO{" +
            "id='" + getId() + "'" +
            ", reason='" + getReason() + "'" +
            ", sendDate='" + getSendDate() + "'" +
            ", senderName='" + getSenderName() + "'" +
            ", senderCode='" + getSenderCode() + "'" +
            ", processDate='" + getProcessDate() + "'" +
            ", processerName='" + getProcesserName() + "'" +
            ", processerCode='" + getProcesserCode() + "'" +
            ", extension='" + getExtension() + "'" +
//            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", link='" + getLink() + "'" +
            ", status='" + getStatus() + "'" +
            ", document=" + getDocument() +
            ", sender=" + getSender() +
            ", processer=" + getProcesser() +
            "}";
    }
}
