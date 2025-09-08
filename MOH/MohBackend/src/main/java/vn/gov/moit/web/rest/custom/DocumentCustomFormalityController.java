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
import vn.gov.moit.repository.DocumentCustomFormalityRepository;
import vn.gov.moit.service.DocumentCustomFormalityService;
import vn.gov.moit.service.custom.IDocumentCustomFormalityCustomService;
import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentCustomFormality}.
 */
@RestController
@RequestMapping("/api/document-custom-formalities")
public class DocumentCustomFormalityController {

    private final Logger log = LoggerFactory.getLogger(DocumentCustomFormalityController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentCustomFormality";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentCustomFormalityService documentCustomFormalityService;

    private final DocumentCustomFormalityRepository documentCustomFormalityRepository;

    private final IDocumentCustomFormalityCustomService documentCustomFormalityCustomService;



    public DocumentCustomFormalityController(
        DocumentCustomFormalityService documentCustomFormalityService,
        DocumentCustomFormalityRepository documentCustomFormalityRepository,
        IDocumentCustomFormalityCustomService documentCustomFormalityCustomService
    ) {
        this.documentCustomFormalityService = documentCustomFormalityService;
        this.documentCustomFormalityRepository = documentCustomFormalityRepository;
        this.documentCustomFormalityCustomService = documentCustomFormalityCustomService;
    }

    /**
     * {@code GET  /document-custom-formalities} : get all the documentCustomFormalities.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentCustomFormalities in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentCustomFormalities(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of DocumentCustomFormalities");
        Page<DocumentCustomFormalityDTO> page = documentCustomFormalityService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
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

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getListDocumentCustomFormalities(
    ) {
        log.debug("REST request to get a page of DocumentCustomFormalities");
        List<DocumentCustomFormalityDTO> list = documentCustomFormalityService.getAll();
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(list));
    }
}
