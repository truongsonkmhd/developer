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
import vn.gov.moit.repository.BorderGateRepository;
import vn.gov.moit.service.BorderGateService;
import vn.gov.moit.service.custom.IBorderGateCustomService;
import vn.gov.moit.service.dto.BorderGateDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/ws/border-gates")
public class BorderGateWebServiceController {

    private final Logger log = LoggerFactory.getLogger(BorderGateWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendBorderGate";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final BorderGateService borderGateService;

    private final BorderGateRepository borderGateRepository;

    private final IBorderGateCustomService borderGateCustomService;

    public BorderGateWebServiceController(BorderGateService borderGateService, BorderGateRepository borderGateRepository, IBorderGateCustomService borderGateCustomService) {
        this.borderGateService = borderGateService;
        this.borderGateRepository = borderGateRepository;
        this.borderGateCustomService = borderGateCustomService;
    }

    /**
     * {@code GET  /border-gates} : get all the borderGates.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of borderGates in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllBorderGates(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of BorderGates");
        Page<BorderGateDTO> page = borderGateService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /border-gates/:id} : get the "id" borderGate.
     *
     * @param id the id of the borderGateDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the borderGateDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getBorderGate(@PathVariable("id") UUID id) {
        log.debug("REST request to get BorderGate : {}", id);
        Optional<BorderGateDTO> borderGateDTO = borderGateService.findOne(id);
        return ResponseEntity.ok().body(
            borderGateDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(borderGateDTO.orElse(null)) : ErrorResponseMessage.ItemNotFound()
        );
    }

    @GetMapping("/by-code")
    public ResponseEntity<IResponseMessage> getByCode(@RequestParam(value = "code") String code){
        log.debug("REST request to delete getByBorderGateCode(borderGateCode: {}): ", code);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.borderGateCustomService.getByCode(code)));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to delete getAll()");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.borderGateCustomService.getAll()));
    }

    @GetMapping("/all/by-license/{licenseId}")
    public ResponseEntity<IResponseMessage> getALlByLicense(@PathVariable("licenseId")  UUID licenseId){
        log.debug("REST request to delete getALlByLicense(licenseId: {}): ", licenseId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.borderGateCustomService.getAllByLicense(licenseId)));
    }
}
