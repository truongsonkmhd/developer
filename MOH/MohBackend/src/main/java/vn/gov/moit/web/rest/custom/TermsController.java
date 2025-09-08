package vn.gov.moit.web.rest.custom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.gov.moit.service.custom.ITermsCustomService;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Terms}.
 */
@RestController
@RequestMapping("/api/terms")
public class TermsController {

    private final Logger log = LoggerFactory.getLogger(TermsController.class);

    private static final String ENTITY_NAME = "bctBackendTerms";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ITermsCustomService termsCustomService;

    public TermsController(ITermsCustomService termsCustomService) {
        this.termsCustomService = termsCustomService;
    }


    @GetMapping("/apply-nsw")
    public ResponseEntity<IResponseMessage> getTermApplyNsw(){
        log.debug("REST request to save Terms(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.termsCustomService.getApplyNSW()));
    }
}
