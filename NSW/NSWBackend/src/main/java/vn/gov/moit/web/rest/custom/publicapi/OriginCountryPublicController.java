package vn.gov.moit.web.rest.custom.publicapi;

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
@RequestMapping("/api/public/origin-countries")
public class OriginCountryPublicController {

    private final Logger log = LoggerFactory.getLogger(OriginCountryPublicController.class);

    private static final String ENTITY_NAME = "bctBackendOriginCountry";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OriginCountryService originCountryService;

    private final OriginCountryRepository originCountryRepository;

    private final IOriginCountryCustomService originCountryCustomService;

    public OriginCountryPublicController(OriginCountryService originCountryService, OriginCountryRepository originCountryRepository, IOriginCountryCustomService originCountryCustomService) {
        this.originCountryService = originCountryService;
        this.originCountryRepository = originCountryRepository;
        this.originCountryCustomService = originCountryCustomService;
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
