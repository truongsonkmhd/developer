package vn.gov.moit.web.rest.custom.share;

import jakarta.validation.Valid;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.LicenseRepository;
import vn.gov.moit.service.LicenseService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.dto.LicenseDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.file.PdfFileInfoDto;
import vn.gov.moit.service.dto.custom.response.file.PdfPageInfoDto;
import vn.gov.moit.util.PdfUtil;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.License}.
 */
@RestController
@RequestMapping("/api/share-data/licenses")
public class LicenseShareDataController {

    private final Logger log = LoggerFactory.getLogger(LicenseShareDataController.class);

    private static final String ENTITY_NAME = "bctBackendLicense";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseService licenseService;

    private final LicenseRepository licenseRepository;

    private final ILicenseCustomService licenseCustomService;

    private final PdfUtil pdfUtil;

    public LicenseShareDataController(LicenseService licenseService, LicenseRepository licenseRepository, ILicenseCustomService licenseCustomService, PdfUtil pdfUtil) {
        this.licenseService = licenseService;
        this.licenseRepository = licenseRepository;
        this.licenseCustomService = licenseCustomService;
        this.pdfUtil = pdfUtil;
    }

    /**
     * {@code GET  /licenses/:id} : get the "id" license.
     *
     * @param id the id of the licenseDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the licenseDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getLicense(@PathVariable("id") UUID id) {
        log.debug("REST request to get License : {}", id);
        Optional<LicenseDTO> licenseDTO = licenseService.findOne(id);
        return ResponseEntity.ok().body(licenseDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(licenseDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getLicenseByDocument(@PathVariable("documentId") UUID documentId,
                                                                 @RequestParam(value = "isFullField", defaultValue = "false") boolean isFullField){
        log.debug("REST request to get getLicenseByDocument(documentId: {}) :", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess( isFullField ?
            this.licenseCustomService.getCurrentLicenseOfDocumentFullField(documentId) :
            this.licenseCustomService.getCurrentLicenseOfDocument(documentId)));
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

    @PostMapping("/exprot-pdf-base64/by-documents")
    public ResponseEntity<IResponseMessage> getExportPdfBase64OfDocuments(@RequestBody List<UUID> documentIds) throws IOException, Docx4JException {
        log.debug("REST request to getPdfBase64OfLicenses(licenseIds: {}) :", documentIds);

        String base64Str = this.licenseCustomService.getPdfFileOfDocuments(documentIds);
        byte[] filePdfContent = Base64.getDecoder().decode(base64Str);
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);
        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);

        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(PdfFileInfoDto.builder()
            .base64Content(base64)
            .pageInfoDtoList(pageInfoDtoList)
            .build()));
    }

    @PostMapping("/export-word/by-documents")
    public ResponseEntity<IResponseMessage> getExportWordOfDocuments(@RequestBody List<UUID> documentIds) {
        log.debug("REST request to getExportWordOfDocuments for documentIds: {}", documentIds);

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            licenseCustomService.getExportWordOfDocuments(documentIds))
        );
    }

    @PostMapping("/export-pdf/by-documents")
    public ResponseEntity<IResponseMessage> getExporPdfOfDocuments(@RequestBody List<UUID> documentIds) {
        log.debug("REST request to getExporPdfOfDocuments for documentIds: {}", documentIds);

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            licenseCustomService.getExportPdfOfDocuments(documentIds))
        );
    }

}
