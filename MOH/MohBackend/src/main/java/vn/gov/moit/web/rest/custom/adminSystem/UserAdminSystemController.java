package vn.gov.moit.web.rest.custom.adminSystem;

import jakarta.validation.Valid;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.BindingResult;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.service.UserService;
import vn.gov.moit.service.custom.IUserCustomService;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.custom.request.AddUserToUserGroupDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateUserDto;
import vn.gov.moit.service.dto.custom.request.search.UserSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;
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

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/admin-system/users")
public class UserAdminSystemController {

    private final Logger log = LoggerFactory.getLogger(UserAdminSystemController.class);

    private static final String ENTITY_NAME = "bctBackendUser";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserService userService;

    private final IUserCustomService userCustomService;

    private final UserRepository userRepository;

    public UserAdminSystemController(UserService userService, IUserCustomService userCustomService, UserRepository userRepository) {
        this.userService = userService;
        this.userCustomService = userCustomService;
        this.userRepository = userRepository;
    }

    /**
     * {@code POST  /users} : Create a new user.
     *
     * @param createOrUpdateUserDto the createOrUpdateUserDto to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new createOrUpdateUserDto, or with status {@code 400 (Bad Request)} if the user has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createUser(
        @Valid @RequestBody CreateOrUpdateUserDto createOrUpdateUserDto,
        BindingResult bindingResult
    ) throws URISyntaxException {
        log.debug("REST request to save User : {}", createOrUpdateUserDto);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        if (createOrUpdateUserDto.getId() != null) {
            throw new BadRequestAlertException("A new user cannot already have an ID", ENTITY_NAME, "idexists");
        }

        UserDTO userDTO = this.userCustomService.customSave(createOrUpdateUserDto);
        return ResponseEntity.created(new URI("/api/users/" + userDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, userDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(userDTO));
    }

    /**
     * {@code PUT  /users/:id} : Updates an existing user.
     *
     * @param id the id of the createOrUpdateUserDto to save.
     * @param createOrUpdateUserDto the createOrUpdateUserDto to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated createOrUpdateUserDto,
     * or with status {@code 400 (Bad Request)} if the createOrUpdateUserDto is not valid,
     * or with status {@code 500 (Internal Server Error)} if the createOrUpdateUserDto couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateUser(
        @PathVariable(value = "id") final UUID id,
        @Valid @RequestBody CreateOrUpdateUserDto createOrUpdateUserDto,
        BindingResult bindingResult
    ) throws URISyntaxException {
        log.debug("REST request to update User : {}, {}", id, createOrUpdateUserDto);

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

        // Cập nhật người dùng
        UserDTO userDTO = this.userCustomService.customUpdate(createOrUpdateUserDto);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(userDTO));
    }

    /**
     * {@code PATCH  /users/:id} : Partial updates given fields of an existing user, field will ignore if it is null
     *
     * @param id the id of the userDTO to save.
     * @param userDTO the userDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userDTO,
     * or with status {@code 400 (Bad Request)} if the userDTO is not valid,
     * or with status {@code 404 (Not Found)} if the userDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the userDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateUser(
        @PathVariable(value = "id", required = false) final UUID id,
        @Valid @RequestBody UserDTO userDTO,
        BindingResult bindingResult
    ) throws URISyntaxException {
        log.debug("REST request to partial update User partially : {}, {}", id, userDTO);

        // Kiểm tra lỗi xác thực
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        // Kiểm tra ID trong DTO
        if (userDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        // Kiểm tra sự tồn tại của người dùng
        if (!userRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<UserDTO> result = userService.partialUpdate(userDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, userDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) :
                ErrorResponseMessage.ItemNotFound());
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

    /**
     * {@code DELETE  /users/:id} : delete the "id" user.
     *
     * @param id the id of the userDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteUser(@PathVariable("id") UUID id) {
        log.debug("REST request to delete User : {}", id);
        userService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    @PostMapping("/registry")
    public ResponseEntity<IResponseMessage> registry(@Valid @RequestBody CreateOrUpdateUserDto createOrUpdateUserDto, BindingResult bindingResult){
        log.debug("REST request to registry User : {}", createOrUpdateUserDto);

        // Kiểm tra lỗi xác thực
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        UserDTO userDTO = this.userCustomService.customSave(createOrUpdateUserDto);
        return ResponseEntity.ok(SuccessResponseMessage.CreatedSuccess(userDTO));
    }

    @PostMapping("/add-to-user-groups")
    public ResponseEntity<IResponseMessage> addToUserGroup(
        @Valid @RequestBody AddUserToUserGroupDto addUserToUserGroupDto,
        BindingResult bindingResult
    ) {
        log.debug("REST request to addToUserGroup(addUserToUserGroupDto: {}): ", addUserToUserGroupDto);

        // Kiểm tra lỗi xác thực
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(SuccessResponseMessage.ProcessSuccess(this.userCustomService.addUserToUserGroup(addUserToUserGroupDto)));
    }


    @GetMapping("/all")
    public ResponseEntity<IResponseMessage> getAll(){
        log.debug("REST request to getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userCustomService.getAll()));
    }

    @GetMapping("/all/by-role-normal-user")
    public ResponseEntity<IResponseMessage> allUserByRoleNormalUser(){
        log.debug("REST request to getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userCustomService.allUserByRoleNormalUser()));
    }

    @GetMapping("/get-all-by-role")
    public ResponseEntity<IResponseMessage> byRole(Pageable pageable){
        log.debug("REST request to getAll(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userCustomService.getAllByRole(pageable)));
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

    @PostMapping("/search/normal-user")
    public ResponseEntity<IResponseMessage> searchUser(@RequestBody UserSearchDto userSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(userSearchDto: {}, pageable: {}): ", userSearchDto, pageable);
        return ResponseEntity.ok().body(this.userCustomService.searchNormalUser(userSearchDto, pageable));
    }

    @PostMapping("/search-all/normal-user")
    public ResponseEntity<IResponseMessage> searchAllUser(@RequestBody UserSearchDto userSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("REST request to search(userSearchDto: {}, pageable: {}): ", userSearchDto, pageable);
        return ResponseEntity.ok().body(this.userCustomService.searchAllNormalUser(userSearchDto, pageable));
    }

    @PostMapping("/processing-status")
    public ResponseEntity<IResponseMessage> getDocumentsBeingProcessedByUser(@RequestParam UUID userId,
                                                                             @PageableDefault(size = 50) Pageable pageable) {
        log.debug("REST request to getDocumentsBeingProcessedByUser(userId: {}, pageable: {}): ", userId, pageable);
        return ResponseEntity.ok().body(this.userCustomService.documentsBeingProcessedByUser(userId, pageable));
    }

    @PostMapping("/sync-from-ad")
    public ResponseEntity<IResponseMessage> syncUserFromAD(){
        log.debug("REST request to syncUserFromAD(): ");
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userCustomService.syncUserFromAD()));
    }
}
