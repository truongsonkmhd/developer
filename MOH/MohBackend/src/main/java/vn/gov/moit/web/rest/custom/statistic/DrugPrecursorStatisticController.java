package vn.gov.moit.web.rest.custom.statistic;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.IDrugPrecursorCustomService;
import vn.gov.moit.service.dto.custom.request.search.DrugPrecursorSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DrugPrecursor}.
 */
@RestController
@RequestMapping("/api/statistic/drug-precursors")
public class DrugPrecursorStatisticController {

    private final Logger log = LoggerFactory.getLogger(DrugPrecursorStatisticController.class);

    private static final String ENTITY_NAME = "bctBackendDrugPrecursor";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final IDrugPrecursorCustomService drugPrecursorCustomService;

    public DrugPrecursorStatisticController(IDrugPrecursorCustomService drugPrecursorCustomService) {
        this.drugPrecursorCustomService = drugPrecursorCustomService;
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to get getAll():");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.drugPrecursorCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody @Valid DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to get search(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return ResponseEntity.ok().body(this.drugPrecursorCustomService.search(drugPrecursorSearchDto, pageable));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody @Valid DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to get searchAll(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return ResponseEntity.ok().body(this.drugPrecursorCustomService.searchAll(drugPrecursorSearchDto, pageable));
    }

}
