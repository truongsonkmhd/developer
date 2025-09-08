package vn.gov.moit.web.rest.custom.publicapi;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.repository.LicenseRepository;
import vn.gov.moit.service.LicenseService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.file.PdfFileInfoDto;
import vn.gov.moit.service.dto.custom.response.file.PdfPageInfoDto;
import vn.gov.moit.util.PdfUtil;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.License}.
 */
@RestController
@RequestMapping("/api/public/licenses")
public class LicensePublicController {

    private final Logger log = LoggerFactory.getLogger(LicensePublicController.class);

    private static final String ENTITY_NAME = "bctBackendLicense";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseService licenseService;

    private final LicenseRepository licenseRepository;

    private final ILicenseCustomService licenseCustomService;

    private final PdfUtil pdfUtil;

    public LicensePublicController(LicenseService licenseService, LicenseRepository licenseRepository, ILicenseCustomService licenseCustomService, PdfUtil pdfUtil) {
        this.licenseService = licenseService;
        this.licenseRepository = licenseRepository;
        this.licenseCustomService = licenseCustomService;
        this.pdfUtil = pdfUtil;
    }

    @GetMapping("/pdf-file/by-license/{licenseId}")
    public ResponseEntity<Object> getPdfFileOfLicense(@PathVariable("licenseId") UUID licenseId, @RequestParam(value = "isView", defaultValue = "false") boolean isView) throws FileNotFoundException, Docx4JException {
        log.debug("REST request to get getPdfFileOfLicense(licenseId: {}) :", licenseId);

        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfLicense(licenseId, isView);

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileCustomDto.getFileName());
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");

        return ResponseEntity.ok()
            .headers(header)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(resource);
    }

    @GetMapping("/pdf-base64/by-license/{licenseId}")
    public ResponseEntity<IResponseMessage> getPdfBase64OfLicense(@PathVariable("licenseId") UUID licenseId, @RequestParam(value = "isView", defaultValue = "false") boolean isView) throws IOException, Docx4JException {
        log.debug("REST request to get getPdfFileOfLicense(licenseId: {}) :", licenseId);

        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfLicense(licenseId, isView);
        byte[] filePdfContent = fileCustomDto.getBytes();
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);
        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);

        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(PdfFileInfoDto.builder()
                .base64Content(base64)
                .pageInfoDtoList(pageInfoDtoList)
            .build()));
    }

    @GetMapping("/pdf-base64/by-documents")
    public ResponseEntity<IResponseMessage> getPdfBase64OfDocuments(@RequestParam List<UUID> documentIds) throws IOException, Docx4JException {
        log.debug("REST request to get getPdfBase64OfLicenses(licenseIds: {}) :", documentIds);

        String base64Str = this.licenseCustomService.getPdfFileOfDocuments(documentIds);
        byte[] filePdfContent = Base64.getDecoder().decode(base64Str);
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);
        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);

        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(PdfFileInfoDto.builder()
            .base64Content(base64)
            .pageInfoDtoList(pageInfoDtoList)
            .build()));
    }

    @GetMapping("/pdf-file/by-edit-document/{documentId}")
    public ResponseEntity<Object> getPdfFileOfEditLicense(@PathVariable("documentId") UUID documentId, @RequestParam(value = "isView", defaultValue = "false") boolean isView) throws FileNotFoundException, Docx4JException {
        log.debug("REST request to get getPdfFileOfLicense(licenseId: {}) :", documentId);

        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfEditDocumentWithNewData(documentId, isView);

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileCustomDto.getFileName());
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");

        return ResponseEntity.ok()
            .headers(header)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(resource);
    }

    @GetMapping("/pdf-base64/by-edit-document/{documentId}")
    public ResponseEntity<IResponseMessage> getPdfBase64OfEditLicense(@PathVariable("documentId") UUID documentId, @RequestParam(value = "isView", defaultValue = "false") boolean isView) throws IOException, Docx4JException {
        log.debug("REST request to get getPdfFileOfLicense(documentId: {}) :", documentId);

        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfEditDocumentWithNewData(documentId, isView);
        byte[] filePdfContent = fileCustomDto.getBytes();
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);
        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);

        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(PdfFileInfoDto.builder()
            .base64Content(base64)
            .pageInfoDtoList(pageInfoDtoList)
            .build()));
    }

    // lấy thông tin file giấy phép của các hồ sơ
    @PostMapping("/pdf-base64/by-documents")
    public ResponseEntity<IResponseMessage> getPdfBase64ByDocuments(@RequestBody @Valid Set<UUID> documentIds) throws ExecutionException, InterruptedException {
        log.debug("REST request to get getPdfBase64ByDocuments(documentIds: {}) :", documentIds);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            this.licenseCustomService.getPdfFileByDocuments(documentIds))
        );
    }
}
