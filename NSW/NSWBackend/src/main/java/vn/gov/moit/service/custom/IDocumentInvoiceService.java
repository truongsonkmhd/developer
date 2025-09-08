package vn.gov.moit.service.custom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.InvoiceDto;
import vn.gov.moit.service.dto.custom.PaymentInforDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

import java.util.UUID;

public interface IDocumentInvoiceService {
    boolean thanhToan(InvoiceDto invoiceDto, UUID documentId);
    PaymentInforDto paymentInfo(UUID documentId);
    Page<InvoiceDto> getLichSuThanhToan(UUID documentId, Pageable pageable);
    DocumentAttachmentDTO previewImgInvoice(UUID id);
    FileCustomDto downloadImgInvoice(UUID id);
}
