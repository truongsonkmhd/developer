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
import vn.gov.moit.repository.NswStatusRepository;
import vn.gov.moit.service.NswStatusService;
import vn.gov.moit.service.dto.NswStatusDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.NswStatus}.
 */
@RestController
@RequestMapping("/api/nsw-statuses")
public class NswStatusController {

    private final Logger log = LoggerFactory.getLogger(NswStatusController.class);

    private static final String ENTITY_NAME = "bctBackendNswStatus";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final NswStatusService nswStatusService;

    private final NswStatusRepository nswStatusRepository;

    public NswStatusController(NswStatusService nswStatusService, NswStatusRepository nswStatusRepository) {
        this.nswStatusService = nswStatusService;
        this.nswStatusRepository = nswStatusRepository;
    }

    /**
     * {@code GET  /nsw-statuses} : get all the nswStatuses.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of nswStatuses in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllNswStatuses(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of NswStatuses");
        Page<NswStatusDTO> page = nswStatusService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /nsw-statuses/:id} : get the "id" nswStatus.
     *
     * @param id the id of the nswStatusDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the nswStatusDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getNswStatus(@PathVariable("id") UUID id) {
        log.debug("REST request to get NswStatus : {}", id);
        Optional<NswStatusDTO> nswStatusDTO = nswStatusService.findOne(id);
        return ResponseEntity.ok().body(nswStatusDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(nswStatusDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }
}
