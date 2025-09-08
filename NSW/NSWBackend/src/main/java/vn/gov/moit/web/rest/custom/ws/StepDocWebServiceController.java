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
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.StepDocRepository;
import vn.gov.moit.service.StepDocService;
import vn.gov.moit.service.custom.IStepDocCustomService;
import vn.gov.moit.service.dto.StepDocDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/ws/step-docs")
public class StepDocWebServiceController {

    private final Logger log = LoggerFactory.getLogger(StepDocWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendStepDoc";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StepDocService stepDocService;

    private final StepDocRepository stepDocRepository;

    private final IStepDocCustomService stepDocCustomService;

    public StepDocWebServiceController(StepDocService stepDocService, StepDocRepository stepDocRepository, IStepDocCustomService stepDocCustomService) {
        this.stepDocService = stepDocService;
        this.stepDocRepository = stepDocRepository;
        this.stepDocCustomService = stepDocCustomService;
    }

    @GetMapping("/current-step-doc/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getCurrentStepDocByDocument(@PathVariable("documentId") UUID documentId,
                                                                        @RequestParam(value = "loaiQuyTrinh", required = false)LoaiQuyTrinhEnum loaiQuyTrinh){
        log.debug("REST request to get getCurrentStepDocByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.stepDocCustomService.getCurrentStepDocOfDocumentAndLoaiQuyTrinh(documentId, loaiQuyTrinh)));
    }
}
