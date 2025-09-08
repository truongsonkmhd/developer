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
import vn.gov.moit.repository.DrugPrecursorRepository;
import vn.gov.moit.service.DrugPrecursorService;
import vn.gov.moit.service.custom.IDrugPrecursorCustomService;
import vn.gov.moit.service.dto.DrugPrecursorDTO;
import vn.gov.moit.service.dto.custom.request.search.DrugPrecursorSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DrugPrecursor}.
 */
@RestController
@RequestMapping("/api/drug-precursors")
public class DrugPrecursorController {

    private final Logger log = LoggerFactory.getLogger(DrugPrecursorController.class);

    private static final String ENTITY_NAME = "bctBackendDrugPrecursor";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DrugPrecursorService drugPrecursorService;

    private final DrugPrecursorRepository drugPrecursorRepository;

    private final IDrugPrecursorCustomService drugPrecursorCustomService;

    public DrugPrecursorController(DrugPrecursorService drugPrecursorService, DrugPrecursorRepository drugPrecursorRepository, IDrugPrecursorCustomService drugPrecursorCustomService) {
        this.drugPrecursorService = drugPrecursorService;
        this.drugPrecursorRepository = drugPrecursorRepository;
        this.drugPrecursorCustomService = drugPrecursorCustomService;
    }

    /**
     * {@code GET  /drug-precursors} : get all the drugPrecursors.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of drugPrecursors in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDrugPrecursors(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of DrugPrecursors");
        Page<DrugPrecursorDTO> page = drugPrecursorService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /drug-precursors/:id} : get the "id" drugPrecursor.
     *
     * @param id the id of the drugPrecursorDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the drugPrecursorDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDrugPrecursor(@PathVariable("id") UUID id) {
        log.debug("REST request to get DrugPrecursor : {}", id);
        Optional<DrugPrecursorDTO> drugPrecursorDTO = drugPrecursorService.findOne(id);
        return ResponseEntity.ok().body(drugPrecursorDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(drugPrecursorDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to get getAll():");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.drugPrecursorCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to get search(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return ResponseEntity.ok().body(this.drugPrecursorCustomService.search(drugPrecursorSearchDto, pageable));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to get searchAll(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return ResponseEntity.ok().body(this.drugPrecursorCustomService.searchAll(drugPrecursorSearchDto, pageable));
    }

}
