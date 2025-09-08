package vn.gov.moit.web.rest.custom.adminProcess;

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
import vn.gov.moit.repository.DocumentTypeRepository;
import vn.gov.moit.service.DocumentTypeService;
import vn.gov.moit.service.custom.IDocumentTypeCustomService;
import vn.gov.moit.service.dto.DocumentTypeDTO;
import vn.gov.moit.service.dto.custom.request.search.DocumentTypeSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentType}.
 */
@RestController
@RequestMapping("/api/admin-process/document-types")
public class DocumentTypeAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(DocumentTypeAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentType";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentTypeService documentTypeService;

    private final DocumentTypeRepository documentTypeRepository;

    private final IDocumentTypeCustomService documentTypeCustomService;

    public DocumentTypeAdminProcessController(DocumentTypeService documentTypeService, DocumentTypeRepository documentTypeRepository, IDocumentTypeCustomService documentTypeCustomService) {
        this.documentTypeService = documentTypeService;
        this.documentTypeRepository = documentTypeRepository;
        this.documentTypeCustomService = documentTypeCustomService;
    }

    @PostMapping("")
    public ResponseEntity<IResponseMessage> createDocumentType(@RequestBody DocumentTypeDTO documentTypeDTO) throws URISyntaxException {
        log.debug("REST request to save ProcessDoc : {}", documentTypeDTO);
        if (documentTypeDTO.getId() != null) {
            throw new BadRequestAlertException("A new DocumentType cannot already have an ID", ENTITY_NAME, "idexists");
        }
        documentTypeDTO = documentTypeCustomService.save(documentTypeDTO);
        return ResponseEntity.created(new URI("/api/process-docs/" + documentTypeDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, documentTypeDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(documentTypeDTO));
    }


    /**
     * {@code PUT  /document-types/:id} : Updates an existing documentType.
     *
     * @param id the id of the documentTypeDTO to save.
     * @param documentTypeDTO the documentTypeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentTypeDTO,
     * or with status {@code 400 (Bad Request)} if the documentTypeDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the documentTypeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateDocumentType(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DocumentTypeDTO documentTypeDTO
    ) throws URISyntaxException {
        log.debug("REST request to update DocumentType : {}, {}", id, documentTypeDTO);
        if (documentTypeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentTypeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentTypeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        documentTypeDTO = this.documentTypeCustomService.update(documentTypeDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentTypeDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(documentTypeDTO));
    }

    /**
     * {@code GET  /document-types} : get all the documentTypes.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentTypes in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentTypes(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of DocumentTypes");
        Page<DocumentTypeDTO> page = documentTypeService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /document-types/:id} : get the "id" documentType.
     *
     * @param id the id of the documentTypeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentTypeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentType(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentType : {}", id);
        Optional<DocumentTypeDTO> documentTypeDTO = documentTypeService.findOne(id);
        return ResponseEntity.ok().body(documentTypeDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(documentTypeDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/by-code")
    public ResponseEntity<IResponseMessage> getByCode(@RequestParam(value = "code") String code){
        log.debug("REST request to get getByCode(code: {}) :", code);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentTypeCustomService.getByCode(code)));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to get getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentTypeCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable,@RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to get search(documentTypeSearchDto: {}, pageable: {}, explainFields: {}) :", documentTypeSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.documentTypeCustomService.search(documentTypeSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable,@RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to get search(documentTypeSearchDto: {}, pageable: {}, explainFields: {}) :", documentTypeSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.documentTypeCustomService.searchAll(documentTypeSearchDto, pageable, explainFields));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteDocumentType(@PathVariable("id") UUID id) {
        log.debug("REST request to delete DocumentType : {}", id);
        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess(this.documentTypeCustomService.delete(id)));
    }

    @PostMapping("/restore/{id}")
    public ResponseEntity<IResponseMessage> restoreDrugPrecursor(@PathVariable("id") UUID id){
        log.debug("REST request to restore DocumentType : {}", id);
        return ResponseEntity.ok().body(SuccessResponseMessage.ProcessSuccess(this.documentTypeCustomService.restore(id)));
    }

}
