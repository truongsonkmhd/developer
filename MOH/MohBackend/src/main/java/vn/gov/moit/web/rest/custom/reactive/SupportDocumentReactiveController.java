package vn.gov.moit.web.rest.custom.reactive;

import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.gov.moit.service.custom.reactive.ISupportDocumentReactiveService;
import vn.gov.moit.service.dto.custom.response.reactive.SupportDocumentPdfReactiveResDto;

/**
 * REST controller for managing {@link vn.gov.moit.domain.SupportDocument}.
 */
@RestController
@RequestMapping("/api/reactive/support-documents")
public class SupportDocumentReactiveController {

    private final Logger log = LoggerFactory.getLogger(SupportDocumentReactiveController.class);

    private static final String ENTITY_NAME = "bctBackendSupportDocument";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ISupportDocumentReactiveService supportDocumentReactiveService;

    public SupportDocumentReactiveController(ISupportDocumentReactiveService supportDocumentReactiveService) {
        this.supportDocumentReactiveService = supportDocumentReactiveService;
    }

    @PostMapping(value = "/pdf/base64-data/by-documentIds", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<SupportDocumentPdfReactiveResDto> getSupportDocumentPdfByDocuments(@RequestBody List<UUID> documentIds) {
        log.debug("REST request to get getSupportDocumentPdfByDocuments(ids: {}) :", documentIds);
        return this.supportDocumentReactiveService.getAllPdfSupportDocumentPdfByDocumentIds(documentIds)
            .doOnError(error -> log.error("Error processing reactive request: ", error))
            .onErrorResume(error -> {
                log.error("Error in reactive stream: ", error);
                return Flux.empty();
            });
    }
}
