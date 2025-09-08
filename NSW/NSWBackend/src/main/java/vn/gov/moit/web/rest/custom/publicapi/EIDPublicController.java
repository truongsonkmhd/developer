package vn.gov.moit.web.rest.custom.publicapi;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.IAddressCustomService;
import vn.gov.moit.service.dto.custom.request.statistic.AddressSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Province}.
 * REST controller for managing {@link vn.gov.moit.domain.District}.
 * REST controller for managing {@link vn.gov.moit.domain.Ward}.
 */
@RestController
@RequestMapping("/api/public/eid")
public class EIDPublicController {

    private final Logger log = LoggerFactory.getLogger(EIDPublicController.class);

    private static final String ENTITY_NAME = "bctBackendAddress-Province-District-Ward";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;


    public EIDPublicController(){
    }

    @GetMapping("/call-back")
    public ResponseEntity<String> callBackGET(){
        return ResponseEntity.ok("CALL BACK GET");
    }


    @PostMapping("/call-back")
    public ResponseEntity<String> callBackPOST(){
        return ResponseEntity.ok("CALL BACK GET");
    }
}
