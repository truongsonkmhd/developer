package vn.gov.moit.web.rest.custom.adminProcess;

import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.service.StepInProcessService;
import vn.gov.moit.service.custom.IStepInProcessCustomService;
import vn.gov.moit.service.dto.StepInProcessDTO;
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
@RequestMapping("/api/admin-process/step-in-processes")
public class StepInProcessAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(StepInProcessAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendStepInProcess";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StepInProcessService stepInProcessService;

    private final StepInProcessRepository stepInProcessRepository;

    private final IStepInProcessCustomService stepInProcessCustomService;

    public StepInProcessAdminProcessController(StepInProcessService stepInProcessService, StepInProcessRepository stepInProcessRepository, IStepInProcessCustomService stepInProcessCustomService) {
        this.stepInProcessService = stepInProcessService;
        this.stepInProcessRepository = stepInProcessRepository;
        this.stepInProcessCustomService = stepInProcessCustomService;
    }

    /**
     * {@code POST  /step-in-processes} : Create a new stepInProcess.
     *
     * @param stepInProcessDTO the stepInProcessDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new stepInProcessDTO, or with status {@code 400 (Bad Request)} if the stepInProcess has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createStepInProcess(@RequestBody StepInProcessDTO stepInProcessDTO) throws URISyntaxException {
        log.debug("REST request to save StepInProcess : {}", stepInProcessDTO);
        if (stepInProcessDTO.getId() != null) {
            throw new BadRequestAlertException("A new stepInProcess cannot already have an ID", ENTITY_NAME, "idexists");
        }
        stepInProcessDTO = stepInProcessService.save(stepInProcessDTO);
        return ResponseEntity.created(new URI("/api/step-in-processes/" + stepInProcessDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, stepInProcessDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(stepInProcessDTO));
    }

    /**
     * {@code PUT  /step-in-processes/:id} : Updates an existing stepInProcess.
     *
     * @param id the id of the stepInProcessDTO to save.
     * @param stepInProcessDTO the stepInProcessDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stepInProcessDTO,
     * or with status {@code 400 (Bad Request)} if the stepInProcessDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the stepInProcessDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateStepInProcess(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody StepInProcessDTO stepInProcessDTO
    ) throws URISyntaxException {
        log.debug("REST request to update StepInProcess : {}, {}", id, stepInProcessDTO);
        if (stepInProcessDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stepInProcessDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stepInProcessRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        stepInProcessDTO = stepInProcessService.update(stepInProcessDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stepInProcessDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(stepInProcessDTO));
    }

    /**
     * {@code PATCH  /step-in-processes/:id} : Partial updates given fields of an existing stepInProcess, field will ignore if it is null
     *
     * @param id the id of the stepInProcessDTO to save.
     * @param stepInProcessDTO the stepInProcessDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated stepInProcessDTO,
     * or with status {@code 400 (Bad Request)} if the stepInProcessDTO is not valid,
     * or with status {@code 404 (Not Found)} if the stepInProcessDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the stepInProcessDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateStepInProcess(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody StepInProcessDTO stepInProcessDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update StepInProcess partially : {}, {}", id, stepInProcessDTO);
        if (stepInProcessDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, stepInProcessDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!stepInProcessRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<StepInProcessDTO> result = stepInProcessService.partialUpdate(stepInProcessDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, stepInProcessDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /step-in-processes} : get all the stepInProcesses.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of stepInProcesses in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllStepInProcesses(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of StepInProcesses");
        Page<StepInProcessDTO> page;
        if (eagerload) {
            page = stepInProcessService.findAllWithEagerRelationships(pageable);
        } else {
            page = stepInProcessService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /step-in-processes/:id} : get the "id" stepInProcess.
     *
     * @param id the id of the stepInProcessDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the stepInProcessDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getStepInProcess(@PathVariable("id") UUID id) {
        log.debug("REST request to get StepInProcess : {}", id);
        Optional<StepInProcessDTO> stepInProcessDTO = stepInProcessService.findOne(id);
        return ResponseEntity.ok(stepInProcessDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(stepInProcessDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /step-in-processes/:id} : delete the "id" stepInProcess.
     *
     * @param id the id of the stepInProcessDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteStepInProcess(@PathVariable("id") UUID id) {
        log.debug("REST request to delete StepInProcess : {}", id);
        stepInProcessService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/all/by-process/{processId}")
    public ResponseEntity<IResponseMessage> getAllByProcess(@PathVariable("processId") UUID processId){
        log.debug("REST request to delete getAllByProcess(processId: {}):", processId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.stepInProcessCustomService.getAllByProcess(processId)));
    }
}
