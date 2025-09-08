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
import vn.gov.moit.repository.DocumentPaymentInfoRepository;
import vn.gov.moit.service.DocumentPaymentInfoService;
import vn.gov.moit.service.custom.IDocumentPaymentInfoCustomService;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentPaymentInfo}.
 */
@RestController
@RequestMapping("/api/document-payment-infos")
public class DocumentPaymentInfoController {

    private final Logger log = LoggerFactory.getLogger(DocumentPaymentInfoController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentPaymentInfo";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentPaymentInfoService documentPaymentInfoService;

    private final DocumentPaymentInfoRepository documentPaymentInfoRepository;

    private final IDocumentPaymentInfoCustomService documentPaymentInfoCustomService;

    public DocumentPaymentInfoController(
        DocumentPaymentInfoService documentPaymentInfoService,
        DocumentPaymentInfoRepository documentPaymentInfoRepository,
        IDocumentPaymentInfoCustomService documentPaymentInfoCustomService
    ) {
        this.documentPaymentInfoService = documentPaymentInfoService;
        this.documentPaymentInfoRepository = documentPaymentInfoRepository;
        this.documentPaymentInfoCustomService = documentPaymentInfoCustomService;
    }

    @GetMapping("/one/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getOneByDocument(@PathVariable("documentId") UUID documentId) {
        log.debug("REST request to save getOneByDocument : {}", documentId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentPaymentInfoCustomService.getOneByDocumentId(documentId)));
    }
}
