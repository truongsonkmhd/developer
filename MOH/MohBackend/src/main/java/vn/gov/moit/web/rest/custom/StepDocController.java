package vn.gov.moit.web.rest.custom;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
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
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.StepDocRepository;
import vn.gov.moit.service.StepDocService;
import vn.gov.moit.service.custom.IStepDocCustomService;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

@RestController
@RequestMapping("/api/step-docs")
public class StepDocController {

    private final Logger log = LoggerFactory.getLogger(StepDocController.class);

    private static final String ENTITY_NAME = "bctBackendStepDoc";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StepDocService stepDocService;

    private final StepDocRepository stepDocRepository;

    private final IStepDocCustomService stepDocCustomService;

    public StepDocController(
        StepDocService stepDocService,
        StepDocRepository stepDocRepository,
        IStepDocCustomService stepDocCustomService
    ) {
        this.stepDocService = stepDocService;
        this.stepDocRepository = stepDocRepository;
        this.stepDocCustomService = stepDocCustomService;
    }

    /**
     * {@code POST  /step-docs} : Create a new stepDoc.
     *
     * @param stepDocDTO the stepDocDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new stepDocDTO, or with status {@code 400 (Bad Request)} if the stepDoc has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createStepDoc(@RequestBody StepDocDTO stepDocDTO) throws URISyntaxException {
        log.debug("REST request to save StepDoc : {}", stepDocDTO);
        if (stepDocDTO.getId() != null) {
            throw new BadRequestAlertException("A new stepDoc cannot already have an ID", ENTITY_NAME, "idexists");
        }
        stepDocDTO = stepDocService.save(stepDocDTO);
        return ResponseEntity.created(new URI("/api/step-docs/" + stepDocDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, stepDocDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(stepDocDTO));
    }

    /**
     * {@code PUT  /step-docs/:id} : Updates an existing stepDoc.
     *
     * @param id the id of the stepDocDTO to save.
     * @param stepDocDTO the stepDocDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stepDocDTO,
     * or with status {@code 400 (Bad Request)} if the stepDocDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the stepDocDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateStepDoc(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody StepDocDTO stepDocDTO
    ) throws URISyntaxException {
        log.debug("REST request to update StepDoc : {}, {}", id, stepDocDTO);
        if (stepDocDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stepDocDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stepDocRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        stepDocDTO = stepDocService.update(stepDocDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stepDocDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(stepDocDTO));
    }

    /**
     * {@code PATCH  /step-docs/:id} : Partial updates given fields of an existing stepDoc, field will ignore if it is null
     *
     * @param id the id of the stepDocDTO to save.
     * @param stepDocDTO the stepDocDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stepDocDTO,
     * or with status {@code 400 (Bad Request)} if the stepDocDTO is not valid,
     * or with status {@code 404 (Not Found)} if the stepDocDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the stepDocDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateStepDoc(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody StepDocDTO stepDocDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update StepDoc partially : {}, {}", id, stepDocDTO);
        if (stepDocDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stepDocDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stepDocRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<StepDocDTO> result = stepDocService.partialUpdate(stepDocDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stepDocDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) : ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /step-docs} : get all the stepDocs.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of stepDocs in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllStepDocs(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of StepDocs");
        Page<StepDocDTO> page;
        if (eagerload) {
            page = stepDocService.findAllWithEagerRelationships(pageable);
        } else {
            page = stepDocService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /step-docs/:id} : get the "id" stepDoc.
     *
     * @param id the id of the stepDocDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the stepDocDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getStepDoc(@PathVariable("id") UUID id) {
        log.debug("REST request to get StepDoc : {}", id);
        Optional<StepDocDTO> stepDocDTO = stepDocService.findOne(id);
        return ResponseEntity.ok()
            .body(
                stepDocDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(stepDocDTO.orElse(null)) : ErrorResponseMessage.ItemNotFound()
            );
    }

    /**
     * {@code DELETE  /step-docs/:id} : delete the "id" stepDoc.
     *
     * @param id the id of the stepDocDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteStepDoc(@PathVariable("id") UUID id) {
        log.debug("REST request to delete StepDoc : {}", id);
        stepDocService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(
        @PathVariable("documentId") UUID documentId,
        @RequestParam(value = "loaiQuyTrinh", required = false) LoaiQuyTrinhEnum loaiQuyTrinh
    ) {
        log.debug("REST request to get getAllByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(this.stepDocCustomService.getAllByDocumentAndLoaiQuyTrinh(documentId, loaiQuyTrinh))
            );
    }

    @GetMapping("/current-step-doc/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getCurrentStepDocByDocument(
        @PathVariable("documentId") UUID documentId,
        @RequestParam(value = "loaiQuyTrinh", required = false) LoaiQuyTrinhEnum loaiQuyTrinh
    ) {
        log.debug("REST request to get getCurrentStepDocByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(
                    this.stepDocCustomService.getCurrentStepDocOfDocumentAndLoaiQuyTrinh(documentId, loaiQuyTrinh)
                )
            );
    }

    @GetMapping("/next-step-doc/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getNextStepDocByDocument(
        @PathVariable("documentId") UUID documentId,
        @RequestParam(value = "loaiQuyTrinh", required = false) LoaiQuyTrinhEnum loaiQuyTrinh,
        @RequestParam(value = "isDocPass", required = false) Boolean isDocPass
    ) {
        log.debug("REST request to get getNextStepDocByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(
                    this.stepDocCustomService.getNextStepDocOfDocumentAndLoaiQuyTrinh(documentId, loaiQuyTrinh, isDocPass)
                )
            );
    }

    // lấy danh sách bước có thể chuyển tiếp khi xử lý yêu cầu SBDS hồ sơ
    @GetMapping("/all/can-be-assign/by-request-edit-doc/{requestEditDocId}")
    public ResponseEntity<IResponseMessage> getAllStepDocCanBeAssignByRequestEditDoc(
        @PathVariable("requestEditDocId") UUID requestEditDocId
    ) {
        log.debug("REST request to get getAllStepDocCanBeAssignByRequestEditDoc(requestEditDocId: {}) : ", requestEditDocId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.stepDocCustomService.getAllCanBeAssignByRequestEditDoc(requestEditDocId)));
    }

    // lấy danh sách bước có thể chuyển tiếp khi xử lý yêu cầu rút hồ sơ
    @GetMapping("/all/can-be-assign/by-request-withdraw-doc/{requestWithdrawDocId}")
    public ResponseEntity<IResponseMessage> getAllStepDocCanBeAssignByRequestWithdrawDoc(
        @PathVariable("requestWithdrawDocId") UUID requestWithdrawDocId
    ) {
        log.debug("REST request to get getAllStepDocCanBeAssignByRequestWithdrawDoc(requestEditDocId: {}) : ", requestWithdrawDocId);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(this.stepDocCustomService.getAllCanBeAssignByRequestWithdrawDoc(requestWithdrawDocId))
            );
    }
}
