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
import vn.gov.moit.repository.DrugPrecursorRepository;
import vn.gov.moit.service.DrugPrecursorService;
import vn.gov.moit.service.custom.IDrugPrecursorCustomService;
import vn.gov.moit.service.dto.DrugPrecursorDTO;
import vn.gov.moit.service.dto.custom.request.search.DrugPrecursorSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DrugPrecursor}.
 */
@RestController
@RequestMapping("/api/admin-process/drug-precursors")
public class DrugPrecursorAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(DrugPrecursorAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendDrugPrecursor";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DrugPrecursorService drugPrecursorService;

    private final DrugPrecursorRepository drugPrecursorRepository;

    private final IDrugPrecursorCustomService drugPrecursorCustomService;

    public DrugPrecursorAdminProcessController(DrugPrecursorService drugPrecursorService, DrugPrecursorRepository drugPrecursorRepository, IDrugPrecursorCustomService drugPrecursorCustomService) {
        this.drugPrecursorService = drugPrecursorService;
        this.drugPrecursorRepository = drugPrecursorRepository;
        this.drugPrecursorCustomService = drugPrecursorCustomService;
    }

    /**
     * {@code POST  /drug-precursors} : Create a new drugPrecursor.
     *
     * @param drugPrecursorDTO the drugPrecursorDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new drugPrecursorDTO, or with status {@code 400 (Bad Request)} if the drugPrecursor has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createDrugPrecursor(@RequestBody DrugPrecursorDTO drugPrecursorDTO) throws URISyntaxException {
        log.debug("REST request to save DrugPrecursor : {}", drugPrecursorDTO);
        if (drugPrecursorDTO.getId() != null) {
            throw new BadRequestAlertException("A new drugPrecursor cannot already have an ID", ENTITY_NAME, "idexists");
        }
        drugPrecursorDTO = this.drugPrecursorCustomService.create(drugPrecursorDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, drugPrecursorDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(drugPrecursorDTO));
    }

    /**
     * {@code PUT  /drug-precursors/:id} : Updates an existing drugPrecursor.
     *
     * @param id the id of the drugPrecursorDTO to save.
     * @param drugPrecursorDTO the drugPrecursorDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated drugPrecursorDTO,
     * or with status {@code 400 (Bad Request)} if the drugPrecursorDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the drugPrecursorDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateDrugPrecursor(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DrugPrecursorDTO drugPrecursorDTO
    ) throws URISyntaxException {
        log.debug("REST request to update DrugPrecursor : {}, {}", id, drugPrecursorDTO);
        if (drugPrecursorDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, drugPrecursorDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!drugPrecursorRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        drugPrecursorDTO = this.drugPrecursorCustomService.update(drugPrecursorDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, drugPrecursorDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(drugPrecursorDTO));
    }

    /**
     * {@code PATCH  /drug-precursors/:id} : Partial updates given fields of an existing drugPrecursor, field will ignore if it is null
     *
     * @param id the id of the drugPrecursorDTO to save.
     * @param drugPrecursorDTO the drugPrecursorDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated drugPrecursorDTO,
     * or with status {@code 400 (Bad Request)} if the drugPrecursorDTO is not valid,
     * or with status {@code 404 (Not Found)} if the drugPrecursorDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the drugPrecursorDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateDrugPrecursor(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DrugPrecursorDTO drugPrecursorDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update DrugPrecursor partially : {}, {}", id, drugPrecursorDTO);
        if (drugPrecursorDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, drugPrecursorDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!drugPrecursorRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DrugPrecursorDTO> result = drugPrecursorService.partialUpdate(drugPrecursorDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, drugPrecursorDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) : ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /drug-precursors} : get all the drugPrecursors.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of drugPrecursors in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDrugPrecursors(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of DrugPrecursors");
        Page<DrugPrecursorDTO> page = drugPrecursorService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /drug-precursors/:id} : get the "id" drugPrecursor.
     *
     * @param id the id of the drugPrecursorDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the drugPrecursorDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDrugPrecursor(@PathVariable("id") UUID id) {
        log.debug("REST request to get DrugPrecursor : {}", id);
        Optional<DrugPrecursorDTO> drugPrecursorDTO = drugPrecursorService.findOne(id);
        return ResponseEntity.ok().body(drugPrecursorDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(drugPrecursorDTO.orElse(null)) : ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /drug-precursors/:id} : delete the "id" drugPrecursor.
     *
     * @param id the id of the drugPrecursorDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteDrugPrecursor(@PathVariable("id") UUID id) {
        log.debug("REST request to delete DrugPrecursor : {}", id);
        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess(this.drugPrecursorCustomService.delete(id)));
    }

    @PostMapping("/restore/{id}")
    public ResponseEntity<IResponseMessage> restoreDrugPrecursor(@PathVariable("id") UUID id){
        log.debug("REST request to restore DrugPrecursor : {}", id);
        return ResponseEntity.ok().body(SuccessResponseMessage.ProcessSuccess(this.drugPrecursorCustomService.restore(id)));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to get getAll():");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.drugPrecursorCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to get search(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return ResponseEntity.ok().body(this.drugPrecursorCustomService.search(drugPrecursorSearchDto, pageable));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to get searchAll(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return ResponseEntity.ok().body(this.drugPrecursorCustomService.searchAll(drugPrecursorSearchDto, pageable));
    }

    @PostMapping("/sync-to-nsw")
    public ResponseEntity<IResponseMessage> syncToNSW() throws InstantiationException, IllegalAccessException {
        log.debug("REST request to get syncToNSW(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.ProcessSuccess(this.drugPrecursorCustomService.syncToNSW()));
    }

}
