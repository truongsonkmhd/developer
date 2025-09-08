package vn.gov.moit.service.custom.handlerFunction.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import jakarta.persistence.EntityManager;
import java.io.FileNotFoundException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.custom.handlerFunction.INswFunction;
import vn.gov.moit.service.custom.handlerFunction.IProcessDocumentService;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateDocumentDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.mapper.DocumentDrugPrecursorMapper;
import vn.gov.moit.service.mapper.DocumentVehicleMapper;
import vn.gov.moit.service.mapper.LicenseBorderGateMapper;
import vn.gov.moit.service.mapper.LicenseDrugPrecursorMapper;
import vn.gov.moit.service.mapper.custom.LicenseCustomMapper;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class ProcessEditLicenseServiceImpl implements IProcessDocumentService {

    DocumentRepository documentRepository;
    UserRepository userRepository;
    StepDocRepository stepDocRepository;
    EditLicenseProcessHistoryRepository editLicenseProcessHistoryRepository;
    RequestEditLicenseRepository requestEditLicenseRepository;
    EditPendingLicenseRepository editPendingLicenseRepository;
    LicenseRepository licenseRepository;
    LicenseBorderGateRepository licenseBorderGateRepository;
    LicenseDrugPrecursorRepository licenseDrugPrecursorRepository;
    DocumentContentRepository documentContentRepository;

    INswFunction nswFunction;
    JwtService jwtService;
    ILicenseCustomService licenseCustomService;
    DocumentDrugPrecursorMapper documentDrugPrecursorMapper;

    LicenseCustomMapper licenseCustomMapper;
    LicenseBorderGateMapper licenseBorderGateMapper;
    LicenseDrugPrecursorMapper licenseDrugPrecursorMapper;
    DocumentVehicleMapper documentVehicleMapper;

    EntityManager entityManager;

    static ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.registerModule(new JSR310Module());
    }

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
            // phân công
            case ASSIGNMENT:
                return assigment(document, stepDocList, currentUser, nextUser, reason, fileBase64Content, fileNameContent);
            // ký số
            case SIGNATURE:
                return signature(document, stepDocList, currentUser, nextUser, reason);
            // phê duyệt
            case APPROVE:
                return approve(
                    document,
                    stepDocList,
                    currentUser,
                    nextUser,
                    reason,
                    processDocumentDto.getLicenseSignedBase64(),
                    fileBase64Content,
                    fileNameContent
                );
            // xin ý kiến
            case CONSULT:
                return consult(document, stepDocList, currentUser, nextUser, reason);
            case PREPARE_LICENSE:
                CreateOrUpdateLicenseDto createOrUpdatePrepareLicense = processDocumentDto.getLicense();
                if (createOrUpdatePrepareLicense == null) throw new RuntimeException("license must not be null!");
                CreateOrUpdateDocumentDto createOrUpdateDocumentDto = processDocumentDto.getCreateOrUpdateDocumentDto();
                if (createOrUpdateDocumentDto == null) throw new RuntimeException("createOrUpdateDocumentDto must not be null!");
                return prepareLicense(
                    document,
                    stepDocList,
                    currentUser,
                    nextUser,
                    createOrUpdatePrepareLicense,
                    createOrUpdateDocumentDto,
                    reason,
                    action,
                    processDocumentDto.getLicenseSignedBase64(),
                    fileBase64Content,
                    fileNameContent
                );
            case PREPARE_LICENSE_AND_SEND:
                CreateOrUpdateLicenseDto createOrUpdatePrepareLicenseAndSend = processDocumentDto.getLicense();
                if (createOrUpdatePrepareLicenseAndSend == null) throw new RuntimeException("license must not be null!");
                CreateOrUpdateDocumentDto createOrUpdateDocumentDtoAndSend = processDocumentDto.getCreateOrUpdateDocumentDto();
                if (createOrUpdateDocumentDtoAndSend == null) throw new RuntimeException("createOrUpdateDocumentDto must not be null!");
                return prepareLicense(
                    document,
                    stepDocList,
                    currentUser,
                    nextUser,
                    createOrUpdatePrepareLicenseAndSend,
                    createOrUpdateDocumentDtoAndSend,
                    reason,
                    action,
                    processDocumentDto.getLicenseSignedBase64(),
                    fileBase64Content,
                    fileNameContent
                );
            default:
                throw new RuntimeException("Action " + action.name() + " not found in ProcessDocument!");
        }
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

            RequestEditLicense requestEditLicense = this.nswFunction.requestEditLicenseByDocumentAndChoXuLy(document.getId());

            CreateOrUpdateLicenseDto initialLicenseData;
            try {
                initialLicenseData = objectMapper.readValue(requestEditLicense.getDocDataEdit(), CreateOrUpdateLicenseDto.class);
            } catch (JsonProcessingException e) {
                log.error("Không thể chuyển đổi docDataEdit thành CreateOrUpdateLicenseDto: " + e.getMessage(), e);
                throw new RuntimeException(
                    "Không thể chuyển đổi oldData thành CreateOrUpdateLicenseDto cho Request EditLicense ID: " + requestEditLicense.getId(),
                    e
                );
            }

            CreateOrUpdateDocumentDto createOrUpdateDocumentDto;
            try {
                createOrUpdateDocumentDto = objectMapper.readValue(
                    requestEditLicense.getDocumentDataEdit(),
                    CreateOrUpdateDocumentDto.class
                );
            } catch (JsonProcessingException e) {
                log.error("Không thể chuyển đổi createOrUpdateDocumentDto thành CreateOrUpdateDocumentDto: " + e.getMessage(), e);
                throw new RuntimeException(
                    "Không thể chuyển đổi createOrUpdateDocumentDto thành CreateOrUpdateDocumentDto cho Request EditLicense ID: " +
                    requestEditLicense.getId(),
                    e
                );
            }

            // backup lại thông tin gốc trong document
            CreateOrUpdateDocumentDto createOrUpdateDocument_BAK = this.createBackupDocument(document);

            if (processingStepDoc.getSttInProcess() == stepDocList.size()) {
                requestEditLicense.setStatus(RequestEditStatusEnum.PheDuyet);
                requestEditLicenseRepository.save(requestEditLicense);

                document.setIsLicensed(true);
                document.setIsEditLicense(true);
                document.setIsProcessingEditLicense(false);
                // ghi thông tin bước đang xử lý và người đang xử lý -> chuyển về luồng chính
                this.nswFunction.setProcessingStepDocAndUser(document, null, null, true);

                this.documentRepository.save(document);

                // nếu là bước cuối update thêm cả thông điều chỉnh giấy phép nữa
                this.nswFunction.updateLicenseByEditLicenseProcess(initialLicenseData, currentUser);
                this.nswFunction.updateDocumentByEditLicenseProcess(document.getId(), createOrUpdateDocumentDto);
            }
            //            else {
            //
            //                this.nswFunction.runAsync(() -> {
            //                    try {
            //                        // lấy thông tin điều chỉnh trong khi sửa giấy phép gắn tạm vào trong document để fillin data
            //                        this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocumentDto);
            //
            //                        License license = this.licenseCustomMapper.toEntityFullData(initialLicenseData);
            //                        this.nswFunction.addOrUpdateEditDocumentContent(document, stepDocList, processingStepDoc, nextUser, license);
            //                    } catch (FileNotFoundException e) {
            //                        throw new RuntimeException(e);
            //                    } catch (Docx4JException e) {
            //                        throw new RuntimeException(e);
            //                    }finally {
            //                        // restore lại dữ liệu gốc của hồ sơ
            //                        this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocument_BAK);
            //                    }
            //                });
            //            }
            EditLicenseProcessHistory editLicenseProcessHistory =
                this.nswFunction.createEditLicenseHistory(
                        requestEditLicense,
                        currentUser,
                        ProcessActionDocEnum.ACCEPT,
                        reason,
                        true,
                        stepDoc.getCompletedTime(),
                        stepDoc.getActiveTime()
                    );

            editLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToEdit(requestEditLicense));
            editLicenseProcessHistoryRepository.save(editLicenseProcessHistory);

            // restore lại dữ liệu  gốc của hồ sơ trước khi kết thúc hàm
            //            this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocument_BAK);

            return true;
        }
        return false;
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
    ) throws FileNotFoundException, Docx4JException { // lấy bước hiện tại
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

            RequestEditLicense requestEditLicense = this.nswFunction.requestEditLicenseByDocumentAndChoXuLy(document.getId());
            EditLicenseProcessHistory editLicenseProcessHistory;

            if (processingStepDoc.getSttInProcess() == 1) {
                document.setIsProcessingEditLicense(false);
                // ghi thông tin bước đang xử lý và người đang xử lý -> chuyển về luồng chính
                this.nswFunction.setProcessingStepDocAndUser(document, null, null, true);
                documentRepository.save(document);

                requestEditLicense.setStatus(RequestEditStatusEnum.TuChoi);
                requestEditLicenseRepository.save(requestEditLicense);

                // xóa dữ liệu của documentContent hiẹn tai đi
                DocumentContent documentContentDelete = this.documentContentRepository.findByDocument_Id(document.getId());
                if (documentContentDelete != null) this.documentContentRepository.deleteById(documentContentDelete.getId());
                //                this.nswFunction.runAsync(() -> {
                //                    try {
                //                        List<StepDoc> lists = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                //                            .stream().sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess()).toList();
                //
                //                        StepDoc currentStepDoc = lists.stream().filter(ele -> ele.getIsProcessing()).findFirst()
                //                            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));
                //
                //                        StepDoc nearestSignatureStepDoc = lists.stream()
                //                            .filter(st -> st.getIsSignatureDoc() && st.getSttInProcess() <= currentStepDoc.getSttInProcess())
                //                            .min(Comparator.comparingInt(StepDoc::getSttInProcess))
                //                            .orElse(processingStepDoc.getIsSignatureDoc() ? processingStepDoc : null);
                //
                //                        if (nearestSignatureStepDoc != null) {
                //                            Set<User> users = stepDocRepository.findUsersByStepDocId(nearestSignatureStepDoc.getId());
                //
                //                            User user = users.iterator().next();
                //
                //                            CreateOrUpdateLicenseDto initialLicenseData;
                //
                //                            try {
                //                                initialLicenseData = objectMapper.readValue(requestEditLicense.getDocData(), CreateOrUpdateLicenseDto.class);
                //                            } catch (JsonProcessingException e) {
                //                                log.error("Không thể chuyển đổi docData thành CreateOrUpdateLicenseDto: " + e.getMessage(), e);
                //                                throw new RuntimeException("Không thể chuyển đổi oldData thành CreateOrUpdateLicenseDto cho Request EditLicense ID: " + requestEditLicense.getId(), e);
                //                            }
                //
                //                            License license = this.licenseCustomMapper.toEntityFullData(initialLicenseData);
                //
                //                            this.nswFunction.backUpDocumentContent(document, user, license);
                //                        }
                //                    } catch (FileNotFoundException e) {
                //                        throw new RuntimeException(e);
                //                    } catch (Docx4JException e) {
                //                        throw new RuntimeException(e);
                //                    }
                //                });
            }

            editLicenseProcessHistory = this.nswFunction.createEditLicenseHistory(
                    requestEditLicense,
                    currentUser,
                    ProcessActionDocEnum.REFUSE,
                    reason,
                    true,
                    stepDoc.getCompletedTime(),
                    stepDoc.getActiveTime()
                );
            editLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToEdit(requestEditLicense));
            editLicenseProcessHistoryRepository.save(editLicenseProcessHistory);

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

            RequestEditLicense requestEditLicense = this.nswFunction.requestEditLicenseByDocumentAndChoXuLy(document.getId());

            // nếu chuyển processingStepDoc.getSttStepGiveBackDoc() == -1 -> trả lại yêu cầu điều chỉnh (tương đưiong từ chôối yêu cầu luôn)
            if (-1 == processingStepDoc.getSttStepGiveBackDoc()) {
                // chuyển về luồng chính
                document.setIsProcessingEditLicense(false);
                // ghi thông tin bước đang xử lý và người đang xử lý -> chuyển về luồng chính
                this.nswFunction.setProcessingStepDocAndUser(document, null, null, true);

                this.documentRepository.save(document);

                requestEditLicense.setStatus(RequestEditStatusEnum.TuChoi);
                this.requestEditLicenseRepository.save(requestEditLicense);
            }

            EditLicenseProcessHistory editLicenseProcessHistory;

            editLicenseProcessHistory = this.nswFunction.createEditLicenseHistory(
                    requestEditLicense,
                    currentUser,
                    ProcessActionDocEnum.GIVEBACK,
                    reason,
                    true,
                    stepDoc.getCompletedTime(),
                    stepDoc.getActiveTime()
                );
            editLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToEdit(requestEditLicense));
            this.editLicenseProcessHistoryRepository.save(editLicenseProcessHistory);

            // xóa dữ liệu của documentContent hiẹn tai đi
            DocumentContent documentContentDelete = this.documentContentRepository.findByDocument_Id(document.getId());
            if (documentContentDelete != null) this.documentContentRepository.deleteById(documentContentDelete.getId());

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

            RequestEditLicense requestEditLicense = this.nswFunction.requestEditLicenseByDocumentAndChoXuLy(document.getId());
            EditLicenseProcessHistory editLicenseProcessHistory;

            editLicenseProcessHistory = this.nswFunction.createEditLicenseHistory(
                    requestEditLicense,
                    currentUser,
                    ProcessActionDocEnum.ASSIGNMENT,
                    reason,
                    true,
                    stepDoc.getCompletedTime(),
                    stepDoc.getActiveTime()
                );
            editLicenseProcessHistory.setSttStep(this.nswFunction.maxSttStepToEdit(requestEditLicense));
            editLicenseProcessHistoryRepository.save(editLicenseProcessHistory);

            return true;
        }

        return false;
    }

    private boolean signature(Document document, List<StepDoc> stepDocList, User currentUser, User nextUser, String reason) {
        // todo code
        return false;
    }

    // phê duyệt
    @Transactional(readOnly = true)
    public boolean approve(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        String reason,
        String licenseSignedBase64,
        String fileBase64Content,
        String fileNameContent
    ) throws JsonProcessingException {
        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList
            .stream()
            .filter(ele -> ele.getIsProcessing())
            .findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        // kiểm tra bước có chức năng phê duyệt không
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

        // kiểm tra có dữ liệu file đã ký lên hay không: cấp phép bắt buộc phải ký số
        if (licenseSignedBase64 == null || licenseSignedBase64.isBlank()) {
            throw new RuntimeException("LicenseSignedBase64 is required!");
        }

        // lưu dữ liệu sửa vào trong DB để service có thể lấy dữ liệu mới gửi đi
        RequestEditLicense requestEditLicense =
            this.requestEditLicenseRepository.findByDocument_IdAndStatus(document.getId(), RequestEditStatusEnum.ChoXuLy).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        this.nswFunction.updateDataByRequestEditLicense(requestEditLicense, currentUser);

        // load lại thông tin mơới của document
        this.entityManager.refresh(document);

        if (
            !this.nswFunction.sendEditLicenseMessageToNSW(
                    document,
                    stepDocList,
                    processingStepDoc,
                    currentUser,
                    nextUser,
                    reason,
                    licenseSignedBase64,
                    fileBase64Content,
                    fileNameContent
                )
        ) {
            //            throw new RuntimeException("Send message to NSW fail!");
            return false;
        }

        if (
            !this.nswFunction.approve(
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
            //            throw new RuntimeException("Approve fail!");
            return false;
        }

        // upate lại thông tin trong requsetEditlicense và ghi lịch sử
        this.nswFunction.updateRequestEditLicense(
                requestEditLicense.getId(),
                currentUser,
                processingStepDoc.getSttInProcess() == stepDocList.size(),
                reason,
                processingStepDoc.getActiveTime()
            );

        return true;
    }

    private boolean consult(Document document, List<StepDoc> stepDocList, User currentUser, User nextUser, String reason) {
        // todo code
        return false;
    }

    private boolean prepareLicense(
        Document document,
        List<StepDoc> stepDocList,
        User currentUser,
        User nextUser,
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto,
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto,
        String reason,
        ProcessActionDocEnum action,
        String licenseSignedBase64,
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
        if (nextUser != null) {
            int nextStepDocStt = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextStepDocStt).findFirst().orElse(null);
            if (nextStepDoc != null && !this.nswFunction.checkPermitProcessStepDoc(nextUser, nextStepDoc.getUserGroup().getUsers())) {
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.USER_NOT_PERMIT_IN_USER_GROUP);
            }
        }

        return this.nswFunction.prepareLicenseToEditLicense(
                document,
                stepDocList,
                processingStepDoc,
                currentUser,
                nextUser,
                createOrUpdateLicenseDto,
                createOrUpdateDocumentDto,
                reason,
                action,
                licenseSignedBase64,
                fileBase64Content,
                fileNameContent
            );
    }

    // utils \\
    /**
     * Hàm thực hiện lấy thông tin backup của Document và lưu vào trong CreateOrUpdateDocumentDto (backup các trường dữ dữ liệu có trong CreateOrUpdateDocumentDto)
     * @param document  : thông tin docuemtn cần update
     * @return  : CreateOrUpdateDocumentDto chứa thông tin update
     *
     * ps: viết ở 2 chỗ khi sửa cần xem set sửa cả ở trong file NswFunctionImpl
     */
    private CreateOrUpdateDocumentDto createBackupDocument(Document document) {
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto = new CreateOrUpdateDocumentDto();
        createOrUpdateDocumentDto.setPurpose(document.getPurpose());
        createOrUpdateDocumentDto.setImExportStartDate(document.getImExportStartDate());
        createOrUpdateDocumentDto.setImExportEndDate(document.getImExportEndDate());
        createOrUpdateDocumentDto.setImExportNumberOfTimes(document.getImExportNumberOfTimes());

        if (document.getVehicleLists() != null) createOrUpdateDocumentDto.setDocumentVehicleDTOList(
            document.getVehicleLists().stream().map(documentVehicleMapper::toDto).toList()
        );

        if (document.getDrugPrecursorLists() != null) createOrUpdateDocumentDto.setDocumentDrugPrecursorDTOList(
            document.getDrugPrecursorLists().stream().map(documentDrugPrecursorMapper::toDto).toList()
        );

        return createOrUpdateDocumentDto;
    }

    /**
     * Hàm  thực hiện restore lại dữ liệu của Document theo những dữ liệu được lưu bên trong CreateOrUpdateDocumentDto (chỉ restore những trường có trong CreateOrUpdateDocument)
     * @param document                  : thông tin nơi cần restore dữ liệu
     * @param createOrUpdateDocumentDto: dữ liệu cũ cần lấy ra
     *
     * ps: viết ở 2 chỗ khi sửa cần xem set sửa cả ở trong file NswFunctionImpl
     */
    private void updateDocumentFromCreateUpdateDocumentDto(Document document, CreateOrUpdateDocumentDto createOrUpdateDocumentDto) {
        if (createOrUpdateDocumentDto != null) {
            document.setPurpose(createOrUpdateDocumentDto.getPurpose());
            document.setImExportStartDate(createOrUpdateDocumentDto.getImExportStartDate());
            document.setImExportEndDate(createOrUpdateDocumentDto.getImExportEndDate());
            document.setImExportNumberOfTimes(createOrUpdateDocumentDto.getImExportNumberOfTimes());

            if (createOrUpdateDocumentDto.getDocumentVehicleDTOList() != null) document.setVehicleLists(
                createOrUpdateDocumentDto
                    .getDocumentVehicleDTOList()
                    .stream()
                    .map(documentVehicleMapper::toEntity)
                    .collect(Collectors.toSet())
            );
            else document.setVehicleLists(new HashSet<>());

            if (createOrUpdateDocumentDto.getDocumentDrugPrecursorDTOList() != null) document.setDrugPrecursorLists(
                createOrUpdateDocumentDto
                    .getDocumentDrugPrecursorDTOList()
                    .stream()
                    .map(documentDrugPrecursorMapper::toEntity)
                    .collect(Collectors.toSet())
            );
            else document.setDrugPrecursorLists(new HashSet<>());
        }
    }
}
