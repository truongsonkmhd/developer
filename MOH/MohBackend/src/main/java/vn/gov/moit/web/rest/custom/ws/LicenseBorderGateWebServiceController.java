package vn.gov.moit.web.rest.custom.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.LicenseBorderGateRepository;
import vn.gov.moit.service.LicenseBorderGateService;
import vn.gov.moit.service.custom.ILicenseBorderGateCustomService;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.LicenseBorderGate}.
 */
@RestController
@RequestMapping("/api/ws/license-border-gates")
public class LicenseBorderGateWebServiceController {

    private final Logger log = LoggerFactory.getLogger(LicenseBorderGateWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendLicenseBorderGate";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseBorderGateService licenseBorderGateService;

    private final LicenseBorderGateRepository licenseBorderGateRepository;

    private final ILicenseBorderGateCustomService licenseBorderGateCustomService;

    public LicenseBorderGateWebServiceController(
        LicenseBorderGateService licenseBorderGateService,
        LicenseBorderGateRepository licenseBorderGateRepository,
        ILicenseBorderGateCustomService licenseBorderGateCustomService
    ) {
        this.licenseBorderGateService = licenseBorderGateService;
        this.licenseBorderGateRepository = licenseBorderGateRepository;
        this.licenseBorderGateCustomService = licenseBorderGateCustomService;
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

    @GetMapping("/all/by-license/{licenseId}")
    public ResponseEntity<IResponseMessage> getAllByLicense(@PathVariable("licenseId") UUID licenseId){
        log.debug("REST request to get getAllByLicense(licenseId: {}) : ", licenseId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.licenseBorderGateCustomService.getAllByLicense(licenseId)));
    }
}
