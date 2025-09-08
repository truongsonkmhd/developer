package vn.gov.moit.service.dto.custom;

import jakarta.persistence.Lob;
import java.time.Instant;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InvoiceDto {

    String message;
    String bankName;
    String bankAccountName;
    String bankAccountNumber;
    String code;
    UUID idInFileServer;

    @Lob
    String fileBase64Content;

    String fileName;
    Instant paymentDate;
    Boolean isPaid;
}
