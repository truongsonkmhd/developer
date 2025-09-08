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
@RequestMapping("/api/public/addresses")
public class AddressPublicController {

    private final Logger log = LoggerFactory.getLogger(AddressPublicController.class);

    private static final String ENTITY_NAME = "bctBackendAddress-Province-District-Ward";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final IAddressCustomService addressCustomService;

    public AddressPublicController(IAddressCustomService addressCustomService){
        this.addressCustomService = addressCustomService;
    }

    @PostMapping("/province/search")
    public ResponseEntity<IResponseMessage> searchProvince(@RequestBody @Valid AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to post searchProvince(addressSearchDto: {}) :", addressSearchDto);
        return ResponseEntity.ok().body(this.addressCustomService.searchProvince(addressSearchDto, pageable));
    }

    @PostMapping("/district/search")
    public ResponseEntity<IResponseMessage> searchDistrict(@RequestParam(value = "provinceId", required = false) UUID provinceId,
                                                           @RequestBody @Valid AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to post searchDistrict(provinceId: {}, addressSearchDto: {}) :", provinceId, addressSearchDto);
        return ResponseEntity.ok().body(this.addressCustomService.searchDistrict(provinceId, addressSearchDto, pageable));
    }

    @PostMapping("/ward/search")
    public ResponseEntity<IResponseMessage> searchWard(@RequestParam(value = "provinceId", required = false) UUID provinceId,
                                                       @RequestParam(value = "districtId", required = false) UUID districtId,
                                                       @RequestBody @Valid AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to post searchWard(provinceId: {}, districtId: {}, addressSearchDto: {}) :", provinceId, districtId, addressSearchDto);
        return ResponseEntity.ok().body(this.addressCustomService.searchWard(provinceId, districtId, addressSearchDto, pageable));
    }
}
