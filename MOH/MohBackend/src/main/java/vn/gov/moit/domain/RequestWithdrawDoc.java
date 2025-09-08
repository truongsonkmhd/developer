package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.RequestWithdrawStatusEnum;

/**
 * yêu cầu xin rút hồ sơ
 */
@Entity
@Table(name = "request_withdraw_doc")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RequestWithdrawDoc implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * thời giân tiếp nhận yêu cầu sửa đổ bổ sung hố sơ từ doanh nghiệp
     */
    @Column(name = "receive_time")
    private Instant receiveTime;

    /**
     * stt của bước quy trình khi có yêu cầu rút hồ sơ dùng để chuyền về bước quy trình khi từ chối yêu cầu
     */
    @Column(name = "step_doc_stt")
    private Integer stepDocStt;

    /**
     * lý do yêu cầu rút hồ sơ của doanh nghiệp
     */
    @Size(max = 2000)
    @Column(name = "reason", length = 2000)
    private String reason;

    /**
     * trạng thái xử lý của yêu cầu rút hồ sơ (ChoXuLy: chưa xử lý | PheDuyet: đồng ý yêu cầu rút hồ sơ | TuChoi: từ chối yêu cầu rút hồ sơ)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RequestWithdrawStatusEnum status;

    /**
     * lý do khi cán bộ BCT xử lý
     */
    @Size(max = 1000)
    @Column(name = "process_reason", length = 1000)
    private String processReason;

    /**
     * thời gian cán bộ BCT thực hiện xử lý
     */
    @Column(name = "process_time")
    private Instant processTime;

    /**
     * tên người thực hiện
     */
    @Column(name = "processor_name")
    private String processorName;

    /**
     * mã người thực hiện
     */
    @Column(name = "processor_code")
    private String processorCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = {
            "process",
            "editLicenseProcess",
            "retrieveLicenseProcess",
            "license",
            "borderGateLists",
            "customFormalityLists",
            "vehicleLists",
            "documentType",
            "expert",
            "issuedBy",
            "requestEditLicenseUser",
            "approveEditLicenseUser",
            "requestRetrieveLicenseUser",
            "approveRetrieveLicenseUser",
            "status",
            "nswStatus",
            "province",
            "district",
            "ward",
            "productionProvince",
            "productionDistrict",
            "productionWard",
            "stepStatus",
            "userInDocuments",
            "drugPrecursorLists",
            "docAttachmentLists",
            "docSupportLists",
            "histories",
            "requestEditDocs",
            "requestWithdrawDocs",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User processor;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public RequestWithdrawDoc id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Instant getReceiveTime() {
        return this.receiveTime;
    }

    public RequestWithdrawDoc receiveTime(Instant receiveTime) {
        this.setReceiveTime(receiveTime);
        return this;
    }

    public void setReceiveTime(Instant receiveTime) {
        this.receiveTime = receiveTime;
    }

    public Integer getStepDocStt() {
        return this.stepDocStt;
    }

    public RequestWithdrawDoc stepDocStt(Integer stepDocStt) {
        this.setStepDocStt(stepDocStt);
        return this;
    }

    public void setStepDocStt(Integer stepDocStt) {
        this.stepDocStt = stepDocStt;
    }

    public String getReason() {
        return this.reason;
    }

    public RequestWithdrawDoc reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public RequestWithdrawStatusEnum getStatus() {
        return this.status;
    }

    public RequestWithdrawDoc status(RequestWithdrawStatusEnum status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(RequestWithdrawStatusEnum status) {
        this.status = status;
    }

    public String getProcessReason() {
        return this.processReason;
    }

    public RequestWithdrawDoc processReason(String processReason) {
        this.setProcessReason(processReason);
        return this;
    }

    public void setProcessReason(String processReason) {
        this.processReason = processReason;
    }

    public Instant getProcessTime() {
        return this.processTime;
    }

    public RequestWithdrawDoc processTime(Instant processTime) {
        this.setProcessTime(processTime);
        return this;
    }

    public void setProcessTime(Instant processTime) {
        this.processTime = processTime;
    }

    public String getProcessorName() {
        return this.processorName;
    }

    public RequestWithdrawDoc processorName(String processorName) {
        this.setProcessorName(processorName);
        return this;
    }

    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }

    public String getProcessorCode() {
        return this.processorCode;
    }

    public RequestWithdrawDoc processorCode(String processorCode) {
        this.setProcessorCode(processorCode);
        return this;
    }

    public void setProcessorCode(String processorCode) {
        this.processorCode = processorCode;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public RequestWithdrawDoc document(Document document) {
        this.setDocument(document);
        return this;
    }

    public User getProcessor() {
        return this.processor;
    }

    public void setProcessor(User user) {
        this.processor = user;
    }

    public RequestWithdrawDoc processor(User user) {
        this.setProcessor(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RequestWithdrawDoc)) {
            return false;
        }
        return getId() != null && getId().equals(((RequestWithdrawDoc) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RequestWithdrawDoc{" +
            "id=" + getId() +
            ", receiveTime='" + getReceiveTime() + "'" +
            ", stepDocStt=" + getStepDocStt() +
            ", reason='" + getReason() + "'" +
            ", status='" + getStatus() + "'" +
            ", processReason='" + getProcessReason() + "'" +
            ", processTime='" + getProcessTime() + "'" +
            ", processorName='" + getProcessorName() + "'" +
            ", processorCode='" + getProcessorCode() + "'" +
            "}";
    }
}
