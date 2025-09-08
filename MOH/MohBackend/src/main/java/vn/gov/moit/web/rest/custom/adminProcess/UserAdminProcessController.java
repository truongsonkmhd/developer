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
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.service.UserService;
import vn.gov.moit.service.custom.IUserCustomService;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.request.search.UserSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/admin-process/users")
public class UserAdminProcessController {

    private final Logger log = LoggerFactory.getLogger(UserAdminProcessController.class);

    private static final String ENTITY_NAME = "bctBackendUser";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserService userService;

    private final IUserCustomService userCustomService;

    private final UserRepository userRepository;

    public UserAdminProcessController(UserService userService, IUserCustomService userCustomService, UserRepository userRepository) {
        this.userService = userService;
        this.userCustomService = userCustomService;
        this.userRepository = userRepository;
    }

    /**
     * {@code GET  /users} : get all the users.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of users in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllUsers(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Users");
        Page<UserDTO> page = userService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /users/:id} : get the "id" user.
     *
     * @param id the id of the userDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the userDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getUser(@PathVariable("id") UUID id) {
        log.debug("REST request to get User : {}", id);
        Optional<UserDTO> userDTO = userService.findOne(id);
        return ResponseEntity.ok().body(userDTO.isPresent() ? SuccessResponseMessage.LoadedSuccess(userDTO.orElse(null)) :
            ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userCustomService.getAll()));
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody UserSearchDto userSearchDto, Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(userSearchDto: {}, pageable: {}, explainFields: {}): ", userSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userCustomService.search(userSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAll(@RequestBody UserSearchDto userSearchDto, Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(userSearchDto: {}, pageable: {}, explainFields: {}): ", userSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userCustomService.searchAll(userSearchDto, pageable, explainFields));
    }

    @GetMapping("/all/by-user-group/{userGroupId}")
    public ResponseEntity<IResponseMessage> getAllByUserGroup(@PathVariable("userGroupId") UUID userGroupId){
        log.debug("REST request to getAllByUserGroup(userGroupId: {}): ", userGroupId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userCustomService.getAllByUserGroup(userGroupId)));
    }

    @PostMapping("/search/by-user-group/{userGroupId}")
    public ResponseEntity<IResponseMessage> searchByUserGroup(@PathVariable("userGroupId") UUID userGroupId,
                                                @RequestBody UserSearchDto userSearchDto, Pageable pageable,
                                                @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchByUserGroup(userGroupId: {}, userSearchDto: {}, pageable: {}, explainFields: {}): ", userGroupId, userSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userCustomService.searchByUserGroup(userGroupId, userSearchDto, pageable, explainFields));
    }

    @PostMapping("/search-all/by-user-group/{userGroupId}")
    public ResponseEntity<IResponseMessage> searchAllByUserGroup(@PathVariable("userGroupId") UUID userGroupId,
                                                @RequestBody UserSearchDto userSearchDto, Pageable pageable,
                                                @RequestParam(value = "explainFields", required = false) String ... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAllByUserGroup(userGroupId: {}, userSearchDto: {}, pageable: {}, explainFields: {}): ", userGroupId, userSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.userCustomService.searchAllByUserGroup(userGroupId, userSearchDto, pageable, explainFields));
    }
}
