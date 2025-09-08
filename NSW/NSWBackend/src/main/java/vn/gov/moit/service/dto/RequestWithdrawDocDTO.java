package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.RequestWithdrawStatusEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.RequestWithdrawDoc} entity.
 */
@Schema(description = "yêu cầu xin rút hồ sơ")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RequestWithdrawDocDTO implements Serializable {

    private UUID id;

    @Schema(description = "thời giân tiếp nhận yêu cầu sửa đổ bổ sung hố sơ từ doanh nghiệp")
    private Instant receiveTime;

    @Schema(description = "stt của bước quy trình khi có yêu cầu rút hồ sơ dùng để chuyền về bước quy trình khi từ chối yêu cầu")
    private Integer stepDocStt;

    @Size(max = 2000)
    @Schema(description = "lý do yêu cầu rút hồ sơ của doanh nghiệp")
    private String reason;

    @Schema(
        description = "trạng thái xử lý của yêu cầu rút hồ sơ (ChoXuLy: chưa xử lý | PheDuyet: đồng ý yêu cầu rút hồ sơ | TuChoi: từ chối yêu cầu rút hồ sơ)"
    )
    private RequestWithdrawStatusEnum status;

    @Size(max = 1000)
    @Schema(description = "lý do khi cán bộ BCT xử lý")
    private String processReason;

    @Schema(description = "thời gian cán bộ BCT thực hiện xử lý")
    private Instant processTime;

    @Schema(description = "tên người thực hiện")
    private String processorName;

    @Schema(description = "mã người thực hiện")
    private String processorCode;

    private DocumentDTO document;

    private UserDTO processor;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Instant getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(Instant receiveTime) {
        this.receiveTime = receiveTime;
    }

    public Integer getStepDocStt() {
        return stepDocStt;
    }

    public void setStepDocStt(Integer stepDocStt) {
        this.stepDocStt = stepDocStt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public RequestWithdrawStatusEnum getStatus() {
        return status;
    }

    public void setStatus(RequestWithdrawStatusEnum status) {
        this.status = status;
    }

    public String getProcessReason() {
        return processReason;
    }

    public void setProcessReason(String processReason) {
        this.processReason = processReason;
    }

    public Instant getProcessTime() {
        return processTime;
    }

    public void setProcessTime(Instant processTime) {
        this.processTime = processTime;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RequestWithdrawDocDTO)) {
            return false;
        }

        RequestWithdrawDocDTO requestWithdrawDocDTO = (RequestWithdrawDocDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, requestWithdrawDocDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RequestWithdrawDocDTO{" +
            "id='" + getId() + "'" +
            ", receiveTime='" + getReceiveTime() + "'" +
            ", stepDocStt=" + getStepDocStt() +
            ", reason='" + getReason() + "'" +
            ", status='" + getStatus() + "'" +
            ", processReason='" + getProcessReason() + "'" +
            ", processTime='" + getProcessTime() + "'" +
            ", processorName='" + getProcessorName() + "'" +
            ", processorCode='" + getProcessorCode() + "'" +
            ", document=" + getDocument() +
            ", processor=" + getProcessor() +
            "}";
    }
}
