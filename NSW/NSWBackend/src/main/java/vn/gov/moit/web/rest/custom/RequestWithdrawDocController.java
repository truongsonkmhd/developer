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
import vn.gov.moit.repository.RequestWithdrawDocRepository;
import vn.gov.moit.service.RequestWithdrawDocService;
import vn.gov.moit.service.custom.IRequestWithdrawDocCustomService;
import vn.gov.moit.service.dto.RequestWithdrawDocDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.RequestWithdrawDoc}.
 */
@RestController
@RequestMapping("/api/request-withdraw-docs")
public class RequestWithdrawDocController {

    private final Logger log = LoggerFactory.getLogger(RequestWithdrawDocController.class);

    private static final String ENTITY_NAME = "bctBackendRequestWithdrawDoc";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RequestWithdrawDocService requestWithdrawDocService;

    private final RequestWithdrawDocRepository requestWithdrawDocRepository;

    private final IRequestWithdrawDocCustomService requestWithdrawDocCustomService;

    public RequestWithdrawDocController(
        RequestWithdrawDocService requestWithdrawDocService,
        RequestWithdrawDocRepository requestWithdrawDocRepository,
        IRequestWithdrawDocCustomService requestWithdrawDocCustomService
    ) {
        this.requestWithdrawDocService = requestWithdrawDocService;
        this.requestWithdrawDocRepository = requestWithdrawDocRepository;
        this.requestWithdrawDocCustomService = requestWithdrawDocCustomService;
    }

    /**
     * {@code GET  /request-withdraw-docs} : get all the requestWithdrawDocs.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of requestWithdrawDocs in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllRequestWithdrawDocs(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of RequestWithdrawDocs");
        Page<RequestWithdrawDocDTO> page = requestWithdrawDocService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /request-withdraw-docs/:id} : get the "id" requestWithdrawDoc.
     *
     * @param id the id of the requestWithdrawDocDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the requestWithdrawDocDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getRequestWithdrawDoc(@PathVariable("id") UUID id) {
        log.debug("REST request to get RequestWithdrawDoc : {}", id);
        Optional<RequestWithdrawDocDTO> requestWithdrawDocDTO = requestWithdrawDocService.findOne(id);
        return ResponseEntity.ok().body(requestWithdrawDocDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(requestWithdrawDocDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocumentId(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to get getAllByDocumentId(documentId: {}): ", documentId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.requestWithdrawDocCustomService.getAllByDocumentId(documentId)));
    }


    @GetMapping("/latest/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getLatestByDocumentId(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to get getLatestByDocumentId(documentId: {}): ", documentId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.requestWithdrawDocCustomService.getLatestByDocumentId(documentId)));
    }

}
