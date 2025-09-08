package vn.gov.moit.web.rest.custom;

import java.util.Optional;
import java.util.UUID;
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
import vn.gov.moit.repository.DocumentTypeRepository;
import vn.gov.moit.service.DocumentTypeService;
import vn.gov.moit.service.custom.IDocumentTypeCustomService;
import vn.gov.moit.service.dto.DocumentTypeDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentType}.
 */
@RestController
@RequestMapping("/api/document-types")
public class DocumentTypeController {

    private final Logger log = LoggerFactory.getLogger(DocumentTypeController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentType";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentTypeService documentTypeService;

    private final DocumentTypeRepository documentTypeRepository;

    private final IDocumentTypeCustomService documentTypeCustomService;

    public DocumentTypeController(
        DocumentTypeService documentTypeService,
        DocumentTypeRepository documentTypeRepository,
        IDocumentTypeCustomService documentTypeCustomService
    ) {
        this.documentTypeService = documentTypeService;
        this.documentTypeRepository = documentTypeRepository;
        this.documentTypeCustomService = documentTypeCustomService;
    }

    /**
     * {@code GET  /document-types} : get all the documentTypes.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentTypes in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentTypes(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of DocumentTypes");
        Page<DocumentTypeDTO> page = documentTypeService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /document-types/:id} : get the "id" documentType.
     *
     * @param id the id of the documentTypeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentTypeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentType(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentType : {}", id);
        Optional<DocumentTypeDTO> documentTypeDTO = documentTypeService.findOne(id);
        return ResponseEntity.ok()
            .body(
                documentTypeDTO.isPresent()
                    ? SuccessResponseMessage.LoadedSuccess(documentTypeDTO.orElse(null))
                    : ErrorResponseMessage.ItemNotFound()
            );
    }

    @GetMapping("/by-code")
    public ResponseEntity<IResponseMessage> getByCode(@RequestParam(value = "code") String code) {
        log.debug("REST request to get getByCode(code: {}) :", code);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentTypeCustomService.getByCode(code)));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(@RequestParam(value = "isDeleted", required = false) Boolean isDeleted) {
        log.debug("REST request to get getAll(isDeleted: {}) :", isDeleted);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentTypeCustomService.getAll(isDeleted)));
    }
}
