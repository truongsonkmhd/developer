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
import vn.gov.moit.repository.DocumentCustomFormalityRepository;
import vn.gov.moit.service.DocumentCustomFormalityService;
import vn.gov.moit.service.custom.IDocumentCustomFormalityCustomService;
import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentCustomFormality}.
 */
@RestController
@RequestMapping("/api/share-data/document-custom-formalities")
public class DocumentCustomFormalityShareDataController {

    private final Logger log = LoggerFactory.getLogger(DocumentCustomFormalityShareDataController.class);

    private static final String ENTITY_NAME = "DocumentCustomFormalityShareDataController";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentCustomFormalityService documentCustomFormalityService;

    private final DocumentCustomFormalityRepository documentCustomFormalityRepository;

    private final IDocumentCustomFormalityCustomService documentCustomFormalityCustomService;



    public DocumentCustomFormalityShareDataController(
        DocumentCustomFormalityService documentCustomFormalityService,
        DocumentCustomFormalityRepository documentCustomFormalityRepository,
        IDocumentCustomFormalityCustomService documentCustomFormalityCustomService
    ) {
        this.documentCustomFormalityService = documentCustomFormalityService;
        this.documentCustomFormalityRepository = documentCustomFormalityRepository;
        this.documentCustomFormalityCustomService = documentCustomFormalityCustomService;
    }

    /**
     * {@code GET  /document-custom-formalities/:id} : get the "id" documentCustomFormality.
     *
     * @param id the id of the documentCustomFormalityDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentCustomFormalityDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentCustomFormality(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentCustomFormality : {}", id);
        Optional<DocumentCustomFormalityDTO> documentCustomFormalityDTO = documentCustomFormalityService.findOne(id);
        return ResponseEntity.ok().body(documentCustomFormalityDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(documentCustomFormalityDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to delete getAllByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentCustomFormalityCustomService.getAllByDocument(documentId)));
    }
}
