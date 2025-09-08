package vn.gov.moit.web.rest.custom;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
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
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;
import vn.gov.moit.repository.DocumentPaymentHistoryRepository;
import vn.gov.moit.service.DocumentPaymentHistoryService;
import vn.gov.moit.service.custom.IDocumentPaymentHistoryCustomService;
import vn.gov.moit.service.custom.impl.DocumentPaymentHistoryCustomServiceImpl;
import vn.gov.moit.service.dto.DocumentPaymentHistoryDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentPaymentHistory}.
 */
@RestController
@RequestMapping("/api/document-payment-histories")
public class DocumentPaymentHistoryController {

    private final Logger log = LoggerFactory.getLogger(DocumentPaymentHistoryController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentPaymentHistory";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentPaymentHistoryService documentPaymentHistoryService;

    private final DocumentPaymentHistoryRepository documentPaymentHistoryRepository;

    private final IDocumentPaymentHistoryCustomService documentPaymentHistoryCustomService;

    public DocumentPaymentHistoryController(
        DocumentPaymentHistoryService documentPaymentHistoryService,
        DocumentPaymentHistoryRepository documentPaymentHistoryRepository,
        IDocumentPaymentHistoryCustomService documentPaymentHistoryCustomService
    ) {
        this.documentPaymentHistoryService = documentPaymentHistoryService;
        this.documentPaymentHistoryRepository = documentPaymentHistoryRepository;
        this.documentPaymentHistoryCustomService = documentPaymentHistoryCustomService;
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId) {
        log.debug("REST request to save getAllByDocument : {}", documentId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentPaymentHistoryCustomService.getAllByDocument(documentId)));
    }
}
