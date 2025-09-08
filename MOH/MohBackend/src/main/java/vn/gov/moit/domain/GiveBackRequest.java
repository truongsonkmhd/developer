package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;

/**
 * phiếu trình
 */
@Entity
@Table(name = "give_back_request")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GiveBackRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * lý do
     */
    @Column(name = "reason")
    private String reason;

    /**
     * thời gian gửi phiếu trình
     */
    @Column(name = "send_date")
    private Instant sendDate;

    /**
     * tên người gửi phiếu trình
     */
    @Column(name = "sender_name")
    private String senderName;

    /**
     * mã người gửi phiếu trình
     */
    @Column(name = "sender_code")
    private String senderCode;

    /**
     * thời gian xử lý phiếu trình
     */
    @Column(name = "process_date")
    private Instant processDate;

    /**
     * tên người xử lý phiếu trình
     */
    @Column(name = "processer_name")
    private String processerName;

    /**
     * mã người xử lý phiếu trình
     */
    @Column(name = "processer_code")
    private String processerCode;

    /**
     * đuôi file
     */
    @Column(name = "extension")
    private String extension;

    /**
     * Tên file gốc khi tải lên
     */
    @Column(name = "original_file_name")
    private String originalFileName;

    /**
     * nội dung file dạng Bas64
     */
    //    @Lob
    //    @Column(name = "file_base_64_content")
    //    private String fileBase64Content;

    /**
     * id trên hệ thống fileServer
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

    /**
     * đường dẫn file
     */
    @Column(name = "link")
    private String link;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private GiveBackRequestStatusEnum status;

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
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User processer;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public GiveBackRequest id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReason() {
        return this.reason;
    }

    public GiveBackRequest reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getSendDate() {
        return this.sendDate;
    }

    public GiveBackRequest sendDate(Instant sendDate) {
        this.setSendDate(sendDate);
        return this;
    }

    public void setSendDate(Instant sendDate) {
        this.sendDate = sendDate;
    }

    public String getSenderName() {
        return this.senderName;
    }

    public GiveBackRequest senderName(String senderName) {
        this.setSenderName(senderName);
        return this;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderCode() {
        return this.senderCode;
    }

    public GiveBackRequest senderCode(String senderCode) {
        this.setSenderCode(senderCode);
        return this;
    }

    public void setSenderCode(String senderCode) {
        this.senderCode = senderCode;
    }

    public Instant getProcessDate() {
        return this.processDate;
    }

    public GiveBackRequest processDate(Instant processDate) {
        this.setProcessDate(processDate);
        return this;
    }

    public void setProcessDate(Instant processDate) {
        this.processDate = processDate;
    }

    public String getProcesserName() {
        return this.processerName;
    }

    public GiveBackRequest processerName(String processerName) {
        this.setProcesserName(processerName);
        return this;
    }

    public void setProcesserName(String processerName) {
        this.processerName = processerName;
    }

    public String getProcesserCode() {
        return this.processerCode;
    }

    public GiveBackRequest processerCode(String processerCode) {
        this.setProcesserCode(processerCode);
        return this;
    }

    public void setProcesserCode(String processerCode) {
        this.processerCode = processerCode;
    }

    public String getExtension() {
        return this.extension;
    }

    public GiveBackRequest extension(String extension) {
        this.setExtension(extension);
        return this;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    //    public String getFileBase64Content() {
    //        return this.fileBase64Content;
    //    }
    //
    //    public GiveBackRequest fileBase64Content(String fileBase64Content) {
    //        this.setFileBase64Content(fileBase64Content);
    //        return this;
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
        return this.idInFileServer;
    }

    public GiveBackRequest idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getLink() {
        return this.link;
    }

    public GiveBackRequest link(String link) {
        this.setLink(link);
        return this;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public GiveBackRequestStatusEnum getStatus() {
        return this.status;
    }

    public GiveBackRequest status(GiveBackRequestStatusEnum status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(GiveBackRequestStatusEnum status) {
        this.status = status;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public GiveBackRequest document(Document document) {
        this.setDocument(document);
        return this;
    }

    public User getSender() {
        return this.sender;
    }

    public void setSender(User user) {
        this.sender = user;
    }

    public GiveBackRequest sender(User user) {
        this.setSender(user);
        return this;
    }

    public User getProcesser() {
        return this.processer;
    }

    public void setProcesser(User user) {
        this.processer = user;
    }

    public GiveBackRequest processer(User user) {
        this.setProcesser(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GiveBackRequest)) {
            return false;
        }
        return getId() != null && getId().equals(((GiveBackRequest) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GiveBackRequest{" +
            "id=" + getId() +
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
            "}";
    }
}
