package vn.gov.moit.web.rest.custom;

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
import vn.gov.moit.repository.SignatureInformationRepository;
import vn.gov.moit.service.SignatureInformationService;
import vn.gov.moit.service.custom.ISignatureInformationCustomService;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.SignatureInformation}.
 */
@RestController
@RequestMapping("/api/signature-informations")
public class SignatureInformationController {

    private final Logger log = LoggerFactory.getLogger(SignatureInformationController.class);

    private static final String ENTITY_NAME = "bctBackendSignatureInformation";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SignatureInformationService signatureInformationService;

    private final SignatureInformationRepository signatureInformationRepository;

    private final ISignatureInformationCustomService signatureInformationCustomService;

    public SignatureInformationController(
        SignatureInformationService signatureInformationService,
        SignatureInformationRepository signatureInformationRepository,
        ISignatureInformationCustomService signatureInformationCustomService
    ) {
        this.signatureInformationService = signatureInformationService;
        this.signatureInformationRepository = signatureInformationRepository;
        this.signatureInformationCustomService = signatureInformationCustomService;
    }

    @GetMapping("/by-current-user")
    public ResponseEntity<IResponseMessage> getByCurrentUser(){
        log.debug("REST request to get getByCurrentUser(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.signatureInformationCustomService.getByCurrentUser()));
    }
}
