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
import vn.gov.moit.repository.DocumentBorderGateRepository;
import vn.gov.moit.service.DocumentBorderGateService;
import vn.gov.moit.service.custom.IDocumentBorderGateCustomService;
import vn.gov.moit.service.dto.DocumentBorderGateDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentBorderGate}.
 */
@RestController
@RequestMapping("/api/document-border-gates")
public class DocumentBorderGateController {

    private final Logger log = LoggerFactory.getLogger(DocumentBorderGateController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentBorderGate";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentBorderGateService documentBorderGateService;

    private final DocumentBorderGateRepository documentBorderGateRepository;

    private final IDocumentBorderGateCustomService documentBorderGateCustomService;

    public DocumentBorderGateController(
        DocumentBorderGateService documentBorderGateService,
        DocumentBorderGateRepository documentBorderGateRepository,
        IDocumentBorderGateCustomService documentBorderGateCustomService
    ) {
        this.documentBorderGateService = documentBorderGateService;
        this.documentBorderGateRepository = documentBorderGateRepository;
        this.documentBorderGateCustomService = documentBorderGateCustomService;
    }

    /**
     * {@code GET  /document-border-gates} : get all the documentBorderGates.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentBorderGates in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentBorderGates(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of DocumentBorderGates");
        Page<DocumentBorderGateDTO> page = documentBorderGateService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /document-border-gates/:id} : get the "id" documentBorderGate.
     *
     * @param id the id of the documentBorderGateDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentBorderGateDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentBorderGate(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentBorderGate : {}", id);
        Optional<DocumentBorderGateDTO> documentBorderGateDTO = documentBorderGateService.findOne(id);
        return ResponseEntity.ok().body(documentBorderGateDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(documentBorderGateDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to delete getAllByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentBorderGateCustomService.getAllByDocument(documentId)));
    }
}
