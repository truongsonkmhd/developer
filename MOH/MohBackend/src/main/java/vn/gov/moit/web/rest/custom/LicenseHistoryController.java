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
import vn.gov.moit.repository.LicenseHistoryRepository;
import vn.gov.moit.service.LicenseHistoryService;
import vn.gov.moit.service.custom.ILicenseHistoryCustomService;
import vn.gov.moit.service.dto.LicenseHistoryDTO;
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
 * REST controller for managing {@link vn.gov.moit.domain.LicenseHistory}.
 */
@RestController
@RequestMapping("/api/license-histories")
public class LicenseHistoryController {

    private final Logger log = LoggerFactory.getLogger(LicenseHistoryController.class);

    private static final String ENTITY_NAME = "bctBackendLicenseHistory";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseHistoryService licenseHistoryService;

    private final LicenseHistoryRepository licenseHistoryRepository;

    private final ILicenseHistoryCustomService licenseHistoryCustomService;

    public LicenseHistoryController(LicenseHistoryService licenseHistoryService, LicenseHistoryRepository licenseHistoryRepository, ILicenseHistoryCustomService licenseHistoryCustomService) {
        this.licenseHistoryService = licenseHistoryService;
        this.licenseHistoryRepository = licenseHistoryRepository;
        this.licenseHistoryCustomService = licenseHistoryCustomService;
    }

    /**
     * {@code POST  /license-histories} : Create a new licenseHistory.
     *
     * @param licenseHistoryDTO the licenseHistoryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new licenseHistoryDTO, or with status {@code 400 (Bad Request)} if the licenseHistory has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createLicenseHistory(@RequestBody LicenseHistoryDTO licenseHistoryDTO)
        throws URISyntaxException {
        log.debug("REST request to save LicenseHistory : {}", licenseHistoryDTO);
        if (licenseHistoryDTO.getId() != null) {
            throw new BadRequestAlertException("A new licenseHistory cannot already have an ID", ENTITY_NAME, "idexists");
        }
        licenseHistoryDTO = licenseHistoryService.save(licenseHistoryDTO);
        return ResponseEntity.created(new URI("/api/license-histories/" + licenseHistoryDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, licenseHistoryDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(licenseHistoryDTO));
    }

    /**
     * {@code PUT  /license-histories/:id} : Updates an existing licenseHistory.
     *
     * @param id the id of the licenseHistoryDTO to save.
     * @param licenseHistoryDTO the licenseHistoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseHistoryDTO,
     * or with status {@code 400 (Bad Request)} if the licenseHistoryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the licenseHistoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateLicenseHistory(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseHistoryDTO licenseHistoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to update LicenseHistory : {}, {}", id, licenseHistoryDTO);
        if (licenseHistoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseHistoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseHistoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        licenseHistoryDTO = licenseHistoryService.update(licenseHistoryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseHistoryDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(licenseHistoryDTO));
    }

    /**
     * {@code PATCH  /license-histories/:id} : Partial updates given fields of an existing licenseHistory, field will ignore if it is null
     *
     * @param id the id of the licenseHistoryDTO to save.
     * @param licenseHistoryDTO the licenseHistoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated licenseHistoryDTO,
     * or with status {@code 400 (Bad Request)} if the licenseHistoryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the licenseHistoryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the licenseHistoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateLicenseHistory(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody LicenseHistoryDTO licenseHistoryDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update LicenseHistory partially : {}, {}", id, licenseHistoryDTO);
        if (licenseHistoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, licenseHistoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!licenseHistoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LicenseHistoryDTO> result = licenseHistoryService.partialUpdate(licenseHistoryDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, licenseHistoryDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /license-histories} : get all the licenseHistories.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of licenseHistories in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllLicenseHistories(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of LicenseHistories");
        Page<LicenseHistoryDTO> page = licenseHistoryService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /license-histories/:id} : get the "id" licenseHistory.
     *
     * @param id the id of the licenseHistoryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the licenseHistoryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getLicenseHistory(@PathVariable("id") UUID id) {
        log.debug("REST request to get LicenseHistory : {}", id);
        Optional<LicenseHistoryDTO> licenseHistoryDTO = licenseHistoryService.findOne(id);
        return ResponseEntity.ok().body(licenseHistoryDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(licenseHistoryDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /license-histories/:id} : delete the "id" licenseHistory.
     *
     * @param id the id of the licenseHistoryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteLicenseHistory(@PathVariable("id") UUID id) {
        log.debug("REST request to delete LicenseHistory : {}", id);
        licenseHistoryService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("all/by-license/{licenseId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("licenseId") UUID licenseId){
        log.debug("REST request to delete getAllByDocument(licenseId: {}) :", licenseId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            this.licenseHistoryCustomService.getAllByLicense(licenseId)));
    }
}
