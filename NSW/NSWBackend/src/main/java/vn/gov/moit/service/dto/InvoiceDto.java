package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.moit.service.dto.custom.PaymentInforDto;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO for {@link vn.gov.moit.domain.Invoice}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDto implements Serializable {
    UUID id;
    UUID idInFileServer;
    String link;
    String message;
    PaymentInforDto paymentInfor;
    String paymentCode;
    /*Số điện thoại*/
    @Schema(description = "Số điện thoại")
    String phone;
    String code;
    @Schema(description = "nội dung file dạng Bas64")
    @Lob
    String fileBase64Content;
    @Schema(description = "tên tệp tên")
    String fileName;
    /*Ngày thanh toán*/
    @Schema(description = "Ngày thanh toán")
    Instant paymentDate;
    Boolean isPaid;
    /*Người nộp tiền*/
    @Schema(description = "Người nộp tiền")
    String handler;
    /*Số hóa đơn / mã giao dịch*/
    @Schema(description = "Số hóa đơn / mã giao dịch")
    String invoiceNumber;
}
