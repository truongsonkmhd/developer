package vn.gov.moit.web.rest.custom.adminSystem;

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
import vn.gov.moit.repository.SignatureInformationRepository;
import vn.gov.moit.service.SignatureInformationService;
import vn.gov.moit.service.custom.ISignatureInformationCustomService;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing {@link vn.gov.moit.domain.SignatureInformation}.
 */
@RestController
@RequestMapping("/api/admin-system/signature-informations")
public class SignatureInformationAdminController {

    private final Logger log = LoggerFactory.getLogger(SignatureInformationAdminController.class);

    private static final String ENTITY_NAME = "bctBackendSignatureInformation";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SignatureInformationService signatureInformationService;

    private final SignatureInformationRepository signatureInformationRepository;

    private final ISignatureInformationCustomService signatureInformationCustomService;

    public SignatureInformationAdminController(
        SignatureInformationService signatureInformationService,
        SignatureInformationRepository signatureInformationRepository,
        ISignatureInformationCustomService signatureInformationCustomService
    ) {
        this.signatureInformationService = signatureInformationService;
        this.signatureInformationRepository = signatureInformationRepository;
        this.signatureInformationCustomService = signatureInformationCustomService;
    }

    /**
     * {@code POST  /signature-informations} : Create a new signatureInformation.
     *
     * @param signatureInformationDTO the signatureInformationDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new signatureInformationDTO, or with status {@code 400 (Bad Request)} if the signatureInformation has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createSignatureInformation(@RequestBody SignatureInformationDTO signatureInformationDTO)
        throws URISyntaxException {
        log.debug("REST request to save SignatureInformation : {}", signatureInformationDTO);
        if (signatureInformationDTO.getId() != null) {
            throw new BadRequestAlertException("A new signatureInformation cannot already have an ID", ENTITY_NAME, "idexists");
        }
//        signatureInformationDTO = signatureInformationService.save(signatureInformationDTO);
        signatureInformationDTO = this.signatureInformationCustomService.save(signatureInformationDTO);
        return ResponseEntity.created(new URI("/api/signature-informations/" + signatureInformationDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, signatureInformationDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(signatureInformationDTO));
    }

    /**
     * {@code PUT  /signature-informations/:id} : Updates an existing signatureInformation.
     *
     * @param id the id of the signatureInformationDTO to save.
     * @param signatureInformationDTO the signatureInformationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated signatureInformationDTO,
     * or with status {@code 400 (Bad Request)} if the signatureInformationDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the signatureInformationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateSignatureInformation(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody SignatureInformationDTO signatureInformationDTO
    ) throws URISyntaxException {
        log.debug("REST request to update SignatureInformation : {}, {}", id, signatureInformationDTO);
        if (signatureInformationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, signatureInformationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!signatureInformationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

//        signatureInformationDTO = signatureInformationService.update(signatureInformationDTO);
        signatureInformationDTO = this.signatureInformationCustomService.save(signatureInformationDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, signatureInformationDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(signatureInformationDTO));
    }

    /**
     * {@code PATCH  /signature-informations/:id} : Partial updates given fields of an existing signatureInformation, field will ignore if it is null
     *
     * @param id the id of the signatureInformationDTO to save.
     * @param signatureInformationDTO the signatureInformationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated signatureInformationDTO,
     * or with status {@code 400 (Bad Request)} if the signatureInformationDTO is not valid,
     * or with status {@code 404 (Not Found)} if the signatureInformationDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the signatureInformationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateSignatureInformation(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody SignatureInformationDTO signatureInformationDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update SignatureInformation partially : {}, {}", id, signatureInformationDTO);
        if (signatureInformationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, signatureInformationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!signatureInformationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SignatureInformationDTO> result = signatureInformationService.partialUpdate(signatureInformationDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, signatureInformationDTO.getId().toString()))
            .body(result.isPresent() ?
                SuccessResponseMessage.UpdatedSuccess(result.orElseThrow()) :
                ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /signature-informations} : get all the signatureInformations.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of signatureInformations in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllSignatureInformations(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get a page of SignatureInformations");
        Page<SignatureInformationDTO> page = signatureInformationService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /signature-informations/:id} : get the "id" signatureInformation.
     *
     * @param id the id of the signatureInformationDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the signatureInformationDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getSignatureInformation(@PathVariable("id") UUID id) {
        log.debug("REST request to get SignatureInformation : {}", id);
        Optional<SignatureInformationDTO> signatureInformationDTO = signatureInformationService.findOne(id);
        return ResponseEntity.ok().body(signatureInformationDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(signatureInformationDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /signature-informations/:id} : delete the "id" signatureInformation.
     *
     * @param id the id of the signatureInformationDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteSignatureInformation(@PathVariable("id") UUID id) {
        log.debug("REST request to delete SignatureInformation : {}", id);
        signatureInformationService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<IResponseMessage> getByUser(@PathVariable("userId") UUID userId){
        log.debug("REST request to get getByUser(userId: {}): ", userId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.signatureInformationCustomService.getByUser(userId)));
    }
}
