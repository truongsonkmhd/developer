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
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.BorderGateRepository;
import vn.gov.moit.service.BorderGateService;
import vn.gov.moit.service.dto.BorderGateDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/border-gates")
public class BorderGateController {

    private final Logger log = LoggerFactory.getLogger(BorderGateController.class);

    private static final String ENTITY_NAME = "bctBackendBorderGate";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final BorderGateService borderGateService;

    private final BorderGateRepository borderGateRepository;

    public BorderGateController(BorderGateService borderGateService, BorderGateRepository borderGateRepository) {
        this.borderGateService = borderGateService;
        this.borderGateRepository = borderGateRepository;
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
        return ResponseEntity.ok().body(borderGateDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(borderGateDTO.orElse(null)):
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getListBorderGates() {
        log.debug("REST request to get a page of BorderGates");
        List<BorderGateDTO> list = borderGateService.getAll();
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(list));
    }

}
