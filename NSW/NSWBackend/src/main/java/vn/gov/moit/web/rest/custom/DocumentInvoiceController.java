package vn.gov.moit.web.rest.custom;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.IDocumentInvoiceService;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.InvoiceDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.HttpHeaderUtil;

import java.util.UUID;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/documents-invoice")
public class DocumentInvoiceController {
    private final IDocumentInvoiceService documentInvoiceService;

    @PostMapping("/{documentId}")
    public ResponseEntity<IResponseMessage> thanhToan(@RequestBody InvoiceDto invoiceDto, @PathVariable UUID documentId){
        boolean thanhToan = documentInvoiceService.thanhToan(invoiceDto,documentId);
        log.debug("REST request to thanh toan: {}",thanhToan);
        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(thanhToan));
    }

    @GetMapping("/payment-info")
    public ResponseEntity<IResponseMessage> getPaymentInfo(@RequestParam UUID documentId){
        log.debug("REST request to get payment info by documentId: {}",documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentInvoiceService.paymentInfo(documentId)));
    }

//    @GetMapping("")
//    public ResponseEntity<IResponseMessage> paymentInfo(@RequestParam UUID documentId){
//        log.debug("REST request to get payment info by documentId: {}",documentId);
//        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentInvoiceService.getPaymentInfo(documentId)));
//    }

    @GetMapping("/history")
    public ResponseEntity<IResponseMessage> getLichSuThanhToan(@RequestParam UUID id, Pageable pageable){
        log.debug("REST request to find lich su thanh toan by documentId: {}", id);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentInvoiceService.getLichSuThanhToan(id, pageable)));
    }

    @GetMapping("/download-file/{id}")
    public ResponseEntity<Object> downloadFileInvoice(@PathVariable UUID id){
        log.debug("REST request to download file by id: {}",id);
        FileCustomDto fileCustomDto = documentInvoiceService.downloadImgInvoice(id);
        if (fileCustomDto == null || fileCustomDto.getBytes() == null) {
            return ResponseEntity.notFound().build();
        }

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, HttpHeaderUtil.encodeFilenameDownload(fileCustomDto.getFileName()));
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        header.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }

    @GetMapping("/preview-file/{id}")
    public ResponseEntity<IResponseMessage> previewFileInvoice(@PathVariable UUID id){
        log.debug("REST request to preview file by id: {}",id);
        DocumentAttachmentDTO documentAttachmentDTO = documentInvoiceService.previewImgInvoice(id);
        if (documentAttachmentDTO == null || documentAttachmentDTO.getFileBase64Content() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentAttachmentDTO));
    }
}
