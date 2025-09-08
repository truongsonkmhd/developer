package vn.gov.moit.web.rest.custom.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.service.DocumentService;
import vn.gov.moit.service.custom.ws.IWebServiceService;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.WsResultDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.request.ws.RequestUpdateDto;
import vn.gov.moit.service.dto.custom.request.ws.WsDocumentDto;
import vn.gov.moit.service.dto.custom.request.ws.WsProcessDocumentDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/ws/documents")
public class DocumentWebServiceController {

    private final Logger log = LoggerFactory.getLogger(DocumentWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendDocument";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentService documentService;

    private final DocumentRepository documentRepository;

    private final IWebServiceService webServiceService;

    public DocumentWebServiceController(DocumentService documentService, DocumentRepository documentRepository, IWebServiceService webServiceService) {
        this.documentService = documentService;
        this.documentRepository = documentRepository;
        this.webServiceService = webServiceService;
    }

    /**
     * {@code POST  /documents} : Create a new document.
     *
     * @param wsDocumentDto the wsDocumentDto to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new wsDocumentDto, or with status {@code 400 (Bad Request)} if the document has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createDocument(@RequestBody WsDocumentDto wsDocumentDto) throws URISyntaxException {
        log.debug("REST request to save Document : {}", wsDocumentDto);
        if (wsDocumentDto.getId() != null) {
            throw new BadRequestAlertException("A new document cannot already have an ID", ENTITY_NAME, "idexists");
        }
        DocumentDTO documentDto = this.webServiceService.wsCreateDocument(wsDocumentDto);
        return ResponseEntity.created(new URI("/api/documents/" + documentDto.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, documentDto.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(documentDto));
    }

    /**
     * {@code PUT  /documents/:id} : Updates an existing document.
     *
     * @param id the id of the wsDocumentDto to save.
     * @param wsDocumentDto the wsDocumentDto to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated wsDocumentDto,
     * or with status {@code 400 (Bad Request)} if the wsDocumentDto is not valid,
     * or with status {@code 500 (Internal Server Error)} if the wsDocumentDto couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateDocument(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody WsDocumentDto wsDocumentDto
    ) throws URISyntaxException {
        log.debug("REST request to update Document : {}, {}", id, wsDocumentDto);
        if (wsDocumentDto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, wsDocumentDto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

//        wsDocumentDto = documentService.update(wsDocumentDto);
        DocumentDTO documentDto = this.webServiceService.wsUpdateDocument(wsDocumentDto);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentDto.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(documentDto));
    }

    /**
     * {@code PATCH  /documents/:id} : Partial updates given fields of an existing document, field will ignore if it is null
     *
     * @param id the id of the documentDTO to save.
     * @param documentDTO the documentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentDTO,
     * or with status {@code 400 (Bad Request)} if the documentDTO is not valid,
     * or with status {@code 404 (Not Found)} if the documentDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the documentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateDocument(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DocumentDTO documentDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Document partially : {}, {}", id, documentDTO);
        if (documentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DocumentDTO> result = documentService.partialUpdate(documentDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /documents} : get all the documents.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documents in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocuments(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Documents");
        Page<DocumentDTO> page = documentService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /documents/:id} : get the "id" document.
     *
     * @param id the id of the documentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocument(@PathVariable("id") UUID id) {
        log.debug("REST request to get Document : {}", id);
        Optional<DocumentDTO> documentDTO = documentService.findOne(id);
        return ResponseEntity.ok().body(documentDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(documentDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /documents/:id} : delete the "id" document.
     *
     * @param id the id of the documentDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteDocument(@PathVariable("id") UUID id) {
        log.debug("REST request to delete Document : {}", id);
        documentService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/by-nswCode")
    public ResponseEntity<IResponseMessage> getByNswCode(@RequestParam(value = "nswCode") String nswCode){
        log.debug("REST request to get getByNswCode(nswCode: {}) : ", nswCode);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.getByNswCode(nswCode)));
    }

    @PostMapping("/process-doc")
    public ResponseEntity<IResponseMessage> processWsDoc(@RequestBody WsProcessDocumentDto wsProcessDocDto){
        log.debug("REST request to post processWsDoc(wsProcessDocDto: {}) : ", wsProcessDocDto);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.ProcessDoc(wsProcessDocDto)));
    }

    @PostMapping("/reject")
    public ResponseEntity<IResponseMessage> rejectWsDoc(@RequestParam(value = "nswCode") String nswCode, @RequestBody Object data){

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsReject(nswCode, data)));
    }

    @PostMapping("/payment-alert")
    public ResponseEntity<IResponseMessage> paymentWsDoc(@RequestParam(value = "nswCode") String nswCode,
                                                         @RequestParam(value = "resultDeadline", required = false) Instant resultDeadline,    // thời hạn trả kết qủa
                                                         @RequestBody WsResultDto wsResultDto){

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsPaymentAlert(nswCode, wsResultDto.getNswStatusCode(), resultDeadline, wsResultDto.getData())));
    }

    @PostMapping("/payment-request")
    public ResponseEntity<IResponseMessage> wsPaymentRequest(@RequestBody RequestDto requestDto){

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsRequestPayment(requestDto)));
    }

    @PostMapping("/result-return")
    public ResponseEntity<IResponseMessage> returnResultWsDoc(@RequestParam(value = "nswCode") String nswCode, @RequestBody WsResultDto wsResultDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsDocumentResultReturn(nswCode, wsResultDto.getNswStatusCode(), wsResultDto.getData())));
    }

    @PostMapping("/request-update")
    public ResponseEntity<IResponseMessage> requestUpdateWsDoc(@RequestBody RequestUpdateDto requestUpdateDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsRequestUpdate(requestUpdateDto)));
    }

    @PostMapping("/accept")
    public ResponseEntity<IResponseMessage> wsDocAccept(@RequestBody RequestDto requestDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsDocumentAccept(requestDto)));
    }

    @PostMapping("/rescheduling-document-return")
    public ResponseEntity<IResponseMessage> wsReschedulingReturnAppointment(@RequestBody RequestDto requestDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsReschedulingDocumentReturn(requestDto)));
    }

    @PostMapping("/reject-document")
    public ResponseEntity<IResponseMessage> wsRejectDocument(@RequestBody RequestDto requestDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsRejectDocument(requestDto)));
    }

    @PostMapping("/doc-result-return")
    public ResponseEntity<IResponseMessage> wsResultReturn(@RequestBody RequestDto requestDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsResultReturn(requestDto)));
    }

    @PostMapping("/remedy-request")
    public ResponseEntity<IResponseMessage> wsRemedyRequest(@RequestBody RequestDto requestDto){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.webServiceService.wsRemedyRequest(requestDto)));
    }

}
