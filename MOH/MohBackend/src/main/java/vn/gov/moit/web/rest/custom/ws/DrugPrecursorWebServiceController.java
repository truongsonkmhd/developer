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
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.DrugPrecursorRepository;
import vn.gov.moit.service.DrugPrecursorService;
import vn.gov.moit.service.custom.IDrugPrecursorCustomService;
import vn.gov.moit.service.dto.DrugPrecursorDTO;
import vn.gov.moit.service.dto.custom.request.search.DrugPrecursorSearchDto;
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
 * REST controller for managing {@link vn.gov.moit.domain.DrugPrecursor}.
 */
@RestController
@RequestMapping("/api/ws/drug-precursors")
public class DrugPrecursorWebServiceController {

    private final Logger log = LoggerFactory.getLogger(DrugPrecursorWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendDrugPrecursor";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final IDrugPrecursorCustomService drugPrecursorCustomService;

    public DrugPrecursorWebServiceController(IDrugPrecursorCustomService drugPrecursorCustomService) {
        this.drugPrecursorCustomService = drugPrecursorCustomService;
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
