package vn.gov.moit.web.rest.custom;

import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.IGiveBackrequestService;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.PdfFileInfoDto;
import vn.gov.moit.service.dto.custom.response.file.PdfPageInfoDto;
import vn.gov.moit.util.PdfUtil;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/give-back-request")
public class GiveBackRequestController {

    private final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private final IGiveBackrequestService giveBackRequestService;

    private final PdfUtil pdfUtil;

    public GiveBackRequestController(IGiveBackrequestService giveBackRequestService, PdfUtil pdfUtil) {
        this.giveBackRequestService = giveBackRequestService;
        this.pdfUtil = pdfUtil;
    }

    @GetMapping("")
    public ResponseEntity<IResponseMessage> getGiveBackRequests(
        @RequestParam UUID documentId,
        Pageable pageable)
    {
        log.debug("REST request to getGiveBackRequests(documentId: {})", documentId);
        return ResponseEntity.ok().body(
            this.giveBackRequestService.getGiveBackRequestsByDocumentAndProcesser(documentId, pageable)
        );
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countGiveBackRequests(
        @RequestParam UUID documentId) {

        long count = this.giveBackRequestService.countByDocumentIdAndStatus(documentId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/exprot-pdf-base64")
    public ResponseEntity<IResponseMessage> getExportPdfBase64OfDocuments(@RequestParam UUID giveBackId) throws IOException, Docx4JException {
        log.debug("REST request to get getExportPdfBase64OfDocuments(giveBackId: {}) :", giveBackId);

        String base64Str = this.giveBackRequestService.getFileOfGiveBack(giveBackId);
        byte[] filePdfContent = Base64.getDecoder().decode(base64Str);
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);
        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);

        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(PdfFileInfoDto.builder()
            .base64Content(base64)
            .pageInfoDtoList(pageInfoDtoList)
            .build()));
    }

    @GetMapping("/base64")
    public ResponseEntity<IResponseMessage> getBase64OfDocuments(@RequestParam UUID giveBackId) {
        log.debug("REST request to get getBase64OfDocuments(giveBackId: {}) :", giveBackId);

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            this.giveBackRequestService.getFileOfGiveBack(giveBackId))
        );
    }

    @GetMapping("/check")
    public ResponseEntity<IResponseMessage> checkGiveBackRequests(@RequestParam UUID documentId) {
        log.debug("REST request to get checkGiveBackRequests(documentId: {}) :", documentId);

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            this.giveBackRequestService.checkGiveBackRequests(documentId))
        );
    }
}
