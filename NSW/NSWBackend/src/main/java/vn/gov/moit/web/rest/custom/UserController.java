package vn.gov.moit.web.rest.custom;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.service.UserService;
import vn.gov.moit.service.custom.IUserCustomService;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserDto;
import vn.gov.moit.service.dto.custom.request.search.UserSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.User}.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final Logger log = LoggerFactory.getLogger(UserController.class);

    private static final String ENTITY_NAME = "bctBackendUser";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserService userService;

    private final UserRepository userRepository;

    private final IUserCustomService userCustomService;

    public UserController(UserService userService, UserRepository userRepository, IUserCustomService userCustomService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.userCustomService = userCustomService;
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

    @PutMapping("/update-info/{id}")
    public ResponseEntity<IResponseMessage> updateInfo(@PathVariable("id") UUID id, @RequestBody @Valid CreateOrUpdateUserDto createOrUpdateUserDto, BindingResult bindingResult){
        log.debug("REST request to updateInfo User : id {}, userDto {}", id, createOrUpdateUserDto);

        // Kiểm tra lỗi xác thực
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        // Kiểm tra ID trong DTO
        if (createOrUpdateUserDto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, createOrUpdateUserDto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        // Kiểm tra sự tồn tại của người dùng
        if (!userRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        return ResponseEntity.ok().body(SuccessResponseMessage.UpdatedSuccess(this.userCustomService.updateInfo(createOrUpdateUserDto)));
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

    @PostMapping("/search-all/normal-user")
    public ResponseEntity<IResponseMessage> searchAllUser(@RequestBody UserSearchDto userSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(userSearchDto: {}, pageable: {}): ", userSearchDto, pageable);
        return ResponseEntity.ok().body(this.userCustomService.searchAllNormalUser(userSearchDto, pageable));
    }

    @GetMapping("/by-username/{username}")
    public ResponseEntity<IResponseMessage> getUserByUserName(@PathVariable("username") String userName) {
        log.debug("REST request to get User by username : {}", userName);
        UserDTO res = userCustomService.getUserInfoByUserName(userName);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(res));
    }

}
