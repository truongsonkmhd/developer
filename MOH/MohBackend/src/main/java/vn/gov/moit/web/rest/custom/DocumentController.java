package vn.gov.moit.web.rest.custom;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import java.io.FileNotFoundException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.service.DocumentService;
import vn.gov.moit.service.custom.IDocumentCustomService;
import vn.gov.moit.service.custom.documentDetail.IDocumentDetailCustomService;
import vn.gov.moit.service.custom.handlerFunction.IProcessDocumentService;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.request.dashboard.DashBoardRequestDto;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.dto.custom.request.search.DocumentSearchDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.ResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.web.rest.errors.BadRequestAlertException;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private static final String ENTITY_NAME = "bctBackendDocument";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    @Value("${executor.thread-pool:5}")
    public int THREAD_POOL;

    private final DocumentService documentService;

    private final DocumentRepository documentRepository;

    private final IDocumentCustomService documentCustomService;
    private final IProcessDocumentService processDocumentServiceImpl;
    private final IProcessDocumentService processEditLicenseServiceImpl;
    private final IProcessDocumentService processRetrieveLicenseServiceImpl;
    private final IDocumentDetailCustomService documentDetailCustomService;

    public DocumentController(
        DocumentService documentService,
        DocumentRepository documentRepository,
        IDocumentCustomService documentCustomService,
        IDocumentDetailCustomService documentDetailCustomService,
        @Qualifier("processDocumentServiceImpl") IProcessDocumentService processDocumentServiceImpl,
        @Qualifier("processEditLicenseServiceImpl") IProcessDocumentService processEditLicenseServiceImpl,
        @Qualifier("processRetrieveLicenseServiceImpl") IProcessDocumentService processRetrieveLicenseServiceImpl
    ) {
        this.documentService = documentService;
        this.documentRepository = documentRepository;
        this.documentCustomService = documentCustomService;
        this.processDocumentServiceImpl = processDocumentServiceImpl;
        this.processEditLicenseServiceImpl = processEditLicenseServiceImpl;
        this.processRetrieveLicenseServiceImpl = processRetrieveLicenseServiceImpl;
        this.documentDetailCustomService = documentDetailCustomService;
    }

    /**
     * {@code POST  /documents} : Create a new document.
     *
     * @param documentDTO the documentDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new documentDTO, or with status {@code 400 (Bad Request)} if the document has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<IResponseMessage> createDocument(@RequestBody DocumentDTO documentDTO) throws URISyntaxException {
        log.debug("REST request to save Document : {}", documentDTO);
        if (documentDTO.getId() != null) {
            throw new BadRequestAlertException("A new document cannot already have an ID", ENTITY_NAME, "idexists");
        }
        documentDTO = documentService.save(documentDTO);
        return ResponseEntity.created(new URI("/api/documents/" + documentDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, documentDTO.getId().toString()))
            .body(SuccessResponseMessage.CreatedSuccess(documentDTO));
    }

    /**
     * {@code PUT  /documents/:id} : Updates an existing document.
     *
     * @param id the id of the documentDTO to save.
     * @param documentDTO the documentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentDTO,
     * or with status {@code 400 (Bad Request)} if the documentDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the documentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<IResponseMessage> updateDocument(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DocumentDTO documentDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Document : {}, {}", id, documentDTO);
        if (documentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        documentDTO = documentService.update(documentDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentDTO.getId().toString()))
            .body(SuccessResponseMessage.UpdatedSuccess(documentDTO));
    }

    /**
     * {@code PATCH  /documents/:id} : Partial updates given fields of an existing document, field will ignore if it is null
     *
     * @param id the id of the documentDTO to save.
     * @param documentDTO the documentDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated documentDTO,
     * or with status {@code 400 (Bad Request)} if the documentDTO is not valid,
     * or with status {@code 404 (Not Found)} if the documentDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the documentDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<IResponseMessage> partialUpdateDocument(
        @PathVariable(value = "id", required = false) final UUID id,
        @RequestBody DocumentDTO documentDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Document partially : {}, {}", id, documentDTO);
        if (documentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, documentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!documentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DocumentDTO> result = documentService.partialUpdate(documentDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, documentDTO.getId().toString()))
            .body(result.isPresent() ? SuccessResponseMessage.UpdatedSuccess(result.orElse(null)) : ErrorResponseMessage.UpdateFail());
    }

    /**
     * {@code GET  /documents} : get all the documents.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of documents in body.
     */
    @GetMapping("")
    public ResponseEntity<IResponseMessage> getAllDocuments(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        log.debug("REST request to get a page of Documents");
        Page<DocumentDTO> page = documentService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(SuccessResponseMessage.LoadedSuccess(page.getContent()));
    }

    /**
     * {@code GET  /documents/:id} : get the "id" document.
     *
     * @param id the id of the documentDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the documentDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IResponseMessage> getDocument(@PathVariable("id") UUID id) {
        log.debug("REST request to get Document : {}", id);
        Optional<DocumentDTO> documentDTO = documentService.findOne(id);
        return ResponseEntity.ok()
            .body(
                documentDTO.isPresent()
                    ? SuccessResponseMessage.LoadedSuccess(documentDTO.orElse(null))
                    : ErrorResponseMessage.ItemNotFound()
            );
    }

    @GetMapping("/by-nsw-code/{nswCode}")
    public ResponseEntity<IResponseMessage> getIdDocumentByNsw(@PathVariable("nswCode") String nswCode) {
        Optional<DocumentDTO> documentDTO = documentService.findByNswCode(nswCode);
        return ResponseEntity.ok()
            .body(
                documentDTO.isPresent()
                    ? SuccessResponseMessage.LoadedSuccess(documentDTO.get().getId())
                    : ErrorResponseMessage.ItemNotFound()
            );
    }

    /**
     * {@code DELETE  /documents/:id} : delete the "id" document.
     *
     * @param id the id of the documentDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<IResponseMessage> deleteDocument(@PathVariable("id") UUID id) {
        log.debug("REST request to delete Document : {}", id);
        documentService.delete(id);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(SuccessResponseMessage.DeletedSuccess(true));
    }

    // search ds hồ sơ cần xử lý
    @PostMapping("/search/need-to-process")
    public ResponseEntity<IResponseMessage> searchListDocumentNeedToProcess(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchListDocumentNeedToProcess(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok()
            .body(this.documentCustomService.searchListDocumentNeedToProcess(documentSearchDto, pageable, explainFields));
    }

    // search all ds hồ sơ cần xử lý
    @PostMapping("/search-all/need-to-process")
    public ResponseEntity<IResponseMessage> searchAllListDocumentNeedToProcess(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAllListDocumentNeedToProcess(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentNeedToProcess(documentSearchDto, pageable, explainFields));
    }

    // search ds hồ sơ có thể cấp phép
    @PostMapping("/search/can-be-licensing")
    public ResponseEntity<IResponseMessage> searchListDocumentCanBeLicensing(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable
    ) {
        log.debug("REST request to searchListDocumentCanBeLicensing(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok().body(this.documentCustomService.searchListDocumentCanBeLicensing(documentSearchDto, pageable));
    }

    // search all ds hồ sơ có thể cấp phép
    @PostMapping("/search-all/can-be-licensing")
    public ResponseEntity<IResponseMessage> searchAllListDocumentCanBeLicensing(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable
    ) {
        log.debug("REST request to searchAllListDocumentCanBeLicensing(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok().body(this.documentCustomService.searchAllListDocumentCanBeLicensing(documentSearchDto, pageable));
    }

    // search ds hồ sơ cần xử lý luồng thu hồi giấy phép
    @PostMapping("/search/need-to-process-retrieve-license")
    public ResponseEntity<IResponseMessage> searchDocumentNeedToProcessRetrieveLicense(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchDocumentNeedToProcessRetrieveLicense(DocumentSearchDto: {}, Pageable: {})",
            documentSearchDto,
            pageable
        );
        return ResponseEntity.ok()
            .body(this.documentCustomService.searchListDocumentNeedToProcessRetrieveLicense(documentSearchDto, pageable));
    }

    // search all ds hồ sơ cần xử lý luồng thu hồi giấy phép
    @PostMapping("/search-all/need-to-process-retrieve-license")
    public ResponseEntity<IResponseMessage> searchAllDocumentNeedToProcessRetrieveLicense(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchAllDocumentNeedToProcessRetrieveLicense(DocumentSearchDto: {}, Pageable: {})",
            documentSearchDto,
            pageable
        );
        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentNeedToProcessRetrieveLicense(documentSearchDto, pageable));
    }

    // search ds hồ sơ cần xử lý luồng điều chỉnh giấy phép
    @PostMapping("/search/need-to-process-edit-license")
    public ResponseEntity<IResponseMessage> searchDocumentNeedToProcessEditLicense(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchDocumentNeedToProcessEditLicense(DocumentSearchDto: {}, Pageable: {})",
            documentSearchDto,
            pageable
        );
        return ResponseEntity.ok().body(this.documentCustomService.searchListDocumentNeedToProcessEditLicense(documentSearchDto, pageable));
    }

    // search all ds hồ sơ cần xử lý luồng điều chỉnh giấy phép
    @PostMapping("/search-all/need-to-process-edit-license")
    public ResponseEntity<IResponseMessage> searchAllDocumentNeedToProcessEditLicense(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchAllDocumentNeedToProcessEditLicense(DocumentSearchDto: {}, Pageable: {})",
            documentSearchDto,
            pageable
        );
        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentNeedToProcessEditLicense(documentSearchDto, pageable));
    }

    // search
    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> searchDocument(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchDocument(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok().body(this.documentCustomService.searchListDocument(documentSearchDto, pageable));
    }

    // search all
    @PostMapping("/search-all")
    public ResponseEntity<IResponseMessage> searchAllDocument(
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAllDocument(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return ResponseEntity.ok().body(this.documentCustomService.searchAllListDocument(documentSearchDto, pageable));
    }

    @PostMapping("/search-all-by-action")
    public ResponseEntity<IResponseMessage> searchAllByAction(
        @RequestParam ProcessActionDocEnum action,
        @RequestParam(required = false) LoaiQuyTrinhEnum loaiQuyTrinh,
        @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable
    ) {
        log.debug(
            "REST request to search all documents with action {} and loaiQuyTrinh {}, search criteria: {}, pageable: {}",
            action,
            loaiQuyTrinh,
            documentSearchDto,
            pageable
        );
        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentNeedToAction(action, documentSearchDto, loaiQuyTrinh, pageable));
    }

    // search ds hồ sơ đã cấp phép
    @PostMapping("/search/licensed")
    public ResponseEntity<IResponseMessage> searchListDocumentLicensed(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}): ", documentSearchDto, pageable);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(this.documentCustomService.searchListDocumentLicensed(documentSearchDto, pageable));
    }

    // search all ds hồ sơ đã cấp phép
    @PostMapping("/search-all/licensed")
    public ResponseEntity<IResponseMessage> searchAllListDocumentLicensed(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchAllListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}, explainFields: {}): ",
            documentSearchDto,
            pageable,
            explainFields
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(this.documentCustomService.searchAllListDocumentLicensed(documentSearchDto, pageable));
    }

    // search ds hồ sơ được chia sẻ
    @PostMapping("/search/shared")
    public ResponseEntity<IResponseMessage> searchListDocumentShared(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchListDocumentShared(DocumentSearchDto: {}, Pageable: {}): ", documentSearchDto, pageable);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(this.documentCustomService.searchListDocumentShared(documentSearchDto, pageable));
    }

    // search all ds hồ sơ được chia sẻ
    @PostMapping("/search-all/shared")
    public ResponseEntity<IResponseMessage> searchAllListDocumentShared(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to searchAllListDocumentShared(DocumentSearchDto: {}, Pageable: {}): ", documentSearchDto, pageable);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(this.documentCustomService.searchAllListDocumentShared(documentSearchDto, pageable));
    }

    // search ds hồ sơ đã từng gửi yêu cầu điều chỉnh/thu hồi giấy phép
    @PostMapping("/search/sent-request-document-license")
    public ResponseEntity<IResponseMessage> searchListDocumentSentRequestDocumentLicense(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchListDocumentSentRequestDocumentLicense(DocumentSearchDto: {}, Pageable: {}, explainFields: {} ): ",
            documentSearchDto,
            pageable,
            explainFields
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok()
            .body(this.documentCustomService.searchListDocumentSentRequestDocumentLicense(documentSearchDto, pageable, explainFields));
    }

    // search all ds hồ sơ đã từng gửi yêu cầu điều chỉnh/thu hồi giấy phép
    @PostMapping("/search-all/sent-request-document-license")
    public ResponseEntity<IResponseMessage> searchAllListDocumentSentRequestDocumentLicense(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchAllListDocumentSentRequestDocumentLicense(DocumentSearchDto: {}, Pageable: {}, explainFields: {} ): ",
            documentSearchDto,
            pageable,
            explainFields
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentSentRequestDocumentLicense(documentSearchDto, pageable, explainFields));
    }

    // search ds hồ sơ đã từng xử lý (tất cả các quy trình)
    @PostMapping("/search/processed")
    public ResponseEntity<IResponseMessage> searchListDocumentProcessed(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchListDocumentProcessed(DocumentSearchDto: {}, Pageable: {}, explainFields: {} ): ",
            documentSearchDto,
            pageable,
            explainFields
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok().body(this.documentCustomService.searchListDocumentProcessed(documentSearchDto, pageable, explainFields));
    }

    // search all ds hồ sơ đã từng xử lý (tất cả các quy trình)
    @PostMapping("/search-all/processed")
    public ResponseEntity<IResponseMessage> searchAllListDocumentProcessed(
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchAllListDocumentProcessed(DocumentSearchDto: {}, Pageable: {}, explainFields: {} ): ",
            documentSearchDto,
            pageable,
            explainFields
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentProcessed(documentSearchDto, pageable, explainFields));
    }

    @GetMapping("/recall-or-give-back/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> checkRecallDocOrGiveBackByDocument(@PathVariable("documentId") UUID documentId) {
        return ResponseEntity.ok().body(this.documentCustomService.checkRecallDocOrGiveBackByDocument(documentId));
    }

    // lấy ra danh sách document đang có phiếu trình bởi người dùng hiện tại
    @PostMapping("/has-give-back-request/by-documents")
    public ResponseEntity<IResponseMessage> hasGiveBackRequestByDocuments(
        @RequestBody List<UUID> documentIds,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug("REST request to processDocument(documentIds: {}, ProcessDocumentDto: {})", documentIds);
        return ResponseEntity.ok().body(this.documentCustomService.hasGiveBackRequestByDocuments(pageable, documentIds, explainFields));
    }

    private final Map<ProcessActionDocEnum, String> MAP_ACTION_TITLE = Map.ofEntries(
        // nsw \\
        Map.entry(ProcessActionDocEnum.REFUSE_NSW_DOC, "Từ chối tiếp nhận hồ sơ"),
        Map.entry(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC, "Đã gửi yêu cầu sửa đổi, bổ  sung"),
        Map.entry(ProcessActionDocEnum.RECEIVE_NSW_DOC, "Tiếp nhận xử lý hồ sơ"),
        Map.entry(ProcessActionDocEnum.LICENSING_NSW_DOC, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC, "Chỉnh sửa giấy phép"),
        Map.entry(ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC, "Thu hồi giấy phép"),
        Map.entry(ProcessActionDocEnum.ACCEPT_REQUEST_EDIT, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.REFUSE_REQUEST_EDIT, "Từ chối hồ sơ"),
        Map.entry(ProcessActionDocEnum.ASSIGN_REQUEST_EDIT, "Chuyển tiếp yêu cầu chỉnh sửa"),
        Map.entry(ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW, "Từ chối yêu cầu rút hồ sơ"),
        Map.entry(ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW, "Chuyển tiếp yêu cầu chỉnh sửa"),
        Map.entry(ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC, "Xác nhận kết quả thanh toán của doanh nghiệp"),
        Map.entry(ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC, "Từ chối kết quả thanh toán của doanh nghiệp"),
        Map.entry(ProcessActionDocEnum.SEND_RESULT_NSW_DOC, "Trả kết quả cho doanh nghiệp"),
        // nội bộ \\
        Map.entry(ProcessActionDocEnum.REQUEST_EDIT_LICENSE_NSW_DOC, "Gửi yêu cầu chỉnh sửa"),
        Map.entry(ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC, "Gửi yêu cầu thu hồi"),
        //        Map.entry(ProcessActionDocEnum.REFUSE, "Từ chối hồ sơ"),
        //        Map.entry(ProcessActionDocEnum.GIVEBACK, "Trả lại hồ sơ"),
        Map.entry(ProcessActionDocEnum.REFUSE, "Trả lại hồ sơ"), // đảo lại text cho trả lại và từ chôí
        Map.entry(ProcessActionDocEnum.GIVEBACK, "Từ chối hồ sơ"),
        Map.entry(ProcessActionDocEnum.ACCEPT, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.APPROVE, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.ASSIGNMENT, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.SIGNATURE, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.CONSULT, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.PREPARE_LICENSE, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND_AND_APPROVE, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.UPDATE_RESULT_C04, "Cập nhật kết quả C04(BCA)"),
        Map.entry(ProcessActionDocEnum.GIVE_BACK_REQUEST, "Xử lý phiếu trình"),
        Map.entry(ProcessActionDocEnum.RECALL_DOC, "Thu hồi"),
        Map.entry(ProcessActionDocEnum.APPRAISE_DOC, "Thực hiện"),
        Map.entry(ProcessActionDocEnum.APPROVE_APPRAISE_DOC, "Phê Duyệt"),
        Map.entry(ProcessActionDocEnum.SHARE_DOC, "Chia Sẻ Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.REMEDY_REQUEST, "Yêu cầu khắc phục")
    );
    private final String PROCESS_SUCCESS = " thành công";
    private final String PROCESS_ERROR = " thất bại";

    // xử lý hồ sơ
    @PostMapping("/process")
    public ResponseEntity<IResponseMessage> processDocument(
        @Valid @RequestBody ProcessDocumentDto processDocumentDto,
        BindingResult bindingResult
    ) throws InstantiationException, IllegalAccessException, JsonProcessingException, FileNotFoundException, Docx4JException {
        log.debug("REST request to processDocument(ProcessDocumentDto: {})", processDocumentDto);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        Document document =
            this.documentRepository.findById(processDocumentDto.getDocumentId()).orElseThrow(
                    () -> new RuntimeException("Document not found!")
                );
        boolean processResult = false;
        if (document.getIsProcessingEditLicense() != null && document.getIsProcessingEditLicense()) {
            processResult = this.processEditLicenseServiceImpl.process(processDocumentDto);
        } else if (document.getIsProcessingRetrieveLicense() != null && document.getIsProcessingRetrieveLicense()) {
            processResult = this.processRetrieveLicenseServiceImpl.process(processDocumentDto);
        } else {
            processResult = this.processDocumentServiceImpl.process(processDocumentDto);
        }
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.ProcessSuccessAndMessage(
                    this.MAP_ACTION_TITLE.get(processDocumentDto.getAction()) + (processResult ? this.PROCESS_SUCCESS : this.PROCESS_ERROR),
                    processResult
                )
            );
    }

    // danh sách những action có thể thưc hiện xử lý đồng loạt
    private final List<ProcessActionDocEnum> LIST_ACTION_CAN_BE_PROCESS_CONCURENT = List.of(
        ProcessActionDocEnum.REFUSE,
        ProcessActionDocEnum.ACCEPT,
        ProcessActionDocEnum.GIVEBACK,
        ProcessActionDocEnum.RECEIVE_NSW_DOC,
        ProcessActionDocEnum.REFUSE_NSW_DOC,
        ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC,
        ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC,
        ProcessActionDocEnum.LICENSING_NSW_DOC,
        ProcessActionDocEnum.ASSIGNMENT,
        ProcessActionDocEnum.SIGNATURE
    );

    @PostMapping("/process-execute")
    public ResponseEntity<IResponseMessage> handleDocumentActions(
        @Valid @RequestBody List<ProcessDocumentDto> processDocumentDtos,
        BindingResult bindingResult
    ) {
        log.debug("REST request to processDocument(processDocumentDtos: {})", processDocumentDtos);

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        if (processDocumentDtos.stream().map(ProcessDocumentDto::getAction).collect(Collectors.toSet()).size() != 1) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.BadRequest("Actions phải giống nhau"));
        }

        ProcessActionDocEnum action = processDocumentDtos.get(0).getAction();
        if (!LIST_ACTION_CAN_BE_PROCESS_CONCURENT.contains(action)) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.BadRequest("Actions không thể được xử lý đồng thời"));
        }

        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL);

        SecurityContext context = SecurityContextHolder.getContext();

        Map<String, CompletableFuture<Boolean>> futureResults = processDocumentDtos
            .stream()
            .collect(
                Collectors.toMap(
                    processDocumentDto -> {
                        UUID documentId = processDocumentDto.getDocumentId();
                        Document document = documentRepository.findById(documentId).orElse(null);
                        return document.getNswCode();
                    },
                    processDocumentDto ->
                        CompletableFuture.supplyAsync(
                            () -> {
                                SecurityContextHolder.setContext(context);
                                try {
                                    return (boolean) ((ResponseMessage) this.processDocument(
                                                processDocumentDto,
                                                bindingResult
                                            ).getBody()).getData();
                                } catch (Exception ex) {
                                    log.error(ex.getMessage(), ex);
                                    return false;
                                }
                            },
                            executorService
                        )
                )
            );

        CompletableFuture<Void> allOf = CompletableFuture.allOf(futureResults.values().toArray(new CompletableFuture[0]));

        Map<String, Boolean> result = futureResults
            .entrySet()
            .stream()
            .collect(
                Collectors.toMap(Map.Entry::getKey, entry -> {
                    try {
                        return entry.getValue().get();
                    } catch (Exception ex) {
                        log.error(ex.getMessage(), ex);
                        return false;
                    }
                })
            );

        return ResponseEntity.ok().body(SuccessResponseMessage.ProcessSuccess(result));
    }

    @GetMapping("/permission-edit-retrieve-license/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getPermissionEditRetrieveLicense(@PathVariable("documentId") UUID documentId) {
        log.debug("REST request to getPermissionEditRetrieveLicense(documentId: {})", documentId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.getPermissionEditRetrieveLicenseByDocument(documentId)));
    }

    @PostMapping("/permission-edit-retrieve-license/by-documents")
    public ResponseEntity<IResponseMessage> getPermissionEditRetrieveLicenses(@RequestBody List<UUID> documentIds) {
        log.debug("REST request to getPermissionEditRetrieveLicenses(documentIds: {})", documentIds);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(this.documentCustomService.getPermissionEditRetrieveLicenseByDocuments(documentIds))
            );
    }

    @PostMapping("/search/can-execute-action")
    public ResponseEntity<IResponseMessage> searchDocumentCanExecuteAction(
        @RequestParam("action") ProcessActionDocEnum action,
        @RequestParam("loaiQuyTrinh") LoaiQuyTrinhEnum loaiQuyTrinh,
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        BindingResult bindingResult,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchDocumentCanExecuteAction(action: {}, loaiQuyTrinh: {}, documentSearchDto: {})",
            action,
            loaiQuyTrinh,
            documentSearchDto
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(
                    this.documentCustomService.searchDocumentCanExecuteAction(
                            action,
                            loaiQuyTrinh,
                            documentSearchDto,
                            pageable,
                            explainFields
                        )
                )
            );
    }

    @PostMapping("/search-all/can-execute-action")
    public ResponseEntity<IResponseMessage> searchAllDocumentCanExecuteAction(
        @RequestParam("action") ProcessActionDocEnum action,
        @RequestParam("loaiQuyTrinh") LoaiQuyTrinhEnum loaiQuyTrinh,
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        BindingResult bindingResult,
        Pageable pageable,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        log.debug(
            "REST request to searchAllDocumentCanExecuteAction(action: {}, loaiQuyTrinh: {}, documentSearchDto: {})",
            action,
            loaiQuyTrinh,
            documentSearchDto
        );
        return ResponseEntity.ok()
            .body(
                this.documentCustomService.searchAllDocumentCanExecuteAction(
                        action,
                        loaiQuyTrinh,
                        documentSearchDto,
                        pageable,
                        explainFields
                    )
            );
    }

    @PostMapping("/search-all-list/can-execute-action")
    public ResponseEntity<IResponseMessage> searchAllListDocumentCanExecuteAction(
        @RequestParam("action") ProcessActionDocEnum action,
        @RequestParam("loaiQuyTrinh") LoaiQuyTrinhEnum loaiQuyTrinh,
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        log.debug(
            "REST request to searchAllDocumentCanExecuteAction(action: {}, loaiQuyTrinh: {}, documentSearchDto: {})",
            action,
            loaiQuyTrinh,
            documentSearchDto
        );
        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentCanExecuteAction(action, loaiQuyTrinh, documentSearchDto, explainFields));
    }

    // search all ds hồ sơ đã cấp phép để in ở bước cuối
    @PostMapping("/search/licensed-by-all-user")
    public ResponseEntity<IResponseMessage> searchAllListDocumentLicensedAllUser(
        @RequestParam Integer isExportedLicenseToPdfStr,
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        Pageable pageable,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchAllListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}, explainFields: {}): ",
            documentSearchDto,
            pageable,
            explainFields
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok()
            .body(this.documentCustomService.searchAllListDocumentLicensedAllUser(documentSearchDto, pageable, isExportedLicenseToPdfStr));
    }

    @PostMapping("/search-list/licensed-by-all-user")
    public ResponseEntity<IResponseMessage> searchListAllDocumentLicensedAllUser(
        @RequestParam Integer isExportedLicenseToPdfStr,
        @Valid @RequestBody DocumentSearchDto documentSearchDto,
        BindingResult bindingResult,
        @RequestParam(value = "explainFields", required = false) String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "REST request to searchAllListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}, explainFields: {}): ",
            documentSearchDto,
            explainFields
        );

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(ErrorResponseMessage.ValidationFail(bindingResult.getAllErrors()));
        }

        return ResponseEntity.ok()
            .body(this.documentCustomService.searchListAllDocumentLicensedAllUser(documentSearchDto, isExportedLicenseToPdfStr));
    }

    // dashboard \\

    // đếm danh sách hồ sơ cần xử lý
    @PostMapping("/count/need-to-process")
    public ResponseEntity<IResponseMessage> countDocumentNeedToProcess(@RequestBody @Valid DashBoardRequestDto dashBoardRequestDto) {
        log.debug("REST request to countDocumentNeedToProcess(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.countDocumentNeedToProcess(dashBoardRequestDto)));
    }

    // đếm danh sách hồ sơ đã cấp phép và có thể yêu cầu điều chỉnh/thui hồi giấy phép
    @PostMapping("/count/licensed")
    public ResponseEntity<IResponseMessage> countDocumentLicensed(@RequestBody @Valid DashBoardRequestDto dashBoardRequestDto) {
        log.debug("REST request to countDocumentLicensed(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.countDocumentLicensed(dashBoardRequestDto)));
    }

    // đếm danh sách hồ sơ cần xử lý luồng điều chỉnh giấy phép
    @PostMapping("/count/need-to-process-edit-license")
    public ResponseEntity<IResponseMessage> countDocumentNeedToProcessEditLicense(
        @RequestBody @Valid DashBoardRequestDto dashBoardRequestDto
    ) {
        log.debug("REST request to countDocumentNeedToProcessEditLicense(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(this.documentCustomService.countDocumentNeedToProcessEditLicense(dashBoardRequestDto))
            );
    }

    // đếm danh sách hồ sơ cần xử lý luồng thu hồi giấy phép
    @PostMapping("/count/need-to-process-retrieve-license")
    public ResponseEntity<IResponseMessage> countDocumentNeedToProcessRetrieveLicense(
        @RequestBody @Valid DashBoardRequestDto dashBoardRequestDto
    ) {
        log.debug("REST request to countDocumentNeedToProcessRetrieveLicense(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        return ResponseEntity.ok()
            .body(
                SuccessResponseMessage.LoadedSuccess(
                    this.documentCustomService.countDocumentNeedToProcessRetrieveLicense(dashBoardRequestDto)
                )
            );
    }

    // đếm danh sách hồ sơ đang theo dõi
    @PostMapping("/count/following")
    public ResponseEntity<IResponseMessage> countDocumentFollowing(@RequestBody @Valid DashBoardRequestDto dashBoardRequestDto) {
        log.debug("REST request to countDocumentFollowing(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.countDocumentFollowing(dashBoardRequestDto)));
    }

    // đếm danh sách hồ sơ
    @PostMapping("/count/all")
    public ResponseEntity<IResponseMessage> countDocument(@RequestBody @Valid DashBoardRequestDto dashBoardRequestDto) {
        log.debug("REST request to countDocument(dashBroadRequestDto: {}): ", dashBoardRequestDto);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.countDocument(dashBoardRequestDto)));
    }

    // lấy hồ sơ full data
    @PostMapping("/by-id/{documentId}/full-data")
    public ResponseEntity<IResponseMessage> getDocumentByIdFullData(@PathVariable("documentId") UUID documentId) {
        log.debug("REST request to getDocumentByIdFullData(documentIds: {}): ", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.getFullDataById(documentId)));
    }

    // lấy danh sách hồ sơ (full data)
    @PostMapping("/by-ids/full-data")
    public ResponseEntity<IResponseMessage> getDocumentByIdsFullData(@RequestBody Set<UUID> documentIds) {
        log.debug("REST request to getDocumentByIdsFullData(documentIds: {}): ", documentIds);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.getFullDataByIds(documentIds)));
    }

    // api lấy số công văn tiền xuất khẩu gửi C04(BCA)
    @GetMapping("/dispatch-number/by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getDispatchNumberByDocument(@PathVariable("documentId") UUID documentId) {
        log.debug("REST request to getDispatchNumberByDocument(documentId: {}): ", documentId);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.getDispatchNumberByDocument(documentId)));
    }

    // api lấy số công văn tiền xuất khẩu gửi C04(BCA)
    @PostMapping("/dispatch-number/by-documents")
    public ResponseEntity<IResponseMessage> getDispatchNumberByDocuments(@RequestBody @Valid Set<UUID> documentIds) {
        log.debug("REST request to getDispatchNumberByDocuments(documentId: {}): ", documentIds);
        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentCustomService.getDispatchNumberByDocuments(documentIds)));
    }

    // api lấy thông tin chi tiết của hồ sơ \\
    @GetMapping("/detail/{documentTypeCode}/{id}")
    public ResponseEntity<IResponseMessage> getDocumentDetail(
        @PathVariable("documentTypeCode") String documentTypeCode,
        @PathVariable("id") UUID id
    ) {
        log.debug("REST request to getDocumentDetail(documentTypeCode: {}, id: {}): ", documentTypeCode, id);

        return ResponseEntity.ok()
            .body(SuccessResponseMessage.LoadedSuccess(this.documentDetailCustomService.getDetail(documentTypeCode, id)));
    }
}
