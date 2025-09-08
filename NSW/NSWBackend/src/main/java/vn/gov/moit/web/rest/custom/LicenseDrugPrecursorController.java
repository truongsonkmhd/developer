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
import vn.gov.moit.repository.LicenseDrugPrecursorRepository;
import vn.gov.moit.service.LicenseDrugPrecursorService;
import vn.gov.moit.service.custom.ILicenseDrugPrecursorCustomService;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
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
 * REST controller for managing {@link vn.gov.moit.domain.LicenseDrugPrecursor}.
 */
@RestController
@RequestMapping("/api/license-drug-precursors")
public class LicenseDrugPrecursorController {

    private final Logger log = LoggerFactory.getLogger(LicenseDrugPrecursorController.class);

    private static final String ENTITY_NAME = "bctBackendLicenseDrugPrecursor";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseDrugPrecursorService licenseDrugPrecursorService;

    private final LicenseDrugPrecursorRepository licenseDrugPrecursorRepository;

    private final ILicenseDrugPrecursorCustomService licenseDrugPrecursorCustomService;

    public LicenseDrugPrecursorController(
        LicenseDrugPrecursorService licenseDrugPrecursorService,
        LicenseDrugPrecursorRepository licenseDrugPrecursorRepository,
        ILicenseDrugPrecursorCustomService licenseDrugPrecursorCustomService
    ) {
        this.licenseDrugPrecursorService = licenseDrugPrecursorService;
        this.licenseDrugPrecursorRepository = licenseDrugPrecursorRepository;
        this.licenseDrugPrecursorCustomService = licenseDrugPrecursorCustomService;
    }

    /**
     * {@code POST  /license-drug-precursors} : Create a new licenseDrugPrecursor.
     *
     * @param licenseDrugPrecursorDTO the licenseDrugPrecursorDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new licenseDrugPrecursorDTO, or with status {@code 400 (Bad Request)} if the licenseDrugPrecursor has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createLicenseDrugPrecursor(@RequestBody LicenseDrugPrecursorDTO licenseDrugPrecursorDTO)
        throws URISyntaxException {
        log.debug("REST request to save LicenseDrugPrecursor : {}", licenseDrugPrecursorDTO);
        if (licenseDrugPrecursorDTO.getId() != null) {
            throw new BadRequestAlertException("A new licenseDrugPrecursor cannot already have an ID", ENTITY_NAME, "idexists");
        }
        licenseDrugPrecursorDTO = licenseDrugPrecursorService.save(licenseDrugPrecursorDTO);
        return ResponseEntity.created(new URI("/api/license-drug-precursors/" + licenseDrugPrecursorDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, licenseDrugPrecursorDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(licenseDrugPrecursorDTO));
    }

    /**
     * {@code PUT  /license-drug-precursors/:id} : Updates an existing licenseDrugPrecursor.
     *
     * @param id the id of the licenseDrugPrecursorDTO to save.
     * @param licenseDrugPrecursorDTO the licenseDrugPrecursorDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseDrugPrecursorDTO,
     * or with status {@code 400 (Bad Request)} if the licenseDrugPrecursorDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the licenseDrugPrecursorDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateLicenseDrugPrecursor(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseDrugPrecursorDTO licenseDrugPrecursorDTO
    ) throws URISyntaxException {
        log.debug("REST request to update LicenseDrugPrecursor : {}, {}", id, licenseDrugPrecursorDTO);
        if (licenseDrugPrecursorDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseDrugPrecursorDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseDrugPrecursorRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        licenseDrugPrecursorDTO = licenseDrugPrecursorService.update(licenseDrugPrecursorDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseDrugPrecursorDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(licenseDrugPrecursorDTO));
    }

    /**
     * {@code PATCH  /license-drug-precursors/:id} : Partial updates given fields of an existing licenseDrugPrecursor, field will ignore if it is null
     *
     * @param id the id of the licenseDrugPrecursorDTO to save.
     * @param licenseDrugPrecursorDTO the licenseDrugPrecursorDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseDrugPrecursorDTO,
     * or with status {@code 400 (Bad Request)} if the licenseDrugPrecursorDTO is not valid,
     * or with status {@code 404 (Not Found)} if the licenseDrugPrecursorDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the licenseDrugPrecursorDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateLicenseDrugPrecursor(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseDrugPrecursorDTO licenseDrugPrecursorDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update LicenseDrugPrecursor partially : {}, {}", id, licenseDrugPrecursorDTO);
        if (licenseDrugPrecursorDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseDrugPrecursorDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseDrugPrecursorRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LicenseDrugPrecursorDTO> result = licenseDrugPrecursorService.partialUpdate(licenseDrugPrecursorDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseDrugPrecursorDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /license-drug-precursors} : get all the licenseDrugPrecursors.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of licenseDrugPrecursors in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllLicenseDrugPrecursors(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of LicenseDrugPrecursors");
        Page<LicenseDrugPrecursorDTO> page = licenseDrugPrecursorService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /license-drug-precursors/:id} : get the "id" licenseDrugPrecursor.
     *
     * @param id the id of the licenseDrugPrecursorDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the licenseDrugPrecursorDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getLicenseDrugPrecursor(@PathVariable("id") UUID id) {
        log.debug("REST request to get LicenseDrugPrecursor : {}", id);
        Optional<LicenseDrugPrecursorDTO> licenseDrugPrecursorDTO = licenseDrugPrecursorService.findOne(id);
        return ResponseEntity.ok().body(licenseDrugPrecursorDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(licenseDrugPrecursorDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /license-drug-precursors/:id} : delete the "id" licenseDrugPrecursor.
     *
     * @param id the id of the licenseDrugPrecursorDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteLicenseDrugPrecursor(@PathVariable("id") UUID id) {
        log.debug("REST request to delete LicenseDrugPrecursor : {}", id);
        licenseDrugPrecursorService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(true));
    }

    @GetMapping("/all/by-license/{licenseId}")
    public ResponseEntity<IResponseMessage> getAllByLicense(@PathVariable("licenseId") UUID licenseId){
        log.debug("REST request to get getAllByLicense(licenseId: {}) : ", licenseId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.licenseDrugPrecursorCustomService.getAllByLicense(licenseId)));
    }
}
