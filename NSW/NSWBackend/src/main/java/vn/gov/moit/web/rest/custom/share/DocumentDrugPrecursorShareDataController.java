package vn.gov.moit.web.rest.custom.share;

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
import vn.gov.moit.domain.DocumentDrugPrecursor;
import vn.gov.moit.repository.DocumentDrugPrecursorRepository;
import vn.gov.moit.service.DocumentDrugPrecursorService;
import vn.gov.moit.service.custom.IDocumentDrugPrecursorCustomService;
import vn.gov.moit.service.dto.DocumentDrugPrecursorDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link DocumentDrugPrecursor}.
 */
@RestController
@RequestMapping("/api/share-data/document-drug-precursors")
public class DocumentDrugPrecursorShareDataController {

    private final Logger log = LoggerFactory.getLogger(DocumentDrugPrecursorShareDataController.class);

    private static final String ENTITY_NAME = "bctBackendDrugPrecursor";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentDrugPrecursorService drugPrecursorService;

    private final DocumentDrugPrecursorRepository drugPrecursorRepository;

    private final IDocumentDrugPrecursorCustomService drugPrecursorCustomService;

    public DocumentDrugPrecursorShareDataController(DocumentDrugPrecursorService drugPrecursorService, DocumentDrugPrecursorRepository drugPrecursorRepository, IDocumentDrugPrecursorCustomService drugPrecursorCustomService) {
        this.drugPrecursorService = drugPrecursorService;
        this.drugPrecursorRepository = drugPrecursorRepository;
        this.drugPrecursorCustomService = drugPrecursorCustomService;
    }

    /**
     * {@code GET  /drug-precursors/:id} : get the "id" drugPrecursor.
     *
     * @param id the id of the drugPrecursorDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the drugPrecursorDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDrugPrecursor(@PathVariable("id") UUID id) {
        log.debug("REST request to get DrugPrecursor : {}", id);
        Optional<DocumentDrugPrecursorDTO> drugPrecursorDTO = drugPrecursorService.findOne(id);
        return ResponseEntity.ok().body(drugPrecursorDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(drugPrecursorDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to delete getAllByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.drugPrecursorCustomService.getAllByDocument(documentId)));
    }
}
