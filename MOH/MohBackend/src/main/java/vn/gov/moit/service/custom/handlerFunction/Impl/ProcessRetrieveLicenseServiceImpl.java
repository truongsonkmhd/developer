package vn.gov.moit.service.custom.handlerFunction.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;
import vn.gov.moit.domain.enumeration.RequestWithdrawStatusEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.handlerFunction.INswFunction;
import vn.gov.moit.service.custom.handlerFunction.IProcessDocumentService;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class ProcessRetrieveLicenseServiceImpl implements IProcessDocumentService {

    DocumentRepository documentRepository;
    UserRepository userRepository;
    StepDocRepository stepDocRepository;
    RetrieveLicenseProcessHistoryRepository retrieveLicenseProcessHistoryRepository;
    RequestRetrieveLicenseRepository requestRetrieveLicenseRepository;

    INswFunction nswFunction;
    JwtService jwtService;

    @Override
    @Transactional
    public boolean process(ProcessDocumentDto processDocumentDto) throws JsonProcessingException {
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
        boolean isDocPass = document.getIsDocPass() == null || document.getIsDocPass();
        List<StepDoc> stepDocList =
            this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                .stream()
                .filter(ele -> ele.getIsDocPass() == null || ele.getIsDocPass() == isDocPass)
                .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
                .toList();

        switch (action) {
            // từ chối
            case REFUSE:
                return refuse(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // trả lại
            case GIVEBACK:
                return giveBack(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // đồng ý
            case ACCEPT:
                return accept(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // phê duyệt
            case APPROVE:
                return approve(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // phân công
            case ASSIGNMENT:
                return assigment(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // ký số
            case SIGNATURE:
                return signature(document, stepDocList, currentUser, nextUser, reason);
            // xin ý kiến
            case CONSULT:
                return consult(document, stepDocList, currentUser, nextUser, reason);
            default:
                throw new RuntimeException("Action " + action.name() + " not found in ProcessDocument!");
        }
        //        return false;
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
    ) {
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

        if (
            this.nswFunction.accept(
                    document,
                    stepDocList,
                    processingStepDoc,
                    currentUser,
                    nextUser,
                    reason,
                    fileBase64Content,
                    fileNameContent
                )
        ) {
            StepDoc stepDoc = stepDocRepository.findById(processingStepDoc.getId()).orElse(null);

            RequestRetrieveLicense requestRetrieveLicense = this.nswFunction.retrieveLicenseByDocumentAndChoXuLy(document.getId());

            if (processingStepDoc.getSttInProcess() == stepDocList.size()) {
                requestRetrieveLicense.setStatus(RequestEditStatusEnum.PheDuyet);
                requestRetrieveLicenseRepository.save(requestRetrieveLicense);

                // cập nhật thông tin các cờ liên quan đến giấy phép
                document.setIsLicensed(false);
                document.setIsRetrieveLicense(true);
                document.setIsProcessingRetrieveLicense(false);
                // ghi thông tin bước đang xử lý và người đang xử lý -> chuyển về luồng chính
                this.nswFunction.setProcessingStepDocAndUser(document, null, null, true);

                documentRepository.save(document);
            }
            RetrieveLicenseProcessHistory retrieveLicenseProcessHistory =
                this.nswFunction.createRetrieveLicenseHistory(
                        requestRetrieveLicense,
                        currentUser,
                        ProcessActionDocEnum.ACCEPT,
                        reason,
                        true,
                        stepDoc.getCompletedTime(),
                        stepDoc.getActiveTime()
                    );

            retrieveLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToRetrieve(requestRetrieveLicense));
            retrieveLicenseProcessHistoryRepository.save(retrieveLicenseProcessHistory);

            return true;
        }
        return false;
    }

    @Transactional
    public boolean approve(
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

        // kiểm tra bước có chức năng phê duyệt hay không
        if (!processingStepDoc.getIsApproveDoc()) {
            throw new RuntimeException(ProcessActionDocEnum.APPROVE.name() + " function is not found in StepDoc!");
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

        if (
            this.nswFunction.approve(
                    document,
                    stepDocList,
                    processingStepDoc,
                    currentUser,
                    nextUser,
                    reason,
                    fileBase64Content,
                    fileNameContent
                )
        ) {
            StepDoc stepDoc = stepDocRepository.findById(processingStepDoc.getId()).orElse(null);

            RequestRetrieveLicense requestRetrieveLicense = this.nswFunction.retrieveLicenseByDocumentAndChoXuLy(document.getId());

            if (
                this.nswFunction.sendRetrieveLicenseMessageToNSW(
                        document,
                        stepDocList,
                        processingStepDoc,
                        currentUser,
                        nextUser,
                        reason,
                        fileBase64Content,
                        fileNameContent
                    )
            ) {
                requestRetrieveLicense.setApproveUser(currentUser);
                requestRetrieveLicense.setProcessingTimeApprove(stepDoc.getCompletedTime());

                if (processingStepDoc.getSttInProcess() == stepDocList.size()) {
                    requestRetrieveLicense.setStatus(RequestEditStatusEnum.PheDuyet);
                }
                requestRetrieveLicenseRepository.save(requestRetrieveLicense);
            } else {
                throw new RuntimeException("Send NSW message fail!");
            }

            RetrieveLicenseProcessHistory retrieveLicenseProcessHistory =
                this.nswFunction.createRetrieveLicenseHistory(
                        requestRetrieveLicense,
                        currentUser,
                        ProcessActionDocEnum.APPROVE,
                        reason,
                        true,
                        stepDoc.getCompletedTime(),
                        stepDoc.getActiveTime()
                    );

            retrieveLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToRetrieve(requestRetrieveLicense));
            retrieveLicenseProcessHistoryRepository.save(retrieveLicenseProcessHistory);

            return true;
        }
        return false;
    }

    private boolean refuse(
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

        if (
            this.nswFunction.refuse(
                    document,
                    stepDocList,
                    processingStepDoc,
                    currentUser,
                    nextUser,
                    reason,
                    fileBase64Content,
                    fileNameContent
                )
        ) {
            StepDoc stepDoc = stepDocRepository.findById(processingStepDoc.getId()).orElse(null);

            RequestRetrieveLicense requestRetrieveLicense = this.nswFunction.retrieveLicenseByDocumentAndChoXuLy(document.getId());
            RetrieveLicenseProcessHistory retrieveLicenseProcessHistory;

            if (processingStepDoc.getSttInProcess() == 1) {
                document.setIsProcessingRetrieveLicense(false);
                // ghi thông tin bước đang xử lý và người đang xử lý -> chuyển về luồng chính
                this.nswFunction.setProcessingStepDocAndUser(document, null, null, true);
                documentRepository.save(document);

                requestRetrieveLicense.setStatus(RequestEditStatusEnum.TuChoi);
                requestRetrieveLicenseRepository.save(requestRetrieveLicense);
            }

            retrieveLicenseProcessHistory = this.nswFunction.createRetrieveLicenseHistory(
                    requestRetrieveLicense,
                    currentUser,
                    ProcessActionDocEnum.REFUSE,
                    reason,
                    true,
                    stepDoc.getCompletedTime(),
                    stepDoc.getActiveTime()
                );
            retrieveLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToRetrieve(requestRetrieveLicense));
            retrieveLicenseProcessHistoryRepository.save(retrieveLicenseProcessHistory);

            return true;
        }
        return false;
    }

    private boolean giveBack(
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

        if (
            nswFunction.giveBack(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            )
        ) {
            StepDoc stepDoc = stepDocRepository.findById(processingStepDoc.getId()).orElse(null);

            RequestRetrieveLicense requestRetrieveLicense = this.nswFunction.retrieveLicenseByDocumentAndChoXuLy(document.getId());

            // nếu chuyển processingStepDoc.getSttStepGiveBackDoc() == -1 -> trả lại yêu cầu điều chỉnh (tương đưiong từ chôối yêu cầu luôn)
            if (-1 == processingStepDoc.getSttStepGiveBackDoc()) {
                //chuyển về luồng chính
                document.setIsProcessingRetrieveLicense(false);
                // ghi thông tin bước đang xử lý và người đang xử lý -> chuyển về luồng chính
                this.nswFunction.setProcessingStepDocAndUser(document, null, null, true);
                documentRepository.save(document);

                requestRetrieveLicense.setStatus(RequestEditStatusEnum.TuChoi);
                this.requestRetrieveLicenseRepository.save(requestRetrieveLicense);
            }

            RetrieveLicenseProcessHistory retrieveLicenseProcessHistory;

            retrieveLicenseProcessHistory = this.nswFunction.createRetrieveLicenseHistory(
                    requestRetrieveLicense,
                    currentUser,
                    ProcessActionDocEnum.GIVEBACK,
                    reason,
                    true,
                    stepDoc.getCompletedTime(),
                    stepDoc.getActiveTime()
                );
            retrieveLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToRetrieve(requestRetrieveLicense));
            retrieveLicenseProcessHistoryRepository.save(retrieveLicenseProcessHistory);

            return true;
        }

        return false;
    }

    private boolean assigment(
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

        if (
            nswFunction.assigment(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                reason,
                fileBase64Content,
                fileNameContent
            )
        ) {
            StepDoc stepDoc = stepDocRepository.findById(processingStepDoc.getId()).orElse(null);

            RequestRetrieveLicense requestRetrieveLicense = this.nswFunction.retrieveLicenseByDocumentAndChoXuLy(document.getId());
            RetrieveLicenseProcessHistory retrieveLicenseProcessHistory;

            retrieveLicenseProcessHistory = this.nswFunction.createRetrieveLicenseHistory(
                    requestRetrieveLicense,
                    currentUser,
                    ProcessActionDocEnum.ASSIGNMENT,
                    reason,
                    true,
                    stepDoc.getCompletedTime(),
                    stepDoc.getActiveTime()
                );
            retrieveLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToRetrieve(requestRetrieveLicense));
            retrieveLicenseProcessHistoryRepository.save(retrieveLicenseProcessHistory);

            return true;
        }

        return false;
    }

    private boolean signature(Document document, List<StepDoc> stepDocList, User currentUser, User nextUser, String reason) {
        // todo code
        return false;
    }

    private boolean consult(Document document, List<StepDoc> stepDocList, User currentUser, User nextUser, String reason) {
        // todo code
        return false;
    }
}
