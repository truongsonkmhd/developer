package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * lịch sử sử lý hồ sơ
 */
@Entity
@Table(name = "document_history")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * tiêu đề
     */
    @Column(name = "title")
    private String title;

    /**
     * nội dung
     */
    @Column(name = "content")
    private String content;

    /**
     * lý do
     */
    @Column(name = "reason")
    private String reason;

    /**
     * loại action
     */
    @Column(name = "action")
    private String action;

    /**
     * cờ đánh dấu có thực hiện call tới NSW hay không
     */
    @Column(name = "is_call_nsw")
    private Boolean isCallNsw;

    /**
     * nội dung bản tin giao tiếp với NSW
     */
    @Column(name = "message_content")
    private String messageContent;

    /**
     * thời gian thực hiện
     */
    @Column(name = "processing_time")
    private Instant processingTime;

    /**
     * thời gian bắt đầu xử lý của bước
     */
    @Column(name = "start_processing_time")
    private Instant startProcessingTime;

    /**
     * tổng thời gian xử lý tính từ lúc chuyển đến bước (tính bằng giờ)
     */
    @Column(name = "total_time_process")
    private Double totalTimeProcess;

    /**
     * dữ liệu cũ
     */
    @Lob
    @Column(name = "old_data")
    private String oldData;

    /**
     * dữ liệu mới
     */
    @Lob
    @Column(name = "new_data")
    private String newData;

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

    /**
     * cờ đánh dấu thực hiện thành công hay thất bại
     */
    @Column(name = "is_success")
    private Boolean isSuccess;

    /**
     * exception message
     */
    @Column(name = "exception_message")
    private String exceptionMessage;

    /**
     * exception detail
     */
    @Lob
    @Column(name = "exception_detail")
    private String exceptionDetail;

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

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "documentHistory")
    @JsonIgnoreProperties(value = { "documentHistory" }, allowSetters = true)
    private Set<DocumentAttachmentHistory> documentAttachmentHistories = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentHistory id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public DocumentHistory title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return this.content;
    }

    public DocumentHistory content(String content) {
        this.setContent(content);
        return this;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReason() {
        return this.reason;
    }

    public DocumentHistory reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getAction() {
        return this.action;
    }

    public DocumentHistory action(String action) {
        this.setAction(action);
        return this;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Boolean getIsCallNsw() {
        return this.isCallNsw;
    }

    public DocumentHistory isCallNsw(Boolean isCallNsw) {
        this.setIsCallNsw(isCallNsw);
        return this;
    }

    public void setIsCallNsw(Boolean isCallNsw) {
        this.isCallNsw = isCallNsw;
    }

    public String getMessageContent() {
        return this.messageContent;
    }

    public DocumentHistory messageContent(String messageContent) {
        this.setMessageContent(messageContent);
        return this;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public Instant getProcessingTime() {
        return this.processingTime;
    }

    public DocumentHistory processingTime(Instant processingTime) {
        this.setProcessingTime(processingTime);
        return this;
    }

    public void setProcessingTime(Instant processingTime) {
        this.processingTime = processingTime;
    }

    public Instant getStartProcessingTime() {
        return this.startProcessingTime;
    }

    public DocumentHistory startProcessingTime(Instant startProcessingTime) {
        this.setStartProcessingTime(startProcessingTime);
        return this;
    }

    public void setStartProcessingTime(Instant startProcessingTime) {
        this.startProcessingTime = startProcessingTime;
    }

    public Double getTotalTimeProcess() {
        return this.totalTimeProcess;
    }

    public DocumentHistory totalTimeProcess(Double totalTimeProcess) {
        this.setTotalTimeProcess(totalTimeProcess);
        return this;
    }

    public void setTotalTimeProcess(Double totalTimeProcess) {
        this.totalTimeProcess = totalTimeProcess;
    }

    public String getOldData() {
        return this.oldData;
    }

    public DocumentHistory oldData(String oldData) {
        this.setOldData(oldData);
        return this;
    }

    public void setOldData(String oldData) {
        this.oldData = oldData;
    }

    public String getNewData() {
        return this.newData;
    }

    public DocumentHistory newData(String newData) {
        this.setNewData(newData);
        return this;
    }

    public void setNewData(String newData) {
        this.newData = newData;
    }

    public String getProcessorName() {
        return this.processorName;
    }

    public DocumentHistory processorName(String processorName) {
        this.setProcessorName(processorName);
        return this;
    }

    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }

    public String getProcessorCode() {
        return this.processorCode;
    }

    public DocumentHistory processorCode(String processorCode) {
        this.setProcessorCode(processorCode);
        return this;
    }

    public void setProcessorCode(String processorCode) {
        this.processorCode = processorCode;
    }

    public Boolean getIsSuccess() {
        return this.isSuccess;
    }

    public DocumentHistory isSuccess(Boolean isSuccess) {
        this.setIsSuccess(isSuccess);
        return this;
    }

    public void setIsSuccess(Boolean isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getExceptionMessage() {
        return this.exceptionMessage;
    }

    public DocumentHistory exceptionMessage(String exceptionMessage) {
        this.setExceptionMessage(exceptionMessage);
        return this;
    }

    public void setExceptionMessage(String exceptionMessage) {
        this.exceptionMessage = exceptionMessage;
    }

    public String getExceptionDetail() {
        return this.exceptionDetail;
    }

    public DocumentHistory exceptionDetail(String exceptionDetail) {
        this.setExceptionDetail(exceptionDetail);
        return this;
    }

    public void setExceptionDetail(String exceptionDetail) {
        this.exceptionDetail = exceptionDetail;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public DocumentHistory document(Document document) {
        this.setDocument(document);
        return this;
    }

    public User getProcessor() {
        return this.processor;
    }

    public void setProcessor(User user) {
        this.processor = user;
    }

    public DocumentHistory processor(User user) {
        this.setProcessor(user);
        return this;
    }

    public Set<DocumentAttachmentHistory> getDocumentAttachmentHistories() {
        return this.documentAttachmentHistories;
    }

    public void setDocumentAttachmentHistories(Set<DocumentAttachmentHistory> documentAttachmentHistories) {
        if (this.documentAttachmentHistories != null) {
            this.documentAttachmentHistories.forEach(i -> i.setDocumentHistory(null));
        }
        if (documentAttachmentHistories != null) {
            documentAttachmentHistories.forEach(i -> i.setDocumentHistory(this));
        }
        this.documentAttachmentHistories = documentAttachmentHistories;
    }

    public DocumentHistory documentAttachmentHistories(Set<DocumentAttachmentHistory> documentAttachmentHistories) {
        this.setDocumentAttachmentHistories(documentAttachmentHistories);
        return this;
    }

    public DocumentHistory addDocumentAttachmentHistories(DocumentAttachmentHistory documentAttachmentHistory) {
        this.documentAttachmentHistories.add(documentAttachmentHistory);
        documentAttachmentHistory.setDocumentHistory(this);
        return this;
    }

    public DocumentHistory removeDocumentAttachmentHistories(DocumentAttachmentHistory documentAttachmentHistory) {
        this.documentAttachmentHistories.remove(documentAttachmentHistory);
        documentAttachmentHistory.setDocumentHistory(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentHistory)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentHistory) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentHistory{" +
            "id=" + getId() +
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
            "}";
    }
}
