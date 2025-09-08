package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import vn.gov.moit.config.converter.AmountRePayableListConverter;
import vn.gov.moit.service.dto.BankInfomationDTO;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

/**
 * thông tin thanh toán
 */
@Entity
@Table(name = "document_payment_info")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentPaymentInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * mã hồ sơ
     */
    @Column(name = "code")
    private String code;

    /**
     * mã hồ sơ tương ứng trên đầu NSW
     */
    @Column(name = "nsw_code")
    private String nswCode;

    /**
     * tên thanh toán
     */
    @Column(name = "payment_name")
    private String paymentName;

    /**
     * mã thanh toán
     */
    @Column(name = "payment_code")
    private String paymentCode;

    /**
     * thông tin chuyển khoản: tên ngân hàng
     */
    @Column(name = "bank_name")
    private String bankName;

    /**
     * thông tin chuyển khoản: số thẻ
     */
    @Column(name = "bank_account_number")
    private String bankAccountNumber;

    /**
     * thông tin chuyển khoản: number
     */
    @Column(name = "bank_account_name")
    private String bankAccountName;

    /**
     * thời gian gửi yêu cầu thanh toán
     */
    @Column(name = "request_payment_time")
    private Instant requestPaymentTime;

    /**
     * thời gian hoàn thành thanh toán
     */
    @Column(name = "complete_payment_time")
    private Instant completePaymentTime;

    /**
     * thông tin doanh nghiệp: tên người nộp hoặc tên công ty
     */
    @Column(name = "company_info")
    private String companyInfo;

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
     * thông tin file qr (id trên file server)
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

    /**
     * thông tin phí cần nộp
     */
    @Lob
    @Column(name = "amount_re_payables")
    @Convert(converter = AmountRePayableListConverter.class)
    private List<BankInfomationDTO.AmountRePayable> amountRePayables = new ArrayList<>();

    /**
     * mã đơn vị tiền
     */
    @Size(max = 10)
    @Column(name = "currency_code", length = 10)
    private String currencyCode;

    /**
     * tên đơn bị tiền
     */
    @Column(name = "currency_name")
    private String currencyName;

    /**
     * cờ đánh dấu là đã thanh toán thành công hay chưa
     */
    @Column(name = "is_paid")
    private Boolean isPaid = false;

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
            "documentContent",
            "documentPaymentInfo",
        },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private Document document;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "documentPaymentInfo")
    @JsonIgnoreProperties(value = { "documentPaymentInfo" }, allowSetters = true)
    private Set<DocumentPaymentHistory> documentPaymentHistoryLists = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public DocumentPaymentInfo id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public DocumentPaymentInfo code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNswCode() {
        return this.nswCode;
    }

    public DocumentPaymentInfo nswCode(String nswCode) {
        this.setNswCode(nswCode);
        return this;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public String getPaymentName() {
        return this.paymentName;
    }

    public DocumentPaymentInfo paymentName(String paymentName) {
        this.setPaymentName(paymentName);
        return this;
    }

    public void setPaymentName(String paymentName) {
        this.paymentName = paymentName;
    }

    public String getPaymentCode() {
        return this.paymentCode;
    }

    public DocumentPaymentInfo paymentCode(String paymentCode) {
        this.setPaymentCode(paymentCode);
        return this;
    }

    public void setPaymentCode(String paymentCode) {
        this.paymentCode = paymentCode;
    }

    public String getBankName() {
        return this.bankName;
    }

    public DocumentPaymentInfo bankName(String bankName) {
        this.setBankName(bankName);
        return this;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankAccountNumber() {
        return this.bankAccountNumber;
    }

    public DocumentPaymentInfo bankAccountNumber(String bankAccountNumber) {
        this.setBankAccountNumber(bankAccountNumber);
        return this;
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getBankAccountName() {
        return this.bankAccountName;
    }

    public DocumentPaymentInfo bankAccountName(String bankAccountName) {
        this.setBankAccountName(bankAccountName);
        return this;
    }

    public void setBankAccountName(String bankAccountName) {
        this.bankAccountName = bankAccountName;
    }

    public Instant getRequestPaymentTime() {
        return this.requestPaymentTime;
    }

    public DocumentPaymentInfo requestPaymentTime(Instant requestPaymentTime) {
        this.setRequestPaymentTime(requestPaymentTime);
        return this;
    }

    public void setRequestPaymentTime(Instant requestPaymentTime) {
        this.requestPaymentTime = requestPaymentTime;
    }

    public Instant getCompletePaymentTime() {
        return this.completePaymentTime;
    }

    public DocumentPaymentInfo completePaymentTime(Instant completePaymentTime) {
        this.setCompletePaymentTime(completePaymentTime);
        return this;
    }

    public void setCompletePaymentTime(Instant completePaymentTime) {
        this.completePaymentTime = completePaymentTime;
    }

    public String getCompanyInfo() {
        return this.companyInfo;
    }

    public DocumentPaymentInfo companyInfo(String companyInfo) {
        this.setCompanyInfo(companyInfo);
        return this;
    }

    public void setCompanyInfo(String companyInfo) {
        this.companyInfo = companyInfo;
    }

    public String getFileName() {
        return this.fileName;
    }

    public DocumentPaymentInfo fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return this.extension;
    }

    public DocumentPaymentInfo extension(String extension) {
        this.setExtension(extension);
        return this;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public UUID getIdInFileServer() {
        return this.idInFileServer;
    }

    public DocumentPaymentInfo idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public List<BankInfomationDTO.AmountRePayable> getAmountRePayables() {
        return this.amountRePayables;
    }

    public DocumentPaymentInfo amountRePayables(List<BankInfomationDTO.AmountRePayable> amountRePayables) {
        this.setAmountRePayables(amountRePayables);
        return this;
    }

    public void setAmountRePayables(List<BankInfomationDTO.AmountRePayable> amountRePayables) {
        this.amountRePayables = amountRePayables;
    }

    public String getCurrencyCode() {
        return this.currencyCode;
    }

    public DocumentPaymentInfo currencyCode(String currencyCode) {
        this.setCurrencyCode(currencyCode);
        return this;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getCurrencyName() {
        return this.currencyName;
    }

    public DocumentPaymentInfo currencyName(String currencyName) {
        this.setCurrencyName(currencyName);
        return this;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }

    public Boolean getIsPaid() {
        return this.isPaid;
    }

    public DocumentPaymentInfo isPaid(Boolean isPaid) {
        this.setIsPaid(isPaid);
        return this;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public DocumentPaymentInfo document(Document document) {
        this.setDocument(document);
        return this;
    }

    public Set<DocumentPaymentHistory> getDocumentPaymentHistoryLists() {
        return this.documentPaymentHistoryLists;
    }

    public void setDocumentPaymentHistoryLists(Set<DocumentPaymentHistory> documentPaymentHistories) {
        if (this.documentPaymentHistoryLists != null) {
            this.documentPaymentHistoryLists.forEach(i -> i.setDocumentPaymentInfo(null));
        }
        if (documentPaymentHistories != null) {
            documentPaymentHistories.forEach(i -> i.setDocumentPaymentInfo(this));
        }
        this.documentPaymentHistoryLists = documentPaymentHistories;
    }

    public DocumentPaymentInfo documentPaymentHistoryLists(Set<DocumentPaymentHistory> documentPaymentHistories) {
        this.setDocumentPaymentHistoryLists(documentPaymentHistories);
        return this;
    }

    public DocumentPaymentInfo addDocumentPaymentHistoryList(DocumentPaymentHistory documentPaymentHistory) {
        this.documentPaymentHistoryLists.add(documentPaymentHistory);
        documentPaymentHistory.setDocumentPaymentInfo(this);
        return this;
    }

    public DocumentPaymentInfo removeDocumentPaymentHistoryList(DocumentPaymentHistory documentPaymentHistory) {
        this.documentPaymentHistoryLists.remove(documentPaymentHistory);
        documentPaymentHistory.setDocumentPaymentInfo(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentPaymentInfo)) {
            return false;
        }
        return getId() != null && getId().equals(((DocumentPaymentInfo) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentPaymentInfo{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", nswCode='" + getNswCode() + "'" +
            ", paymentName='" + getPaymentName() + "'" +
            ", paymentCode='" + getPaymentCode() + "'" +
            ", bankName='" + getBankName() + "'" +
            ", bankAccountNumber='" + getBankAccountNumber() + "'" +
            ", bankAccountName='" + getBankAccountName() + "'" +
            ", requestPaymentTime='" + getRequestPaymentTime() + "'" +
            ", completePaymentTime='" + getCompletePaymentTime() + "'" +
            ", companyInfo='" + getCompanyInfo() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", extension='" + getExtension() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", amountRePayable='" + getAmountRePayables() + "'" +
            ", currencyCode='" + getCurrencyCode() + "'" +
            ", currencyName='" + getCurrencyName() + "'" +
            ", isPaid='" + getIsPaid() + "'" +
            "}";
    }
}
