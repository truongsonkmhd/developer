package vn.gov.moit.web.rest.custom.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.DocumentVehicleRepository;
import vn.gov.moit.service.DocumentVehicleService;
import vn.gov.moit.service.custom.IDocumentVehicleCustomService;
import vn.gov.moit.service.dto.DocumentVehicleDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentVehicle}.
 */
@RestController
@RequestMapping("/api/ws/document-vehicles")
public class DocumentVehicleWebServiceController {

    private final Logger log = LoggerFactory.getLogger(DocumentVehicleWebServiceController.class);

    private static final String ENTITY_NAME = "bctBackendDocumentVehicle";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentVehicleService documentVehicleService;

    private final DocumentVehicleRepository documentVehicleRepository;

    private final IDocumentVehicleCustomService documentVehicleCustomService;

    public DocumentVehicleWebServiceController(DocumentVehicleService documentVehicleService, DocumentVehicleRepository documentVehicleRepository, IDocumentVehicleCustomService documentVehicleCustomService) {
        this.documentVehicleService = documentVehicleService;
        this.documentVehicleRepository = documentVehicleRepository;
        this.documentVehicleCustomService = documentVehicleCustomService;
    }

    /**
     * {@code GET  /document-vehicles} : get all the documentVehicles.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documentVehicles in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocumentVehicles(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of DocumentVehicles");
        Page<DocumentVehicleDTO> page = documentVehicleService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /document-vehicles/:id} : get the "id" documentVehicle.
     *
     * @param id the id of the documentVehicleDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentVehicleDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocumentVehicle(@PathVariable("id") UUID id) {
        log.debug("REST request to get DocumentVehicle : {}", id);
        Optional<DocumentVehicleDTO> documentVehicleDTO = documentVehicleService.findOne(id);
        return ResponseEntity.ok().body(documentVehicleDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(documentVehicleDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllByDocument(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to delete getAllByDocument(documentId: {}) : ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentVehicleCustomService.getAllByDocument(documentId)));
    }
}
