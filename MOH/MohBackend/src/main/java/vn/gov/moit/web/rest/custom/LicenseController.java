package vn.gov.moit.web.rest.custom;

import jakarta.validation.Valid;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/licenses")
public class LicenseController {

    private final Logger log = LoggerFactory.getLogger(LicenseController.class);

    private static final String ENTITY_NAME = "bctBackendLicense";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseService licenseService;

    private final LicenseRepository licenseRepository;

    private final ILicenseCustomService licenseCustomService;

    private final PdfUtil pdfUtil;

    public LicenseController(LicenseService licenseService, LicenseRepository licenseRepository, ILicenseCustomService licenseCustomService, PdfUtil pdfUtil) {
        this.licenseService = licenseService;
        this.licenseRepository = licenseRepository;
        this.licenseCustomService = licenseCustomService;
        this.pdfUtil = pdfUtil;
    }

    /**
     * {@code POST  /licenses} : Create a new license.
     *
     * @param createOrUpdateLicenseDto the createOrUpdateLicenseDto to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new createOrUpdateLicenseDto, or with status {@code 400 (Bad Request)} if the license has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createLicense(@RequestBody CreateOrUpdateLicenseDto createOrUpdateLicenseDto) throws URISyntaxException {
        log.debug("REST request to save License : {}", createOrUpdateLicenseDto);
        if (createOrUpdateLicenseDto.getId() != null) {
            throw new BadRequestAlertException("A new license cannot already have an ID", ENTITY_NAME, "idexists");
        }
        LicenseDTO licenseDTO = this.licenseCustomService.create(createOrUpdateLicenseDto);
        return ResponseEntity.created(new URI("/api/licenses/" + licenseDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, licenseDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(licenseDTO));

    }

    /**
     * {@code PUT  /licenses/:id} : Updates an existing license.
     *
     * @param id the id of the licenseDTO to save.
     * @param licenseDTO the licenseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseDTO,
     * or with status {@code 400 (Bad Request)} if the licenseDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the licenseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateLicense(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseDTO licenseDTO
    ) throws URISyntaxException {
        log.debug("REST request to update License : {}, {}", id, licenseDTO);
        if (licenseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        licenseDTO = licenseService.update(licenseDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(licenseDTO));
    }

    /**
     * {@code PATCH  /licenses/:id} : Partial updates given fields of an existing license, field will ignore if it is null
     *
     * @param id the id of the licenseDTO to save.
     * @param licenseDTO the licenseDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseDTO,
     * or with status {@code 400 (Bad Request)} if the licenseDTO is not valid,
     * or with status {@code 404 (Not Found)} if the licenseDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the licenseDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateLicense(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseDTO licenseDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update License partially : {}, {}", id, licenseDTO);
        if (licenseDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LicenseDTO> result = licenseService.partialUpdate(licenseDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /licenses} : get all the licenses.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of licenses in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllLicenses(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of Licenses");
        Page<LicenseDTO> page = licenseService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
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

    /**
     * {@code DELETE  /licenses/:id} : delete the "id" license.
     *
     * @param id the id of the licenseDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteLicense(@PathVariable("id") UUID id) {
        log.debug("REST request to delete License : {}", id);
        licenseService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getLicenseByDocument(@PathVariable("documentId") UUID documentId,
                                                                 @RequestParam(value = "isFullField", defaultValue = "false") boolean isFullField){
        log.debug("REST request to get getLicenseByDocument(documentId: {}) :", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess( isFullField ?
            this.licenseCustomService.getCurrentLicenseOfDocumentFullField(documentId) :
            this.licenseCustomService.getCurrentLicenseOfDocument(documentId)));
    }

    @GetMapping("/new-data-by-document/{documentId}")
    public ResponseEntity<IResponseMessage> liscenseNewDataByDocument(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to get getLicenseByDocument(documentId: {}) :", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess( licenseCustomService.licenseNewDataFindByDocument(documentId)));
    }

    @GetMapping("/change-info-by-document/{documentId}")
    public ResponseEntity<IResponseMessage> liscenseChangeInfoByDocument(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to get getLicenseByDocument(documentId: {}) :", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess( licenseCustomService.changeInfo(documentId)));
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
        log.debug("REST request to getPdfFileOfLicense(licenseId: {}) :", licenseId);

        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfLicense(licenseId, isView);
        byte[] filePdfContent = fileCustomDto.getBytes();
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);
        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);

        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(PdfFileInfoDto.builder()
                .base64Content(base64)
                .pageInfoDtoList(pageInfoDtoList)
            .build()));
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

    @PostMapping("/export-word-bca/by-documents")
    public ResponseEntity<IResponseMessage> getExportWordBCAOfDocuments(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate,
        @RequestParam UUID userId,
        @RequestBody List<UUID> documentIds) {
        log.debug("REST request to getExportWordBCAOfDocuments for documentIds: {}", documentIds);

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            licenseCustomService.getExportWordBCAOfDocuments(startDate, endDate, userId, documentIds))
        );
    }

    @PostMapping("/export-pdf/by-documents")
    public ResponseEntity<IResponseMessage> getExporPdfOfDocuments(@RequestBody List<UUID> documentIds) {
        log.debug("REST request to getExporPdfOfDocuments for documentIds: {}", documentIds);

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            licenseCustomService.getExportPdfOfDocuments(documentIds))
        );
    }


    @GetMapping("/pdf-file/by-edit-document/{documentId}")
    public ResponseEntity<Object> getPdfFileOfEditLicense(@PathVariable("documentId") UUID documentId, @RequestParam(value = "isView", defaultValue = "false") boolean isView) throws FileNotFoundException, Docx4JException {
        log.debug("REST request to get getPdfFileOfLicense(licenseId: {}) :", documentId);

//        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfEditDocument(documentId, isView);
        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfEditDocument(documentId, isView);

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

//        FileCustomDto fileCustomDto = this.licenseCustomService.getPdfFileOfEditDocument(documentId, isView);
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
