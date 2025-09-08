package vn.gov.moit.web.rest.custom;

import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.ProcessDocRepository;
import vn.gov.moit.service.ProcessDocService;
import vn.gov.moit.service.custom.IProcessDocCustomService;
import vn.gov.moit.service.dto.ProcessDocDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/process-docs")
public class ProcessDocController {

    private final Logger log = LoggerFactory.getLogger(ProcessDocController.class);

    private static final String ENTITY_NAME = "bctBackendProcessDoc";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProcessDocService processDocService;

    private final ProcessDocRepository processDocRepository;

    private final IProcessDocCustomService processDocCustomService;

    public ProcessDocController(ProcessDocService processDocService, ProcessDocRepository processDocRepository, IProcessDocCustomService processDocCustomService) {
        this.processDocService = processDocService;
        this.processDocRepository = processDocRepository;
        this.processDocCustomService = processDocCustomService;
    }

    /**
     * {@code POST  /process-docs} : Create a new processDoc.
     *
     * @param processDocDTO the processDocDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new processDocDTO, or with status {@code 400 (Bad Request)} if the processDoc has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createProcessDoc(@RequestBody ProcessDocDTO processDocDTO) throws URISyntaxException {
        log.debug("REST request to save ProcessDoc : {}", processDocDTO);
        if (processDocDTO.getId() != null) {
            throw new BadRequestAlertException("A new processDoc cannot already have an ID", ENTITY_NAME, "idexists");
        }
        processDocDTO = processDocService.save(processDocDTO);
        return ResponseEntity.created(new URI("/api/process-docs/" + processDocDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, processDocDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(processDocDTO));
    }

    /**
     * {@code PUT  /process-docs/:id} : Updates an existing processDoc.
     *
     * @param id the id of the processDocDTO to save.
     * @param processDocDTO the processDocDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated processDocDTO,
     * or with status {@code 400 (Bad Request)} if the processDocDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the processDocDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateProcessDoc(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody ProcessDocDTO processDocDTO
    ) throws URISyntaxException {
        log.debug("REST request to update ProcessDoc : {}, {}", id, processDocDTO);
        if (processDocDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, processDocDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!processDocRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        processDocDTO = processDocService.update(processDocDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, processDocDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(processDocDTO));
    }

    /**
     * {@code PATCH  /process-docs/:id} : Partial updates given fields of an existing processDoc, field will ignore if it is null
     *
     * @param id the id of the processDocDTO to save.
     * @param processDocDTO the processDocDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated processDocDTO,
     * or with status {@code 400 (Bad Request)} if the processDocDTO is not valid,
     * or with status {@code 404 (Not Found)} if the processDocDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the processDocDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateProcessDoc(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody ProcessDocDTO processDocDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update ProcessDoc partially : {}, {}", id, processDocDTO);
        if (processDocDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, processDocDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!processDocRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProcessDocDTO> result = processDocService.partialUpdate(processDocDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, processDocDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /process-docs} : get all the processDocs.
     *
     * @param pageable the pagination information.
     * @param filter the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of processDocs in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllProcessDocs(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "filter", required = false) String filter
    ) {
        if ("document-is-null".equals(filter)) {
            log.debug("REST request to get all ProcessDocs where document is null");
            return new ResponseEntity<>(SuccessResponseMessage.LoadedSuccess(processDocService.findAllWhereDocumentIsNull()), HttpStatus.OK);
        }
        log.debug("REST request to get a page of ProcessDocs");
        Page<ProcessDocDTO> page = processDocService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /process-docs/:id} : get the "id" processDoc.
     *
     * @param id the id of the processDocDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the processDocDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getProcessDoc(@PathVariable("id") UUID id) {
        log.debug("REST request to get ProcessDoc : {}", id);
        Optional<ProcessDocDTO> processDocDTO = processDocService.findOne(id);
        return ResponseEntity.ok().body(processDocDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(processDocDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /process-docs/:id} : delete the "id" processDoc.
     *
     * @param id the id of the processDocDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteProcessDoc(@PathVariable("id") UUID id) {
        log.debug("REST request to delete ProcessDoc : {}", id);
        processDocService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    // lấy thông tin quy trình hiện tại của hồ sơ (có thông tin của bước quy trình bên  trong)
    @GetMapping("/current-process/by-document/{documentId}/include-step-doc")
    public ResponseEntity<IResponseMessage> getCurrentProcessByDocument(@PathVariable("documentId") UUID documentId,
                                                                        @RequestParam(value = "loaiQuyTrinh", required = false)LoaiQuyTrinhEnum loaiQuyTrinh){
        log.debug("REST request to get getCurrentProcessByDocument(documentId: {}, loaiQuyTrinh: {}): ", documentId, loaiQuyTrinh);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            this.processDocCustomService.getCurrentProcessDocByDocumentAndLoaiQuyTrinh(documentId, loaiQuyTrinh)
        ));
    }
}
