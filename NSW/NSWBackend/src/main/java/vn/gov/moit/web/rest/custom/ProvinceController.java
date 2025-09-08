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
import vn.gov.moit.repository.ProvinceRepository;
import vn.gov.moit.service.ProvinceService;
import vn.gov.moit.service.custom.IProvinceCustomService;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.custom.request.search.ProvinceSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Province}.
 */
@RestController
@RequestMapping("/api/provinces")
public class ProvinceController {

    private final Logger log = LoggerFactory.getLogger(ProvinceController.class);

    private static final String ENTITY_NAME = "bctBackendProvince";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProvinceService provinceService;

    private final ProvinceRepository provinceRepository;
    private final IProvinceCustomService provinceCustomService;

    public ProvinceController(ProvinceService provinceService, ProvinceRepository provinceRepository, IProvinceCustomService provinceCustomService) {
        this.provinceService = provinceService;
        this.provinceRepository = provinceRepository;
        this.provinceCustomService = provinceCustomService;
    }

    /**
     * {@code GET  /provinces} : get all the provinces.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of provinces in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllProvinces(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Provinces");
        Page<ProvinceDTO> page = provinceService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /provinces/:id} : get the "id" province.
     *
     * @param id the id of the provinceDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the provinceDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getProvince(@PathVariable("id") UUID id) {
        log.debug("REST request to get Province : {}", id);
        Optional<ProvinceDTO> provinceDTO = provinceService.findOne(id);
        return ResponseEntity.ok().body(provinceDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(provinceDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> searchProvince(@RequestBody ProvinceSearchDto provinceSearchDto, Pageable pageable){
        log.debug("REST request to get searchProvince(provinceSearchDto: {}, pageable: {}) : ", provinceSearchDto, pageable);
        return ResponseEntity.ok().body(this.provinceCustomService.search(provinceSearchDto, pageable));
    }

    @GetMapping("/category")
    public ResponseEntity<IResponseMessage> getCategory(){
        log.debug("REST request to get category province");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.provinceCustomService.category()));
    }
}
