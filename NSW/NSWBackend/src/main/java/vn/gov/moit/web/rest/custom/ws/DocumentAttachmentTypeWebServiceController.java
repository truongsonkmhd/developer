package vn.gov.moit.web.rest.custom.ws;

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
import vn.gov.moit.repository.DocumentAttachmentTypeRepository;
import vn.gov.moit.service.DocumentAttachmentTypeService;
import vn.gov.moit.service.custom.IDocumentAttachmentTypeCustomService;
import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentAttachmentType}.
 */
@RestController
@RequestMapping("/api/ws/document-attachment-types")
public class DocumentAttachmentTypeWebServiceController {

    private final Logger log = LoggerFactory.getLogger(DocumentAttachmentTypeWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentAttachmentType";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentAttachmentTypeService documentAttachmentTypeService;

    private final DocumentAttachmentTypeRepository documentAttachmentTypeRepository;

    private final IDocumentAttachmentTypeCustomService documentAttachmentTypeCustomService;

    public DocumentAttachmentTypeWebServiceController(
        DocumentAttachmentTypeService documentAttachmentTypeService,
        DocumentAttachmentTypeRepository documentAttachmentTypeRepository,
        IDocumentAttachmentTypeCustomService documentAttachmentTypeCustomService
    ) {
        this.documentAttachmentTypeService = documentAttachmentTypeService;
        this.documentAttachmentTypeRepository = documentAttachmentTypeRepository;
        this.documentAttachmentTypeCustomService = documentAttachmentTypeCustomService;
    }

    /**
     * {@code GET  /document-attachment-types} : get all the documentAttachmentTypes.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentAttachmentTypes in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentAttachmentTypes(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of DocumentAttachmentTypes");
        Page<DocumentAttachmentTypeDTO> page = documentAttachmentTypeService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /document-attachment-types/:id} : get the "id" documentAttachmentType.
     *
     * @param id the id of the documentAttachmentTypeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentAttachmentTypeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentAttachmentType(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentAttachmentType : {}", id);
        Optional<DocumentAttachmentTypeDTO> documentAttachmentTypeDTO = documentAttachmentTypeService.findOne(id);
        return ResponseEntity.ok().body(documentAttachmentTypeDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(documentAttachmentTypeDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/by-code")
    public ResponseEntity<IResponseMessage> getByCode(@RequestParam(value = "code") String code){
        log.debug("getByCode(code: {}): ", code);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentAttachmentTypeCustomService.getByCode(code)));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("getAll()");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentAttachmentTypeCustomService.getAll()));
    }
}
