package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.BankInfomation} entity.
 */
@Schema(description = "bảng danh mục thông tin chuyển khoản theo các thủ tục")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BankInfomationDTO implements Serializable {

    private UUID id;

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

    @Schema(description = "tên file mã QR")
    private String fileName;

    @Schema(description = "ID trên fileServer")
    private UUID idInFileServer;

    @Schema(description = "nội dung file dạng Bas64")
    @Lob
    private String fileBase64Content;

    @Schema(description = "thông tin phí cần nộp")
    private List<AmountRePayable> amountRePayables = new ArrayList<>();

    @Size(max = 10)
    @Schema(description = "mã đơn vị tiền")
    private String currencyCode;

    @Schema(description = "tên đơn vị tiền")
    private String currencyName;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public UUID getIdInFileServer() {
        return idInFileServer;
    }

    public void setIdInFileServer(UUID idInFileServer) {
        this.idInFileServer = idInFileServer;
    }

    public String getFileBase64Content() {
        return fileBase64Content;
    }

    public void setFileBase64Content(String fileBase64Content) {
        this.fileBase64Content = fileBase64Content;
    }

    public List<AmountRePayable> getAmountRePayables() {
        return amountRePayables;
    }

    public void setAmountRePayables(List<AmountRePayable> amountRePayables) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BankInfomationDTO)) {
            return false;
        }

        BankInfomationDTO bankInfomationDTO = (BankInfomationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, bankInfomationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BankInfomationDTO{" +
            "id='" + getId() + "'" +
            ", paymentName='" + getPaymentName() + "'" +
            ", paymentCode='" + getPaymentCode() + "'" +
            ", bankName='" + getBankName() + "'" +
            ", bankAccountNumber='" + getBankAccountNumber() + "'" +
            ", bankAccountName='" + getBankAccountName() + "'" +
            ", fileName='" + getFileName() + "'" +
            ", idInFileServer='" + getIdInFileServer() + "'" +
            ", fileBase64Content='" + getFileBase64Content() + "'" +
            ", amountRePayable='" + getAmountRePayables() + "'" +
            ", currencyCode='" + getCurrencyCode() + "'" +
            ", currencyName='" + getCurrencyName() + "'" +
            "}";
    }

    public static class AmountRePayable {
        private Integer stt;
        private String name;
        private String code;
        private Double amount;
        private String currencyName;
        private String currencyCode;
        private String description;

        public AmountRePayable() {
        }

        public AmountRePayable(Integer stt, String name, String code, Double amount, String currencyName, String currencyCode, String description) {
            this.stt = stt;
            this.name = name;
            this.code = code;
            this.amount = amount;
            this.currencyName = currencyName;
            this.currencyCode = currencyCode;
            this.description = description;
        }

        public Integer getStt() {
            return stt;
        }

        public void setStt(Integer stt) {
            this.stt = stt;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public Double getAmount() {
            return amount;
        }

        public void setAmount(Double amount) {
            this.amount = amount;
        }

        public String getCurrencyName() {
            return currencyName;
        }

        public void setCurrencyName(String currencyName) {
            this.currencyName = currencyName;
        }

        public String getCurrencyCode() {
            return currencyCode;
        }

        public void setCurrencyCode(String currencyCode) {
            this.currencyCode = currencyCode;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}


