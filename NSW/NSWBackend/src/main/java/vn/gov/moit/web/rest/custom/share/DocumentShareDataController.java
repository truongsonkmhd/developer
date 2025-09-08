package vn.gov.moit.web.rest.custom.share;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.service.DocumentService;
import vn.gov.moit.service.custom.IDocumentCustomService;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.request.search.DocumentSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/share-data/documents")
public class DocumentShareDataController {

    private final Logger log = LoggerFactory.getLogger(DocumentShareDataController.class);

    private static final String ENTITY_NAME = "DocumentShareDataController";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentService documentService;

    private final DocumentRepository documentRepository;

    private final IDocumentCustomService documentCustomService;

    public DocumentShareDataController(DocumentService documentService, DocumentRepository documentRepository, IDocumentCustomService documentCustomService){
        this.documentService = documentService;
        this.documentRepository = documentRepository;
        this.documentCustomService = documentCustomService;
    }

    /**
     * {@code GET  /documents/:id} : get the "id" document.
     *
     * @param id the id of the documentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocument(@PathVariable("id") UUID id) {
        log.debug("REST request to get Document : {}", id);
        Optional<DocumentDTO> documentDTO = documentService.findOne(id);
        return ResponseEntity.ok().body(documentDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(documentDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    // search danh sachs hồ sơ đã cấp phép (chưa bị thu hồi)
    @PostMapping("/search/document-licensed")
    public ResponseEntity<IResponseMessage> searchListDocumentLicensed(@RequestBody DocumentSearchDto documentSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchListDocumentLicensed(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok().body(this.documentCustomService.searchDocumentLicensedShareData(documentSearchDto, pageable, explainFields));
    }

    // search all danh sachs hồ sơ đã cấp phép (chưa bị thu hồi)
    @PostMapping("/search-all/document-licensed")
    public ResponseEntity<IResponseMessage> searchAllListDocumentLicensed(@RequestBody DocumentSearchDto documentSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAllListDocumentLicensed(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok().body(this.documentCustomService.searchAllDocumentLicensedShareData(documentSearchDto, pageable, explainFields));
    }

    // search danh sachs hồ sơ đã cấp phép (chưa bị thu hồi) và theo trạng thái in
    @PostMapping("/search/licensed-by-all-user")
    public ResponseEntity<IResponseMessage> searchAllListDocumentLicensedAllUser(@RequestParam Integer isExportedLicenseToPdfStr, @Valid @RequestBody DocumentSearchDto documentSearchDto, Pageable pageable, BindingResult bindingResult,
                                                                                 @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAllListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}, explainFields: {}): ", documentSearchDto, pageable, explainFields);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(this.documentCustomService.searchAllListDocumentLicensedAllUser(documentSearchDto, pageable, isExportedLicenseToPdfStr));
    }

    // search danh sachs chọn all hồ sơ đã cấp phép (chưa bị thu hồi) và theo trạng thái in
    @PostMapping("/search-list/licensed-by-all-user")
    public ResponseEntity<IResponseMessage> searchListAllDocumentLicensedAllUser(@RequestParam Integer isExportedLicenseToPdfStr, @Valid @RequestBody DocumentSearchDto documentSearchDto, BindingResult bindingResult,
                                                                                 @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAllListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}, explainFields: {}): ", documentSearchDto, explainFields);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(this.documentCustomService.searchListAllDocumentLicensedAllUser(documentSearchDto, isExportedLicenseToPdfStr));
    }
}
