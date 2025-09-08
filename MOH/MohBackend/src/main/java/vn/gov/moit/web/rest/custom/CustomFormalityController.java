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
import vn.gov.moit.repository.CustomFormalityRepository;
import vn.gov.moit.service.CustomFormalityService;
import vn.gov.moit.service.dto.CustomFormalityDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/custom-formalities")
public class CustomFormalityController {

    private final Logger log = LoggerFactory.getLogger(CustomFormalityController.class);

    private static final String ENTITY_NAME = "bctBackendCustomFormality";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CustomFormalityService customFormalityService;

    private final CustomFormalityRepository customFormalityRepository;

    public CustomFormalityController(CustomFormalityService customFormalityService, CustomFormalityRepository customFormalityRepository) {
        this.customFormalityService = customFormalityService;
        this.customFormalityRepository = customFormalityRepository;
    }

    /**
     * {@code GET  /custom-formalities} : get all the customFormalities.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of customFormalities in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllCustomFormalities(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of CustomFormalities");
        Page<CustomFormalityDTO> page = customFormalityService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /custom-formalities/:id} : get the "id" customFormality.
     *
     * @param id the id of the customFormalityDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the customFormalityDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getCustomFormality(@PathVariable("id") UUID id) {
        log.debug("REST request to get CustomFormality : {}", id);
        Optional<CustomFormalityDTO> customFormalityDTO = customFormalityService.findOne(id);
        return ResponseEntity.ok().body(customFormalityDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(customFormalityDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getListCustomFormalities(
    ) {
        log.debug("REST request to get a page of CustomFormalities");
        List<CustomFormalityDTO> list = customFormalityService.getAll();
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(list));
    }

}
