package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.DocumentPaymentInfo} entity.
 */
@Schema(description = "thông tin thanh toán")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DocumentPaymentInfoDTO implements Serializable {

    private UUID id;

    @Schema(description = "mã hồ sơ")
    private String code;

    @Schema(description = "mã hồ sơ tương ứng trên đầu NSW")
    private String nswCode;

    @Schema(description = "tên thanh toán")
    private String paymentName;

    @Schema(description = "mã thanh toán")
    private String paymentCode;

    @Schema(description = "thông tin chuyển khoản: tên ngân hàng")
    private String bankName;

    @Schema(description = "thông tin chuyển khoản: số thẻ")
    private String bankAccountNumber;

    @Schema(description = "thông tin chuyển khoản: number")
    private String bankAccountName;

    @Schema(description = "thời gian gửi yêu cầu thanh toán")
    private Instant requestPaymentTime;

    @Schema(description = "thời gian hoàn thành thanh toán")
    private Instant completePaymentTime;

    @Schema(description = "thông tin doanh nghiệp: tên người nộp hoặc tên công ty")
    private String companyInfo;

    @Schema(description = "tên file")
    private String fileName;

    @Size(max = 50)
    @Schema(description = "đuôi file")
    private String extension;

    @Schema(description = "thông tin file kết quả cuối cùng (id trên file server)")
    private UUID idInFileServer;

    @Schema(description = "thông tin phí cần nộp")
    private List<BankInfomationDTO.AmountRePayable> amountRePayables = new ArrayList<>();

    @Size(max = 10)
    @Schema(description = "mã đơn vị tiền")
    private String currencyCode;

    @Schema(description = "tên đơn vị tiền")
    private String currencyName;

    @Schema(description = "cờ đánh dấu là đã thanh toán thành công hay chưa")
    private Boolean isPaid = false;

    private DocumentDTO document;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNswCode() {
        return nswCode;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public String getPaymentName() {
        return paymentName;
    }

    public void setPaymentName(String paymentName) {
        this.paymentName = paymentName;
    }

    public String getPaymentCode() {
        return paymentCode;
    }

    public void setPaymentCode(String paymentCode) {
        this.paymentCode = paymentCode;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankAccountNumber() {
        return bankAccountNumber;
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getBankAccountName() {
        return bankAccountName;
    }

    public void setBankAccountName(String bankAccountName) {
        this.bankAccountName = bankAccountName;
    }

    public Instant getRequestPaymentTime() {
        return requestPaymentTime;
    }

    public void setRequestPaymentTime(Instant requestPaymentTime) {
        this.requestPaymentTime = requestPaymentTime;
    }

    public Instant getCompletePaymentTime() {
        return completePaymentTime;
    }

    public void setCompletePaymentTime(Instant completePaymentTime) {
        this.completePaymentTime = completePaymentTime;
    }

    public String getCompanyInfo() {
        return companyInfo;
    }

    public void setCompanyInfo(String companyInfo) {
        this.companyInfo = companyInfo;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public List<BankInfomationDTO.AmountRePayable> getAmountRePayables() {
        return amountRePayables;
    }

    public void setAmountRePayables(List<BankInfomationDTO.AmountRePayable> amountRePayables) {
        this.amountRePayables = amountRePayables;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }

    public Boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }

    public DocumentDTO getDocument() {
        return document;
    }

    public void setDocument(DocumentDTO document) {
        this.document = document;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DocumentPaymentInfoDTO)) {
            return false;
        }

        DocumentPaymentInfoDTO documentPaymentInfoDTO = (DocumentPaymentInfoDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, documentPaymentInfoDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DocumentPaymentInfoDTO{" +
            "id='" + getId() + "'" +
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
            ", document=" + getDocument() +
            "}";
    }
}
