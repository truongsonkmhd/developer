package vn.gov.moit.web.rest.custom;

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
import vn.gov.moit.repository.DocumentHistoryRepository;
import vn.gov.moit.service.DocumentHistoryService;
import vn.gov.moit.service.custom.IDocumentHistoryCustomService;
import vn.gov.moit.service.dto.DocumentHistoryDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentHistory}.
 */
@RestController
@RequestMapping("/api/document-histories")
public class DocumentHistoryController {

    private final Logger log = LoggerFactory.getLogger(DocumentHistoryController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentHistory";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentHistoryService documentHistoryService;

    private final DocumentHistoryRepository documentHistoryRepository;

    private final IDocumentHistoryCustomService documentHistoryCustomService;

    public DocumentHistoryController(DocumentHistoryService documentHistoryService, DocumentHistoryRepository documentHistoryRepository,
                                     IDocumentHistoryCustomService documentHistoryCustomService) {
        this.documentHistoryService = documentHistoryService;
        this.documentHistoryRepository = documentHistoryRepository;
        this.documentHistoryCustomService = documentHistoryCustomService;
    }

    /**
     * {@code POST  /document-histories} : Create a new documentHistory.
     *
     * @param documentHistoryDTO the documentHistoryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new documentHistoryDTO, or with status {@code 400 (Bad Request)} if the documentHistory has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createDocumentHistory(@RequestBody DocumentHistoryDTO documentHistoryDTO)
        throws URISyntaxException {
        log.debug("REST request to save DocumentHistory : {}", documentHistoryDTO);
        if (documentHistoryDTO.getId() != null) {
            throw new BadRequestAlertException("A new documentHistory cannot already have an ID", ENTITY_NAME, "idexists");
        }
        documentHistoryDTO = documentHistoryService.save(documentHistoryDTO);
        return ResponseEntity.created(new URI("/api/document-histories/" + documentHistoryDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, documentHistoryDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(documentHistoryDTO));
    }

    /**
     * {@code PUT  /document-histories/:id} : Updates an existing documentHistory.
     *
     * @param id the id of the documentHistoryDTO to save.
     * @param documentHistoryDTO the documentHistoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentHistoryDTO,
     * or with status {@code 400 (Bad Request)} if the documentHistoryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the documentHistoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateDocumentHistory(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DocumentHistoryDTO documentHistoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to update DocumentHistory : {}, {}", id, documentHistoryDTO);
        if (documentHistoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentHistoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentHistoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        documentHistoryDTO = documentHistoryService.update(documentHistoryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentHistoryDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(documentHistoryDTO));
    }

    /**
     * {@code PATCH  /document-histories/:id} : Partial updates given fields of an existing documentHistory, field will ignore if it is null
     *
     * @param id the id of the documentHistoryDTO to save.
     * @param documentHistoryDTO the documentHistoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentHistoryDTO,
     * or with status {@code 400 (Bad Request)} if the documentHistoryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the documentHistoryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the documentHistoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateDocumentHistory(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DocumentHistoryDTO documentHistoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update DocumentHistory partially : {}, {}", id, documentHistoryDTO);
        if (documentHistoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentHistoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentHistoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DocumentHistoryDTO> result = documentHistoryService.partialUpdate(documentHistoryDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentHistoryDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /document-histories} : get all the documentHistories.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentHistories in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentHistories(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of DocumentHistories");
        Page<DocumentHistoryDTO> page = documentHistoryService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /document-histories/:id} : get the "id" documentHistory.
     *
     * @param id the id of the documentHistoryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentHistoryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentHistory(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentHistory : {}", id);
        Optional<DocumentHistoryDTO> documentHistoryDTO = documentHistoryService.findOne(id);
        return ResponseEntity.ok().body(documentHistoryDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(documentHistoryDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /document-histories/:id} : delete the "id" documentHistory.
     *
     * @param id the id of the documentHistoryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteDocumentHistory(@PathVariable("id") UUID id) {
        log.debug("REST request to delete DocumentHistory : {}", id);
        documentHistoryService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId, Pageable pageable){
        log.debug("REST request to get getAllByDocument(documentId: {}): ", documentId);
        return ResponseEntity.ok().body(this.documentHistoryCustomService.getAllByDocument(documentId, pageable));
    }

    @GetMapping("/base64-data/{documentHistoryId}")
    public ResponseEntity<IResponseMessage> base64DataByDocumentHistory(@PathVariable("documentHistoryId") UUID documentHistoryId){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            documentHistoryCustomService.base64DataByDocumentHistory(documentHistoryId))
        );
    }
}
