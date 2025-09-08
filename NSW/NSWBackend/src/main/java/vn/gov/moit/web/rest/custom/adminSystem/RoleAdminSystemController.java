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
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.repository.RoleRepository;
import vn.gov.moit.service.RoleService;
import vn.gov.moit.service.custom.IRoleCustomService;
import vn.gov.moit.service.dto.RoleDTO;
import vn.gov.moit.service.dto.custom.request.search.RoleSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.Role}.
 */
@RestController
@RequestMapping("/api/admin-system/roles")
public class RoleAdminSystemController {

    private final Logger log = LoggerFactory.getLogger(RoleAdminSystemController.class);

    private static final String ENTITY_NAME = "bctBackendRole";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RoleService roleService;

    private final RoleRepository roleRepository;

    private final IRoleCustomService roleCustomService;

    public RoleAdminSystemController(RoleService roleService, RoleRepository roleRepository, IRoleCustomService roleCustomService) {
        this.roleService = roleService;
        this.roleRepository = roleRepository;
        this.roleCustomService = roleCustomService;
    }

    /**
     * {@code GET  /roles} : get all the roles.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of roles in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllRoles(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Roles");
        Page<RoleDTO> page = roleService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /roles/:id} : get the "id" role.
     *
     * @param id the id of the roleDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the roleDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getRole(@PathVariable("id") UUID id) {
        log.debug("REST request to get Role : {}", id);
        Optional<RoleDTO> roleDTO = roleService.findOne(id);
        return ResponseEntity.ok().body(roleDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(roleDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to get getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.roleCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody RoleSearchDto roleSearchDto, Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to get search(roleSearchDto: {}, pageable: {}, explainFields: {}): ", roleSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.roleCustomService.search(roleSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody RoleSearchDto roleSearchDto, Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to get searchAll(roleSearchDto: {}, pageable: {}, explainFields: {}): ", roleSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.roleCustomService.searchAll(roleSearchDto, pageable, explainFields));
    }
}
