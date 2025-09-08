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
import vn.gov.moit.repository.LicenseRepository;
import vn.gov.moit.service.LicenseService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.dto.LicenseDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.License}.
 */
@RestController
@RequestMapping("/api/ws/licenses")
public class LicenseWebServiceController {

    private final Logger log = LoggerFactory.getLogger(LicenseWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendLicense";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LicenseService licenseService;

    private final LicenseRepository licenseRepository;

    private final ILicenseCustomService licenseCustomService;

    public LicenseWebServiceController(LicenseService licenseService, LicenseRepository licenseRepository, ILicenseCustomService licenseCustomService) {
        this.licenseService = licenseService;
        this.licenseRepository = licenseRepository;
        this.licenseCustomService = licenseCustomService;
    }

    /**
     * {@code GET  /licenses} : get all the licenses.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of licenses in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllLicenses(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of Licenses");
        Page<LicenseDTO> page = licenseService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /licenses/:id} : get the "id" license.
     *
     * @param id the id of the licenseDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the licenseDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getLicense(@PathVariable("id") UUID id) {
        log.debug("REST request to get License : {}", id);
        Optional<LicenseDTO> licenseDTO = licenseService.findOne(id);
        return ResponseEntity.ok().body(licenseDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(licenseDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getLicenseByDocument(@PathVariable("documentId") UUID documentId,
                                                                 @RequestParam(value = "isFullField", defaultValue = "false") boolean isFullField){
        log.debug("REST request to delete getCurrentLicenseOfDocument(documentId: {}) :", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess( isFullField ?
            this.licenseCustomService.getCurrentLicenseOfDocumentFullField(documentId) :
            this.licenseCustomService.getCurrentLicenseOfDocument(documentId)));
    }
}
