package vn.gov.moit.service.custom.handlerFunction.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.FileNotFoundException;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;
import vn.gov.moit.domain.enumeration.RequestWithdrawStatusEnum;
import vn.gov.moit.domain.enumeration.StatusSendCVC04Enum;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.custom.handlerFunction.INswFunction;
import vn.gov.moit.service.custom.handlerFunction.IProcessDocumentService;
import vn.gov.moit.service.dto.BorderGateDTO;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateDocumentDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.mapper.BorderGateMapper;
import vn.gov.moit.service.mapper.VehicleMapper;
import vn.gov.moit.util.TransactionTemplateUtil;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class ProcessDocumentServiceImpl implements IProcessDocumentService {

    DocumentRepository documentRepository;
    UserRepository userRepository;
    StepDocRepository stepDocRepository;
    RequestEditDocRepository requestEditDocRepository;
    RequestWithdrawDocRepository requestWithdrawDocRepository;
    LicenseRepository licenseRepository;
    ILicenseCustomService licenseCustomService;
    DocumentContentRepository documentContentRepository;
    GiveBackRequestRepository giveBackRequestRepository;
    BorderGateRepository borderGateRepository;
    VehicleRepository vehicleRepository;

    BorderGateMapper borderGateMapper;
    VehicleMapper vehicleMapper;

    TransactionTemplateUtil transactionTemplateUtil;
    INswFunction nswFunction;
    JwtService jwtService;

    // danh sách các Action xử lý yêu cầu chỉnh sửa hồ sơ vào xử lý yêu cầu rút hồ sơ
    private final List<ProcessActionDocEnum> ACTION_PROCESS_NSWEDIT_NSWWITHDRAW = List.of(
        ProcessActionDocEnum.ACCEPT_REQUEST_EDIT,
        ProcessActionDocEnum.REFUSE_REQUEST_EDIT,
        ProcessActionDocEnum.ASSIGN_REQUEST_EDIT,
        ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW,
        ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW,
        ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW,
        ProcessActionDocEnum.RECALL_DOC,
        ProcessActionDocEnum.GIVE_BACK_REQUEST
    );

    @Override
    @Transactional
    public boolean process(ProcessDocumentDto processDocumentDto) throws JsonProcessingException, FileNotFoundException, Docx4JException {
        log.debug("ProcessDocument(processDocumentDto: {}): ", processDocumentDto);

        User currentUser = this.jwtService.getCurrentUser();
        User nextUser = processDocumentDto.getNextUserId() != null
            ? this.userRepository.findById(processDocumentDto.getNextUserId()).orElseThrow(
                    () -> new RuntimeException("NextUser not found!")
                )
            : null;
        ProcessActionDocEnum action = processDocumentDto.getAction();
        Document document =
            this.documentRepository.findById(processDocumentDto.getDocumentId()).orElseThrow(
                    () -> new RuntimeException("Document is not found!")
                );
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto = processDocumentDto.getCreateOrUpdateDocumentDto();
//        String action = processDocumentDto.getAction().getMsgFunction();
        String reason = processDocumentDto.getReason() != null ? processDocumentDto.getReason() : "";
        String fileBase64Content = null;
        String fileNameContent = null;
        if (processDocumentDto.getDocumentAttachmentHistoryDTO() != null) {
            fileBase64Content = processDocumentDto.getDocumentAttachmentHistoryDTO().getFileBase64Content() != null
                ? processDocumentDto.getDocumentAttachmentHistoryDTO().getFileBase64Content()
                : "";
            fileNameContent = processDocumentDto.getDocumentAttachmentHistoryDTO().getFileName() != null
                ? processDocumentDto.getDocumentAttachmentHistoryDTO().getFileName()
                : "";
        }

        UUID giveBackRequestId = processDocumentDto.getGiveBackRequestId() != null ? processDocumentDto.getGiveBackRequestId() : null;

        // kiểm tra trạng thái hồ sơ
        NswFunctionImpl.validProcessDocument(document, null, null, action);

        boolean isDocPass = document.getIsDocPass() == null || document.getIsDocPass();
        List<StepDoc> stepDocList =
            this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                .stream()
                .filter(ele -> ele.getIsDocPass() == null || ele.getIsDocPass() == isDocPass)
                .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
                .toList();

        // khi đang có yêu cầu chỉnh sửa hồ sơ hay yêu cầu rút hồ sơ sẽ ko được thực hiện các action ko liên quan
        if (
            ((document.getIsNswRequestEdit() != null && document.getIsNswRequestEdit()) ||
                (document.getIsNswWithdraw() != null && document.getIsNswWithdraw()))
        ) {
            // nếu đang có yêu cầu sửa đổi bổ sung hoặc yêu cầu xin rút hồ sơ thì sẽ chỉ được gọi các Action liên quan đến việc xử lý yêu cầu này
            // luồng chính sẽ bị block lại
            if (!ACTION_PROCESS_NSWEDIT_NSWWITHDRAW.stream().anyMatch(ele -> ele.equals(action))) {
                throw new RuntimeException(
                    "Block main process because has " +
                    (document.getIsNswRequestEdit() != null && document.getIsNswRequestEdit() ? "nswRequestEdit" : "nswRequestWithDraw")
                );
            }
        }

        switch (action) {
            // nsw

            // từ chối hồ sơ
            case REFUSE_NSW_DOC:
                return this.refuseNswDoc(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // yêu cầu chỉnh sửa
            case REQUEST_EDIT_NSW_DOC:
                return this.requestEditNswDoc(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent, action.getMsgFunction());
            case REMEDY_REQUEST:
                return this.remedyRequestNswDoc(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent, processDocumentDto.getSupportDocumentIds());
            // tiếp nhận hồ sơ
            case RECEIVE_NSW_DOC:
                return this.receiveNswDoc(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // cấp giấy phép
            case LICENSING_NSW_DOC:
                return this.licensingNswDoc(
                        document,
                        stepDocList,
                        currentUser,
                        nextUser,
                        reason,
                        processDocumentDto.getLicenseSignedBase64(),
                        fileBase64Content,
                        fileNameContent
                    );
            case ACCEPT_REQUEST_EDIT:
            case REFUSE_REQUEST_EDIT:
            case ASSIGN_REQUEST_EDIT:
                RequestEditDoc requestEditDoc =
                    this.requestEditDocRepository.findById(processDocumentDto.getRequestEditDocId()).orElseThrow(
                            () -> new RuntimeException("RequestEditDoc not found!")
                        );
                if (requestEditDoc.getDocument().getId() != document.getId()) { // nếu yêu cầu chỉnh sửa không phải của hồ sơ -> trả về lỗi
                    throw new RuntimeException("RequestEditDoc or Document is not correct!");
                }
                if (!RequestEditStatusEnum.ChoXuLy.equals(requestEditDoc.getStatus())) {
                    throw new RuntimeException("Status of RequestEditDoc must be " + RequestEditStatusEnum.ChoXuLy.name());
                }
                if (
                    ProcessActionDocEnum.ACCEPT_REQUEST_EDIT.equals(action)
                ) return this.acceptRequestEdit( // TH đồng ý
                        document,
                        stepDocList,
                        currentUser,
                        reason,
                        requestEditDoc,
                        fileBase64Content,
                        fileNameContent
                    );
                else if (
                    ProcessActionDocEnum.REFUSE_REQUEST_EDIT.equals(action)
                ) return this.refuseRequestEdit( // TH từ chối                                                            // Th từ chối
                        document,
                        stepDocList,
                        currentUser,
                        reason,
                        requestEditDoc,
                        fileBase64Content,
                        fileNameContent
                    );
                else {
                    StepDoc assignStepDoc = stepDocList
                        .stream()
                        .filter(ele -> ele.getSttInProcess() == processDocumentDto.getAssignStepStt())
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("AssinStep not found!"));
                    return this.assignRequestEdit(
                            document,
                            stepDocList,
                            currentUser,
                            nextUser,
                            reason,
                            assignStepDoc,
                            requestEditDoc,
                            fileBase64Content,
                            fileNameContent
                        );
                }
            case ACCEPT_REQUEST_WITHDRAW:
            case REFUSE_REQUEST_WITHDRAW:
            case ASSIGN_REQUEST_WITHDRAW:
                RequestWithdrawDoc requestWithdrawDoc =
                    this.requestWithdrawDocRepository.findById(processDocumentDto.getRequestWithDrawDocId()).orElseThrow(
                            () -> new RuntimeException("RequestWithdrawDoc not found!")
                        );
                if (requestWithdrawDoc.getDocument().getId() != document.getId()) { // nếu yêu rút không phải của hồ sơ -> trả về lỗi
                    throw new RuntimeException("RequestWithdrawDoc or Document is not correct!");
                }
                if (!RequestWithdrawStatusEnum.ChoXuLy.equals(requestWithdrawDoc.getStatus())) {
                    throw new RuntimeException("Status of RequestWithdrawDoc must be " + RequestWithdrawStatusEnum.ChoXuLy.name());
                }
                if (ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW.equals((action))) return this.acceptRequestWithDraw(
                        document,
                        stepDocList,
                        currentUser,
                        reason,
                        requestWithdrawDoc,
                        fileBase64Content,
                        fileNameContent
                    );
                else if (ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW.equals(action)) return this.refuseRequestWithDraw(
                        document,
                        stepDocList,
                        currentUser,
                        reason,
                        requestWithdrawDoc,
                        fileBase64Content,
                        fileNameContent
                    );
                else {
                    StepDoc assignStepDoc = stepDocList
                        .stream()
                        .filter(ele -> ele.getSttInProcess() == processDocumentDto.getAssignStepStt())
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("AssinStep not found!"));
                    return this.assignRequestWithDraw(
                            document,
                            stepDocList,
                            currentUser,
                            nextUser,
                            reason,
                            assignStepDoc,
                            requestWithdrawDoc,
                            fileBase64Content,
                            fileNameContent
                        );
                }
            case REQUEST_EDIT_LICENSE_NSW_DOC:
                CreateOrUpdateLicenseDto dtoLicense = processDocumentDto.getLicense();
                if (dtoLicense == null) throw new RuntimeException("license must not be null!");
                List<StepDoc> listStepDocsByEdit = stepDocRepository.findAllByProcessDoc_Id(document.getEditLicenseProcess().getId());
                return this.requestEditLicenseNswDoc(
                        document,
                        createOrUpdateDocumentDto,
                        listStepDocsByEdit,
                        currentUser,
                        nextUser,
                        reason,
                        dtoLicense,
                        fileBase64Content,
                        fileNameContent
                    );
            case REQUEST_RETRIEVE_LICENSE_NSW_DOC:
                List<StepDoc> listStepDocsByRetrieve = stepDocRepository.findAllByProcessDoc_Id(
                    document.getRetrieveLicenseProcess().getId()
                );
                return this.requestRetrieveLicenseNswDoc(
                        document,
                        listStepDocsByRetrieve,
                        currentUser,
                        nextUser,
                        reason,
                        fileBase64Content,
                        fileNameContent
                    );
            case ACCEPT_PAYMENT_RESULT_NSW_DOC:
                return this.acceptPaymentResultNswDoc(
                        document,
                        stepDocList,
                        currentUser,
                        nextUser,
                        reason,
                        fileBase64Content,
                        fileNameContent
                    );
            case REFUSE_PAYMENT_RESULT_NSW_DOC:
                return this.refusePaymentResultNswDoc(
                        document,
                        stepDocList,
                        currentUser,
                        nextUser,
                        reason,
                        fileBase64Content,
                        fileNameContent
                    );
            case SEND_RESULT_NSW_DOC:
                return this.sendResultNswDoc(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent, processDocumentDto.getSupportDocumentIds());
            // internal
            // từ chối
            case REFUSE:
                return this.refuse(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // trả lại
            case GIVEBACK:
                return this.giveBack(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // đồng ý
            case ACCEPT:
                return this.accept(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // phân công
            case ASSIGNMENT:
                return this.assigment(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // ký số
            case SIGNATURE:
                return this.signature(
                        document,
                        stepDocList,
                        currentUser,
                        nextUser,
                        reason,
                        fileBase64Content,
                        fileNameContent,
                        processDocumentDto.getSupportDocumentSignedDataList()
                    );
            // xin ý kiến
            case CONSULT:
                return this.consult(document, stepDocList, currentUser, nextUser, reason);
            case PREPARE_LICENSE:
            case PREPARE_LICENSE_AND_SEND:
                CreateOrUpdateLicenseDto createOrUpdateLicenseDto = processDocumentDto.getLicense();
                if (createOrUpdateLicenseDto == null) throw new RuntimeException("license must not be null!");
                return this.prepareLicense(
                        document,
                        stepDocList,
                        currentUser,
                        nextUser,
                        createOrUpdateLicenseDto,
                        reason,
                        action,
                        fileBase64Content,
                        fileNameContent
                    );
            case UPDATE_RESULT_C04:
                return this.updateResultC04(
                        document,
                        stepDocList,
                        currentUser,
                        processDocumentDto.getStatusSendCVC04(),
                        reason,
                        fileBase64Content,
                        fileNameContent
                    );
            case RECALL_DOC:
                return this.recallDoc(document, stepDocList, currentUser, reason, fileBase64Content, fileNameContent);
            case GIVE_BACK_REQUEST:
                return this.giveBackRequest(
                        document,
                        stepDocList,
                        currentUser,
                        giveBackRequestId,
                        processDocumentDto.getStatusGiveBack(),
                        reason,
                        fileBase64Content,
                        fileNameContent
                    );
            case APPRAISE_DOC:
                // nếu là xử lý thẩm định hồ sơ thì đến bước này sẽ bắt đầu quyết định rẽ nhánh -> cần lấy lại stepDocList theo kết quả thẩm định
                stepDocList = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                    .stream()
                    .filter(ele -> ele.getIsDocPass() == null || ele.getIsDocPass() == processDocumentDto.getIsDocPass())
                    .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
                    .toList();
                return this.appraise(
                        document,
                        stepDocList,
                        currentUser,
                        nextUser,
                        processDocumentDto.getIsDocPass(),
                        reason,
                        fileBase64Content,
                        fileNameContent
                    );
            case APPROVE_APPRAISE_DOC:
                return this.approveAppraise(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            case SHARE_DOC:
                return this.shareDocument(document, stepDocList, currentUser, processDocumentDto.getSharedUserIds() ,reason, fileBase64Content, fileNameContent);
            default:
                throw new RuntimeException("Action " + action.name() + " not found in ProcessDocument!");
        }
    }

    // utils \\
    @Transactional
    public boolean refuseNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng từ chối Hồ Sơ NSW không
        if (!processingStepDoc.getIsRefuseNswDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.REFUSE_NSW_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        // từ chối ko cần check (vì không có nextUser)

        return this.nswFunction.refuseNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean requestEditNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        String action
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng yêu cầu chỉnh sửa hay không Hồ Sơ NSW không
        if (!processingStepDoc.getIsRequestEditNswDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        // yêu cầu sửa đổi bổ sung ko cần check (vì không có nextUser)

        return this.nswFunction.requestEditNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent,
                action
            );
    }


    @Transactional
    public boolean remedyRequestNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        Set<UUID> supportDocumentIds
    ){
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng yêu cầu khắc phục hay không Hồ Sơ NSW không
        if (!processingStepDoc.getIsProcessing()) {
            throw new RuntimeException(ProcessActionDocEnum.REMEDY_REQUEST.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        // yêu cầu khắc phục sung ko cần check (vì không có nextUser)

        return this.nswFunction.remedyRequestNswDoc(
            document,
            stepDocList,
            processingStepDoc,
            supportDocumentIds,
            currentUser,
            nextUser,
            reason,
            fileBase64Content,
            fileNameContent
        );
    }

    @Transactional
    public boolean receiveNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng tiếp nhận Hồ Sơ NSW không
        if (!processingStepDoc.getIsReceiveNswDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.RECEIVE_NSW_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        //        if (this.transactionTemplateUtil.executeCommitNow(() ->
        //            this.nswFunction.receiveNswDoc(document, stepDocList, processingStepDoc, currentUser, nextUser, reason, fileBase64Content, fileNameContent)
        //        )) {
        //            this.nswFunction.runAsync(() -> {
        //                try {
        //                    this.nswFunction.addOrUpdateDocumentContent(document, stepDocList, processingStepDoc, nextUser);
        //                } catch (FileNotFoundException e) {
        //                    throw new RuntimeException(e);
        //                } catch (Docx4JException e) {
        //                    throw new RuntimeException(e);
        //                }
        //            });
        //            return true;
        //        }
        //        return false;
        return this.nswFunction.receiveNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean licensingNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String licenseSignedBase64,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng cấp giấy phép NSW không
        if (!processingStepDoc.getIsLicensingNswDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.LICENSING_NSW_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra có dữ liệu file đã ký lên hay không: cấp phép bắt buộc phải ký số
        if (licenseSignedBase64 == null || licenseSignedBase64.isBlank()) {
            throw new RuntimeException("LicenseSignedBase64 is required!");
        }

        return this.nswFunction.licensingNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                licenseSignedBase64,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean acceptRequestEdit(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        String reason,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    ) throws JsonProcessingException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra xem bước hiện tại có cho phép xử lý yêu cầu sửa đổi bổ sung của doanh nghiệp (có được phép đồng ý hay không)
        if (processingStepDoc.getIsHandleNswRequestEdit() == null || !processingStepDoc.getIsHandleNswRequestEdit()) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_ACCEPT_NSW_REQUEST_EDIT);
        }

        return this.nswFunction.acceptRequestEdit(
                document,
                currentUser,
                processingStepDoc,
                reason,
                requestEditDoc,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean refuseRequestEdit(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        String reason,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        //        thay đổi nghiệp vụ: từ chối yêu cầu sửa đổi bổ sung hồ sơ -> từ chối hồ sơ luôn
        //        return this.nswFunction.refuseRequestEdit(document, currentUser, processingStepDoc, reason, requestEditDoc, fileBase64Content, fileNameContent);
        if (
            this.nswFunction.refuseRequestEdit(
                    document,
                    currentUser,
                    processingStepDoc,
                    reason,
                    requestEditDoc,
                    fileBase64Content,
                    fileNameContent
                )
        ) return this.nswFunction.refuseNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                null,
                reason,
                fileBase64Content,
                fileNameContent
            );
        return false;
    }

    @Transactional
    public boolean assignRequestEdit(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        StepDoc assignStepDoc,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra quyền thao tác của người dùng ở bước hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // valid bước muốn chuyển tiếp (bước muốn chuyển tiếp phải khác bước hiện tại và là bước nhỏ hơn hoặc ngay sau bước đầu tiên khi nhận được yêu cầu xin rút hồ sơ)
        if (
            !(processingStepDoc.getSttInProcess() != assignStepDoc.getSttInProcess() &&
                assignStepDoc.getSttInProcess() <= requestEditDoc.getStepDocStt() + 1)
        ) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.ASSIGN_STEPDOC_IS_NOT_CORRECT);
        }

        // nếu bước chuyển tiếp đã có người từng xử lý -> chỉ có thể chuyển tiếp cho người đó
        if (assignStepDoc.getUserInStepDocs() != null && !assignStepDoc.getUserInStepDocs().isEmpty()) {
            if (!nswFunction.checkPermitProcessStepDoc(nextUser, assignStepDoc.getUserInStepDocs())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_IN_ASSIGN_STEPDOC_IS_NOT_CORRECT);
            }
        }

        return this.nswFunction.assignRequestEdit(
                document,
                stepDocList,
                processingStepDoc,
                assignStepDoc,
                currentUser,
                nextUser,
                reason,
                requestEditDoc,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean acceptRequestWithDraw(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        String reason,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        return this.nswFunction.acceptRequestWithDraw(
                document,
                currentUser,
                processingStepDoc,
                reason,
                requestWithdrawDoc,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean refuseRequestWithDraw(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        String reason,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        return this.nswFunction.refuseRequestWithDraw(
                document,
                currentUser,
                processingStepDoc,
                reason,
                requestWithdrawDoc,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean requestEditLicenseNswDoc(
        Document document,
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto,
        List<StepDoc> listStepDocs,
        User user,
        User nextUser,
        String reason,
        CreateOrUpdateLicenseDto dtoLicense,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        //kiểm tra xem hồ sơ đã cấp phép hay chưa
        if (!document.getIsLicensed()) {
            throw new RuntimeException("Unlicensed profile");
        }

        // kiểm tra danh sách bước
        if (listStepDocs == null) {
            throw new RuntimeException("List of StepDocs is null");
        }

        // kiểm tra người hiện tại có trong user group không
        if (!this.nswFunction.isUserInProcessDocUserGroups(user, document.getEditLicenseProcess())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
        }

        return this.nswFunction.requestEditLicenseNswDoc(
                document,
                createOrUpdateDocumentDto,
                listStepDocs,
                user,
                nextUser,
                reason,
                dtoLicense,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean requestRetrieveLicenseNswDoc(
        Document document,
        List<StepDoc> listStepDocs,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        //kiểm tra xem hồ sơ đã cấp phép hay chưa
        if (!document.getIsLicensed()) {
            throw new RuntimeException("Unlicensed profile");
        }

        // kiểm tra danh sách bước
        if (listStepDocs == null) {
            throw new RuntimeException("List of StepDocs is null");
        }

        // kiểm tra người hiện tại có trong user group không
        if (!this.nswFunction.isUserInProcessDocUserGroups(user, document.getRetrieveLicenseProcess())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
        }

        return this.nswFunction.requestRetrieveLicenseNswDoc(
                document,
                listStepDocs,
                user,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean acceptPaymentResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng tiếp nhận Hồ Sơ NSW không
        if (!processingStepDoc.getIsConfirmPaymentNswDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        return this.nswFunction.acceptPaymentResultNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean refusePaymentResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng tiếp nhận Hồ Sơ NSW không
        if (!processingStepDoc.getIsConfirmPaymentNswDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        return this.nswFunction.refusePaymentResultNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean sendResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        Set<UUID> supportDocumentIds
    ) throws FileNotFoundException, Docx4JException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng tiếp nhận Hồ Sơ NSW không
        if (!processingStepDoc.getIsSendResultNswDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.SEND_RESULT_NSW_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        if(supportDocumentIds.isEmpty()) {
            throw new RuntimeException("supportDocumentIds: " + AppConstant.ExceptionConstant.ExceptionMessage.MUST_NOT_BE_NULL_OR_EMPTY);
        }

        return this.nswFunction.sendResultNswDoc(
                document,
                stepDocList,
                processingStepDoc,
                supportDocumentIds,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean refuse(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) { // lấy bước hiện tại
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng từ chối hay không
        if (!processingStepDoc.getIsRefuseDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.REFUSE.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        return this.nswFunction.refuse(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean assignRequestWithDraw(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        StepDoc assignStepDoc,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // valid bước muốn chuyển tiếp (bước muốn chuyển tiếp phải khác bước hiện tại và là bước nhỏ hơn hoặc ngay sau bước đầu tiên khi nhận được yêu cầu xin rút hồ sơ)
        if (
            processingStepDoc.getSttInProcess() != assignStepDoc.getSttInProcess() &&
            assignStepDoc.getSttInProcess() <= requestWithdrawDoc.getStepDocStt() + 1
        ) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.ASSIGN_STEPDOC_IS_NOT_CORRECT);
        }

        // nếu bước chuyển tiếp đã có người từng xử lý -> chỉ có thể chuyển tiếp cho người đó
        if (assignStepDoc.getUserInStepDocs() != null && !assignStepDoc.getUserInStepDocs().isEmpty()) {
            if (!nswFunction.checkPermitProcessStepDoc(nextUser, assignStepDoc.getUserInStepDocs())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_IN_ASSIGN_STEPDOC_IS_NOT_CORRECT);
            }
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = assignStepDoc.getSttInProcess();
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        return this.nswFunction.assignRequestWithDraw(
                document,
                stepDocList,
                processingStepDoc,
                assignStepDoc,
                currentUser,
                nextUser,
                reason,
                requestWithdrawDoc,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean giveBack(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng trả lại hay không
        if (!processingStepDoc.getIsGiveBackDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.GIVEBACK.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        // trả lại ko cần check (vì không có nextUser)

        return this.nswFunction.giveBack(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean accept(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng đồng ý hay không
        if (!processingStepDoc.getIsAcceptDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.ACCEPT.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        //        if (this.transactionTemplateUtil.executeCommitNow(() ->
        //            this.nswFunction.accept(document, stepDocList, processingStepDoc, currentUser, nextUser, reason, fileBase64Content, fileNameContent)
        //        )) {
        //            this.nswFunction.runAsync(() -> {
        //                try {
        //                    this.nswFunction.addOrUpdateDocumentContent(document, stepDocList, processingStepDoc, nextUser);
        //                } catch (FileNotFoundException e) {
        //                    throw new RuntimeException(e);
        //                } catch (Docx4JException e) {
        //                    throw new RuntimeException(e);
        //                }
        //            });
        //            return true;
        //        }
        //        return false;

        return this.nswFunction.accept(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean assigment(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng phân công hay không
        if (!processingStepDoc.getIsAssignmentDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.ASSIGNMENT.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_IN_ASSIGN_STEPDOC_IS_NOT_CORRECT);
            }
        }

        return this.nswFunction.assigment(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean signature(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        List<FileBase64CustomDto> supportDocumentSignedDataList
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng phân công hay không
        if (!processingStepDoc.getIsSignatureDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.SIGNATURE.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_IN_ASSIGN_STEPDOC_IS_NOT_CORRECT);
            }
        }

        return this.nswFunction.signature(
                document,
                stepDocList,
                currentUser,
                nextUser,
                processingStepDoc,
                reason,
                fileBase64Content,
                fileNameContent,
                supportDocumentSignedDataList
            );
    }

    @Transactional
    public boolean consult(Document document, List<StepDoc> stepDocList, User currentUser, User nextUser, String reason) {
        // todo code
        return false;
    }

    @Transactional
    public boolean recallDoc(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // kiểm tra xem hồ sơ đã cấp phép chưa
        if (document.getIsLicensed()) {
            throw new RuntimeException("Hồ sơ đã được cấp phép");
        }

        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        StepDoc recallDoc = null;

        // kiểm tra bước hiện tại đã được thực hiện hay chưa
        if (processingStepDoc.getIsActionCompleted()) {
            // nếu đã thực hiện rồi thì chỉ có thể thu hồi về bước trước
            recallDoc = this.nswFunction.findNextStepAfterCurrent(
                    document.getProcess().getId(),
                    currentUser.getId(),
                    processingStepDoc.getSttInProcess()
                ).orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

            // kiểm tra nếu recallDoc không nằm ngay trước processingStepDoc
            if (recallDoc.getSttInProcess() != processingStepDoc.getSttInProcess() + 1) {
                throw new RuntimeException("Bước gần nhất mà người dùng thực hiện không nằm ngay sau bước hiện tại");
            }

            if (
                ((document.getIsNswRequestEdit() != null && document.getIsNswRequestEdit()) ||
                    (document.getIsNswWithdraw() != null && document.getIsNswWithdraw()))
            ) {
                //xử lý việc khi mà đang điều chỉnh hoặc thu hồi khi mà chuyển tiếp
                if (
                    !recallDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_EDIT.name()) ||
                    !recallDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW.name())
                ) {
                    throw new RuntimeException("Bước muốn thu hồi không phải chuyển tiếp sang bước hiện tại");
                }
            }
        } else {
            // lấy bước cuối cùng của người dùng trước bước hiện tại
            recallDoc = this.nswFunction.findLastStepByUserAndProcess(
                    document.getProcess().getId(),
                    currentUser.getId(),
                    processingStepDoc.getSttInProcess()
                ).orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

            // kiểm tra nếu recallDoc không nằm ngay trước processingStepDoc
            if (recallDoc.getSttInProcess() != processingStepDoc.getSttInProcess() - 1) {
                throw new RuntimeException("Bước gần nhất mà người dùng thực hiện không nằm ngay trước bước hiện tại");
            }
        }

        // kiểm tra recallDoc có chức năng thu hồi hay không
        if (recallDoc.getIsRecallDoc() != null) {
            if (!recallDoc.getIsRecallDoc()) {
                throw new RuntimeException("Bước gần nhất mà người dùng thực hiện không có chức năng thu hồi");
            }
        }

        return this.nswFunction.recallDoc(document, processingStepDoc, recallDoc, currentUser, reason, fileBase64Content, fileNameContent);
    }

    @Transactional
    public boolean giveBackRequest(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        UUID giveBackRequestId,
        GiveBackRequestStatusEnum statusGiveBack,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // kiểm tra xem hồ sơ đã cấp phép chưa
        if (document.getIsLicensed()) {
            throw new RuntimeException("Hồ sơ đã được cấp phép");
        }

        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        if (statusGiveBack.equals(GiveBackRequestStatusEnum.DaGui)) {
            // kiểm tra bước hiện tại đã được thực hiện hay chưa
            if (processingStepDoc.getIsActionCompleted()) {
                throw new RuntimeException("Bước hiện tại đã được thực hiện");
            }
        }

        UUID userSenderID;

        if (giveBackRequestId != null) {
            // kiểm tra quyền thao tác của người dùng hiện tại
            if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
            }

            GiveBackRequest giveBackRequest = giveBackRequestRepository
                .findById(giveBackRequestId)
                .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
            userSenderID = giveBackRequest.getSender().getId();
        } else {
            userSenderID = currentUser.getId();
        }

        StepDoc recallDoc = null;

        // kiểm tra bước hiện tại đã được thực hiện hay chưa
        if (processingStepDoc.getIsActionCompleted()) {
            //nếu đã thực hiện rồi thì chỉ có thể thu hồi về bước trước
            recallDoc = this.nswFunction.findNextStepAfterCurrent(
                    document.getProcess().getId(),
                    userSenderID,
                    processingStepDoc.getSttInProcess()
                ).orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

            if (
                ((document.getIsNswRequestEdit() != null && document.getIsNswRequestEdit()) ||
                    (document.getIsNswWithdraw() != null && document.getIsNswWithdraw()))
            ) {
                //xử lý việc khi mà đang điều chỉnh hoặc thu hồi khi mà chuyển tiếp
                if (
                    !recallDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_EDIT.name()) ||
                    !recallDoc.getExecutedActionName().equals(ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW.name())
                ) {
                    throw new RuntimeException("Bước muốn thu hồi không phải chuyển tiếp sang bước hiện tại");
                }
            }
        } else {
            // lấy bước cuối cùng của người dùng trước bước hiện tại
            recallDoc = this.nswFunction.findLastStepByUserAndProcess(
                    document.getProcess().getId(),
                    userSenderID,
                    processingStepDoc.getSttInProcess()
                ).orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        }

        // kiểm tra nếu lastStepDoc không nằm ngay trước hoặc sau processingStepDoc
        if (recallDoc.getIsRecallDoc() != null) {
            if (!recallDoc.getIsRecallDoc()) {
                throw new RuntimeException("Bước gần nhất mà người dùng thực hiện không có chức năng gửi phiếu trình");
            }
        }

        return this.nswFunction.giveBackRequest(
                document,
                processingStepDoc,
                recallDoc,
                giveBackRequestId,
                statusGiveBack,
                currentUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean appraise(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        boolean isDocPass,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng thẩm định hồ sơ hay không
        if (!processingStepDoc.getIsAppraiseDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.APPRAISE_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        return this.nswFunction.appraise(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                isDocPass,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean approveAppraise(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng thẩm định hồ sơ hay không
        if (!processingStepDoc.getIsApproveAppraiseDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.APPROVE_APPRAISE_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo: phê duyệt thẩm định không cần kiểm tra vì không có người tiếp theo

        return this.nswFunction.approveAppraise(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            );
    }

    @Transactional
    public boolean shareDocument(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        Set<UUID> sharedUserIds,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng thẩm định hồ sơ hay không
        if (!processingStepDoc.getIsShareDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.SHARE_DOC.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo: phê duyệt thẩm định không cần kiểm tra vì không có người tiếp theo

        return this.nswFunction.shareDocument(
            document,
            stepDocList,
            processingStepDoc,
            currentUser,
            sharedUserIds,
            reason,
            fileBase64Content,
            fileNameContent
        );
    }

    @Transactional
    public boolean prepareLicense(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto,
        String reason,
        ProcessActionDocEnum action,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng phân công hay không
        if (!processingStepDoc.getIsPrepareLicenseDoc()) {
            throw new RuntimeException(action.name() + " function is not found in StepDoc!");
        }

        // kiểm tra quyền thao tác của người dùng hiện tại
        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESS_STEPDOC);
        }

        // kiểm tra người tiếp theo có nằm trong danh sách nhóm người dùng được phép hay không
        if (ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND.equals(action) && nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        if (
            this.transactionTemplateUtil.executeCommitNow(
                    () ->
                        this.nswFunction.prepareLicense(
                                document,
                                stepDocList,
                                processingStepDoc,
                                currentUser,
                                nextUser,
                                createOrUpdateLicenseDto,
                                reason,
                                action,
                                fileBase64Content,
                                fileNameContent
                            )
                )
        ) {
            this.nswFunction.runAsync(() -> {
                    try {
                        this.nswFunction.addOrUpdateDocumentContent(document, stepDocList, processingStepDoc, nextUser);
                    } catch (FileNotFoundException e) {
                        throw new RuntimeException(e);
                    } catch (Docx4JException e) {
                        throw new RuntimeException(e);
                    }
                });
            return true;
        }

        return false;
    }

    @Transactional
    public boolean updateResultC04(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        StatusSendCVC04Enum statusSendCVC04,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // không cần kiểm tra bước hiện tại có nút hay không mà chỉ cần check trong quy trình có nút hay không vì có thể update sau khi qua bước
        if (stepDocList.stream().allMatch(ele -> ele.getIsExportCVC04() == null || !ele.getIsExportCVC04())) {
            throw new RuntimeException(ProcessActionDocEnum.UPDATE_RESULT_C04.name() + " function is not found in ProcessDoc!");
        }

        // kiểm tra người hiện tại có quyền trong luồng xử lý hồ sơ hay không
        if (stepDocList.stream().allMatch(ele -> this.nswFunction.checkPermitProcessStepDoc(currentUser, ele.getUserInStepDocs()))) {
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_PROCESSDOC);
        }

        return this.nswFunction.updateResultC04(document, currentUser, statusSendCVC04, reason, fileBase64Content, fileNameContent);
    }
}
