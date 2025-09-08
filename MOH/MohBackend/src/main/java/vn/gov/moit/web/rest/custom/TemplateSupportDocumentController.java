package vn.gov.moit.web.rest.custom;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.repository.TemplateSupportDocumentRepository;
import vn.gov.moit.service.TemplateSupportDocumentService;
import vn.gov.moit.service.custom.ITemplateSupportDocumentCustomService;
import vn.gov.moit.service.dto.TemplateSupportDocumentDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.HttpHeaderUtil;

/**
 * REST controller for managing {@link vn.gov.moit.domain.TemplateSupportDocument}.
 */
@RestController
@RequestMapping("/api/template-support-documents")
public class TemplateSupportDocumentController {

    private final Logger log = LoggerFactory.getLogger(TemplateSupportDocumentController.class);

    private static final String ENTITY_NAME = "bctBackendTemplateSupportDocument";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TemplateSupportDocumentService templateSupportDocumentService;

    private final TemplateSupportDocumentRepository templateSupportDocumentRepository;

    private final ITemplateSupportDocumentCustomService templateSupportDocumentCustomService;

    public TemplateSupportDocumentController(
        TemplateSupportDocumentService templateSupportDocumentService,
        TemplateSupportDocumentRepository templateSupportDocumentRepository,
        ITemplateSupportDocumentCustomService templateSupportDocumentCustomService
    ) {
        this.templateSupportDocumentService = templateSupportDocumentService;
        this.templateSupportDocumentRepository = templateSupportDocumentRepository;
        this.templateSupportDocumentCustomService = templateSupportDocumentCustomService;
    }

    /**
     * {@code GET  /template-support-documents/:id} : get the "id" templateSupportDocument.
     *
     * @param id the id of the templateSupportDocumentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the templateSupportDocumentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getTemplateSupportDocument(@PathVariable("id") UUID id) {
        log.debug("REST request to get TemplateSupportDocument : {}", id);
        Optional<TemplateSupportDocumentDTO> templateSupportDocumentDTO = templateSupportDocumentService.findOne(id);
        return ResponseEntity.ok()
            .body(
                templateSupportDocumentDTO.isPresent()
                    ? SuccessResponseMessage.LoadedSuccess(templateSupportDocumentDTO.orElseThrow())
                    : ErrorResponseMessage.ItemNotFound()
            );
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(@RequestParam(value = "isActivated") Boolean isActivated) {
        log.debug("REST request to restore getAll(isActivated: {}): ", isActivated);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.templateSupportDocumentCustomService.getAll(isActivated)));
    }

    @GetMapping("/all/by-document-type-code/{documentTypeCode}")
    public ResponseEntity<IResponseMessage> getAllByDocumentTypeCode(
        @PathVariable("documentTypeCode") String documentTypeCode,
        @RequestParam(value = "isActivated") Boolean isActivated
    ) {
        log.debug("REST request to restore getAllByDocumentTypeCode(isActivated: {}): ", isActivated);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(
                    this.templateSupportDocumentCustomService.getAllByDocumentTypeCode(documentTypeCode, isActivated)
                )
            );
    }

    @GetMapping("/download-template-file/{id}")
    public ResponseEntity<Object> downloadTemplateFile(@PathVariable("id") UUID id) throws IOException {
        log.debug("REST request to get downloadTemplateFile(id: {}) :", id);

        FileCustomDto fileCustomDto = this.templateSupportDocumentCustomService.getTempLateFile(id);

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, HttpHeaderUtil.encodeFilename(fileCustomDto.getFileName()));
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }

    @PostMapping("/create-support-document/by-template/{templateId}")
    public ResponseEntity<IResponseMessage> createSupportDocumentByTemplate(
        @PathVariable("templateId") UUID templateId,
        @RequestParam("documentId") UUID documentId
    ) throws IOException, Docx4JException {
        log.debug("REST request to get downloadTemplateFile(templateId: {}) :", templateId);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.CreatedSuccess(
                    this.templateSupportDocumentCustomService.createSupportDocumentByTemplate(templateId, documentId)
                )
            );
    }

    @GetMapping("/download-support-document/by-template/{templateId}")
    public ResponseEntity<Object> downloadSupportDocument(@PathVariable("templateId") UUID id, @RequestParam("documentId") UUID documentId)
        throws IOException, Docx4JException {
        log.debug("REST request to get downloadSupportDocument(templateId: {}, documentId: {}) :", id, documentId);

        FileCustomDto fileCustomDto = this.templateSupportDocumentCustomService.downloadSupportDocumentByTemplate(id, documentId);

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, HttpHeaderUtil.encodeFilename(fileCustomDto.getFileName()));
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        header.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }
}
