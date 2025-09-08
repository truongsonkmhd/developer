package vn.gov.moit.web.rest.custom;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.repository.StepStatusRepository;
import vn.gov.moit.service.StepStatusService;
import vn.gov.moit.service.custom.IStepStatusCustomService;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.custom.request.search.StepStatusSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link StepStatus}.
 */
@RestController
@RequestMapping("/api/step-statuses")
public class StepStatusController {

    private final Logger log = LoggerFactory.getLogger(StepStatusController.class);

    private static final String ENTITY_NAME = "bctBackendStepStatus";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StepStatusService stepStatusService;

    private final StepStatusRepository stepStatusRepository;

    private final IStepStatusCustomService stepStatusCustomService;

    public StepStatusController(StepStatusService stepStatusService, StepStatusRepository stepStatusRepository, IStepStatusCustomService stepStatusCustomService) {
        this.stepStatusService = stepStatusService;
        this.stepStatusRepository = stepStatusRepository;
        this.stepStatusCustomService = stepStatusCustomService;
    }

    /**
     * {@code GET  /step-statuses/:id} : get the "id" stepStatus.
     *
     * @param id the id of the stepStatusDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the stepStatusDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getStepStatus(@PathVariable("id") UUID id) {
        log.debug("REST request to get StepStatus : {}", id);
        Optional<StepStatusDTO> stepStatusDTO = stepStatusService.findOne(id);
        return ResponseEntity.ok().body(stepStatusDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(stepStatusDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(@RequestParam(value = "isDeleted", required = false) Boolean isDeleted){
        log.debug("REST request to restore getAll(isDeleted: {}): ", isDeleted);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.stepStatusCustomService.getAll(isDeleted)));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody @Valid StepStatusSearchDto stepStatusSearchDto, Pageable pageable
        , @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to restore search(stepStatusSearchDto: {}, pageable: {}, explainFields: {}): ", stepStatusSearchDto, pageable, explainFields);
        IResponseMessage result = this.stepStatusCustomService.search(stepStatusSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(result);
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody @Valid StepStatusSearchDto stepStatusSearchDto, Pageable pageable
        , @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to restore searchAll(stepStatusSearchDto: {}, pageable: {}, explainFields: {}): ", stepStatusSearchDto, pageable, explainFields);
        IResponseMessage result = this.stepStatusCustomService.searchAll(stepStatusSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(result);
    }
}
