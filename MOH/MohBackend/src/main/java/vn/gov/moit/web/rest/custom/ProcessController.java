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
import vn.gov.moit.repository.ProcessRepository;
import vn.gov.moit.service.ProcessService;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Process}.
 */
@RestController
@RequestMapping("/api/processes")
public class ProcessController {

    private final Logger log = LoggerFactory.getLogger(ProcessController.class);

    private static final String ENTITY_NAME = "bctBackendProcess";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProcessService processService;

    private final ProcessRepository processRepository;

    public ProcessController(ProcessService processService, ProcessRepository processRepository) {
        this.processService = processService;
        this.processRepository = processRepository;
    }

    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllProcesses(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Processes");
        Page<ProcessDTO> page = processService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /processes/:id} : get the "id" process.
     *
     * @param id the id of the processDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the processDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getProcess(@PathVariable("id") UUID id) {
        log.debug("REST request to get Process : {}", id);
        Optional<ProcessDTO> processDTO = processService.findOne(id);
        return ResponseEntity.ok().body(processDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(processDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

}
