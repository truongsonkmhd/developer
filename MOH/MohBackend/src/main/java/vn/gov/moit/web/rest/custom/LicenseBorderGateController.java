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
import vn.gov.moit.repository.LicenseBorderGateRepository;
import vn.gov.moit.service.LicenseBorderGateService;
import vn.gov.moit.service.custom.ILicenseBorderGateCustomService;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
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
 * REST controller for managing {@link vn.gov.moit.domain.LicenseBorderGate}.
 */
@RestController
@RequestMapping("/api/license-border-gates")
public class LicenseBorderGateController {

    private final Logger log = LoggerFactory.getLogger(LicenseBorderGateController.class);

    private static final String ENTITY_NAME = "bctBackendLicenseBorderGate";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseBorderGateService licenseBorderGateService;

    private final LicenseBorderGateRepository licenseBorderGateRepository;

    private final ILicenseBorderGateCustomService licenseBorderGateCustomService;

    public LicenseBorderGateController(
        LicenseBorderGateService licenseBorderGateService,
        LicenseBorderGateRepository licenseBorderGateRepository,
        ILicenseBorderGateCustomService licenseBorderGateCustomService
    ) {
        this.licenseBorderGateService = licenseBorderGateService;
        this.licenseBorderGateRepository = licenseBorderGateRepository;
        this.licenseBorderGateCustomService = licenseBorderGateCustomService;
    }

    /**
     * {@code POST  /license-border-gates} : Create a new licenseBorderGate.
     *
     * @param licenseBorderGateDTO the licenseBorderGateDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new licenseBorderGateDTO, or with status {@code 400 (Bad Request)} if the licenseBorderGate has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createLicenseBorderGate(@RequestBody LicenseBorderGateDTO licenseBorderGateDTO)
        throws URISyntaxException {
        log.debug("REST request to save LicenseBorderGate : {}", licenseBorderGateDTO);
        if (licenseBorderGateDTO.getId() != null) {
            throw new BadRequestAlertException("A new licenseBorderGate cannot already have an ID", ENTITY_NAME, "idexists");
        }
        licenseBorderGateDTO = licenseBorderGateService.save(licenseBorderGateDTO);
        return ResponseEntity.created(new URI("/api/license-border-gates/" + licenseBorderGateDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, licenseBorderGateDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(licenseBorderGateDTO));
    }

    /**
     * {@code PUT  /license-border-gates/:id} : Updates an existing licenseBorderGate.
     *
     * @param id the id of the licenseBorderGateDTO to save.
     * @param licenseBorderGateDTO the licenseBorderGateDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseBorderGateDTO,
     * or with status {@code 400 (Bad Request)} if the licenseBorderGateDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the licenseBorderGateDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateLicenseBorderGate(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseBorderGateDTO licenseBorderGateDTO
    ) throws URISyntaxException {
        log.debug("REST request to update LicenseBorderGate : {}, {}", id, licenseBorderGateDTO);
        if (licenseBorderGateDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseBorderGateDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseBorderGateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        licenseBorderGateDTO = licenseBorderGateService.update(licenseBorderGateDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseBorderGateDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(licenseBorderGateDTO));
    }

    /**
     * {@code PATCH  /license-border-gates/:id} : Partial updates given fields of an existing licenseBorderGate, field will ignore if it is null
     *
     * @param id the id of the licenseBorderGateDTO to save.
     * @param licenseBorderGateDTO the licenseBorderGateDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseBorderGateDTO,
     * or with status {@code 400 (Bad Request)} if the licenseBorderGateDTO is not valid,
     * or with status {@code 404 (Not Found)} if the licenseBorderGateDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the licenseBorderGateDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateLicenseBorderGate(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseBorderGateDTO licenseBorderGateDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update LicenseBorderGate partially : {}, {}", id, licenseBorderGateDTO);
        if (licenseBorderGateDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseBorderGateDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseBorderGateRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LicenseBorderGateDTO> result = licenseBorderGateService.partialUpdate(licenseBorderGateDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseBorderGateDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /license-border-gates} : get all the licenseBorderGates.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of licenseBorderGates in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllLicenseBorderGates(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of LicenseBorderGates");
        Page<LicenseBorderGateDTO> page = licenseBorderGateService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /license-border-gates/:id} : get the "id" licenseBorderGate.
     *
     * @param id the id of the licenseBorderGateDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the licenseBorderGateDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getLicenseBorderGate(@PathVariable("id") UUID id) {
        log.debug("REST request to get LicenseBorderGate : {}", id);
        Optional<LicenseBorderGateDTO> licenseBorderGateDTO = licenseBorderGateService.findOne(id);
        return ResponseEntity.ok().body(licenseBorderGateDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(licenseBorderGateDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /license-border-gates/:id} : delete the "id" licenseBorderGate.
     *
     * @param id the id of the licenseBorderGateDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteLicenseBorderGate(@PathVariable("id") UUID id) {
        log.debug("REST request to delete LicenseBorderGate : {}", id);
        licenseBorderGateService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/all/by-license/{licenseId}")
    public ResponseEntity<IResponseMessage> getAllByLicense(@PathVariable("licenseId") UUID licenseId){
        log.debug("REST request to get getAllByLicense(licenseId: {}) : ", licenseId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.licenseBorderGateCustomService.getAllByLicense(licenseId)));
    }
}
