package vn.gov.moit.web.rest.custom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.DocumentAttachmentRepository;
import vn.gov.moit.service.DocumentAttachmentService;
import vn.gov.moit.service.custom.IDocumentAttachmentCustomService;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.HttpHeaderUtil;
import vn.gov.moit.util.PdfUtil;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/document-attachments")
public class DocumentAttachmentController {

    private final Logger log = LoggerFactory.getLogger(DocumentAttachmentController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentAttachment";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentAttachmentService documentAttachmentService;

    private final DocumentAttachmentRepository documentAttachmentRepository;

    private final IDocumentAttachmentCustomService documentAttachmentCustomService;

    public DocumentAttachmentController(
        DocumentAttachmentService documentAttachmentService,
        DocumentAttachmentRepository documentAttachmentRepository,
        IDocumentAttachmentCustomService documentAttachmentCustomService
    ) {
        this.documentAttachmentService = documentAttachmentService;
        this.documentAttachmentRepository = documentAttachmentRepository;
        this.documentAttachmentCustomService = documentAttachmentCustomService;
    }

    /**
     * {@code GET  /document-attachments} : get all the documentAttachments.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentAttachments in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentAttachments(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of DocumentAttachments");
        Page<DocumentAttachmentDTO> page = documentAttachmentService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /document-attachments/:id} : get the "id" documentAttachment.
     *
     * @param id the id of the documentAttachmentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentAttachmentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentAttachment(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentAttachment : {}", id);
        Optional<DocumentAttachmentDTO> documentAttachmentDTO = documentAttachmentService.findOne(id);
        return ResponseEntity.ok().body(documentAttachmentDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(documentAttachmentDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to get getAllByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentAttachmentCustomService.getAllByDocument(documentId)));
    }

    @GetMapping("/view-file/{id}")
    public ResponseEntity<?> viewFile(@PathVariable("id") UUID id){
        log.debug("REST request to get viewFile(documentId: {}) : ", id);

        FileCustomDto fileCustomDto = this.documentAttachmentCustomService.getFileById(id);

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileCustomDto.getFileName());
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");

        return ResponseEntity.ok()
            .headers(header)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(resource);
    }


}
