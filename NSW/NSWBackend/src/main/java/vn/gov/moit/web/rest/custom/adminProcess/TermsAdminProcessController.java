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
import vn.gov.moit.repository.TermsRepository;
import vn.gov.moit.service.TermsService;
import vn.gov.moit.service.custom.ITermsCustomService;
import vn.gov.moit.service.dto.TermsDTO;
import vn.gov.moit.service.dto.custom.request.search.TermsSearchDTO;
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
 * REST controller for managing {@link vn.gov.moit.domain.Terms}.
 */
@RestController
@RequestMapping("/api/admin-process/terms")
public class TermsAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(TermsAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendTerms";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TermsService termsService;

    private final TermsRepository termsRepository;

    private final ITermsCustomService termsCustomService;

    public TermsAdminProcessController(TermsService termsService, TermsRepository termsRepository, ITermsCustomService termsCustomServic) {
        this.termsService = termsService;
        this.termsRepository = termsRepository;
        this.termsCustomService = termsCustomServic;
    }

    /**
     * {@code POST  /terms} : Create a new terms.
     *
     * @param termsDTO the termsDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new termsDTO, or with status {@code 400 (Bad Request)} if the terms has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createTerms(@RequestBody TermsDTO termsDTO) throws URISyntaxException {
        log.debug("REST request to save Terms : {}", termsDTO);
        if (termsDTO.getId() != null) {
            throw new BadRequestAlertException("A new terms cannot already have an ID", ENTITY_NAME, "idexists");
        }
        termsDTO = termsService.save(termsDTO);

        return ResponseEntity.ok().headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, termsDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(termsDTO));
    }

    /**
     * {@code PUT  /terms/:id} : Updates an existing terms.
     *
     * @param id the id of the termsDTO to save.
     * @param termsDTO the termsDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated termsDTO,
     * or with status {@code 400 (Bad Request)} if the termsDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the termsDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateTerms(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody TermsDTO termsDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Terms : {}, {}", id, termsDTO);
        if (termsDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, termsDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!termsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        termsDTO = termsService.update(termsDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, termsDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(termsDTO));
    }

    /**
     * {@code PATCH  /terms/:id} : Partial updates given fields of an existing terms, field will ignore if it is null
     *
     * @param id the id of the termsDTO to save.
     * @param termsDTO the termsDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated termsDTO,
     * or with status {@code 400 (Bad Request)} if the termsDTO is not valid,
     * or with status {@code 404 (Not Found)} if the termsDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the termsDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateTerms(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody TermsDTO termsDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Terms partially : {}, {}", id, termsDTO);
        if (termsDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, termsDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!termsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TermsDTO> result = termsService.partialUpdate(termsDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, termsDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) : ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /terms} : get all the terms.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of terms in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllTerms(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Terms");
        Page<TermsDTO> page = termsService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /terms/:id} : get the "id" terms.
     *
     * @param id the id of the termsDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the termsDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getTerms(@PathVariable("id") UUID id) {
        log.debug("REST request to get Terms : {}", id);
        Optional<TermsDTO> termsDTO = termsService.findOne(id);
        return ResponseEntity.ok().body(termsDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(termsDTO.orElse(null))
            : ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /terms/:id} : delete the "id" terms.
     *
     * @param id the id of the termsDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteTerms(@PathVariable("id") UUID id) {
        log.debug("REST request to delete Terms : {}", id);
        termsService.delete(id);
        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to getAll Terms :");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.termsCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody @Valid TermsSearchDTO termsSearchDTO,
                                                   Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search Terms :");
        return ResponseEntity.ok().body(this.termsCustomService.search(termsSearchDTO, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody @Valid TermsSearchDTO termsSearchDTO,
                                                   Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search Terms :");
        return ResponseEntity.ok().body(this.termsCustomService.searchAll(termsSearchDTO, pageable, explainFields));
    }

    @PostMapping("/{termsId}/sync-to-nsw")
    public ResponseEntity<IResponseMessage> syncToNSW(@PathVariable("termsId") UUID termsId){
        log.debug("REST request to syncToNSW Terms : termsId: {}", termsId);
        return ResponseEntity.ok().body(SuccessResponseMessage.ProcessSuccess(this.termsCustomService.syncToNSW(termsId)));
    }
}
