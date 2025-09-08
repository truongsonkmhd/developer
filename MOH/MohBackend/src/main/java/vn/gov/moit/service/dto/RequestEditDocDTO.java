package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.RequestEditDoc} entity.
 */
@Schema(description = "lưu thông tin các yêu cầu sửa đổi bổ sung")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RequestEditDocDTO implements Serializable {

    private UUID id;

    @Schema(description = "thời giân tiếp nhận yêu cầu sửa đổ bổ sung hố sơ từ doanh nghiệp")
    private Instant receiveTime;

    @Schema(description = "stt của bước quy trình khi có yêu cầu sửa bổi bổ sung dùng để chuyền về bước quy trình khi từ chối yêu cầu")
    private Integer stepDocStt;

    @Size(max = 2000)
    @Schema(description = "lý do yêu cầu sửa đổi bổ sung của doanh nghiệp")
    private String reason;

    @Schema(description = "dữ liệu chỉnh sửa (dữ liệu của bộ hồ sơ sau khi chỉnh sửa theo dạng JSON)")
    @Lob
    private String docDataEdit;

    @Schema(description = "dữ liệu của hồ sơ trước thời điểm thực hiện yêu cầu chỉnh sửa (lưu dạng JSON)")
    @Lob
    private String docData;

    @Schema(description = "thông tin các trường thay đổi dữ liệu (lưu danh sách các trường dữ liệu thay đổi theo dạng JSONArray)")
    @Lob
    private String changeInfo;

    @Schema(
        description = "trạng thái xử lý của yêu cầu chỉnh sửa hồ sơ (ChoXuLy: chưa xử lý | PheDuyet: đồng ý YCSDBS hồ sơ | TuChoi: từ chối YCSDBS hồ sơ)"
    )
    private RequestEditStatusEnum status;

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

    public String getDocDataEdit() {
        return docDataEdit;
    }

    public void setDocDataEdit(String docDataEdit) {
        this.docDataEdit = docDataEdit;
    }

    public String getDocData() {
        return docData;
    }

    public void setDocData(String docData) {
        this.docData = docData;
    }

    public String getChangeInfo() {
        return changeInfo;
    }

    public void setChangeInfo(String changeInfo) {
        this.changeInfo = changeInfo;
    }

    public RequestEditStatusEnum getStatus() {
        return status;
    }

    public void setStatus(RequestEditStatusEnum status) {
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
        if (!(o instanceof RequestEditDocDTO)) {
            return false;
        }

        RequestEditDocDTO requestEditDocDTO = (RequestEditDocDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, requestEditDocDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RequestEditDocDTO{" +
            "id='" + getId() + "'" +
            ", receiveTime='" + getReceiveTime() + "'" +
            ", stepDocStt=" + getStepDocStt() +
            ", reason='" + getReason() + "'" +
            ", docDataEdit='" + getDocDataEdit() + "'" +
            ", docData='" + getDocData() + "'" +
            ", changeInfo='" + getChangeInfo() + "'" +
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
