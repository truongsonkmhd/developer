package vn.gov.moit.service.custom.impl;

import com.google.common.base.Strings;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.ProcessDocRepository;
import vn.gov.moit.repository.StepDocRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IDocumentCustomService;
import vn.gov.moit.service.custom.handlerFunction.INswFunction;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.custom.search.impl.SearchCustomServiceImpl;
import vn.gov.moit.service.dto.*;
import vn.gov.moit.service.dto.custom.request.dashboard.DashBoardRequestDto;
import vn.gov.moit.service.dto.custom.request.search.DocumentSearchDto;
import vn.gov.moit.service.dto.custom.response.ConcurrentDocumentDto;
import vn.gov.moit.service.dto.custom.response.DocumentCustomResponseDTO;
import vn.gov.moit.service.dto.custom.response.DocumentWithUsersDTO;
import vn.gov.moit.service.dto.custom.response.PermissionEditRetrieveLicenseDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.ResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.dashboard.DashBoardResponseDto;
import vn.gov.moit.service.mapper.DocumentMapper;
import vn.gov.moit.service.mapper.UserMapper;
import vn.gov.moit.service.mapper.custom.DocumentCustomMapper;
import vn.gov.moit.util.CacheUtil;
import vn.gov.moit.util.GenerateLicenseNumberUtil;
import vn.gov.moit.util.HibernateUtil;
import vn.gov.moit.util.ObjectUtil;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentCustomServiceImpl implements IDocumentCustomService {

    private final DocumentMapper documentMapper;
    private final DocumentRepository documentRepository;
    private final ProcessDocRepository processDocRepository;
    private final StepDocRepository stepDocRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final DocumentCustomMapper documentCustomMapper;

    private final HibernateUtil hibernateUtil;
    private final JwtService jwtService;
    private final EntityManager entityManager;
    private final ObjectUtil objectUtil;
    private final ISearchCustomService searchCustomService;
    private final CacheUtil cacheUtil;
    private final INswFunction nswFunction;
    private final GenerateLicenseNumberUtil generateLicenseNumberUtil;

    @Value("${executor.thread-pool:5}")
    public int THREAD_POOL;

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocumentNeedToProcess(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentNeedToProcess(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentNeedToProcess(
                jwtService.getCurrentUser().getId(),
                documentSearchDto,
                false,
                pageable,
                explainFields
            );
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentNeedToProcess(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug("searchAllListDocumentNeedToProcess(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentNeedToProcess(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable, explainFields);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocumentCanBeLicensing(DocumentSearchDto documentSearchDto, Pageable pageable) {
        log.debug("searchListDocumentCanBeLicensing(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentCanBeLicensing(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentCanBeLicensing(DocumentSearchDto documentSearchDto, Pageable pageable) {
        log.debug("searchAllListDocumentCanBeLicensing(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentCanBeLicensing(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocumentNeedToProcessRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentNeedToProcessRetrieveLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentNeedToPrecessRetrieveLicense(
                jwtService.getCurrentUser().getId(),
                documentSearchDto,
                false,
                pageable
            );
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentNeedToProcessRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentNeedToProcessRetrieveLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentNeedToPrecessRetrieveLicense(
                jwtService.getCurrentUser().getId(),
                documentSearchDto,
                true,
                pageable
            );
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocumentNeedToProcessEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentNeedToProcessEditLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentNeedToPrecessEditLicense(
                jwtService.getCurrentUser().getId(),
                documentSearchDto,
                false,
                pageable
            );
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentNeedToProcessEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchAllListDocumentNeedToProcessEditLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentNeedToPrecessEditLicense(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentNeedToAction(
        ProcessActionDocEnum action,
        DocumentSearchDto documentSearchDto,
        LoaiQuyTrinhEnum loaiQuyTrinhEnum,
        Pageable pageable
    ) {
        log.debug("searchAllListDocumentNeedToProcessEditLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentNeedToAction(
                jwtService.getCurrentUser().getId(),
                action,
                documentSearchDto,
                loaiQuyTrinhEnum,
                pageable
            );
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocument(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchListDocument(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocument(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocument(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchAllListDocument(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocument(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocumentCanBeRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable) {
        log.debug("searchListDocumentCanBeRetrieveLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentCanBeRetrieveLicense(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentCanBeRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable) {
        log.debug("searchAllListDocumentCanBeRetrieveLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentCanBeRetrieveLicense(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocumentCanBeEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable) {
        log.debug("searchListDocumentCanBeEditLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentCanBeEditLicense(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentCanBeEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable) {
        log.debug("searchAllListDocumentCanBeEditLicense(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchListDocumentCanBeEditLicense(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListDocumentLicensed(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentLicensed(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentLicensed(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentLicensed(DocumentSearchDto documentSearchDto, Pageable pageable)
        throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentLicensed(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentLicensed(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    @Override
    public IResponseMessage searchListDocumentShared(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentShared(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentShared(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    @Override
    public IResponseMessage searchAllListDocumentShared(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("searchListDocumentShared(DocumentSearchDto: {}, Pageable: {})", documentSearchDto, pageable);
        return this.buildSearchDocumentShared(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchAllListDocumentLicensedAllUser(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        Integer isExportedLicenseToPdfStr
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}, isExportedLicenseToPdfStr: {})",
            documentSearchDto,
            pageable,
            isExportedLicenseToPdfStr
        );
        return this.buildSearchDocumentLicensedAllUser(documentSearchDto, pageable, isExportedLicenseToPdfStr);
    }

    //    @Transactional(readOnly = true)
    @Override
    public IResponseMessage searchListAllDocumentLicensedAllUser(DocumentSearchDto documentSearchDto, Integer isExportedLicenseToPdfStr)
        throws ExecutionException, InterruptedException {
        log.debug(
            "searchListDocumentLicensed(DocumentSearchDto: {}, Pageable: {}, isExportedLicenseToPdfStr: {})",
            documentSearchDto,
            isExportedLicenseToPdfStr
        );
        return this.buildSearchListDocumentLicensedAllUser(documentSearchDto, isExportedLicenseToPdfStr);
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchListDocumentSentRequestDocumentLicense(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchListDocumentSentRequestDocumentLicense(DocumentSearchDto: {}, Pageable: {}, explainFields: {})",
            documentSearchDto,
            pageable,
            explainFields
        );
        return this.buildSearchDocumentSentRequestDocumentLicense(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchAllListDocumentSentRequestDocumentLicense(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchAllListDocumentSentRequestDocumentLicense(DocumentSearchDto: {}, Pageable: {}, explainFields: {})",
            documentSearchDto,
            pageable,
            explainFields
        );
        return this.buildSearchDocumentSentRequestDocumentLicense(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchListDocumentProcessed(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException {
        log.debug(
            "searchListDocumentProcessed(DocumentSearchDto: {}, Pageable: {}, explainFields: {})",
            documentSearchDto,
            pageable,
            explainFields
        );
        return this.buildSearchDocumentProcessed(jwtService.getCurrentUser().getId(), documentSearchDto, false, pageable);
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchAllListDocumentProcessed(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException {
        log.debug(
            "searchAllListDocumentProcessed(DocumentSearchDto: {}, Pageable: {}, explainFields: {})",
            documentSearchDto,
            pageable,
            explainFields
        );
        return this.buildSearchDocumentProcessed(jwtService.getCurrentUser().getId(), documentSearchDto, true, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage checkRecallDocOrGiveBackByDocument(UUID documentId) {
        log.debug("checkRecallDocOrGiveBackByDocument(documentId: {})", documentId);

        Document document = this.documentRepository.findById(documentId).orElseThrow(() -> new RuntimeException("Document is not found!"));

        List<StepDoc> stepDocList =
            this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                .stream()
                .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
                .toList();

        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        Integer sttInProcess = processingStepDoc.getSttInProcess();
        User user = jwtService.getCurrentUser();
        StepDoc lastStepDoc = null;

        if (
            ((document.getIsNswRequestEdit() != null && document.getIsNswRequestEdit()) ||
                (document.getIsNswWithdraw() != null && document.getIsNswWithdraw()))
        ) {
            if (processingStepDoc.getIsActionCompleted()) {
                lastStepDoc = this.nswFunction.findNextStepAfterCurrent(
                        document.getProcess().getId(),
                        user.getId(),
                        processingStepDoc.getSttInProcess()
                    ).orElse(null);

                if (lastStepDoc == null) {
                    log.debug("Bước muốn thu hồi hoặc gửi phiếu trình không tồn tại");
                    return null;
                }

                //xử lý việc khi mà đang điều chỉnh hoặc thu hồi khi mà chuyển tiếp
                if (
                    lastStepDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_EDIT.name()) ||
                    lastStepDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW.name())
                ) {
                    Boolean isRecallDoc = lastStepDoc.getIsRecallDoc();
                    if (isRecallDoc != null && isRecallDoc && !document.getIsLicensed()) {
                        if (lastStepDoc.getSttInProcess() == sttInProcess + 1) {
                            return new ResponseMessage(true, 200, "Document recall step found", ProcessActionDocEnum.RECALL_DOC);
                        } else {
                            return new ResponseMessage(
                                true,
                                200,
                                "Document give back doc step found",
                                ProcessActionDocEnum.GIVE_BACK_REQUEST
                            );
                        }
                    }
                }
            } else {
                lastStepDoc = this.nswFunction.findLastStepByUserAndProcess(
                        document.getProcess().getId(),
                        user.getId(),
                        sttInProcess
                    ).orElse(null);

                if (lastStepDoc == null) {
                    log.debug("Bước muốn thu hồi hoặc gửi phiếu trình không tồn tại");
                    return null;
                }

                //xử lý việc khi mà đang điều chỉnh hoặc thu hồi khi mà chuyển tiếp
                if (
                    lastStepDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_EDIT.name()) ||
                    lastStepDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW.name())
                ) {
                    Boolean isRecallDoc = lastStepDoc.getIsRecallDoc();
                    if (isRecallDoc != null && isRecallDoc && !document.getIsLicensed()) {
                        if (lastStepDoc.getSttInProcess() == sttInProcess - 1) {
                            return new ResponseMessage(true, 200, "Document recall step found", ProcessActionDocEnum.RECALL_DOC);
                        } else {
                            return new ResponseMessage(
                                true,
                                200,
                                "Document give back doc step found",
                                ProcessActionDocEnum.GIVE_BACK_REQUEST
                            );
                        }
                    }
                }
            }
        } else {
            if (processingStepDoc.getIsActionCompleted()) {
                return null;
            }

            lastStepDoc = this.nswFunction.findLastStepByUserAndProcess(document.getProcess().getId(), user.getId(), sttInProcess).orElse(
                    null
                );
            if (lastStepDoc != null) {
                Boolean isRecallDoc = lastStepDoc.getIsRecallDoc();
                if (isRecallDoc != null && isRecallDoc && !document.getIsLicensed()) {
                    if (lastStepDoc.getSttInProcess() == sttInProcess - 1) {
                        return new ResponseMessage(true, 200, "Document recall step found", ProcessActionDocEnum.RECALL_DOC);
                    } else {
                        return new ResponseMessage(true, 200, "Document give back doc step found", ProcessActionDocEnum.GIVE_BACK_REQUEST);
                    }
                }
            }
        }
        return null;
    }

    @Transactional(readOnly = true)
    public IResponseMessage hasGiveBackRequestByDocuments(Pageable pageable, List<UUID> documentIds, String... explainFields)
        throws ExecutionException, InterruptedException {
        User user = jwtService.getCurrentUser();
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> query = builder.createQuery(Long.class);
                Root<GiveBackRequest> giveBackRequestRoot = query.from(GiveBackRequest.class);

                Join<GiveBackRequest, Document> documentJoin = giveBackRequestRoot.join(GiveBackRequest_.DOCUMENT);
                Join<Document, ProcessDoc> processDocJoin = documentJoin.join(Document_.PROCESS);
                Join<ProcessDoc, StepDoc> stepDocJoin = processDocJoin.join(ProcessDoc_.STEP_DOCS);
                Join<StepDoc, User> userJoin = stepDocJoin.join(StepDoc_.USER_IN_STEP_DOCS);

                List<Predicate> predicateList = new ArrayList<>();

                predicateList.add(builder.equal(stepDocJoin.get(StepDoc_.IS_PROCESSING), true));
                predicateList.add(builder.equal(userJoin.get(User_.ID), user.getId()));

                predicateList.add(
                    builder.and(
                        builder.notEqual(documentJoin.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                        builder.notEqual(documentJoin.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
                    )
                );

                predicateList.add(
                    builder.or(
                        builder.equal(giveBackRequestRoot.get(GiveBackRequest_.STATUS), GiveBackRequestStatusEnum.DaGui),
                        builder.equal(giveBackRequestRoot.get(GiveBackRequest_.STATUS), GiveBackRequestStatusEnum.ChoXyLy)
                    )
                );

                if (documentIds != null && !documentIds.isEmpty()) {
                    predicateList.add(documentJoin.get(Document_.ID).in(documentIds));
                }

                query.where(predicateList.toArray(new Predicate[predicateList.size()]));
                query.select(builder.countDistinct(documentJoin));
                Long totalRecord = this.entityManager.createQuery(query).getSingleResult();
                return totalRecord;
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<GiveBackRequest> giveBackRequestRoot = query.from(GiveBackRequest.class);

        Join<GiveBackRequest, Document> documentJoin = giveBackRequestRoot.join(GiveBackRequest_.DOCUMENT);
        Join<Document, ProcessDoc> processDocJoin = documentJoin.join(Document_.PROCESS);
        Join<ProcessDoc, StepDoc> stepDocJoin = processDocJoin.join(ProcessDoc_.STEP_DOCS);
        Join<StepDoc, User> userJoin = stepDocJoin.join(StepDoc_.USER_IN_STEP_DOCS);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(builder.equal(stepDocJoin.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(builder.equal(userJoin.get(User_.ID), user.getId()));

        predicateList.add(
            builder.and(
                builder.notEqual(documentJoin.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                builder.notEqual(documentJoin.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
            )
        );

        predicateList.add(
            builder.or(
                builder.equal(giveBackRequestRoot.get(GiveBackRequest_.STATUS), GiveBackRequestStatusEnum.DaGui),
                builder.equal(giveBackRequestRoot.get(GiveBackRequest_.STATUS), GiveBackRequestStatusEnum.ChoXyLy)
            )
        );

        if (documentIds != null && !documentIds.isEmpty()) {
            predicateList.add(documentJoin.get(Document_.ID).in(documentIds));
        }

        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(documentJoin).distinct(true);
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentJoin, builder));
        }
        Query finalQuery = entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }

        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    /**
     * người dùng hiện tại có thể thực hiện các chức năng gì ở hồ sơ (gửi yêu cầu thu hồi giấy phép, gửi yêu cầu điều chỉnh giấy phép)
     *
     * @param documentId : id của hồ sơ
     * @return
     */
    @Transactional(readOnly = true)
    @Override
    public PermissionEditRetrieveLicenseDto getPermissionEditRetrieveLicenseByDocument(UUID documentId) {
        log.debug("getPermissionEditRetrieveLicenseByDocument(documentId: {}): ", documentId);
        PermissionEditRetrieveLicenseDto permissionEditRetrieveLicenseDto = new PermissionEditRetrieveLicenseDto();

        Document document =
            this.documentRepository.findById(documentId).orElseThrow(
                    () -> new RuntimeException("Document: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        // nếu đang xin thu hồi hoặc điều chỉnh -> ko thể xin thu hồi hoặc điều chỉnh nữa
        if (
            (document.getIsProcessingEditLicense() != null && document.getIsProcessingEditLicense()) ||
            (document.getIsProcessingRetrieveLicense() != null && document.getIsProcessingRetrieveLicense())
        ) {
            return permissionEditRetrieveLicenseDto;
        }

        // lấy user hiện tại \\
        User currentUser = jwtService.getCurrentUser();
        currentUser = this.userRepository.findById(currentUser.getId()).orElseThrow(
                () -> new RuntimeException("User: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
            );
        List<UUID> userGroupIdsOfUser = currentUser.getUserGroups().stream().map(UserGroup::getId).toList();

        // kiểm tra quyền gửi yêu cầu thu hồi
        ProcessDoc retrieveLicenseProcessDoc =
            this.processDocRepository.findById(document.getRetrieveLicenseProcess().getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            "RetrieveLicenseProcess: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND
                        )
                );
        List<UUID> userGroupCanBeRetrieveIds = retrieveLicenseProcessDoc.getUserGroups().stream().map(UserGroup::getId).toList();
        if (userGroupIdsOfUser.stream().anyMatch(ele -> userGroupCanBeRetrieveIds.stream().anyMatch(ele1 -> ele1.equals(ele)))) {
            permissionEditRetrieveLicenseDto.setIsRetrieveLicense(true);
        }

        // kiểm tra quyền gửi yêu cầu điều chỉnh
        ProcessDoc processDoc =
            this.processDocRepository.findById(document.getEditLicenseProcess().getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            "EditLicenseProcess: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND
                        )
                );
        List<UUID> userGroupCanBeEditIds = processDoc.getUserGroups().stream().map(UserGroup::getId).toList();
        if (userGroupIdsOfUser.stream().anyMatch(ele -> userGroupCanBeEditIds.stream().anyMatch(ele1 -> ele1.equals(ele)))) {
            permissionEditRetrieveLicenseDto.setIsEditLicense(true);
        }
        return permissionEditRetrieveLicenseDto;
    }

    @Transactional(readOnly = true)
    @Override
    public Map<UUID, PermissionEditRetrieveLicenseDto> getPermissionEditRetrieveLicenseByDocuments(List<UUID> documentIds) {
        log.debug("getPermissionEditRetrieveLicenseByDocuments(documentIds: {}): ", documentIds);

        // Lấy user hiện tại
        User currentUser = jwtService.getCurrentUser();
        currentUser = this.userRepository.findById(currentUser.getId()).orElseThrow(
                () -> new RuntimeException("User: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
            );
        List<UUID> userGroupIdsOfUser = currentUser.getUserGroups().stream().map(UserGroup::getId).toList();

        // Lấy danh sách các Document từ documentIds
        List<Document> documents = this.documentRepository.findAllById(documentIds);

        // Tạo Map chứa kết quả
        Map<UUID, PermissionEditRetrieveLicenseDto> result = new HashMap<>();

        // Kiểm tra và xử lý từng Document
        for (Document document : documents) {
            PermissionEditRetrieveLicenseDto dto = new PermissionEditRetrieveLicenseDto();

            // Nếu đang xin thu hồi hoặc điều chỉnh, không thể thực hiện nữa
            if (
                (document.getIsProcessingEditLicense() != null && document.getIsProcessingEditLicense()) ||
                (document.getIsProcessingRetrieveLicense() != null && document.getIsProcessingRetrieveLicense())
            ) {
                result.put(document.getId(), dto); // Trả về DTO mặc định
                continue;
            }

            // Kiểm tra quyền gửi yêu cầu thu hồi
            ProcessDoc retrieveLicenseProcessDoc =
                this.processDocRepository.findById(document.getRetrieveLicenseProcess().getId()).orElseThrow(
                        () ->
                            new RuntimeException(
                                "RetrieveLicenseProcess: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND
                            )
                    );
            List<UUID> userGroupCanBeRetrieveIds = retrieveLicenseProcessDoc.getUserGroups().stream().map(UserGroup::getId).toList();
            if (userGroupIdsOfUser.stream().anyMatch(ele -> userGroupCanBeRetrieveIds.contains(ele))) {
                dto.setIsRetrieveLicense(true);
            }

            // Kiểm tra quyền gửi yêu cầu điều chỉnh
            ProcessDoc processDoc =
                this.processDocRepository.findById(document.getEditLicenseProcess().getId()).orElseThrow(
                        () ->
                            new RuntimeException(
                                "EditLicenseProcess: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND
                            )
                    );
            List<UUID> userGroupCanBeEditIds = processDoc.getUserGroups().stream().map(UserGroup::getId).toList();
            if (userGroupIdsOfUser.stream().anyMatch(ele -> userGroupCanBeEditIds.contains(ele))) {
                dto.setIsEditLicense(true);
            }

            result.put(document.getId(), dto);
        }

        return result;
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchDocumentCanExecuteAction(
        ProcessActionDocEnum action,
        LoaiQuyTrinhEnum loaiQuyTrinh,
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchAllDocumentCanExecuteAction(action: {}, loaiQuyTrinh: {}, documentSearchDto: {}, pageable: {}," +
            " explainFields: {}): ",
            action,
            loaiQuyTrinh,
            documentSearchDto,
            pageable,
            explainFields
        );
        User currentUser = this.jwtService.getCurrentUser();
        return this.buildSearchDocumentCanExecuteAction(
                currentUser.getId(),
                documentSearchDto,
                action,
                loaiQuyTrinh,
                false,
                pageable,
                explainFields
            );
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchAllDocumentCanExecuteAction(
        ProcessActionDocEnum action,
        LoaiQuyTrinhEnum loaiQuyTrinh,
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchAllDocumentCanExecuteAction(action: {}, loaiQuyTrinh: {}, documentSearchDto: {}, pageable: {}," +
            " explainFields: {}): ",
            action,
            loaiQuyTrinh,
            documentSearchDto,
            pageable,
            explainFields
        );
        User currentUser = this.jwtService.getCurrentUser();
        return this.buildSearchDocumentCanExecuteAction(
                currentUser.getId(),
                documentSearchDto,
                action,
                loaiQuyTrinh,
                true,
                pageable,
                explainFields
            );
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchAllListDocumentCanExecuteAction(
        ProcessActionDocEnum action,
        LoaiQuyTrinhEnum loaiQuyTrinh,
        DocumentSearchDto documentSearchDto,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchAllDocumentCanExecuteAction(action: {}, loaiQuyTrinh: {}, documentSearchDto: {}," + " explainFields: {}): ",
            action,
            loaiQuyTrinh,
            documentSearchDto,
            explainFields
        );
        User currentUser = this.jwtService.getCurrentUser();
        return this.buildListSearchDocumentCanExecuteAction(
                currentUser.getId(),
                documentSearchDto,
                action,
                loaiQuyTrinh,
                true,
                explainFields
            );
    }

    @Override
    //    @Transactional(readOnly = true)
    public IResponseMessage searchDocumentLicensedShareData(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchDocumentLicensed(documentSearchDto: {}, pageable: {}, explainFields: {}): ",
            documentSearchDto,
            pageable,
            explainFields
        );
        return this.buildSearchDocumentLicensedShareData(documentSearchDto, false, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAllDocumentLicensedShareData(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        log.debug(
            "searchDocumentLicensed(documentSearchDto: {}, pageable: {}, explainFields: {}): ",
            documentSearchDto,
            pageable,
            explainFields
        );
        return this.buildSearchDocumentLicensedShareData(documentSearchDto, true, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public DashBoardResponseDto countDocumentNeedToProcess(DashBoardRequestDto dashBoardRequestDto) {
        log.debug("countDocumentNeedToProcess(dashBoardRequestDto: {}): ", dashBoardRequestDto);

        User currentUser = this.jwtService.getCurrentUser();
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = builder.createQuery(Long.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);
        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.equal(documentRoot.get(Document_.ID), stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID))
        );
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), currentUser.getId()));

        predicateList.add(
            builder.and(
                builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
            )
        );

        return DashBoardResponseDto.builder()
            .quantity(this.buildCount(builder, query, documentRoot, predicateList, dashBoardRequestDto, false))
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashBoardResponseDto countDocumentLicensed(DashBoardRequestDto dashBoardRequestDto) {
        log.debug("countDocumentLicensed(dashBoardRequestDto: {}): ", dashBoardRequestDto);

        //        User currentUser = this.jwtService.getCurrentUser();
        //        Set<UUID> userGroupIds = this.userRepository.findById(currentUser.getId())
        //            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND))
        //            .getUserGroups().stream().map(ele -> ele.getId()).collect(Collectors.toSet());

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = builder.createQuery(Long.class);
        Root<Document> documentRoot = query.from(Document.class);
        List<Predicate> predicateList = new ArrayList<>();
        //        predicateList.add(
        //            builder.or(
        //                builder.in(documentRoot.get(Document_.RETRIEVE_LICENSE_PROCESS).get(ProcessDoc_.USER_GROUPS).get(UserGroup_.ID)).value(userGroupIds),
        //                builder.in(documentRoot.get(Document_.EDIT_LICENSE_PROCESS).get(ProcessDoc_.USER_GROUPS).get(UserGroup_.ID)).value(userGroupIds)
        //            )
        //        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
        predicateList.add(builder.notEqual(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), true));

        return DashBoardResponseDto.builder()
            .quantity(this.buildCount(builder, query, documentRoot, predicateList, dashBoardRequestDto, true))
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashBoardResponseDto countDocumentNeedToProcessEditLicense(DashBoardRequestDto dashBoardRequestDto) {
        log.debug("countDocumentNeedToProcessEditLicense(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        User currentUser = this.jwtService.getCurrentUser();
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = builder.createQuery(Long.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.equal(stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep)
        );
        predicateList.add(
            builder.equal(
                stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID),
                documentRoot.get(Document_.EDIT_LICENSE_PROCESS).get(ProcessDoc_.ID)
            )
        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), currentUser.getId()));

        return DashBoardResponseDto.builder()
            .quantity(this.buildCount(builder, query, documentRoot, predicateList, dashBoardRequestDto, false))
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashBoardResponseDto countDocumentNeedToProcessRetrieveLicense(DashBoardRequestDto dashBoardRequestDto) {
        log.debug("countDocumentNeedToProcessRetrieveLicense(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        User currentUser = this.jwtService.getCurrentUser();
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = builder.createQuery(Long.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.equal(stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep)
        );
        predicateList.add(
            builder.equal(
                stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID),
                documentRoot.get(Document_.RETRIEVE_LICENSE_PROCESS).get(ProcessDoc_.ID)
            )
        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), currentUser.getId()));

        return DashBoardResponseDto.builder()
            .quantity(this.buildCount(builder, query, documentRoot, predicateList, dashBoardRequestDto, false))
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashBoardResponseDto countDocumentFollowing(DashBoardRequestDto dashBoardRequestDto) {
        log.debug("countDocumentFollowing(dashBoardRequestDto: {}): ", dashBoardRequestDto);
        return DashBoardResponseDto.builder().quantity(0L).build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashBoardResponseDto countDocument(DashBoardRequestDto dashBoardRequestDto) {
        log.debug("countDocument(dashBoardRequestDto: {}): ", dashBoardRequestDto);

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = builder.createQuery(Long.class);
        Root<Document> documentRoot = query.from(Document.class);
        List<Predicate> predicateList = new ArrayList<>();

        return DashBoardResponseDto.builder()
            .quantity(this.buildCount(builder, query, documentRoot, predicateList, dashBoardRequestDto, false))
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentCustomResponseDTO getFullDataById(UUID documentId) {
        log.debug("getFullDataByIds(documentId: {}): ", documentId);
        Document document =
            this.documentRepository.findById(documentId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        return this.covertToDtoFullData(document);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentCustomResponseDTO> getFullDataByIds(Set<UUID> documentIds) {
        log.debug("getFullDataByIds(documentIds: {}): ", documentIds);
        List<Document> documents = this.documentRepository.findAllByIdIn(documentIds);
        return documents.stream().map(this::covertToDtoFullData).toList();
    }

    private final String KEY_CONGVAN_TIEN_XUATKHAU_C04 = "CongVanTienXuatKhau_C04";
    private final String FORMAT_CONGVAN_TIEN_XUATKHAU_C04 = "${STT}/TBTXK-HC/${YY}";

    @Override
    @Transactional
    public String getDispatchNumberByDocument(UUID documentId) {
        log.debug("getDispatchNumberByDocument(documentId: {}): ", documentId);
        Document document =
            this.documentRepository.findById(documentId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        if (!Strings.isNullOrEmpty(document.getDispatchNumberCVC04())) {
            return document.getDispatchNumberCVC04();
        } else {
            String dispatchNumberCVC04 =
                this.generateLicenseNumberUtil.generateNumber(this.KEY_CONGVAN_TIEN_XUATKHAU_C04, this.FORMAT_CONGVAN_TIEN_XUATKHAU_C04);
            document.setDispatchNumberCVC04(dispatchNumberCVC04);
            this.documentRepository.save(document);
            return dispatchNumberCVC04;
        }
    }

    @Override
    @Transactional
    public Map<UUID, String> getDispatchNumberByDocuments(Set<UUID> documentIds) {
        Map<UUID, String> result = new HashMap<>();
        for (UUID documentId : documentIds) {
            result.put(documentId, this.getDispatchNumberByDocument(documentId));
        }
        return result;
    }

    // danh sanh sách hồ sơ cần xử lý
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchDocumentNeedToProcess(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> query = builder.createQuery(Long.class);
                Root<Document> documentRoot = query.from(Document.class);
                Root<StepDoc> stepDocRoot = query.from(StepDoc.class);
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.equal(
                        documentRoot.get(Document_.ID),
                        stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID)
                    )
                );
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));

                predicateList.add(
                    builder.and(
                        builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                        builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
                    )
                );

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicateSearch =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
                if (predicateSearch != null && !predicateSearch.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(predicateSearch.toArray(new Predicate[predicateSearch.size()])));
                    } else {
                        predicateList.addAll(predicateSearch);
                    }
                }
                query.where(predicateList.toArray(new Predicate[predicateList.size()]));
                query.select(builder.count(documentRoot.get(Document_.ID)));
                Long totalRecord = this.entityManager.createQuery(query).getSingleResult();
                return totalRecord;
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.equal(documentRoot.get(Document_.ID), stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID))
        );
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));

        predicateList.add(
            builder.and(
                builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
            )
        );

        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicateSearch =
            this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
        if (predicateSearch != null && !predicateSearch.isEmpty()) {
            if (isSearchAll) {
                predicateList.add(builder.or(predicateSearch.toArray(new Predicate[predicateSearch.size()])));
            } else {
                predicateList.addAll(predicateSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(documentRoot);
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }

        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    // ds hồ sơ có thể cấp giấy phép
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchDocumentCanBeLicensing(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL);

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Object> searchCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Document> query = builder.createQuery(Document.class);
                Root<Document> documentRoot = query.from(Document.class);
                Root<StepDoc> stepDocRoot = query.from(StepDoc.class);

                //  hồ cơ chưa cấp phép và đang ở bước quy trình có chức năng 'Cấp giấy phép'
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.equal(
                        documentRoot.get(Document_.ID),
                        stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID)
                    )
                );
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_LICENSING_NSW_DOC), true));
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));
                predicateList.add(builder.notEqual(documentRoot.get(Document_.IS_LICENSED), true));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> searchPredicate =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
                if (searchPredicate != null && !searchPredicate.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(searchPredicate.toArray(new Predicate[searchPredicate.size()])));
                    } else {
                        predicateList.addAll(searchPredicate);
                    }
                }

                query.where(predicateList.toArray(new Predicate[predicateList.size()]));

                query.select(documentRoot);
                if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
                    query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
                }
                Query finalQuery = entityManager.createQuery(query);
                if (pageable.getPageSize() > 0) {
                    finalQuery.setFirstResult((int) pageable.getOffset());
                    finalQuery.setMaxResults(pageable.getPageSize());
                }
                //            return finalQuery.getResultList().stream().map(ele -> this.documentMapper.toDto((Document) ele)).collect(Collectors.toList());
                return this.convertDocumentToDto(finalQuery.getResultList());
            },
            executor
        );

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> query = builder.createQuery(Long.class);
                Root<Document> documentRoot = query.from(Document.class);
                Root<StepDoc> stepDocRoot = query.from(StepDoc.class);

                // hồ cơ chưa cấp phép và đang ở bước quy trình có chức năng 'Cấp giấy phép'
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.equal(
                        documentRoot.get(Document_.ID),
                        stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID)
                    )
                );
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_LICENSING_NSW_DOC), true));
                predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), false));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicateSearch =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
                if (predicateSearch != null && !predicateSearch.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(predicateSearch.toArray(new Predicate[predicateSearch.size()])));
                    } else {
                        predicateList.addAll(predicateSearch);
                    }
                }
                query.where(predicateList.toArray(new Predicate[predicateList.size()]));
                query.select(builder.count(documentRoot.get(Document_.ID)));
                Long totalRecord = this.entityManager.createQuery(query).getSingleResult();
                return totalRecord;
            },
            executor
        );

        CompletableFuture<PageResponseMessage> combinedFuture = searchCompletableFuture.thenCombineAsync(
            countCompletableFuture,
            (data, count) -> {
                return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), count, data);
            },
            executor
        );
        try {
            return combinedFuture.get();
        } catch (InterruptedException | ExecutionException ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex);
        }
    }

    // ds hồ sơ đang cần xử lý thu hồi giấy phép
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchListDocumentNeedToPrecessRetrieveLicense(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSeasrchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);
                Root<StepDoc> countStepDocRoot = countQuery.from(StepDoc.class);

                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.equal(
                        countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH),
                        LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep
                    )
                );
                predicateList.add(
                    builder.equal(
                        countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID),
                        countDocumentRoot.get(Document_.RETRIEVE_LICENSE_PROCESS).get(ProcessDoc_.ID)
                    )
                );
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true));
                predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.IS_PROCESSING), true));
                predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto, explainFields);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSeasrchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }
                countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                countQuery.select(builder.count(countDocumentRoot.get(Document_.ID)));
                Long totalRecord = this.entityManager.createQuery(countQuery).getSingleResult();
                return totalRecord;
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.equal(stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep)
        );
        predicateList.add(
            builder.equal(
                stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID),
                documentRoot.get(Document_.RETRIEVE_LICENSE_PROCESS).get(ProcessDoc_.ID)
            )
        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));

        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch =
            this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSeasrchAll) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(documentRoot);
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    // ds hồ sơ đang cần xử lý điều chỉnh giấy phép
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchListDocumentNeedToPrecessEditLicense(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSeasrchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }
        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);
                Root<StepDoc> countStepDocRoot = countQuery.from(StepDoc.class);

                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.equal(
                        countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH),
                        LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep
                    )
                );
                predicateList.add(
                    builder.equal(
                        countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID),
                        countDocumentRoot.get(Document_.EDIT_LICENSE_PROCESS).get(ProcessDoc_.ID)
                    )
                );
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true));
                predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.IS_PROCESSING), true));
                predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto, explainFields);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSeasrchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }
                countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                countQuery.select(builder.count(countDocumentRoot.get(Document_.ID)));
                Long totalRecord = this.entityManager.createQuery(countQuery).getSingleResult();
                return totalRecord;
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.equal(stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep)
        );
        predicateList.add(
            builder.equal(
                stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID),
                documentRoot.get(Document_.EDIT_LICENSE_PROCESS).get(ProcessDoc_.ID)
            )
        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));

        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch =
            this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSeasrchAll) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(documentRoot);
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchListDocumentNeedToAction(
        UUID userId,
        ProcessActionDocEnum action,
        DocumentSearchDto documentSearchDto,
        LoaiQuyTrinhEnum loaiQuyTrinhEnum,
        Pageable pageable
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Document> cq = cb.createQuery(Document.class);
        Root<Document> document = cq.from(Document.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.addAll(hibernateUtil.buildSearchQuery(document, null, Document.class, documentSearchDto));

        Predicate mainProcessPredicate = null;
        Predicate editLicenseProcessPredicate = null;
        Predicate retrieveLicenseProcessPredicate = null;

        if (loaiQuyTrinhEnum == null || loaiQuyTrinhEnum == LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo) {
            Join<Document, ProcessDoc> process = document.join(Document_.PROCESS, JoinType.LEFT);
            Join<ProcessDoc, StepDoc> stepDoc = process.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);
            Join<StepDoc, User> userInStepDoc = stepDoc.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
            mainProcessPredicate = buildActionPredicate(cb, stepDoc, userInStepDoc, userId, action);
        } else if (loaiQuyTrinhEnum == null || loaiQuyTrinhEnum == LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep) {
            Join<Document, ProcessDoc> editLicenseProcess = document.join(Document_.EDIT_LICENSE_PROCESS, JoinType.LEFT);
            Join<ProcessDoc, StepDoc> editLicenseStepDoc = editLicenseProcess.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);
            Join<StepDoc, User> editLicenseUserInStepDoc = editLicenseStepDoc.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
            editLicenseProcessPredicate = buildActionPredicate(cb, editLicenseStepDoc, editLicenseUserInStepDoc, userId, action);
        } else if (loaiQuyTrinhEnum == null || loaiQuyTrinhEnum == LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep) {
            Join<Document, ProcessDoc> retrieveLicenseProcess = document.join(Document_.RETRIEVE_LICENSE_PROCESS, JoinType.LEFT);
            Join<ProcessDoc, StepDoc> retrieveLicenseStepDoc = retrieveLicenseProcess.join(ProcessDoc_.STEP_DOCS, JoinType.LEFT);
            Join<StepDoc, User> retrieveLicenseUserInStepDoc = retrieveLicenseStepDoc.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.LEFT);
            retrieveLicenseProcessPredicate = buildActionPredicate(
                cb,
                retrieveLicenseStepDoc,
                retrieveLicenseUserInStepDoc,
                userId,
                action
            );
        }

        if (mainProcessPredicate != null) {
            predicates.add(mainProcessPredicate);
        }
        if (editLicenseProcessPredicate != null) {
            predicates.add(editLicenseProcessPredicate);
        }
        if (retrieveLicenseProcessPredicate != null) {
            predicates.add(retrieveLicenseProcessPredicate);
        }

        cq.select(document).distinct(true).where(cb.or(predicates.toArray(new Predicate[0])));

        if (pageable.getSort().isSorted()) {
            List<Order> orders = new ArrayList<>();
            for (Sort.Order sortOrder : pageable.getSort()) {
                String property = sortOrder.getProperty();
                if (sortOrder.isAscending()) {
                    orders.add(cb.asc(document.get(property)));
                } else {
                    orders.add(cb.desc(document.get(property)));
                }
            }
            cq.orderBy(orders);
        } else {
            cq.orderBy(cb.desc(document.get(Document_.MODIFIED_DATE)));
        }

        List<Document> documents = entityManager.createQuery(cq).getResultList();

        List<DocumentWithUsersDTO> dataSearchWithNextStepDoc = new ArrayList<>();
        List<DocumentWithUsersDTO> dataSearchWithoutNextStepDoc = new ArrayList<>();

        documents.forEach(doc -> {
            DocumentDTO documentDTO = this.documentMapper.toDto(doc);

            List<UserDTO> nextStepUserDTOS = new ArrayList<>();
            UserDTO nextStepDefaultUserDTO = null;

            if (action == ProcessActionDocEnum.ACCEPT) {
                Set<StepDoc> currentStepDocs = doc.getIsProcessingEditLicense()
                    ? doc.getEditLicenseProcess().getStepDocs()
                    : (doc.getIsProcessingRetrieveLicense()
                            ? doc.getRetrieveLicenseProcess().getStepDocs()
                            : doc.getProcess().getStepDocs());

                StepDoc currentStepDoc = currentStepDocs.stream().filter(StepDoc::getIsProcessing).findFirst().orElse(null);

                if (currentStepDoc != null) {
                    Integer nextStepOrder = currentStepDoc.getSttInProcess() + 1;
                    StepDoc nextStepDoc = currentStepDocs
                        .stream()
                        .filter(stepDoc -> stepDoc.getSttInProcess().equals(nextStepOrder))
                        .findFirst()
                        .orElse(null);

                    if (nextStepDoc != null) {
                        UserGroup userGroup = nextStepDoc.getUserGroup();
                        if (userGroup != null) {
                            nextStepUserDTOS = userGroup
                                .getUsers()
                                .stream()
                                .map(user -> userMapper.toDto(user))
                                .collect(Collectors.toList());
                        }

                        if (nextStepDoc.getDefaultUser() != null) {
                            nextStepDefaultUserDTO = userMapper.toDto(nextStepDoc.getDefaultUser());
                        }

                        dataSearchWithNextStepDoc.add(new DocumentWithUsersDTO(documentDTO, nextStepDefaultUserDTO, nextStepUserDTOS));
                    } else {
                        if (!doc.getIsProcessingEditLicense() && !doc.getIsProcessingRetrieveLicense()) {
                            dataSearchWithoutNextStepDoc.add(new DocumentWithUsersDTO(documentDTO, null, null));
                        }
                    }
                }
            } else if (action == ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC && doc.getIsProcessingEditLicense()) {
                Set<StepDoc> currentStepDocs = doc.getEditLicenseProcess().getStepDocs();

                StepDoc currentStepDoc = currentStepDocs.stream().filter(StepDoc::getIsProcessing).findFirst().orElse(null);

                if (currentStepDoc != null) {
                    Integer nextStepOrder = currentStepDoc.getSttInProcess() + 1;
                    StepDoc nextStepDoc = currentStepDocs
                        .stream()
                        .filter(stepDoc -> stepDoc.getSttInProcess().equals(nextStepOrder))
                        .findFirst()
                        .orElse(null);

                    if (nextStepDoc == null) {
                        dataSearchWithoutNextStepDoc.add(new DocumentWithUsersDTO(documentDTO, null, null));
                    }
                }
            } else if (action == ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC && doc.getIsProcessingRetrieveLicense()) {
                Set<StepDoc> currentStepDocs = doc.getRetrieveLicenseProcess().getStepDocs();

                StepDoc currentStepDoc = currentStepDocs.stream().filter(StepDoc::getIsProcessing).findFirst().orElse(null);

                if (currentStepDoc != null) {
                    Integer nextStepOrder = currentStepDoc.getSttInProcess() + 1;
                    StepDoc nextStepDoc = currentStepDocs
                        .stream()
                        .filter(stepDoc -> stepDoc.getSttInProcess().equals(nextStepOrder))
                        .findFirst()
                        .orElse(null);

                    if (nextStepDoc == null) {
                        dataSearchWithoutNextStepDoc.add(new DocumentWithUsersDTO(documentDTO, null, null));
                    }
                }
            } else if (action == ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC) {
                Set<StepDoc> currentStepDocs = doc.getRetrieveLicenseProcess().getStepDocs();

                StepDoc nextStepDoc = currentStepDocs
                    .stream()
                    .filter(stepDoc -> stepDoc.getSttInProcess().equals(1))
                    .findFirst()
                    .orElse(null);

                if (nextStepDoc != null) {
                    UserGroup userGroup = nextStepDoc.getUserGroup();
                    if (userGroup != null) {
                        nextStepUserDTOS = userGroup.getUsers().stream().map(user -> userMapper.toDto(user)).collect(Collectors.toList());
                    }

                    if (nextStepDoc.getDefaultUser() != null) {
                        nextStepDefaultUserDTO = userMapper.toDto(nextStepDoc.getDefaultUser());
                    }

                    dataSearchWithNextStepDoc.add(new DocumentWithUsersDTO(documentDTO, nextStepDefaultUserDTO, nextStepUserDTOS));
                }
            }
        });

        List<DocumentWithUsersDTO> dataSearch = new ArrayList<>();
        dataSearch.addAll(dataSearchWithNextStepDoc);
        dataSearch.addAll(dataSearchWithoutNextStepDoc);

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), (long) dataSearch.size(), dataSearch);
    }

    // ds hồ sơ đang cần xử lý điều chỉnh giấy phép
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchListDocument(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSeasrchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);

                List<Predicate> predicateList = new ArrayList<>();

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto, explainFields);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSeasrchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }
                countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                countQuery.select(builder.count(countDocumentRoot.get(Document_.ID)));
                Long totalRecord = this.entityManager.createQuery(countQuery).getSingleResult();
                return totalRecord;
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);

        List<Predicate> predicateList = new ArrayList<>();
        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch =
            this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSeasrchAll) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(documentRoot);
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    // ds hồ có có thể thu hồi giấy phép
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchListDocumentCanBeRetrieveLicense(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL);
        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Object> searchCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Document> query = builder.createQuery(Document.class);
                Root<Document> documentRoot = query.from(Document.class);

                // hồ sơ đã cấp phép và chưa thu hồi
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));
                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }
                List<Predicate> searchPredicate =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
                if (searchPredicate != null && !searchPredicate.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(searchPredicate.toArray(new Predicate[searchPredicate.size()])));
                    } else {
                        predicateList.addAll(searchPredicate);
                    }
                }

                query.where(predicateList.toArray(new Predicate[predicateList.size()]));

                query.select(documentRoot);
                if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
                    query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
                }
                Query finalQuery = entityManager.createQuery(query);
                if (pageable.getPageSize() > 0) {
                    finalQuery.setFirstResult((int) pageable.getOffset());
                    finalQuery.setMaxResults(pageable.getPageSize());
                }
                //            return finalQuery.getResultList().stream().map(ele -> this.documentMapper.toDto((Document) ele)).collect(Collectors.toList());
                return this.convertDocumentToDto(finalQuery.getResultList());
            },
            executor
        );

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> query = builder.createQuery(Long.class);
                Root<Document> documentRoot = query.from(Document.class);

                // hồ sơ đã cấp phép và chưa thu hồi
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));
                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> searchPredicate =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
                if (searchPredicate != null && !searchPredicate.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(searchPredicate.toArray(new Predicate[searchPredicate.size()])));
                    } else {
                        predicateList.addAll(searchPredicate);
                    }
                }
                query.where(predicateList.toArray(new Predicate[predicateList.size()]));
                query.select(builder.count(documentRoot.get(Document_.ID)));
                Long totalRecord = this.entityManager.createQuery(query).getSingleResult();
                return totalRecord;
            },
            executor
        );

        CompletableFuture<PageResponseMessage> combinedFuture = searchCompletableFuture.thenCombineAsync(
            countCompletableFuture,
            (data, count) -> {
                return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), count, data);
            },
            executor
        );
        try {
            return combinedFuture.get();
        } catch (InterruptedException | ExecutionException ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex);
        }
    }

    // ds hồ sơ có thể điều chỉnh giấy phép
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearchListDocumentCanBeEditLicense(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL);
        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Object> searchCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Document> query = builder.createQuery(Document.class);
                Root<Document> documentRoot = query.from(Document.class);

                // hồ sơ đã cấp gấy phép và chưa thu hồi \\
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));
                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> searchPredicate =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
                if (searchPredicate != null && !searchPredicate.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(searchPredicate.toArray(new Predicate[searchPredicate.size()])));
                    } else {
                        predicateList.addAll(searchPredicate);
                    }
                }
                query.where(predicateList.toArray(new Predicate[predicateList.size()]));

                query.select(documentRoot);
                if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
                    query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
                }
                Query finalQuery = entityManager.createQuery(query);
                if (pageable.getPageSize() > 0) {
                    finalQuery.setFirstResult((int) pageable.getOffset());
                    finalQuery.setMaxResults(pageable.getPageSize());
                }
                //            return finalQuery.getResultList().stream().map(ele -> this.documentMapper.toDto((Document) ele)).collect(Collectors.toList());
                return this.convertDocumentToDto(finalQuery.getResultList());
            },
            executor
        );

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> query = builder.createQuery(Long.class);
                Root<Document> documentRoot = query.from(Document.class);

                // hồ sơ đã cấp gấy phép và chưa thu hồi \\
                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
                predicateList.add(builder.equal(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));
                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> searchPredicate =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto, explainFields);
                if (searchPredicate != null && !searchPredicate.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(searchPredicate.toArray(new Predicate[searchPredicate.size()])));
                    } else {
                        predicateList.addAll(searchPredicate);
                    }
                }
                query.where(predicateList.toArray(new Predicate[predicateList.size()]));

                query.select(builder.count(documentRoot.get(Document_.ID)));
                Long totalRecord = this.entityManager.createQuery(query).getSingleResult();
                return totalRecord;
            },
            executor
        );

        CompletableFuture<PageResponseMessage> combinedFuture = searchCompletableFuture.thenCombineAsync(
            countCompletableFuture,
            (data, count) -> {
                return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), count, data);
            },
            executor
        );
        try {
            return combinedFuture.get();
        } catch (InterruptedException | ExecutionException ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex);
        }
    }

    // danh sách hồ sơ đã cấp phép
    @Transactional(readOnly = true)
    public IResponseMessage buildSearchDocumentLicensed(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        //        Set<UUID> userGroupIds = this.userRepository.findById(userId)
        //            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND))
        //            .getUserGroups().stream().map(ele -> ele.getId()).collect(Collectors.toSet());

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);

                List<Predicate> predicateList = new ArrayList<>();
                //            predicateList.add(
                //                builder.or(
                //                    builder.in(countDocumentRoot.get(Document_.RETRIEVE_LICENSE_PROCESS).get(ProcessDoc_.USER_GROUPS).get(UserGroup_.ID)).value(userGroupIds),
                //                    builder.in(countDocumentRoot.get(Document_.EDIT_LICENSE_PROCESS).get(ProcessDoc_.USER_GROUPS).get(UserGroup_.ID)).value(userGroupIds)
                //                )
                //            );
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_LICENSED), true));
                predicateList.add(builder.notEqual(countDocumentRoot.get(Document_.IS_RETRIEVE_LICENSE), true));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }

                countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                countQuery.select(builder.countDistinct(countDocumentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(countQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);

        List<Predicate> predicateList = new ArrayList<>();
        //        predicateList.add(
        //            builder.or(
        //                builder.in(documentRoot.get(Document_.RETRIEVE_LICENSE_PROCESS).get(ProcessDoc_.USER_GROUPS).get(UserGroup_.ID)).value(userGroupIds),
        //                builder.in(documentRoot.get(Document_.EDIT_LICENSE_PROCESS).get(ProcessDoc_.USER_GROUPS).get(UserGroup_.ID)).value(userGroupIds)
        //            )
        //        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
        predicateList.add(builder.notEqual(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), true));
        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSearchAll) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(documentRoot);
        query.distinct(true);
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    // danh sách hồ sơ đã cấp phép
    @Transactional(readOnly = true)
    public IResponseMessage buildSearchDocumentShared(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);

                List<Predicate> predicateList = new ArrayList<>();

                predicateList.add(builder.equal(countDocumentRoot.get(Document_.USER_SHAREDS).get(UserDocumentShared_.USER).get(User_.ID), userId));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }

                countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                countQuery.select(builder.countDistinct(countDocumentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(countQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);

        List<Predicate> predicateList = new ArrayList<>();

        predicateList.add(builder.equal(documentRoot.get(Document_.USER_SHAREDS).get(UserDocumentShared_.USER).get(User_.ID), userId));

        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSearchAll) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        query.select(documentRoot);
        query.distinct(true);
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    @Transactional(readOnly = true)
    public IResponseMessage buildSearchDocumentLicensedAllUser(
        DocumentSearchDto documentSearchDto,
        Pageable pageable,
        Integer isExportedLicenseToPdfStr
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        // Xây dựng tiêu chí đếm số lượng kết quả
        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);

                List<Predicate> predicateList = new ArrayList<>();

                // Thêm điều kiện is_license = true và is_retrieve = false
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_LICENSED), true));
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                if (isExportedLicenseToPdfStr != 0) {
                    Boolean isExportedLicenseToPdf = (isExportedLicenseToPdfStr == 1) ? Boolean.TRUE : Boolean.FALSE;
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_SEND_GP_C04), isExportedLicenseToPdf));
                }

                if (documentSearchDto.getIssuedDate_Start() != null) {
                    predicateList.add(
                        builder.greaterThanOrEqualTo(countDocumentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_Start())
                    );
                }

                if (documentSearchDto.getIssuedDate_End() != null) {
                    predicateList.add(
                        builder.lessThanOrEqualTo(countDocumentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_End())
                    );
                }

                // Thêm các điều kiện tìm kiếm từ DocumentSearchDto
                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                }

                countQuery.where(predicateList.toArray(new Predicate[0]));
                countQuery.select(builder.countDistinct(countDocumentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(countQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        // Xây dựng tiêu chí truy vấn để lấy danh sách kết quả
        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);

        List<Predicate> predicateList = new ArrayList<>();

        // Thêm điều kiện is_license = true và is_retrieve = false
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));

        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        if (isExportedLicenseToPdfStr != 0) {
            Boolean isExportedLicenseToPdf = (isExportedLicenseToPdfStr == 1) ? Boolean.TRUE : Boolean.FALSE;
            predicateList.add(builder.equal(documentRoot.get(Document_.IS_SEND_GP_C04), isExportedLicenseToPdf));
        }

        if (documentSearchDto.getIssuedDate_Start() != null) {
            predicateList.add(
                builder.greaterThanOrEqualTo(documentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_Start())
            );
        }

        if (documentSearchDto.getIssuedDate_End() != null) {
            predicateList.add(builder.lessThanOrEqualTo(documentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_End()));
        }

        // Thêm các điều kiện tìm kiếm từ DocumentSearchDto
        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
        }

        query.where(predicateList.toArray(new Predicate[0]));
        query.select(documentRoot);
        query.distinct(true);

        // Áp dụng sắp xếp nếu có trong pageable
        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }

        // Thực hiện truy vấn
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        // Trả về kết quả tìm kiếm dưới dạng trang
        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    @Transactional(readOnly = true)
    public IResponseMessage buildSearchListDocumentLicensedAllUser(DocumentSearchDto documentSearchDto, Integer isExportedLicenseToPdfStr)
        throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        // Xây dựng tiêu chí đếm số lượng kết quả
        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);

                List<Predicate> predicateList = new ArrayList<>();

                // Thêm điều kiện is_license = true và is_retrieve = false
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_LICENSED), true));
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                if (isExportedLicenseToPdfStr != 0) {
                    Boolean isExportedLicenseToPdf = (isExportedLicenseToPdfStr == 1) ? Boolean.TRUE : Boolean.FALSE;
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_SEND_GP_C04), isExportedLicenseToPdf));
                }

                if (documentSearchDto.getIssuedDate_Start() != null) {
                    predicateList.add(
                        builder.greaterThanOrEqualTo(countDocumentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_Start())
                    );
                }

                if (documentSearchDto.getIssuedDate_End() != null) {
                    predicateList.add(
                        builder.lessThanOrEqualTo(countDocumentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_End())
                    );
                }

                // Thêm các điều kiện tìm kiếm từ DocumentSearchDto
                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                }

                countQuery.where(predicateList.toArray(new Predicate[0]));
                countQuery.select(builder.countDistinct(countDocumentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(countQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        // Xây dựng tiêu chí truy vấn để lấy danh sách kết quả
        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);

        List<Predicate> predicateList = new ArrayList<>();

        // Thêm điều kiện is_license = true và is_retrieve = false
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_LICENSED), true));
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_RETRIEVE_LICENSE), false));

        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        if (isExportedLicenseToPdfStr != 0) {
            Boolean isExportedLicenseToPdf = (isExportedLicenseToPdfStr == 1) ? Boolean.TRUE : Boolean.FALSE;
            predicateList.add(builder.equal(documentRoot.get(Document_.IS_SEND_GP_C04), isExportedLicenseToPdf));
        }

        if (documentSearchDto.getIssuedDate_Start() != null) {
            predicateList.add(
                builder.greaterThanOrEqualTo(documentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_Start())
            );
        }

        if (documentSearchDto.getIssuedDate_End() != null) {
            predicateList.add(builder.lessThanOrEqualTo(documentRoot.get(Document_.ISSUED_DATE), documentSearchDto.getIssuedDate_End()));
        }

        // Thêm các điều kiện tìm kiếm từ DocumentSearchDto
        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
        }

        query.where(predicateList.toArray(new Predicate[0]));
        query.select(documentRoot);
        query.distinct(true);

        // Thực hiện truy vấn
        Query finalQuery = this.entityManager.createQuery(query);
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        // Trả về kết quả tìm kiếm dưới dạng trang
        return SuccessResponseMessage.LoadedSuccess(dataSearch);
    }

    private Predicate buildActionPredicate(
        CriteriaBuilder cb,
        Join<ProcessDoc, StepDoc> stepDoc,
        Join<StepDoc, User> userInStepDoc,
        UUID userId,
        ProcessActionDocEnum action
    ) {
        Predicate userPredicate = cb.equal(userInStepDoc.get(User_.ID), userId);

        Predicate actionPredicate = null;
        switch (action) {
            case ACCEPT:
                actionPredicate = cb.and(cb.isTrue(stepDoc.get(StepDoc_.IS_ACCEPT_DOC)), cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING)));
                break;
            case EDIT_LICENSE_NSW_DOC:
                actionPredicate = cb.and(cb.isTrue(stepDoc.get(StepDoc_.IS_ACCEPT_DOC)), cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING)));
                break;
            case RETRIEVE_LICENSE_NSW_DOC:
                actionPredicate = cb.and(cb.isTrue(stepDoc.get(StepDoc_.IS_ACCEPT_DOC)), cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING)));
                break;
            case REFUSE:
                actionPredicate = cb.and(cb.isTrue(stepDoc.get(StepDoc_.IS_REFUSE_DOC)), cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING)));
                break;
            case GIVEBACK:
                actionPredicate = cb.and(cb.isTrue(stepDoc.get(StepDoc_.IS_GIVE_BACK_DOC)), cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING)));
                break;
            case RECEIVE_NSW_DOC:
                actionPredicate = cb.and(
                    cb.isTrue(stepDoc.get(StepDoc_.IS_RECEIVE_NSW_DOC)),
                    cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING))
                );
                break;
            case REFUSE_NSW_DOC:
                actionPredicate = cb.and(
                    cb.isTrue(stepDoc.get(StepDoc_.IS_REFUSE_NSW_DOC)),
                    cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING))
                );
                break;
            case LICENSING_NSW_DOC:
                actionPredicate = cb.and(
                    cb.isTrue(stepDoc.get(StepDoc_.IS_LICENSING_NSW_DOC)),
                    cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING))
                );
                break;
            case REQUEST_RETRIEVE_LICENSE_NSW_DOC:
                actionPredicate = cb.and(
                    cb.isTrue(stepDoc.get(StepDoc_.IS_RETRIEVE_LICENSE_NSW_DOC)),
                    cb.isTrue(stepDoc.get(StepDoc_.IS_PROCESSING))
                );
                break;
            default:
                throw new IllegalArgumentException("Unsupported action: " + action);
        }

        return cb.and(userPredicate, actionPredicate);
    }

    // danh sách hồ sơ đã từng gửi yêu cầu điều chỉnh/thu hồi giấy phép
    @Transactional(readOnly = true)
    public IResponseMessage buildSearchDocumentSentRequestDocumentLicense(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        // Truy vấn đếm
        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);

                Join<Document, RequestEditLicense> joinEditLicense = countDocumentRoot.join(Document_.REQUEST_EDIT_LICENSES, JoinType.LEFT);
                Join<Document, RequestRetrieveLicense> joinRetrieveLicense = countDocumentRoot.join(
                    Document_.REQUEST_RETRIEVE_LICENSES,
                    JoinType.LEFT
                );

                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.or(
                        builder.and(
                            builder.equal(
                                countDocumentRoot.get(Document_.ID),
                                joinEditLicense.get(RequestEditLicense_.DOCUMENT).get(Document_.ID)
                            ),
                            builder.equal(joinEditLicense.get(RequestEditLicense_.REQUEST_USER).get(User_.ID), userId)
                        ),
                        builder.and(
                            builder.equal(
                                countDocumentRoot.get(Document_.ID),
                                joinRetrieveLicense.get(RequestRetrieveLicense_.DOCUMENT).get(Document_.ID)
                            ),
                            builder.equal(joinRetrieveLicense.get(RequestRetrieveLicense_.REQUEST_USER).get(User_.ID), userId)
                        )
                    )
                );
                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[0])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }

                countQuery.where(predicateList.toArray(new Predicate[0]));
                countQuery.select(builder.countDistinct(countDocumentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(countQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        // Truy vấn dữ liệu
        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);

        Join<Document, RequestEditLicense> joinEditLicense = documentRoot.join(Document_.REQUEST_EDIT_LICENSES, JoinType.LEFT);
        Join<Document, RequestRetrieveLicense> joinRetrieveLicense = documentRoot.join(Document_.REQUEST_RETRIEVE_LICENSES, JoinType.LEFT);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.or(
                builder.and(
                    builder.equal(documentRoot.get(Document_.ID), joinEditLicense.get(RequestEditLicense_.DOCUMENT).get(Document_.ID)),
                    builder.equal(joinEditLicense.get(RequestEditLicense_.REQUEST_USER).get(User_.ID), userId)
                ),
                builder.and(
                    builder.equal(
                        documentRoot.get(Document_.ID),
                        joinRetrieveLicense.get(RequestRetrieveLicense_.DOCUMENT).get(Document_.ID)
                    ),
                    builder.equal(joinRetrieveLicense.get(RequestRetrieveLicense_.REQUEST_USER).get(User_.ID), userId)
                )
            )
        );
        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSearchAll) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[0])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }

        query.where(predicateList.toArray(new Predicate[0]));
        query.distinct(true);
        query.select(documentRoot);
        if (!pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    // build danh sách hồ sơ đã từng xử lý
    @Transactional(readOnly = true)
    public IResponseMessage buildSearchDocumentProcessed(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);

                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.equal(countDocumentRoot.get(Document_.USER_IN_DOCUMENTS).get(UserInDocument_.USER).get(User_.ID), userId)
                );
                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }

                countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                countQuery.select(builder.count(countDocumentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(countQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);

        List<Predicate> predicatesList = new ArrayList<>();
        predicatesList.add(builder.equal(documentRoot.get(Document_.USER_IN_DOCUMENTS).get(UserInDocument_.USER).get(User_.ID), userId));
        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicatesList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSearchAll) {
                predicatesList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicatesList.addAll(predicatesSearch);
            }
        }

        query.where(predicatesList.toArray(new Predicate[predicatesList.size()]));
        query.select(documentRoot);
        if (!pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }

        //        List<DocumentDTO> dataSearch = this.documentMapper.toDto(finalQuery.getResultList());
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    // Map: Action và tên trường để kiểm tra xem StepDoc có chức năng này hay không
    private final Map<ProcessActionDocEnum, String> MAP_ACTION_FIELDNAME = Map.ofEntries(
        Map.entry(ProcessActionDocEnum.ACCEPT, StepDoc_.IS_ACCEPT_DOC),
        Map.entry(ProcessActionDocEnum.REFUSE, StepDoc_.IS_REFUSE_DOC),
        Map.entry(ProcessActionDocEnum.GIVEBACK, StepDoc_.IS_GIVE_BACK_DOC),
        Map.entry(ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC, StepDoc_.IS_ACCEPT_DOC),
        Map.entry(ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC, StepDoc_.IS_ACCEPT_DOC),
        Map.entry(ProcessActionDocEnum.RECEIVE_NSW_DOC, StepDoc_.IS_RECEIVE_NSW_DOC),
        Map.entry(ProcessActionDocEnum.REFUSE_NSW_DOC, StepDoc_.IS_REFUSE_NSW_DOC),
        Map.entry(ProcessActionDocEnum.LICENSING_NSW_DOC, StepDoc_.IS_LICENSING_NSW_DOC),
        Map.entry(ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC, StepDoc_.IS_RETRIEVE_LICENSE_NSW_DOC),
        Map.entry(ProcessActionDocEnum.SEND_CV_C04, StepDoc_.IS_EXPORT_CV_C04),
        Map.entry(ProcessActionDocEnum.ASSIGNMENT, StepDoc_.IS_ASSIGNMENT_DOC),
        Map.entry(ProcessActionDocEnum.SIGNATURE, StepDoc_.IS_SIGNATURE_DOC)
    );

    // Map: LoaiQuyTrinh và tên trường để join sang bên bảng stepDoc
    private final Map<LoaiQuyTrinhEnum, String> MAP_LOAIQUYTRINH_FIELDNAME = Map.ofEntries(
        Map.entry(LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo, Document_.PROCESS),
        Map.entry(LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep, Document_.EDIT_LICENSE_PROCESS),
        Map.entry(LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep, Document_.RETRIEVE_LICENSE_PROCESS)
    );

    private final List<ProcessActionDocEnum> LIST_ACTION_MUST_BE_GET_NEXT_STEP = List.of(
        ProcessActionDocEnum.ACCEPT,
        ProcessActionDocEnum.RECEIVE_NSW_DOC,
        ProcessActionDocEnum.LICENSING_NSW_DOC
    );

    @Transactional(readOnly = true)
    public IResponseMessage buildSearchDocumentCanExecuteAction(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        ProcessActionDocEnum action,
        LoaiQuyTrinhEnum loaiQuyTrinh,
        boolean isSearch,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        //        String fieldNameWithAction = MAP_ACTION_FIELDNAME.get(action);
        String fieldNameQuyTrinh = MAP_LOAIQUYTRINH_FIELDNAME.get(loaiQuyTrinh);

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
                Root<Document> countDocumentRoot = countQuery.from(Document.class);
                Root<StepDoc> countStepDocRoot = countQuery.from(StepDoc.class);
                List<Predicate> predicateList = new ArrayList<>();
                //            predicateList.add(builder.equal(countDocumentRoot.get(fieldNameQuyTrinh).get(ProcessDoc_.ID), countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID)));
                predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), loaiQuyTrinh));
                predicateList.add(
                    builder.equal(
                        countDocumentRoot.get(Document_.ID),
                        countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID)
                    )
                );
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_NSW_REQUEST_EDIT), false)); // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
                predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_NSW_WITHDRAW), false)); // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
                predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.IS_PROCESSING), true));
                predicateList.add(this.buildPredicateWithAction(action, loaiQuyTrinh, builder, countStepDocRoot));
                predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));
                //            predicateList.add(
                //                builder.and(
                //                    builder.notEqual(countDocumentRoot.get(Document_.IS_NSW_REQUEST_EDIT), true),       // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
                //                    builder.notEqual(countDocumentRoot.get(Document_.IS_NSW_WITHDRAW), true),           // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
                //                    builder.equal(countDocumentRoot.get(fieldNameQuyTrinh).get(ProcessDoc_.ID), countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID)),
                //                    builder.equal(countStepDocRoot.get(StepDoc_.IS_PROCESSING), true),
                ////                    builder.equal(countStepDocRoot.get(fieldNameWithAction), true),
                //                    this.buildPredicateWithAction(action, loaiQuyTrinh, builder, countStepDocRoot),
                //                    builder.equal(countStepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId)
                //                )
                //            );

                if (LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinh)) {
                    predicateList.add(
                        builder.and(
                            builder.notEqual(countDocumentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                            builder.notEqual(countDocumentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
                        )
                    );
                }

                // hình thức hồ sơ search "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(countDocumentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);

                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSearch) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }

                countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                countQuery.select(builder.count(countDocumentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(countQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);
        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), loaiQuyTrinh));
        predicateList.add(
            builder.equal(documentRoot.get(Document_.ID), stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID))
        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_NSW_REQUEST_EDIT), false)); // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_NSW_WITHDRAW), false)); // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(this.buildPredicateWithAction(action, loaiQuyTrinh, builder, stepDocRoot));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));
        //        predicateList.add(
        //            builder.and(
        //                builder.notEqual(documentRoot.get(Document_.IS_NSW_REQUEST_EDIT), true),        // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
        //                builder.notEqual(documentRoot.get(Document_.IS_NSW_WITHDRAW), true),            // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
        //                builder.equal(documentRoot.get(fieldNameQuyTrinh).get(ProcessDoc_.ID), stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID)),
        //                builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true),
        ////                builder.equal(stepDocRoot.get(fieldNameWithAction), true),
        //                this.buildPredicateWithAction(action, loaiQuyTrinh, builder, stepDocRoot),
        //                builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId)
        //            )
        //        );

        if (LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinh)) {
            predicateList.add(
                builder.and(
                    builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                    builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
                )
            );
        }

        // hình thức hồ sơ search "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);

        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSearch) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }

        query.where(predicateList.toArray(new Predicate[predicatesSearch.size()]));
        //        query.distinct(true);
        query.select(documentRoot);
        if (!pageable.getSort().isEmpty()) {
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(query);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }

        List<Document> documentList = finalQuery.getResultList();
        List<ConcurrentDocumentDto> dataSearch = new ArrayList<>();
        // tối ưu hóa dữ liệu trả về (giảm số lượng query tránh n+1)
        if (!documentList.isEmpty()) {
            Map<UUID, UUID> mapDocumentId_ProcessDocId = this.getMapDocumentId_ProcessDocId(documentList, loaiQuyTrinh);

            List<StepDoc> stepDocList = this.stepDocRepository.findAllByProcessDoc_IdIn(new HashSet<>(mapDocumentId_ProcessDocId.values()));

            Map<UUID, List<StepDoc>> mapProcessDocID_ListStepDoc = stepDocList
                .stream()
                .collect(Collectors.groupingBy(ele -> ele.getProcessDoc().getId()));

            Map<UUID, User> mapUserId_User = new HashMap<>();
            Map<UUID, List<User>> mapUserGroupId_ListUser = new HashMap<>();
            Map<UUID, User> mapProcessDocId_NextUser = new HashMap<>();
            Map<UUID, List<User>> mapProcessDocId_NextListUser = new HashMap<>();
            Map<UUID, StepDoc> mapProcessDocId_CurrentStepDoc = new HashMap<>();

            for (Map.Entry<UUID, List<StepDoc>> entry : mapProcessDocID_ListStepDoc.entrySet()) {
                StepDoc currentStepDoc = entry.getValue().stream().filter(StepDoc::getIsProcessing).findFirst().orElse(null);

                mapProcessDocId_CurrentStepDoc.put(entry.getKey(), currentStepDoc);

                if (currentStepDoc != null) {
                    int nextStepDocStt = currentStepDoc.getSttInProcess() + 1;
                    StepDoc nextStepDoc = entry
                        .getValue()
                        .stream()
                        .filter(ele -> ele.getSttInProcess() == nextStepDocStt)
                        .findFirst()
                        .orElse(null);

                    if (currentStepDoc.getIsFinalStep() != null && currentStepDoc.getIsFinalStep()) {
                        mapProcessDocId_NextUser.put(entry.getKey(), null);
                        mapProcessDocId_NextListUser.put(entry.getKey(), null);
                    }

                    if (nextStepDoc != null) {
                        if (nextStepDoc.getUserGroup() != null) {
                            UUID userGroupId = nextStepDoc.getUserGroup().getId();

                            if (!mapUserGroupId_ListUser.containsKey(userGroupId)) {
                                List<User> users = this.userRepository.findAllByUserGroups_Id(userGroupId).stream().toList();
                                mapUserGroupId_ListUser.put(userGroupId, users);
                                users.forEach(user -> {
                                    mapUserId_User.put(user.getId(), user);
                                });
                            }
                        }

                        if (!mapUserId_User.containsKey(nextStepDoc.getDefaultUser().getId())) {
                            User user = this.userRepository.findById(nextStepDoc.getDefaultUser().getId()).orElse(null);
                            mapUserId_User.put(nextStepDoc.getDefaultUser().getId(), user);
                        }

                        List<User> listUser = mapUserGroupId_ListUser.get(nextStepDoc.getUserGroup().getId());
                        mapProcessDocId_NextListUser.put(entry.getKey(), listUser);
                        // nếu user hiện tại có trong danh sách người xử lý tiếp theo -> gợi ý người hiện tại
                        User currentUserInNextStep = null;
                        if (listUser != null) {
                            currentUserInNextStep = listUser.stream().filter(ele -> ele.getId().equals(userId)).findFirst().orElse(null);
                        }
                        if (currentUserInNextStep != null) {
                            mapProcessDocId_NextUser.put(entry.getKey(), currentUserInNextStep);
                        } else {
                            mapProcessDocId_NextUser.put(entry.getKey(), mapUserId_User.get(nextStepDoc.getDefaultUser().getId()));
                        }
                    }
                }
            }

            dataSearch = documentList
                .stream()
                .map(document -> {
                    return ConcurrentDocumentDto.builder()
                        .id(document.getId())
                        .nswCode(document.getNswCode())
                        .hinhThuc(document.getHinhThuc())
                        .loaiHoSo(document.getLoaiHoSo())
                        .purpose(document.getPurpose())
                        .processDeadlineTime(document.getProcessDeadlineTime())
                        .stepStatusName(document.getStepStatusName())
                        .defaultUser(this.convertUserToDto(mapProcessDocId_NextUser.get(mapDocumentId_ProcessDocId.get(document.getId()))))
                        .usersInNextStep(
                            this.convertUserToDto(mapProcessDocId_NextListUser.get(mapDocumentId_ProcessDocId.get(document.getId())))
                        )
                        .provinceName(document.getProvinceName())
                        .receiveTime(document.getReceiveTime())
                        .companyName(document.getCompanyName())
                        .taxCode(document.getTaxCode())
                        .address(document.getAddress())
                        .build();
                })
                .toList();
        }

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    @Transactional(readOnly = true)
    public IResponseMessage buildSearchDocumentLicensedShareData(
        DocumentSearchDto documentSearchDto,
        boolean isSearchAll,
        Pageable pageable,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        HinhThucHoSoEnum hinhThucSearch;
        if (documentSearchDto.getHinhThuc() != null) {
            hinhThucSearch = documentSearchDto.getHinhThuc();
            documentSearchDto.setHinhThuc(null);
        } else {
            hinhThucSearch = null;
        }

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(
            () -> {
                CriteriaQuery<Long> criteriaQuery = builder.createQuery(Long.class);
                Root<Document> documentRoot = criteriaQuery.from(Document.class);

                List<Predicate> predicateList = new ArrayList<>();
                predicateList.add(
                    builder.and(
                        builder.equal(documentRoot.get(Document_.LICENSE).get(License_.IS_SEND_LICENSE), true),
                        builder.equal(documentRoot.get(Document_.LICENSE).get(License_.IS_RETRIEVE_LICENSE), false)
                    )
                );
                // hình thức hồ sơ "AND"
                if (hinhThucSearch != null) {
                    predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
                }

                List<Predicate> predicatesSearch =
                    this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
                if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
                    if (isSearchAll) {
                        predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
                    } else {
                        predicateList.addAll(predicatesSearch);
                    }
                }

                criteriaQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
                criteriaQuery.select(builder.count(documentRoot.get(Document_.ID)));
                return this.entityManager.createQuery(criteriaQuery).getSingleResult();
            },
            SearchCustomServiceImpl.EXECUTOR
        );

        CriteriaQuery<Document> criteriaQuery = builder.createQuery(Document.class);
        Root<Document> documentRoot = criteriaQuery.from(Document.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.and(
                builder.equal(documentRoot.get(Document_.LICENSE).get(License_.IS_SEND_LICENSE), true),
                builder.equal(documentRoot.get(Document_.LICENSE).get(License_.IS_RETRIEVE_LICENSE), false)
            )
        );
        // hình thức hồ sơ "AND"
        if (hinhThucSearch != null) {
            predicateList.add(builder.equal(documentRoot.get(Document_.HINH_THUC), hinhThucSearch));
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);
        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSearchAll) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }

        criteriaQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        criteriaQuery.select(documentRoot);
        if (!pageable.getSort().isEmpty()) {
            criteriaQuery.orderBy(QueryUtils.toOrders(pageable.getSort(), documentRoot, builder));
        }
        Query finalQuery = this.entityManager.createQuery(criteriaQuery);
        if (pageable.getPageSize() > 0) {
            finalQuery.setFirstResult((int) pageable.getOffset());
            finalQuery.setMaxResults(pageable.getPageSize());
        }
        List<DocumentDTO> dataSearch = this.convertDocumentToDto(finalQuery.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    @Transactional(readOnly = true)
    public IResponseMessage buildListSearchDocumentCanExecuteAction(
        UUID userId,
        DocumentSearchDto documentSearchDto,
        ProcessActionDocEnum action,
        LoaiQuyTrinhEnum loaiQuyTrinh,
        boolean isSearch,
        String... explainFields
    ) throws ExecutionException, InterruptedException {
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        //        String fieldNameWithAction = MAP_ACTION_FIELDNAME.get(action);
        String fieldNameQuyTrinh = MAP_LOAIQUYTRINH_FIELDNAME.get(loaiQuyTrinh);

        //        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(() -> {
        //            CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        //            Root<Document> countDocumentRoot = countQuery.from(Document.class);
        //            Root<StepDoc> countStepDocRoot = countQuery.from(StepDoc.class);
        //            List<Predicate> predicateList = new ArrayList<>();
        //            predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), loaiQuyTrinh));
        //            predicateList.add(builder.equal(countDocumentRoot.get(Document_.ID), countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID)));
        //            predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_NSW_REQUEST_EDIT), false));      // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
        //            predicateList.add(builder.equal(countDocumentRoot.get(Document_.IS_NSW_WITHDRAW), false));          // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
        //            predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        //            predicateList.add(this.buildPredicateWithAction(action, loaiQuyTrinh, builder, countStepDocRoot));
        //            predicateList.add(builder.equal(countStepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));
        ////            predicateList.add(
        ////                builder.and(
        ////                    builder.notEqual(countDocumentRoot.get(Document_.IS_NSW_REQUEST_EDIT), true),       // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
        ////                    builder.notEqual(countDocumentRoot.get(Document_.IS_NSW_WITHDRAW), true),           // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
        ////                    builder.equal(countDocumentRoot.get(fieldNameQuyTrinh).get(ProcessDoc_.ID), countStepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID)),
        ////                    builder.equal(countStepDocRoot.get(StepDoc_.IS_PROCESSING), true),
        //////                    builder.equal(countStepDocRoot.get(fieldNameWithAction), true),
        ////                    this.buildPredicateWithAction(action, loaiQuyTrinh, builder, countStepDocRoot),
        ////                    builder.equal(countStepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId)
        ////                )
        ////            );
        //
        //            if (LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinh)) {
        //                predicateList.add(builder.and(
        //                        builder.notEqual(countDocumentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
        //                        builder.notEqual(countDocumentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
        //                    )
        //                );
        //            }
        //
        //            List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(countDocumentRoot, null, Document.class, documentSearchDto);
        //
        //            if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
        //                if (isSearch) {
        //                    predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
        //                } else {
        //                    predicateList.addAll(predicatesSearch);
        //                }
        //            }
        //
        //            countQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        //            countQuery.select(builder.countDistinct(countDocumentRoot.get(Document_.ID)));
        //            return this.entityManager.createQuery(countQuery).getSingleResult();
        //        }, SearchCustomServiceImpl.EXECUTOR);

        CriteriaQuery<Document> query = builder.createQuery(Document.class);
        Root<Document> documentRoot = query.from(Document.class);
        Root<StepDoc> stepDocRoot = query.from(StepDoc.class);
        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.LOAI_QUY_TRINH), loaiQuyTrinh));
        predicateList.add(
            builder.equal(documentRoot.get(Document_.ID), stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.DOCUMENT).get(Document_.ID))
        );
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_NSW_REQUEST_EDIT), false)); // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
        predicateList.add(builder.equal(documentRoot.get(Document_.IS_NSW_WITHDRAW), false)); // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true));
        predicateList.add(this.buildPredicateWithAction(action, loaiQuyTrinh, builder, stepDocRoot));
        predicateList.add(builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId));
        //        predicateList.add(
        //            builder.and(
        //                builder.notEqual(documentRoot.get(Document_.IS_NSW_REQUEST_EDIT), true),        // ko lấy những hồ sơ đang trong quy trình xử lý yêu cầu sửa đổi bổ sung từ NSW
        //                builder.notEqual(documentRoot.get(Document_.IS_NSW_WITHDRAW), true),            // ko lấy những hồ s đang trong quy trình xử lý yêu cầu rút hồ sơ từ NSW
        //                builder.equal(documentRoot.get(fieldNameQuyTrinh).get(ProcessDoc_.ID), stepDocRoot.get(StepDoc_.PROCESS_DOC).get(ProcessDoc_.ID)),
        //                builder.equal(stepDocRoot.get(StepDoc_.IS_PROCESSING), true),
        ////                builder.equal(stepDocRoot.get(fieldNameWithAction), true),
        //                this.buildPredicateWithAction(action, loaiQuyTrinh, builder, stepDocRoot),
        //                builder.equal(stepDocRoot.get(StepDoc_.USER_IN_STEP_DOCS).get(User_.ID), userId)
        //            )
        //        );

        if (LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinh)) {
            predicateList.add(
                builder.and(
                    builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_RETRIEVE_LICENSE), true),
                    builder.notEqual(documentRoot.get(Document_.IS_PROCESSING_EDIT_LICENSE), true)
                )
            );
        }

        List<Predicate> predicatesSearch = this.hibernateUtil.buildSearchQuery(documentRoot, null, Document.class, documentSearchDto);

        if (predicatesSearch != null && !predicatesSearch.isEmpty()) {
            if (isSearch) {
                predicateList.add(builder.or(predicatesSearch.toArray(new Predicate[predicatesSearch.size()])));
            } else {
                predicateList.addAll(predicatesSearch);
            }
        }

        query.where(predicateList.toArray(new Predicate[predicatesSearch.size()]));
        //        query.distinct(true);
        query.select(documentRoot);

        Query finalQuery = this.entityManager.createQuery(query);

        List<Document> documentList = finalQuery.getResultList();

        //        List<ConcurrentDocumentDto> dataSearch = documentList.stream()
        //            .map(document -> ConcurrentDocumentDto.builder()
        //                .id(document.getId())
        //                .nswCode(document.getNswCode())
        //                .hinhThuc(document.getHinhThuc())
        //                .loaiHoSo(document.getLoaiHoSo())
        //                .purpose(document.getPurpose())
        //                .processDeadlineTime(document.getProcessDeadlineTime())
        //                .stepStatusName(document.getStepStatusName())
        //                .provinceName(document.getProvinceName())
        //                .receiveTime(document.getReceiveTime())
        //                .companyName(document.getCompanyName())
        //                .build()
        //            )
        //            .toList();

        List<ConcurrentDocumentDto> dataSearch = new ArrayList<>();
        // tối ưu hóa dữ liệu trả về (giảm số lượng query tránh n+1)
        if (!documentList.isEmpty()) {
            Map<UUID, UUID> mapDocumentId_ProcessDocId = this.getMapDocumentId_ProcessDocId(documentList, loaiQuyTrinh);

            List<StepDoc> stepDocList = this.stepDocRepository.findAllByProcessDoc_IdIn(new HashSet<>(mapDocumentId_ProcessDocId.values()));

            Map<UUID, List<StepDoc>> mapProcessDocID_ListStepDoc = stepDocList
                .stream()
                .collect(Collectors.groupingBy(ele -> ele.getProcessDoc().getId()));

            Map<UUID, User> mapUserId_User = new HashMap<>();
            Map<UUID, List<User>> mapUserGroupId_ListUser = new HashMap<>();
            Map<UUID, User> mapProcessDocId_NextUser = new HashMap<>();
            Map<UUID, List<User>> mapProcessDocId_NextListUser = new HashMap<>();
            Map<UUID, StepDoc> mapProcessDocId_CurrentStepDoc = new HashMap<>();

            for (Map.Entry<UUID, List<StepDoc>> entry : mapProcessDocID_ListStepDoc.entrySet()) {
                StepDoc currentStepDoc = entry.getValue().stream().filter(StepDoc::getIsProcessing).findFirst().orElse(null);

                mapProcessDocId_CurrentStepDoc.put(entry.getKey(), currentStepDoc);

                if (currentStepDoc != null) {
                    int nextStepDocStt = currentStepDoc.getSttInProcess() + 1;
                    StepDoc nextStepDoc = entry
                        .getValue()
                        .stream()
                        .filter(ele -> ele.getSttInProcess() == nextStepDocStt)
                        .findFirst()
                        .orElse(null);

                    if (currentStepDoc.getIsFinalStep() != null && currentStepDoc.getIsFinalStep()) {
                        mapProcessDocId_NextUser.put(entry.getKey(), null);
                        mapProcessDocId_NextListUser.put(entry.getKey(), null);
                    }

                    if (nextStepDoc != null) {
                        if (nextStepDoc.getUserGroup() != null) {
                            UUID userGroupId = nextStepDoc.getUserGroup().getId();

                            if (!mapUserGroupId_ListUser.containsKey(userGroupId)) {
                                List<User> users = this.userRepository.findAllByUserGroups_Id(userGroupId).stream().toList();
                                mapUserGroupId_ListUser.put(userGroupId, users);
                                users.forEach(user -> {
                                    mapUserId_User.put(user.getId(), user);
                                });
                            }
                        }

                        if (!mapUserId_User.containsKey(nextStepDoc.getDefaultUser().getId())) {
                            User user = this.userRepository.findById(nextStepDoc.getDefaultUser().getId()).orElse(null);
                            mapUserId_User.put(nextStepDoc.getDefaultUser().getId(), user);
                        }

                        List<User> listUser = mapUserGroupId_ListUser.get(nextStepDoc.getUserGroup().getId());
                        mapProcessDocId_NextListUser.put(entry.getKey(), listUser);
                        // nếu user hiện tại có trong danh sách người xử lý tiếp theo -> gợi ý người hiện tại
                        User currentUserInNextStep = null;
                        if (listUser != null) {
                            currentUserInNextStep = listUser.stream().filter(ele -> ele.getId().equals(userId)).findFirst().orElse(null);
                        }
                        if (currentUserInNextStep != null) {
                            mapProcessDocId_NextUser.put(entry.getKey(), currentUserInNextStep);
                        } else {
                            mapProcessDocId_NextUser.put(entry.getKey(), mapUserId_User.get(nextStepDoc.getDefaultUser().getId()));
                        }
                    }
                }
            }

            dataSearch = documentList
                .stream()
                .map(document -> {
                    return ConcurrentDocumentDto.builder()
                        .id(document.getId())
                        .nswCode(document.getNswCode())
                        .hinhThuc(document.getHinhThuc())
                        .loaiHoSo(document.getLoaiHoSo())
                        .purpose(document.getPurpose())
                        .processDeadlineTime(document.getProcessDeadlineTime())
                        .stepStatusName(document.getStepStatusName())
                        .defaultUser(this.convertUserToDto(mapProcessDocId_NextUser.get(mapDocumentId_ProcessDocId.get(document.getId()))))
                        .usersInNextStep(
                            this.convertUserToDto(mapProcessDocId_NextListUser.get(mapDocumentId_ProcessDocId.get(document.getId())))
                        )
                        .provinceName(document.getProvinceName())
                        .receiveTime(document.getReceiveTime())
                        .companyName(document.getCompanyName())
                        .build();
                })
                .toList();
        }

        return SuccessResponseMessage.LoadedSuccess(dataSearch);
    }

    /**
     * build Predicate dựa trên action và quy trình
     *
     * @param action           : action
     * @param loaiQuyTrinhEnum : loại quy trình
     * @param builder          : CriteriaQuery
     * @param stepDocRoot      : Root<StepDoc>
     * @return : Predicate tương ứng
     */
    private Predicate buildPredicateWithAction(
        ProcessActionDocEnum action,
        LoaiQuyTrinhEnum loaiQuyTrinhEnum,
        CriteriaBuilder builder,
        Root<StepDoc> stepDocRoot
    ) {
        if (ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC.equals(action)) {
            return builder.and(
                builder.equal(stepDocRoot.get(StepDoc_.IS_ACCEPT_DOC), true),
                builder.equal(stepDocRoot.get(StepDoc_.IS_FINAL_STEP), true)
            );
        } else if (ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC.equals(action)) {
            return builder.and(
                builder.equal(stepDocRoot.get(StepDoc_.IS_ACCEPT_DOC), true),
                builder.equal(stepDocRoot.get(StepDoc_.IS_FINAL_STEP), true)
            );
        } else if (ProcessActionDocEnum.ACCEPT.equals(action) && LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(loaiQuyTrinhEnum)) {
            // nếu action là ACCEPT và trong quy trình điều chỉnh giấy phép: thì chỉ lấy những hồ sơ đang ở bước ko phải là bước cuối và có chức năng Đồng Ý
            return builder.and(
                builder.equal(stepDocRoot.get(StepDoc_.IS_ACCEPT_DOC), true),
                builder.equal(stepDocRoot.get(StepDoc_.IS_FINAL_STEP), false)
            );
        } else if (ProcessActionDocEnum.ACCEPT.equals(action) && LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(loaiQuyTrinhEnum)) {
            // nếu action là ACCEPT và trong quy trình thu hồi giấy phép: thì chỉ lấy những hồ sơ đang ở bước ko phải là bước cuối và có chức năng Đồng Ý
            return builder.and(
                builder.equal(stepDocRoot.get(StepDoc_.IS_ACCEPT_DOC), true),
                builder.equal(stepDocRoot.get(StepDoc_.IS_FINAL_STEP), false)
            );
        } else {
            String fieldNameWithAction = MAP_ACTION_FIELDNAME.get(action);
            return builder.equal(stepDocRoot.get(fieldNameWithAction), true);
        }
    }

    /**
     * lấy dánh sách id của ProcessDoc tương ứng với Document theo loai quy trình tương ứng
     *
     * @param documentList     : danh sách document
     * @param loaiQuyTrinhEnum : loại quy trình
     * @return : Map kết quả: key: DocumentId, value: ProcessDocId tương ứng
     */
    private Map<UUID, UUID> getMapDocumentId_ProcessDocId(List<Document> documentList, LoaiQuyTrinhEnum loaiQuyTrinhEnum) {
        Map<UUID, UUID> result = new HashMap<>();
        if (documentList != null) {
            if (LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(loaiQuyTrinhEnum)) {
                result = documentList.stream().collect(Collectors.toMap(Document::getId, ele -> ele.getProcess().getId()));
            } else if (LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(loaiQuyTrinhEnum)) {
                result = documentList.stream().collect(Collectors.toMap(Document::getId, ele -> ele.getEditLicenseProcess().getId()));
            } else if (LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(loaiQuyTrinhEnum)) {
                result = documentList.stream().collect(Collectors.toMap(Document::getId, ele -> ele.getRetrieveLicenseProcess().getId()));
            } else {
                throw new RuntimeException(loaiQuyTrinhEnum + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IS_NOT_DEFINE);
            }
        }
        return result;
    }

    /**
     * convert User về Dto để trả dữ liệu ra
     *
     * @param user : user cần convert
     * @return : user sau khi convert (chỉ có một số thông tin cơ bản)
     */
    private UserDTO convertUserToDto(User user) {
        if (user == null) return null;
        try {
            return this.objectUtil.copyProperties(user, new UserDTO(), UserDTO.class);
        } catch (IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }
    }

    /**
     * convert list User về Dto để trả dữ liệu ra
     *
     * @param users : list user cần convert
     * @return : list user sau khi convert (chỉ có một số thông tin cơ bản)
     */
    private List<UserDTO> convertUserToDto(List<User> users) {
        if (users == null) return new ArrayList<>();
        return users.stream().map(ele -> this.convertUserToDto(ele)).toList();
    }

    /**
     * @param builder             : criteriaBuild
     * @param query               : criteriaQuery
     * @param documentRoot        : Root
     * @param predicateList       : List<Predicate> điều kiện theo từng loại
     * @param dashBoardRequestDto : điều kiện đếm
     * @param isDistinct          : cờ đánh dấu có cần countDistinct hay không
     * @return : số lượng Document tương ứng
     */
    private Long buildCount(
        CriteriaBuilder builder,
        CriteriaQuery<Long> query,
        Root<Document> documentRoot,
        List<Predicate> predicateList,
        DashBoardRequestDto dashBoardRequestDto,
        boolean isDistinct
    ) {
        if (dashBoardRequestDto != null) {
            if (dashBoardRequestDto.getReceiveTime() != null) {
                predicateList.add(
                    builder.greaterThanOrEqualTo(documentRoot.get(Document_.RECEIVE_TIME), dashBoardRequestDto.getReceiveTime())
                );
            }
            if (dashBoardRequestDto.getReceiveTime_End() != null) {
                predicateList.add(
                    builder.lessThanOrEqualTo(documentRoot.get(Document_.RECEIVE_TIME), dashBoardRequestDto.getReceiveTime_End())
                );
            }
        }
        query.where(predicateList.toArray(new Predicate[predicateList.size()]));
        if (isDistinct) query.select(builder.countDistinct(documentRoot.get(Document_.ID)));
        else query.select(builder.count(documentRoot.get(Document_.ID)));
        return this.entityManager.createQuery(query).getSingleResult();
    }

    /**
     * hàm thực convert Document entity về DTo và thêm các thông tin liên quan đến: bước quy trình đang xử lý, ngươời đang xử lý, trạng thái
     *
     * @param documents : danh sách document cần convert
     * @return : danh sách dto kết quả
     */
    private List<DocumentDTO> convertDocumentToDto(List<Document> documents) {
        if (documents == null) return null;
        List<DocumentDTO> documentDTOS = this.documentMapper.toDto(documents);
        Map<UUID, String> Map_StepStatusId_Name =
            this.cacheUtil.getAllStepStatus().stream().collect(Collectors.toMap(ele -> ele.getId(), ele -> ele.getName()));
        // tạo Map User.Id - User.FullName
        Set<UUID> userIds = documents.stream().map(Document::getProcesserId).filter(ele -> ele != null).collect(Collectors.toSet());
        Map<UUID, String> Map_UserID_FullName =
            this.userRepository.findAllByIdIn(userIds).stream().collect(Collectors.toMap(ele -> ele.getId(), ele -> ele.getFullName()));
        // tạo Map StepDoc.Id - StepDoc.Name
        Set<UUID> stepDocIds = documents
            .stream()
            .map(Document::getProcessingStepDocId)
            .filter(ele -> ele != null)
            .collect(Collectors.toSet());
        Map<UUID, String> Map_StepDoc_Name =
            this.stepDocRepository.findAllByIdIn(stepDocIds).stream().collect(Collectors.toMap(ele -> ele.getId(), ele -> ele.getName()));
        return documentDTOS
            .stream()
            .map(ele -> {
                try {
                    if (ele.getProcesserId() != null) ele.setProcesserName(Map_UserID_FullName.getOrDefault(ele.getProcesserId(), null));
                    if (ele.getProcessingStepDocId() != null) ele.setProcessingStepDocName(
                        Map_StepDoc_Name.getOrDefault(ele.getProcessingStepDocId(), null)
                    );
                    if (ele.getStepStatus() != null) {
                        ele.setStepStatusName(Map_StepStatusId_Name.getOrDefault(ele.getStepStatus().getId(), null));
                    }
                } catch (Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
                return ele;
            })
            .toList();
    }

    /**
     * Hàm thực hiện convert Document Entity sang DTO Full dữ liệu (có các thông tin con bên trong vd như thông tin tiền chất)
     *
     * @param document : Document Entity
     * @return : Dto FullData tương ứng
     */
    private DocumentCustomResponseDTO covertToDtoFullData(Document document) {
        if (document == null) return null;
        DocumentCustomResponseDTO result = this.documentCustomMapper.toDto(document);

        // thông tin người ký công văn
        StepDoc currentStepDoc = document.getProcess().getStepDocs().stream().filter(StepDoc::getIsProcessing).findFirst().orElse(null);
        if (currentStepDoc != null) {
            if (currentStepDoc.getIsExportCVC04() != null && currentStepDoc.getIsExportCVC04()) {
                result.setSignUserIdExportCVC04(currentStepDoc.getSignUserIdExportCVC04());
                result.setSignNameExportCVC04(currentStepDoc.getSignNameExportCVC04());
                result.setSignRankExportCVC04(currentStepDoc.getSignRankExportCVC04());
            }
        }

        // thông tin cửa khẩu
        if (document.getBorderGateLists() != null) {
            result.setBorderGateLists(
                document
                    .getBorderGateLists()
                    .stream()
                    .map(bordergate -> {
                        DocumentBorderGateDTO dto = new DocumentBorderGateDTO();
                        dto.setId(bordergate.getId());
                        dto.setName(bordergate.getName());
                        dto.setCode(bordergate.getCode());
                        dto.setStt(bordergate.getStt());
                        return dto;
                    })
                    .toList()
            );
        }

        // thông tin nơi làm thủ tục hải quan
        if (document.getCustomFormalityLists() != null) {
            result.setCustomFormalityLists(
                document
                    .getCustomFormalityLists()
                    .stream()
                    .map(customFormality -> {
                        DocumentCustomFormalityDTO dto = new DocumentCustomFormalityDTO();
                        dto.setId(customFormality.getId());
                        dto.setName(customFormality.getName());
                        dto.setCode(customFormality.getCode());
                        dto.setStt(customFormality.getStt());
                        return dto;
                    })
                    .toList()
            );
        }

        // thông tin phương tiện
        if (document.getVehicleLists() != null) {
            result.setVehicleLists(
                document
                    .getVehicleLists()
                    .stream()
                    .map(vehicle -> {
                        DocumentVehicleDTO dto = new DocumentVehicleDTO();
                        dto.setId(vehicle.getId());
                        dto.setName(vehicle.getName());
                        dto.setCode(vehicle.getCode());
                        dto.setStt(vehicle.getStt());
                        return dto;
                    })
                    .toList()
            );
        }

        // thông tin tiền chất
        if (document.getDrugPrecursorLists() != null) {
            result.setDrugPrecursorLists(
                document
                    .getDrugPrecursorLists()
                    .stream()
                    .map(drugPrecursor -> {
                        DocumentDrugPrecursorDTO dto = new DocumentDrugPrecursorDTO();
                        dto.setId(drugPrecursor.getId());
                        dto.setName(drugPrecursor.getName());
                        dto.setCode(drugPrecursor.getCode());
                        dto.setStt(drugPrecursor.getStt());
                        dto.setCasCode(drugPrecursor.getCasCode());
                        dto.setHsCode(drugPrecursor.getHsCode());
                        dto.setHsCodeMix(drugPrecursor.getHsCodeMix());
                        dto.setVietNameseName(drugPrecursor.getVietNameseName());
                        dto.setEnglishName(drugPrecursor.getEnglishName());
                        dto.setIupacName(drugPrecursor.getIupacName());
                        dto.setTraceName(drugPrecursor.getTraceName());
                        dto.setFormulaChemical(drugPrecursor.getFormulaChemical());
                        dto.setConcentration(drugPrecursor.getConcentration());
                        dto.setConcentrationMin(drugPrecursor.getConcentrationMin());
                        dto.setConcentrationMax(drugPrecursor.getConcentrationMax());
                        dto.setStastus(drugPrecursor.getStastus());
                        dto.setQuantity(drugPrecursor.getQuantity());
                        dto.setCustomQuantity(drugPrecursor.getCustomQuantity());
                        dto.setRemainingQuantity(drugPrecursor.getRemainingQuantity());
                        dto.setQuantityUnitName(drugPrecursor.getQuantityUnitName());
                        dto.setQuantityUnitCode(drugPrecursor.getQuantityUnitCode());
                        dto.setDescribe(drugPrecursor.getDescribe());
                        dto.setOriginCountryName(drugPrecursor.getOriginCountryName());
                        dto.setOriginCountryCode(drugPrecursor.getOriginCountryCode());
                        dto.setLoaiGiayToMuaBan(drugPrecursor.getLoaiGiayToMuaBan());
                        dto.setSoHuuLoaiGiayToMuaBan(drugPrecursor.getSoHuuLoaiGiayToMuaBan());
                        dto.setContractNumber(drugPrecursor.getContractNumber());
                        dto.setContractSignedDate(drugPrecursor.getContractSignedDate());
                        dto.setContractCompanyName(drugPrecursor.getContractCompanyName());
                        return dto;
                    })
                    .toList()
            );
        }

        // thông tin file đính kèm
        if (document.getDocAttachmentLists() != null) {
            result.setDocumentAttachmentLists(
                document
                    .getDocAttachmentLists()
                    .stream()
                    .map(documentAttachment -> {
                        DocumentAttachmentDTO dto = new DocumentAttachmentDTO();
                        dto.setId(documentAttachment.getId());
                        dto.setFileName(documentAttachment.getFileName());
                        dto.setExtension(documentAttachment.getExtension());
                        dto.setStt(documentAttachment.getStt());
                        dto.setIdInFileServer(documentAttachment.getIdInFileServer());
                        dto.setLink(documentAttachment.getLink());
                        dto.setDocAttachmentTypeName(documentAttachment.getDocAttachmentTypeName());
                        dto.setDocAttachmentTypeCode(documentAttachment.getDocAttachmentTypeCode());
                        return dto;
                    })
                    .toList()
            );
        }

        return result;
    }
}
