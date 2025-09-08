package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;

/**
 * lưu thông tin các yêu cầu sửa đổi bổ sung
 */
@Entity
@Table(name = "request_edit_doc")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RequestEditDoc implements Serializable {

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
     * stt của bước quy trình khi có yêu cầu sửa bổi bổ sung dùng để chuyền về bước quy trình khi từ chối yêu cầu
     */
    @Column(name = "step_doc_stt")
    private Integer stepDocStt;

    /**
     * lý do yêu cầu sửa đổi bổ sung của doanh nghiệp
     */
    @Size(max = 2000)
    @Column(name = "reason", length = 2000)
    private String reason;

    /**
     * dữ liệu chỉnh sửa (dữ liệu của bộ hồ sơ sau khi chỉnh sửa theo dạng JSON)
     */
    @Lob
    @Column(name = "doc_data_edit")
    private String docDataEdit;

    /**
     * dữ liệu của hồ sơ trước thời điểm thực hiện yêu cầu chỉnh sửa (lưu dạng JSON)
     */
    @Lob
    @Column(name = "doc_data")
    private String docData;

    /**
     * thông tin các trường thay đổi dữ liệu (lưu danh sách các trường dữ liệu thay đổi theo dạng JSONArray)
     */
    @Lob
    @Column(name = "change_info")
    private String changeInfo;

    /**
     * trạng thái xử lý của yêu cầu chỉnh sửa hồ sơ (ChoXuLy: chưa xử lý | PheDuyet: đồng ý YCSDBS hồ sơ | TuChoi: từ chối YCSDBS hồ sơ)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RequestEditStatusEnum status;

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

    public RequestEditDoc id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Instant getReceiveTime() {
        return this.receiveTime;
    }

    public RequestEditDoc receiveTime(Instant receiveTime) {
        this.setReceiveTime(receiveTime);
        return this;
    }

    public void setReceiveTime(Instant receiveTime) {
        this.receiveTime = receiveTime;
    }

    public Integer getStepDocStt() {
        return this.stepDocStt;
    }

    public RequestEditDoc stepDocStt(Integer stepDocStt) {
        this.setStepDocStt(stepDocStt);
        return this;
    }

    public void setStepDocStt(Integer stepDocStt) {
        this.stepDocStt = stepDocStt;
    }

    public String getReason() {
        return this.reason;
    }

    public RequestEditDoc reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDocDataEdit() {
        return this.docDataEdit;
    }

    public RequestEditDoc docDataEdit(String docDataEdit) {
        this.setDocDataEdit(docDataEdit);
        return this;
    }

    public void setDocDataEdit(String docDataEdit) {
        this.docDataEdit = docDataEdit;
    }

    public String getDocData() {
        return this.docData;
    }

    public RequestEditDoc docData(String docData) {
        this.setDocData(docData);
        return this;
    }

    public void setDocData(String docData) {
        this.docData = docData;
    }

    public String getChangeInfo() {
        return this.changeInfo;
    }

    public RequestEditDoc changeInfo(String changeInfo) {
        this.setChangeInfo(changeInfo);
        return this;
    }

    public void setChangeInfo(String changeInfo) {
        this.changeInfo = changeInfo;
    }

    public RequestEditStatusEnum getStatus() {
        return this.status;
    }

    public RequestEditDoc status(RequestEditStatusEnum status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(RequestEditStatusEnum status) {
        this.status = status;
    }

    public String getProcessReason() {
        return this.processReason;
    }

    public RequestEditDoc processReason(String processReason) {
        this.setProcessReason(processReason);
        return this;
    }

    public void setProcessReason(String processReason) {
        this.processReason = processReason;
    }

    public Instant getProcessTime() {
        return this.processTime;
    }

    public RequestEditDoc processTime(Instant processTime) {
        this.setProcessTime(processTime);
        return this;
    }

    public void setProcessTime(Instant processTime) {
        this.processTime = processTime;
    }

    public String getProcessorName() {
        return this.processorName;
    }

    public RequestEditDoc processorName(String processorName) {
        this.setProcessorName(processorName);
        return this;
    }

    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }

    public String getProcessorCode() {
        return this.processorCode;
    }

    public RequestEditDoc processorCode(String processorCode) {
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

    public RequestEditDoc document(Document document) {
        this.setDocument(document);
        return this;
    }

    public User getProcessor() {
        return this.processor;
    }

    public void setProcessor(User user) {
        this.processor = user;
    }

    public RequestEditDoc processor(User user) {
        this.setProcessor(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RequestEditDoc)) {
            return false;
        }
        return getId() != null && getId().equals(((RequestEditDoc) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RequestEditDoc{" +
            "id=" + getId() +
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
            "}";
    }
}
