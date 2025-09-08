package vn.gov.moit.web.rest.custom.adminProcess;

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
import vn.gov.moit.repository.UserGroupRepository;
import vn.gov.moit.service.UserGroupService;
import vn.gov.moit.service.custom.IUserGroupCustomService;
import vn.gov.moit.service.dto.UserGroupDTO;
import vn.gov.moit.service.dto.custom.request.search.UserGroupSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.UserGroup}.
 */
@RestController
@RequestMapping("/api/admin-process/user-groups")
public class UserGroupAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(UserGroupAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendUserGroup";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserGroupService userGroupService;

    private final UserGroupRepository userGroupRepository;

    private final IUserGroupCustomService userGroupCustomService;

    public UserGroupAdminProcessController(UserGroupService userGroupService, UserGroupRepository userGroupRepository, IUserGroupCustomService userGroupCustomService) {
        this.userGroupService = userGroupService;
        this.userGroupRepository = userGroupRepository;
        this.userGroupCustomService = userGroupCustomService;
    }

    /**
     * {@code GET  /user-groups} : get all the userGroups.
     *
     * @param pageable the pagination information.
     * @param filter the filter of the request.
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

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to get getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userGroupCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody UserGroupSearchDto userGroupSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(userGroupSearchDto: {}, pageable: {}, explainFields: {}) : ", userGroupSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userGroupCustomService.search(userGroupSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody UserGroupSearchDto userGroupSearchDto, Pageable pageable, @RequestParam(value = "explainFields", required = false) String ...explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAll(userGroupSearchDto: {}, pageable: {}, explainFields: {}) : ", userGroupSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userGroupCustomService.searchAll(userGroupSearchDto, pageable, explainFields));
    }
}
