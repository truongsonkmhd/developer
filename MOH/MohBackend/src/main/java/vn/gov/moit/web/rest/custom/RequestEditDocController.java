package vn.gov.moit.web.rest.custom;

import com.fasterxml.jackson.core.JsonProcessingException;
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
import vn.gov.moit.repository.RequestEditDocRepository;
import vn.gov.moit.service.RequestEditDocService;
import vn.gov.moit.service.custom.IRequestEditDocCustomService;
import vn.gov.moit.service.dto.RequestEditDocDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.RequestEditDoc}.
 */
@RestController
@RequestMapping("/api/request-edit-docs")
public class RequestEditDocController {

    private final Logger log = LoggerFactory.getLogger(RequestEditDocController.class);

    private static final String ENTITY_NAME = "bctBackendRequestEditDoc";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RequestEditDocService requestEditDocService;

    private final RequestEditDocRepository requestEditDocRepository;

    private final IRequestEditDocCustomService requestEditDocCustomService;

    public RequestEditDocController(RequestEditDocService requestEditDocService, RequestEditDocRepository requestEditDocRepository, IRequestEditDocCustomService requestEditDocCustomService) {
        this.requestEditDocService = requestEditDocService;
        this.requestEditDocRepository = requestEditDocRepository;
        this.requestEditDocCustomService = requestEditDocCustomService;
    }

    /**
     * {@code GET  /request-edit-docs} : get all the requestEditDocs.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of requestEditDocs in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllRequestEditDocs(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of RequestEditDocs");
        Page<RequestEditDocDTO> page = requestEditDocService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /request-edit-docs/:id} : get the "id" requestEditDoc.
     *
     * @param id the id of the requestEditDocDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the requestEditDocDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getRequestEditDoc(@PathVariable("id") UUID id) {
        log.debug("REST request to get RequestEditDoc : {}", id);
        Optional<RequestEditDocDTO> requestEditDocDTO = requestEditDocService.findOne(id);
        return ResponseEntity.ok().body(requestEditDocDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(requestEditDocDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocumentId(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to get getAllByDocumentId(documentId: {}) :", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.requestEditDocCustomService.getAllByDocumentId(documentId)));
    }

    @GetMapping("/latest/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getLatestByDocumentId(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to get getLatestByDocumentId(documentId: {}) :", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.requestEditDocCustomService.getLatestByDocumentId(documentId)));
    }

    @GetMapping("/file-change/{fileChangeId}/by-request-edit-doc/{reqEditDocId}")
    public ResponseEntity<IResponseMessage> getFileChangeByFileChangeIdAndReqEditDocId(@PathVariable("fileChangeId") UUID fileChangeId,
                                                                                       @PathVariable("reqEditDocId") UUID reqEditDocId) throws JsonProcessingException {
        log.debug("REST request to get getFileChangeByFileChangeIdAndReqEditDocId(fileChangeId: {}, reqEditDocId: {}) :", fileChangeId, reqEditDocId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.requestEditDocCustomService.getFileBase64ByFileChangeIdAndReqEditDocId(fileChangeId, reqEditDocId)));
    }

    @PostMapping("/create")
    public ResponseEntity<IResponseMessage> save(@RequestBody() RequestEditDocDTO requestEditDocDTO){
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.requestEditDocService.save(requestEditDocDTO)));
    }
}
