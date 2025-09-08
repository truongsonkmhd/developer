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
import vn.gov.moit.constant.StatusDeleteQueryEnum;
import vn.gov.moit.repository.ProcessRepository;
import vn.gov.moit.service.ProcessService;
import vn.gov.moit.service.custom.IProcessCustomService;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.custom.request.CreateUpdateProcessDto;
import vn.gov.moit.service.dto.custom.request.search.ProcessSearchDto;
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

@RestController
@RequestMapping("/api/admin-process/processes")
public class ProcessAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(ProcessAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendProcess";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProcessService processService;

    private final ProcessRepository processRepository;

    private final IProcessCustomService processCustomService;

    public ProcessAdminProcessController(ProcessService processService, ProcessRepository processRepository, IProcessCustomService processCustomService) {
        this.processService = processService;
        this.processRepository = processRepository;
        this.processCustomService = processCustomService;
    }

    /**
     * {@code POST  /processes} : Create a new process.
     *
     * @param createUpdateProcessDto the processDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new processDTO, or with status {@code 400 (Bad Request)} if the process has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createProcess(@RequestBody CreateUpdateProcessDto createUpdateProcessDto) throws URISyntaxException {
        log.debug("REST request to save Process : {}", createUpdateProcessDto);
        if (createUpdateProcessDto.getId() != null) {
            throw new BadRequestAlertException("A new process cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ProcessDTO processDTO = this.processCustomService.createUpdateProcess(createUpdateProcessDto);
        return ResponseEntity.created(new URI("/api/processes/" + processDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, processDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(processDTO));
    }

    /**
     * {@code PUT  /processes/:id} : Updates an existing process.
     *
     * @param id the id of the processDTO to save.
     * @param createUpdateProcessDto the processDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated processDTO,
     * or with status {@code 400 (Bad Request)} if the processDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the processDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateProcess(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody CreateUpdateProcessDto createUpdateProcessDto
    ) throws URISyntaxException {
        log.debug("REST request to update Process : {}, {}", id, createUpdateProcessDto);
        if (createUpdateProcessDto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, createUpdateProcessDto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!processRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ProcessDTO processDTO = this.processCustomService.createUpdateProcess(createUpdateProcessDto);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, processDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(processDTO));
    }

    /**
     * {@code PATCH  /processes/:id} : Partial updates given fields of an existing process, field will ignore if it is null
     *
     * @param id the id of the processDTO to save.
     * @param processDTO the processDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated processDTO,
     * or with status {@code 400 (Bad Request)} if the processDTO is not valid,
     * or with status {@code 404 (Not Found)} if the processDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the processDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateProcess(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody ProcessDTO processDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Process partially : {}, {}", id, processDTO);
        if (processDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, processDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!processRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProcessDTO> result = processService.partialUpdate(processDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, processDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /processes} : get all the processes.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of processes in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllProcesses(@org.springdoc.core.annotations.ParameterObject Pageable pageable,
            @RequestParam(value = "deleteStatus", required = false) StatusDeleteQueryEnum deleteStatus) {
        log.debug("REST request to get a page of Processes");
//        Page<ProcessDTO> page = processService.findAll(pageable);
        Page<ProcessDTO> page = this.processCustomService.customFindAll(deleteStatus, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /processes/:id} : get the "id" process.
     *
     * @param id the id of the processDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the processDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getProcess(@PathVariable("id") UUID id) {
        log.debug("REST request to get Process : {}", id);
        Optional<ProcessDTO> processDTO = processService.findOne(id);
        return ResponseEntity.ok().body(processDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(processDTO.orElse(null))
            : ErrorResponseMessage.ItemNotFound());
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
//        processService.delete(id);
        this.processCustomService.customDelete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @PostMapping("/restore/{id}")
    public ResponseEntity<IResponseMessage> restoreProcess(@PathVariable("id") UUID id){
        log.debug("REST request to restoreProcess Process : {}", id);
        this.processCustomService.customRestore(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(true));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to delete getAll():");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.processCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody ProcessSearchDto processSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to delete search(processSearchDto: {}, pageable: {}, explainFields: {}): ", processSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.processCustomService.search(processSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody ProcessSearchDto processSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to delete searchAll(processSearchDto: {}, pageable: {}, explainFields: {}): ", processSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.processCustomService.searchAll(processSearchDto, pageable, explainFields));
    }
}

