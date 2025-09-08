package vn.gov.moit.web.rest.custom;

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
import vn.gov.moit.repository.OriginCountryRepository;
import vn.gov.moit.service.OriginCountryService;
import vn.gov.moit.service.custom.IOriginCountryCustomService;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.custom.request.search.OriginCountrySearchDTO;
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
 * REST controller for managing {@link vn.gov.moit.domain.OriginCountry}.
 */
@RestController
@RequestMapping("/api/origin-countries")
public class OriginCountryController {

    private final Logger log = LoggerFactory.getLogger(OriginCountryController.class);

    private static final String ENTITY_NAME = "bctBackendOriginCountry";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OriginCountryService originCountryService;

    private final OriginCountryRepository originCountryRepository;

    private final IOriginCountryCustomService originCountryCustomService;

    public OriginCountryController(OriginCountryService originCountryService, OriginCountryRepository originCountryRepository, IOriginCountryCustomService originCountryCustomService) {
        this.originCountryService = originCountryService;
        this.originCountryRepository = originCountryRepository;
        this.originCountryCustomService = originCountryCustomService;
    }

    /**
     * {@code POST  /origin-countries} : Create a new originCountry.
     *
     * @param originCountryDTO the originCountryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new originCountryDTO, or with status {@code 400 (Bad Request)} if the originCountry has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createOriginCountry(@RequestBody OriginCountryDTO originCountryDTO) throws URISyntaxException {
        log.debug("REST request to save OriginCountry : {}", originCountryDTO);
        if (originCountryDTO.getId() != null) {
            throw new BadRequestAlertException("A new originCountry cannot already have an ID", ENTITY_NAME, "idexists");
        }
        originCountryDTO = originCountryService.save(originCountryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, originCountryDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(originCountryDTO));
    }

    /**
     * {@code PUT  /origin-countries/:id} : Updates an existing originCountry.
     *
     * @param id the id of the originCountryDTO to save.
     * @param originCountryDTO the originCountryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated originCountryDTO,
     * or with status {@code 400 (Bad Request)} if the originCountryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the originCountryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateOriginCountry(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody OriginCountryDTO originCountryDTO
    ) throws URISyntaxException {
        log.debug("REST request to update OriginCountry : {}, {}", id, originCountryDTO);
        if (originCountryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, originCountryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!originCountryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        originCountryDTO = originCountryService.update(originCountryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, originCountryDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(originCountryDTO));
    }

    /**
     * {@code PATCH  /origin-countries/:id} : Partial updates given fields of an existing originCountry, field will ignore if it is null
     *
     * @param id the id of the originCountryDTO to save.
     * @param originCountryDTO the originCountryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated originCountryDTO,
     * or with status {@code 400 (Bad Request)} if the originCountryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the originCountryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the originCountryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateOriginCountry(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody OriginCountryDTO originCountryDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update OriginCountry partially : {}, {}", id, originCountryDTO);
        if (originCountryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, originCountryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!originCountryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<OriginCountryDTO> result = originCountryService.partialUpdate(originCountryDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, originCountryDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(result.isPresent() ?
                SuccessResponseMessage.UpdatedSuccess(result.orElse(null))
                : ErrorResponseMessage.UpdateFail()));
    }

    /**
     * {@code GET  /origin-countries} : get all the originCountries.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of originCountries in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllOriginCountries(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of OriginCountries");
        Page<OriginCountryDTO> page = originCountryService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /origin-countries/:id} : get the "id" originCountry.
     *
     * @param id the id of the originCountryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the originCountryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getOriginCountry(@PathVariable("id") UUID id) {
        log.debug("REST request to get OriginCountry : {}", id);
        Optional<OriginCountryDTO> originCountryDTO = originCountryService.findOne(id);
        return ResponseEntity.ok().body(originCountryDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(originCountryDTO.orElse(null))
            : ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /origin-countries/:id} : delete the "id" originCountry.
     *
     * @param id the id of the originCountryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteOriginCountry(@PathVariable("id") UUID id) {
        log.debug("REST request to delete OriginCountry : {}", id);
        originCountryService.delete(id);
        return ResponseEntity.ok().headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to getAll OriginCountry : {}");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.originCountryCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody @Valid OriginCountrySearchDTO originCountrySearchDTO,
                                                   Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search OriginCountry : originCountrySearchDTO{}, explainFields: {}", originCountrySearchDTO, explainFields);
        return ResponseEntity.ok().body(this.originCountryCustomService.search(originCountrySearchDTO, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody @Valid OriginCountrySearchDTO originCountrySearchDTO,
                                                   Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAll OriginCountry : originCountrySearchDTO{}, explainFields: {}", originCountrySearchDTO, explainFields);
        return ResponseEntity.ok().body(this.originCountryCustomService.searchAll(originCountrySearchDTO, pageable, explainFields));
    }
}
