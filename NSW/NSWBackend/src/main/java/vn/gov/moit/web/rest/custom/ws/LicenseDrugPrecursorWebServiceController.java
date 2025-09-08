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
import vn.gov.moit.repository.LicenseDrugPrecursorRepository;
import vn.gov.moit.service.LicenseDrugPrecursorService;
import vn.gov.moit.service.custom.ILicenseDrugPrecursorCustomService;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.LicenseDrugPrecursor}.
 */
@RestController
@RequestMapping("/api/ws/license-drug-precursors")
public class LicenseDrugPrecursorWebServiceController {

    private final Logger log = LoggerFactory.getLogger(LicenseDrugPrecursorWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendLicenseDrugPrecursor";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseDrugPrecursorService licenseDrugPrecursorService;

    private final LicenseDrugPrecursorRepository licenseDrugPrecursorRepository;

    private final ILicenseDrugPrecursorCustomService licenseDrugPrecursorCustomService;

    public LicenseDrugPrecursorWebServiceController(
        LicenseDrugPrecursorService licenseDrugPrecursorService,
        LicenseDrugPrecursorRepository licenseDrugPrecursorRepository,
        ILicenseDrugPrecursorCustomService licenseDrugPrecursorCustomService
    ) {
        this.licenseDrugPrecursorService = licenseDrugPrecursorService;
        this.licenseDrugPrecursorRepository = licenseDrugPrecursorRepository;
        this.licenseDrugPrecursorCustomService = licenseDrugPrecursorCustomService;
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

    @GetMapping("/all/by-license/{licenseId}")
    public ResponseEntity<IResponseMessage> getAllByLicenseId(@PathVariable("licenseId") UUID licenseId){
        log.debug("REST request to delete getAllByLicenseId(licenseId: {}) :", licenseId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            this.licenseDrugPrecursorCustomService.getAllByLicense(licenseId)));
    }
}
