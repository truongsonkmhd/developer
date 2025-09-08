package vn.gov.moit.web.rest.custom.adminProcess;

import jakarta.validation.Valid;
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
import tech.jhipster.web.util.ResponseUtil;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.repository.StepStatusRepository;
import vn.gov.moit.service.StepStatusService;
import vn.gov.moit.service.custom.IStepStatusCustomService;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.custom.request.search.StepStatusSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.StepStatus}.
 */
@RestController
@RequestMapping("/api/admin-process/step-statuses")
public class StepStatusAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(StepStatusAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendStepStatus";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StepStatusService stepStatusService;

    private final StepStatusRepository stepStatusRepository;

    private final IStepStatusCustomService stepStatusCustomService;

    public StepStatusAdminProcessController(StepStatusService stepStatusService, StepStatusRepository stepStatusRepository, IStepStatusCustomService stepStatusCustomService) {
        this.stepStatusService = stepStatusService;
        this.stepStatusRepository = stepStatusRepository;
        this.stepStatusCustomService = stepStatusCustomService;
    }

    /**
     * {@code POST  /step-statuses} : Create a new stepStatus.
     *
     * @param stepStatusDTO the stepStatusDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new stepStatusDTO, or with status {@code 400 (Bad Request)} if the stepStatus has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createStepStatus(@RequestBody StepStatusDTO stepStatusDTO) throws URISyntaxException {
        log.debug("REST request to save StepStatus : {}", stepStatusDTO);
        if (stepStatusDTO.getId() != null) {
            throw new BadRequestAlertException("A new stepStatus cannot already have an ID", ENTITY_NAME, "idexists");
        }
        stepStatusDTO = this.stepStatusCustomService.create(stepStatusDTO);
        return ResponseEntity.created(new URI("/api/step-statuses/" + stepStatusDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, stepStatusDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(stepStatusDTO));
    }

    /**
     * {@code PUT  /step-statuses/:id} : Updates an existing stepStatus.
     *
     * @param id the id of the stepStatusDTO to save.
     * @param stepStatusDTO the stepStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stepStatusDTO,
     * or with status {@code 400 (Bad Request)} if the stepStatusDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the stepStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateStepStatus(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody StepStatusDTO stepStatusDTO
    ) throws URISyntaxException {
        log.debug("REST request to update StepStatus : {}, {}", id, stepStatusDTO);
        if (stepStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stepStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stepStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        stepStatusDTO = this.stepStatusCustomService.update(stepStatusDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stepStatusDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(stepStatusDTO));
    }

    /**
     * {@code PATCH  /step-statuses/:id} : Partial updates given fields of an existing stepStatus, field will ignore if it is null
     *
     * @param id the id of the stepStatusDTO to save.
     * @param stepStatusDTO the stepStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stepStatusDTO,
     * or with status {@code 400 (Bad Request)} if the stepStatusDTO is not valid,
     * or with status {@code 404 (Not Found)} if the stepStatusDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the stepStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateStepStatus(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody StepStatusDTO stepStatusDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update StepStatus partially : {}, {}", id, stepStatusDTO);
        if (stepStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stepStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stepStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<StepStatusDTO> result = stepStatusService.partialUpdate(stepStatusDTO);

        return ResponseEntity.ok()
        .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stepStatusDTO.getId().toString()))
        .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElseThrow()) :
            ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /step-statuses} : get all the stepStatuses.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of stepStatuses in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllStepStatuses(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of StepStatuses");
        Page<StepStatusDTO> page = stepStatusService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /step-statuses/:id} : get the "id" stepStatus.
     *
     * @param id the id of the stepStatusDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the stepStatusDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getStepStatus(@PathVariable("id") UUID id) {
        log.debug("REST request to get StepStatus : {}", id);
        Optional<StepStatusDTO> stepStatusDTO = stepStatusService.findOne(id);
        return ResponseEntity.ok().body(stepStatusDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(stepStatusDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /step-statuses/:id} : delete the "id" stepStatus.
     *
     * @param id the id of the stepStatusDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteStepStatus(@PathVariable("id") UUID id) {
        log.debug("REST request to delete StepStatus : {}", id);
        boolean result = this.stepStatusCustomService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(result ? SuccessResponseMessage.DeletedSuccess() : ErrorResponseMessage.DeleteFail());
    }

    @PostMapping("/restore/{id}")
    public ResponseEntity<IResponseMessage> restoreStepStatus(@PathVariable("id") UUID id){
        log.debug("REST request to restore StepStatus : {}", id);
        boolean result = this.stepStatusCustomService.restore(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(result ? SuccessResponseMessage.UpdatedSuccess() : ErrorResponseMessage.UpdateFail());
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(@RequestParam(value = "isDeleted", required = false) Boolean isDeleted){
        log.debug("REST request to restore getAll(isDeleted: {}): ", isDeleted);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.stepStatusCustomService.getAll(isDeleted)));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody @Valid StepStatusSearchDto stepStatusSearchDto, Pageable pageable
        , @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to restore search(stepStatusSearchDto: {}, pageable: {}, explainFields: {}): ", stepStatusSearchDto, pageable, explainFields);
        IResponseMessage result = this.stepStatusCustomService.search(stepStatusSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(result);
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody @Valid StepStatusSearchDto stepStatusSearchDto, Pageable pageable
        , @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to restore searchAll(stepStatusSearchDto: {}, pageable: {}, explainFields: {}): ", stepStatusSearchDto, pageable, explainFields);
        IResponseMessage result = this.stepStatusCustomService.searchAll(stepStatusSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(result);
    }
}
