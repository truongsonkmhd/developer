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
import vn.gov.moit.repository.UserDocumentSharedRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.service.UserDocumentSharedService;
import vn.gov.moit.service.UserService;
import vn.gov.moit.service.custom.IUserCustomService;
import vn.gov.moit.service.custom.IUserDocumentSharedCustomService;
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
@RequestMapping("/api/user-document-shareds")
public class UserDocumentSharedController {

    private final Logger log = LoggerFactory.getLogger(UserDocumentSharedController.class);

    private static final String ENTITY_NAME = "bctBackendUserDocumentShared";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserDocumentSharedService userDocumentSharedService;

    private final UserDocumentSharedRepository userDocumentSharedRepository;

    private final IUserDocumentSharedCustomService userDocumentSharedCustomService;

    public UserDocumentSharedController(
        UserDocumentSharedService userDocumentSharedService,
        UserDocumentSharedRepository userDocumentSharedRepository,
        IUserDocumentSharedCustomService userDocumentSharedCustomService
    ) {
        this.userDocumentSharedService = userDocumentSharedService;
        this.userDocumentSharedRepository = userDocumentSharedRepository;
        this.userDocumentSharedCustomService = userDocumentSharedCustomService;
    }

    @GetMapping("/all/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllNormalUser(@PathVariable("documentId") UUID documentId){
        log.debug("REST request to getAllNormalUser(documentId: {}): ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.userDocumentSharedCustomService.getAllByDocument(documentId)));
    }
}
