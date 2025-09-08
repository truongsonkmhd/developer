package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import vn.gov.moit.config.converter.AmountRePayableListConverter;
import vn.gov.moit.service.dto.BankInfomationDTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * bảng danh mục thông tin chuyển khoản theo các thủ tục
 */
@Entity
@Table(name = "bank_infomation")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BankInfomation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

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
     * tên file mã QR
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * ID trên fileServer
     */
    @Column(name = "id_in_file_server")
    private UUID idInFileServer;

//    /**
//     * nội dung file dạng Bas64
//     */
//    @Lob
//    @Column(name = "file_base_64_content")
//    private String fileBase64Content;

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

    @JsonIgnoreProperties(
        value = { "bankInfo", "created", "modified", "deleted", "process", "editLicenseProcess", "retrieveLicenseProcess" },
        allowSetters = true
    )
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "bankInfo")
    private DocumentType documentType;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public BankInfomation id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getPaymentName() {
        return this.paymentName;
    }

    public BankInfomation paymentName(String paymentName) {
        this.setPaymentName(paymentName);
        return this;
    }

    public void setPaymentName(String paymentName) {
        this.paymentName = paymentName;
    }

    public String getPaymentCode() {
        return this.paymentCode;
    }

    public BankInfomation paymentCode(String paymentCode) {
        this.setPaymentCode(paymentCode);
        return this;
    }

    public void setPaymentCode(String paymentCode) {
        this.paymentCode = paymentCode;
    }

    public String getBankName() {
        return this.bankName;
    }

    public BankInfomation bankName(String bankName) {
        this.setBankName(bankName);
        return this;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankAccountNumber() {
        return this.bankAccountNumber;
    }

    public BankInfomation bankAccountNumber(String bankAccountNumber) {
        this.setBankAccountNumber(bankAccountNumber);
        return this;
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getBankAccountName() {
        return this.bankAccountName;
    }

    public BankInfomation bankAccountName(String bankAccountName) {
        this.setBankAccountName(bankAccountName);
        return this;
    }

    public void setBankAccountName(String bankAccountName) {
        this.bankAccountName = bankAccountName;
    }

    public String getFileName() {
        return this.fileName;
    }

    public BankInfomation fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public UUID getIdInFileServer() {
        return this.idInFileServer;
    }

    public BankInfomation idInFileServer(UUID idInFileServer) {
        this.setIdInFileServer(idInFileServer);
        return this;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

//    public String getFileBase64Content() {
//        return this.fileBase64Content;
//    }
//
//    public BankInfomation fileBase64Content(String fileBase64Content) {
//        this.setFileBase64Content(fileBase64Content);
//        return this;
//    }
//
//    public void setFileBase64Content(String fileBase64Content) {
//        this.fileBase64Content = fileBase64Content;
//    }

    public List<BankInfomationDTO.AmountRePayable> getAmountRePayables() {
        return this.amountRePayables;
    }

    public BankInfomation amountRePayable(List<BankInfomationDTO.AmountRePayable> amountRePayable) {
        this.setAmountRePayable(amountRePayable);
        return this;
    }

    public void setAmountRePayable(List<BankInfomationDTO.AmountRePayable> amountRePayables) {
        this.amountRePayables = amountRePayables;
    }

    public String getCurrencyCode() {
        return this.currencyCode;
    }

    public BankInfomation currencyCode(String currencyCode) {
        this.setCurrencyCode(currencyCode);
        return this;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getCurrencyName() {
        return this.currencyName;
    }

    public BankInfomation currencyName(String currencyName) {
        this.setCurrencyName(currencyName);
        return this;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }

    public DocumentType getDocumentType() {
        return this.documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        if (this.documentType != null) {
            this.documentType.setBankInfo(null);
        }
        if (documentType != null) {
            documentType.setBankInfo(this);
        }
        this.documentType = documentType;
    }

    public BankInfomation documentType(DocumentType documentType) {
        this.setDocumentType(documentType);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BankInfomation)) {
            return false;
        }
        return getId() != null && getId().equals(((BankInfomation) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BankInfomation{" +
            "id=" + getId() +
            ", paymentName='" + getPaymentName() + "'" +
            ", paymentCode='" + getPaymentCode() + "'" +
            ", bankName='" + getBankName() + "'" +
            ", bankAccountNumber='" + getBankAccountNumber() + "'" +
            ", bankAccountName='" + getBankAccountName() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
//            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", amountRePayable='" + getAmountRePayables() + "'" +
            ", currencyCode='" + getCurrencyCode() + "'" +
            ", currencyName='" + getCurrencyName() + "'" +
            "}";
    }
}
