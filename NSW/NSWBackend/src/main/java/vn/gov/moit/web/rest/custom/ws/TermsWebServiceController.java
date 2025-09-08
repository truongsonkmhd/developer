package vn.gov.moit.web.rest.custom.ws;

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
import vn.gov.moit.repository.TermsRepository;
import vn.gov.moit.service.TermsService;
import vn.gov.moit.service.custom.ITermsCustomService;
import vn.gov.moit.service.dto.TermsDTO;
import vn.gov.moit.service.dto.custom.request.search.TermsSearchDTO;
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
 * REST controller for managing {@link vn.gov.moit.domain.Terms}.
 */
@RestController
@RequestMapping("/api/ws/terms")
public class TermsWebServiceController {

    private final Logger log = LoggerFactory.getLogger(TermsWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendTerms";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TermsService termsService;

    public TermsWebServiceController(TermsService termsService) {
        this.termsService = termsService;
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
}
