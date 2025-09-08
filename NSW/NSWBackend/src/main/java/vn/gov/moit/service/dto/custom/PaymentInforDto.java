package vn.gov.moit.service.dto.custom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.moit.domain.PaymentInfor;
import vn.gov.moit.service.dto.DocumentDTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link PaymentInfor}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentInforDto implements Serializable {
    private UUID id;
    private UUID idInFileServer;
    @Schema(description = "nội dung file dạng Bas64")
    @Lob
    private String fileBase64Content;
    private String fileName;
    private DocumentDTO document;
    private String bankName;
    private String bankAccountName;
    private String bankAccountNumber;
    private List<AmountRePayable> amountRePayables = new ArrayList<>();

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
