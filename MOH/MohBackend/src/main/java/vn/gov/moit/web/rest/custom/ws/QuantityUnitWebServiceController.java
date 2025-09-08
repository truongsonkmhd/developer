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
import vn.gov.moit.repository.QuantityUnitRepository;
import vn.gov.moit.service.QuantityUnitService;
import vn.gov.moit.service.custom.IQuantityUnitCustomService;
import vn.gov.moit.service.dto.QuantityUnitDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.QuantityUnit}.
 */
@RestController
@RequestMapping("/api/ws/quantity-units")
public class QuantityUnitWebServiceController {

    private final Logger log = LoggerFactory.getLogger(QuantityUnitWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendQuantityUnit";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final QuantityUnitService quantityUnitService;

    private final QuantityUnitRepository quantityUnitRepository;

    private final IQuantityUnitCustomService quantityUnitCustomService;

    public QuantityUnitWebServiceController(QuantityUnitService quantityUnitService, QuantityUnitRepository quantityUnitRepository, IQuantityUnitCustomService quantityUnitCustomService) {
        this.quantityUnitService = quantityUnitService;
        this.quantityUnitRepository = quantityUnitRepository;
        this.quantityUnitCustomService = quantityUnitCustomService;
    }

    /**
     * {@code GET  /quantity-units} : get all the quantityUnits.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of quantityUnits in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllQuantityUnits(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of QuantityUnits");
        Page<QuantityUnitDTO> page = quantityUnitService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /quantity-units/:id} : get the "id" quantityUnit.
     *
     * @param id the id of the quantityUnitDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the quantityUnitDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getQuantityUnit(@PathVariable("id") UUID id) {
        log.debug("REST request to get QuantityUnit : {}", id);
        Optional<QuantityUnitDTO> quantityUnitDTO = quantityUnitService.findOne(id);
        return ResponseEntity.ok().body(quantityUnitDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(quantityUnitDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/by-code")
    public ResponseEntity<IResponseMessage> getByCode(@RequestParam(value = "code") String code){
        log.debug("REST request to delete getByCode(code: {}) :", code);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.quantityUnitCustomService.getByCode(code)));
    }
}
