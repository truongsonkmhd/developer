package vn.gov.moit.web.rest.custom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.DistrictRepository;
import vn.gov.moit.service.DistrictService;
import vn.gov.moit.service.custom.IDistrictCustomService;
import vn.gov.moit.service.dto.DistrictDTO;
import vn.gov.moit.service.dto.custom.request.search.DistrictSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/districts")
public class DistrictController {

    private final Logger log = LoggerFactory.getLogger(DistrictController.class);

    private static final String ENTITY_NAME = "bctBackendDistrict";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DistrictService districtService;

    private final DistrictRepository districtRepository;

    private final IDistrictCustomService districtCustomService;

    public DistrictController(DistrictService districtService, DistrictRepository districtRepository, IDistrictCustomService districtCustomService) {
        this.districtService = districtService;
        this.districtRepository = districtRepository;
        this.districtCustomService = districtCustomService;
    }

    /**
     * {@code GET  /districts} : get all the districts.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of districts in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDistricts(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Districts");
        Page<DistrictDTO> page = districtService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /districts/:id} : get the "id" district.
     *
     * @param id the id of the districtDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the districtDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDistrict(@PathVariable("id") UUID id) {
        log.debug("REST request to get District : {}", id);
        Optional<DistrictDTO> districtDTO = districtService.findOne(id);
        return ResponseEntity.ok().body(districtDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(districtDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> searchDistrict(@RequestBody DistrictSearchDTO districtSearchDTO, Pageable pageable){
        log.debug("REST request to search District(districtSearchDTO : {}, pageable: {}) : ", districtSearchDTO, pageable);
        return ResponseEntity.ok().body(this.districtCustomService.search(districtSearchDTO, pageable));
    }

}
