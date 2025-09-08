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
import vn.gov.moit.repository.UserGroupRepository;
import vn.gov.moit.service.UserGroupService;
import vn.gov.moit.service.custom.IUserGroupCustomService;
import vn.gov.moit.service.dto.UserGroupDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserGroupDto;
import vn.gov.moit.service.dto.custom.request.search.UserGroupSearchDto;
import vn.gov.moit.service.dto.custom.response.UserGroupUpdateResponseDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.UserGroup}.
 */
@RestController
@RequestMapping("/api/admin-system/user-groups")
public class UserGroupAdminSystemController {

    private final Logger log = LoggerFactory.getLogger(UserGroupAdminSystemController.class);

    private static final String ENTITY_NAME = "bctBackendUserGroup";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserGroupService userGroupService;

    private final UserGroupRepository userGroupRepository;

    private final IUserGroupCustomService userGroupCustomService;

    public UserGroupAdminSystemController(UserGroupService userGroupService, UserGroupRepository userGroupRepository, IUserGroupCustomService userGroupCustomService) {
        this.userGroupService = userGroupService;
        this.userGroupRepository = userGroupRepository;
        this.userGroupCustomService = userGroupCustomService;
    }

    /**
     * {@code POST  /user-groups} : Create a new userGroup.
     *
     * @param createOrUpdateUserGroupDto the userGroupDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new userGroupDTO, or with status {@code 400 (Bad Request)} if the userGroup has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createUserGroup(@RequestBody CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto) throws URISyntaxException {
        log.debug("REST request to save UserGroup : {}", createOrUpdateUserGroupDto);
        if (createOrUpdateUserGroupDto.getId() != null) {
            throw new BadRequestAlertException("A new userGroup cannot already have an ID", ENTITY_NAME, "idexists");
        }
//        userGroupDTO = userGroupService.save(userGroupDTO);
        UserGroupDTO UserGroupDTO = this.userGroupCustomService.createUserGroup(createOrUpdateUserGroupDto);
        return ResponseEntity.created(new URI("/api/user-groups/" + UserGroupDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, UserGroupDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(UserGroupDTO));
    }

    /**
     * {@code PUT  /user-groups/:id} : Updates an existing userGroup.
     *
     * @param id                         the id of the userGroupDTO to save.
     * @param createOrUpdateUserGroupDto the userGroupDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userGroupDTO,
     * or with status {@code 400 (Bad Request)} if the userGroupDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the userGroupDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateUserGroup(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody CreateOrUpdateUserGroupDto createOrUpdateUserGroupDto
    ) throws URISyntaxException {
        log.debug("REST request to update UserGroup : {}, {}", id, createOrUpdateUserGroupDto);
        if (createOrUpdateUserGroupDto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, createOrUpdateUserGroupDto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userGroupRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        UserGroupUpdateResponseDTO response = this.userGroupCustomService.updateUserGroup(createOrUpdateUserGroupDto);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, response.getUserGroupDTO().getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(response));

    }

    /**
     * {@code PATCH  /user-groups/:id} : Partial updates given fields of an existing userGroup, field will ignore if it is null
     *
     * @param id           the id of the userGroupDTO to save.
     * @param userGroupDTO the userGroupDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userGroupDTO,
     * or with status {@code 400 (Bad Request)} if the userGroupDTO is not valid,
     * or with status {@code 404 (Not Found)} if the userGroupDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the userGroupDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = {"application/json", "application/merge-patch+json"})
    public ResponseEntity<IResponseMessage> partialUpdateUserGroup(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody UserGroupDTO userGroupDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update UserGroup partially : {}, {}", id, userGroupDTO);
        if (userGroupDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userGroupDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!userGroupRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<UserGroupDTO> result = userGroupService.partialUpdate(userGroupDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userGroupDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElseThrow())
                : ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /user-groups} : get all the userGroups.
     *
     * @param pageable the pagination information.
     * @param filter   the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of userGroups in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllUserGroups(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "filter", required = false) String filter
    ) {
        log.debug("REST request to get a page of UserGroups");
        Page<UserGroupDTO> page = userGroupService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /user-groups/:id} : get the "id" userGroup.
     *
     * @param id the id of the userGroupDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the userGroupDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getUserGroup(@PathVariable("id") UUID id) {
        log.debug("REST request to get UserGroup : {}", id);
        Optional<UserGroupDTO> userGroupDTO = userGroupService.findOne(id);
        return ResponseEntity.ok().body(userGroupDTO.isPresent() ?
            SuccessResponseMessage.LoadedSuccess(userGroupDTO.orElseThrow()) :
            ErrorResponseMessage.ItemNotFound());
    }

    /**
     * {@code DELETE  /user-groups/:id} : delete the "id" userGroup.
     *
     * @param id the id of the userGroupDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteUserGroup(@PathVariable("id") UUID id) {
        log.debug("REST request to delete UserGroup : {}", id);
        userGroupService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll() {
        log.debug("REST request to get getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userGroupCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody UserGroupSearchDto userGroupSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(userGroupSearchDto: {}, pageable: {}, explainFields: {}) : ", userGroupSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userGroupCustomService.search(userGroupSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody UserGroupSearchDto userGroupSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAll(userGroupSearchDto: {}, pageable: {}, explainFields: {}) : ", userGroupSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userGroupCustomService.searchAll(userGroupSearchDto, pageable, explainFields));
    }
}
