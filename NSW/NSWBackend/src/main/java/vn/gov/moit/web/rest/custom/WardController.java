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
import vn.gov.moit.repository.WardRepository;
import vn.gov.moit.service.WardService;
import vn.gov.moit.service.custom.IWardCustomService;
import vn.gov.moit.service.dto.WardDTO;
import vn.gov.moit.service.dto.custom.request.search.WardSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Ward}.
 */
@RestController
@RequestMapping("/api/wards")
public class WardController {

    private final Logger log = LoggerFactory.getLogger(WardController.class);

    private static final String ENTITY_NAME = "bctBackendWard";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final WardService wardService;

    private final WardRepository wardRepository;

    private final IWardCustomService wardCustomService;

    public WardController(WardService wardService, WardRepository wardRepository, IWardCustomService wardCustomService) {
        this.wardService = wardService;
        this.wardRepository = wardRepository;
        this.wardCustomService = wardCustomService;
    }

    /**
     * {@code GET  /wards} : get all the wards.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of wards in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllWards(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Wards");
        Page<WardDTO> page = wardService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /wards/:id} : get the "id" ward.
     *
     * @param id the id of the wardDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the wardDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> get(@PathVariable("id") UUID id) {
        log.debug("REST request to get Ward : {}", id);
        Optional<WardDTO> wardDTO = wardService.findOne(id);
        return ResponseEntity.ok().body(wardDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(wardDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> searchWard(@RequestBody WardSearchDTO wardSearchDTO, Pageable pageable){
        log.debug("REST request to get search Ward (wardSearchDTO: {}, pageable: {}) : ", wardSearchDTO, pageable);
        return ResponseEntity.ok().body(this.wardCustomService.search(wardSearchDTO, pageable));
    }

    @GetMapping("/category/{idProvince}")
    public ResponseEntity<IResponseMessage> getCategory(@PathVariable UUID idProvince){
        log.debug("REST request to get category ward by id province: {}", idProvince);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.wardCustomService.category(idProvince)));
    }
}
