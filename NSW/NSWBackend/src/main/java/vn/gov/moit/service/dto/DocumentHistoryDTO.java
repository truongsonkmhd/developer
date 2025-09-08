package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import lombok.Builder;
import lombok.NoArgsConstructor;
import vn.gov.moit.domain.DocumentAttachmentHistory;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentHistory} entity.
 */
@Schema(description = "lịch sử sử lý hồ sơ")
@NoArgsConstructor
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentHistoryDTO implements Serializable {
    private UUID id;

    @Schema(description = "tiêu đề")
    private String title;

    @Schema(description = "nội dung")
    private String content;

    @Schema(description = "lý do")
    private String reason;

    @Schema(description = "loại action")
    private String action;

    @Schema(description = "cờ đánh dấu có thực hiện call tới NSW hay không")
    private Boolean isCallNsw;

    @Schema(description = "nội dung bản tin giao tiếp với NSW")
    private String messageContent;

    @Schema(description = "thời gian thực hiện")
    private Instant processingTime;

    @Schema(description = "thời gian bắt đầu xử lý của bước")
    private Instant startProcessingTime;

    @Schema(description = "tổng thời gian xử lý tính từ lúc chuyển đến bước (tính bằng giờ)")
    private Double totalTimeProcess;

    @Schema(description = "dữ liệu cũ")
    @Lob
    private String oldData;

    @Schema(description = "dữ liệu mới")
    @Lob
    private String newData;

    @Schema(description = "tên người thực hiện")
    private String processorName;

    @Schema(description = "mã người thực hiện")
    private String processorCode;

    @Schema(description = "cờ đánh dấu thực hiện thành công hay thất bại")
    private Boolean isSuccess;

    @Schema(description = "exception message")
    private String exceptionMessage;

    @Schema(description = "exception detail")
    @Lob
    private String exceptionDetail;

    private DocumentDTO document;

    private DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO;

    private UserDTO processor;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Boolean getIsCallNsw() {
        return isCallNsw;
    }

    public void setIsCallNsw(Boolean isCallNsw) {
        this.isCallNsw = isCallNsw;
    }

    public String getMessageContent() {
        return messageContent;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public Instant getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(Instant processingTime) {
        this.processingTime = processingTime;
    }

    public Instant getStartProcessingTime() {
        return startProcessingTime;
    }

    public void setStartProcessingTime(Instant startProcessingTime) {
        this.startProcessingTime = startProcessingTime;
    }

    public Double getTotalTimeProcess() {
        return totalTimeProcess;
    }

    public void setTotalTimeProcess(Double totalTimeProcess) {
        this.totalTimeProcess = totalTimeProcess;
    }

    public String getOldData() {
        return oldData;
    }

    public void setOldData(String oldData) {
        this.oldData = oldData;
    }

    public String getNewData() {
        return newData;
    }

    public void setNewData(String newData) {
        this.newData = newData;
    }

    public String getProcessorName() {
        return processorName;
    }

    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }

    public String getProcessorCode() {
        return processorCode;
    }

    public void setProcessorCode(String processorCode) {
        this.processorCode = processorCode;
    }

    public Boolean getIsSuccess() {
        return isSuccess;
    }

    public void setIsSuccess(Boolean isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public void setExceptionMessage(String exceptionMessage) {
        this.exceptionMessage = exceptionMessage;
    }

    public String getExceptionDetail() {
        return exceptionDetail;
    }

    public void setExceptionDetail(String exceptionDetail) {
        this.exceptionDetail = exceptionDetail;
    }

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    public UserDTO getProcessor() {
        return processor;
    }

    public void setProcessor(UserDTO processor) {
        this.processor = processor;
    }

    public DocumentAttachmentHistoryDTO getDocumentAttachmentHistoryDTO() {
        return documentAttachmentHistoryDTO;
    }

    public void setDocumentAttachmentHistoryDTO(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO) {
        this.documentAttachmentHistoryDTO = documentAttachmentHistoryDTO;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentHistoryDTO)) {
            return false;
        }

        DocumentHistoryDTO documentHistoryDTO = (DocumentHistoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentHistoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentHistoryDTO{" +
            "id='" + getId() + "'" +
            ", title='" + getTitle() + "'" +
            ", content='" + getContent() + "'" +
            ", reason='" + getReason() + "'" +
            ", action='" + getAction() + "'" +
            ", isCallNsw='" + getIsCallNsw() + "'" +
            ", messageContent='" + getMessageContent() + "'" +
            ", processingTime='" + getProcessingTime() + "'" +
            ", startProcessingTime='" + getStartProcessingTime() + "'" +
            ", totalTimeProcess=" + getTotalTimeProcess() +
            ", oldData='" + getOldData() + "'" +
            ", newData='" + getNewData() + "'" +
            ", processorName='" + getProcessorName() + "'" +
            ", processorCode='" + getProcessorCode() + "'" +
            ", isSuccess='" + getIsSuccess() + "'" +
            ", exceptionMessage='" + getExceptionMessage() + "'" +
            ", exceptionDetail='" + getExceptionDetail() + "'" +
            ", document=" + getDocument() +
            ", processor=" + getProcessor() +
            "}";
    }
}
