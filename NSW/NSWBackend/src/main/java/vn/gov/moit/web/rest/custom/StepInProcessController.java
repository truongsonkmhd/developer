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
import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.service.StepInProcessService;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.StepInProcess}.
 */
@RestController
@RequestMapping("/api/step-in-processes")
public class StepInProcessController {

    private final Logger log = LoggerFactory.getLogger(StepInProcessController.class);

    private static final String ENTITY_NAME = "bctBackendStepInProcess";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StepInProcessService stepInProcessService;

    private final StepInProcessRepository stepInProcessRepository;

    public StepInProcessController(StepInProcessService stepInProcessService, StepInProcessRepository stepInProcessRepository) {
        this.stepInProcessService = stepInProcessService;
        this.stepInProcessRepository = stepInProcessRepository;
    }

    /**
     * {@code GET  /step-in-processes} : get all the stepInProcesses.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of stepInProcesses in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllStepInProcesses(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of StepInProcesses");
        Page<StepInProcessDTO> page;
        if (eagerload) {
            page = stepInProcessService.findAllWithEagerRelationships(pageable);
        } else {
            page = stepInProcessService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /step-in-processes/:id} : get the "id" stepInProcess.
     *
     * @param id the id of the stepInProcessDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the stepInProcessDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getStepInProcess(@PathVariable("id") UUID id) {
        log.debug("REST request to get StepInProcess : {}", id);
        Optional<StepInProcessDTO> stepInProcessDTO = stepInProcessService.findOne(id);
        return ResponseEntity.ok().body(stepInProcessDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(stepInProcessDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

}
