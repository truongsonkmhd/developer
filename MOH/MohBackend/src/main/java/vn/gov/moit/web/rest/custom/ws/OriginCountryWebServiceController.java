package vn.gov.moit.web.rest.custom.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.OriginCountryRepository;
import vn.gov.moit.service.OriginCountryService;
import vn.gov.moit.service.custom.IOriginCountryCustomService;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.OriginCountry}.
 */
@RestController
@RequestMapping("/api/ws/origin-countries")
public class OriginCountryWebServiceController {

    private final Logger log = LoggerFactory.getLogger(OriginCountryWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendOriginCountry";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OriginCountryService originCountryService;

    private final OriginCountryRepository originCountryRepository;

    private final IOriginCountryCustomService originCountryCustomService;

    public OriginCountryWebServiceController(OriginCountryService originCountryService, OriginCountryRepository originCountryRepository, IOriginCountryCustomService originCountryCustomServic) {
        this.originCountryService = originCountryService;
        this.originCountryRepository = originCountryRepository;
        this.originCountryCustomService = originCountryCustomServic;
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
            SuccessResponseMessage.LoadedSuccess(originCountryDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/by-code")
    public ResponseEntity<IResponseMessage> getByCode(@RequestParam(value = "code") String code){
        log.debug("REST request to delete getByCode(code: {}) : ", code);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.originCountryCustomService.getByCode(code)));
    }
}
