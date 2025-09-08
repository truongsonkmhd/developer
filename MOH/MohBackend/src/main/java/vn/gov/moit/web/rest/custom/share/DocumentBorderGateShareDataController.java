package vn.gov.moit.web.rest.custom.share;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
@RequestMapping("/api/share-data/document-border-gates")
public class DocumentBorderGateShareDataController {

    private final Logger log = LoggerFactory.getLogger(DocumentBorderGateShareDataController.class);

    private static final String ENTITY_NAME = "DocumentBorderGateShareDataController";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentBorderGateService documentBorderGateService;

    private final DocumentBorderGateRepository documentBorderGateRepository;

    private final IDocumentBorderGateCustomService documentBorderGateCustomService;

    public DocumentBorderGateShareDataController(
        DocumentBorderGateService documentBorderGateService,
        DocumentBorderGateRepository documentBorderGateRepository,
        IDocumentBorderGateCustomService documentBorderGateCustomService
    ) {
        this.documentBorderGateService = documentBorderGateService;
        this.documentBorderGateRepository = documentBorderGateRepository;
        this.documentBorderGateCustomService = documentBorderGateCustomService;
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
