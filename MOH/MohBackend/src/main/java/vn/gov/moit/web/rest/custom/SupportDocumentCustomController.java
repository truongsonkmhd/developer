package vn.gov.moit.web.rest.custom;

import jakarta.validation.Valid;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import vn.gov.moit.repository.SupportDocumentRepository;
import vn.gov.moit.service.SupportDocumentService;
import vn.gov.moit.service.custom.ISupportDocumentCustomService;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.dto.custom.request.CreateUpdateSupportDocumentDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.reactive.SupportDocumentPdfReactiveResDto;
import vn.gov.moit.util.HttpHeaderUtil;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.SupportDocument}.
 */
@RestController
@RequestMapping("/api/support-documents")
public class SupportDocumentCustomController {

    private final Logger log = LoggerFactory.getLogger(SupportDocumentCustomController.class);

    private static final String ENTITY_NAME = "bctBackendSupportDocument";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SupportDocumentService supportDocumentService;

    private final SupportDocumentRepository supportDocumentRepository;

    private final ISupportDocumentCustomService supportDocumentCustomService;

    public SupportDocumentCustomController(
        SupportDocumentService supportDocumentService,
        SupportDocumentRepository supportDocumentRepository,
        ISupportDocumentCustomService supportDocumentCustomService
    ) {
        this.supportDocumentService = supportDocumentService;
        this.supportDocumentRepository = supportDocumentRepository;
        this.supportDocumentCustomService = supportDocumentCustomService;
    }

    /**
     * {@code POST  /support-documents} : Create a new supportDocument.
     *
     * @param createUpdateSupportDocumentDto the supportDocumentDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new supportDocumentDTO, or with status {@code 400 (Bad Request)} if the supportDocument has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createSupportDocument(
        @Valid @RequestBody CreateUpdateSupportDocumentDto createUpdateSupportDocumentDto
    ) throws URISyntaxException {
        log.debug("REST request to save CreateUpdateSupportDocumentDto : {}", createUpdateSupportDocumentDto);
        if (createUpdateSupportDocumentDto.getId() != null) {
            throw new BadRequestAlertException("A new supportDocument cannot already have an ID", ENTITY_NAME, "idexists");
        }
        SupportDocumentDTO supportDocumentDTO = this.supportDocumentCustomService.customCreateOrUpdate(createUpdateSupportDocumentDto);
        return ResponseEntity.created(new URI("/api/support-documents/" + supportDocumentDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, supportDocumentDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(supportDocumentDTO));
    }

    /**
     * {@code PUT  /support-documents/:id} : Updates an existing supportDocument.
     *
     * @param id the id of the supportDocumentDTO to save.
     * @param createUpdateSupportDocumentDto the supportDocumentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supportDocumentDTO,
     * or with status {@code 400 (Bad Request)} if the supportDocumentDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the supportDocumentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateSupportDocument(
        @PathVariable(value = "id", required = false) final UUID id,
        @Valid @RequestBody CreateUpdateSupportDocumentDto createUpdateSupportDocumentDto
    ) throws URISyntaxException {
        log.debug("REST request to update SupportDocument : {}, {}", id, createUpdateSupportDocumentDto);
        if (createUpdateSupportDocumentDto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, createUpdateSupportDocumentDto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supportDocumentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        SupportDocumentDTO supportDocumentDTO = this.supportDocumentCustomService.customCreateOrUpdate(createUpdateSupportDocumentDto);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, supportDocumentDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(supportDocumentDTO));
    }

    /**
     * {@code DELETE  /processes/:id} : delete the "id" process.
     *
     * @param id the id of the processDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteProcess(@PathVariable("id") UUID id) {
        log.debug("REST request to delete Process : {}", id);
        this.supportDocumentService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    /**
     * {@code GET  /support-documents/:id} : get the "id" supportDocument.
     *
     * @param id the id of the supportDocumentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the supportDocumentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getSupportDocument(@PathVariable("id") UUID id) {
        log.debug("REST request to get SupportDocument : {}", id);
        Optional<SupportDocumentDTO> supportDocumentDTO = supportDocumentService.findOne(id);
        return ResponseEntity.ok()
            .body(
                supportDocumentDTO.isPresent()
                    ? SuccessResponseMessage.LoadedSuccess(supportDocumentDTO.orElseThrow())
                    : ErrorResponseMessage.ItemNotFound()
            );
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId) {
        log.debug("REST request to delete getAllByDocument : {}", documentId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.supportDocumentCustomService.getAllByDocumentId(documentId)));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Object> download(@PathVariable("id") UUID id) throws IOException {
        log.debug("REST request to get downloadTemplateFile(id: {}) :", id);

        FileCustomDto fileCustomDto = this.supportDocumentCustomService.getSupportDocumentFile(id);

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, HttpHeaderUtil.encodeFilename(fileCustomDto.getFileName()));
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        header.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }

    @PostMapping("/pdf/base64-data/by-ids")
    public ResponseEntity<IResponseMessage> getBase64DataByIds(@RequestBody List<UUID> ids) {
        log.debug("REST request to get getBase64DataByIds(ids: {}) :", ids);
        List<FileBase64CustomDto> supportDocumentDTOS = this.supportDocumentCustomService.getPdfFilesByIds(ids);
        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(supportDocumentDTOS));
    }

    @PostMapping("/pdf/base64-data/by-documentIds")
    public ResponseEntity<IResponseMessage> getBase64DataByDocumentIds(@RequestBody List<UUID> documentIds) {
        log.debug("REST request to get getBase64DataByDocumentIds(documentIds: {}) :", documentIds);
        List<SupportDocumentPdfReactiveResDto> supportDocumentPdfReactiveResDTOs =
            this.supportDocumentCustomService.getPdfFilesByDocumentIds(documentIds);
        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(supportDocumentPdfReactiveResDTOs));
    }

    @GetMapping("/editor-config/{id}")
    public ResponseEntity<IResponseMessage> getEditorConfigDocumentSupport(
        @PathVariable("id") UUID id,
        @RequestParam("baseUrl") String baseUrl
    ){
        log.debug("REST request to get getEditorConfigDocumentSupport(id: {}) :", id);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.supportDocumentCustomService.getEditorConfig(id, baseUrl)));
    }

    @PostMapping("/edit")
    public ResponseEntity<IResponseMessage> saveEditSupportDocument(@RequestBody Map<String, Object> payload){
        log.debug("REST request to get saveEditSupportDocument(payload: {}) :", payload);
        return ResponseEntity.ok().body(SuccessResponseMessage.UpdatedSuccess(this.supportDocumentCustomService.editSupportDocument(payload)));
    }
}
