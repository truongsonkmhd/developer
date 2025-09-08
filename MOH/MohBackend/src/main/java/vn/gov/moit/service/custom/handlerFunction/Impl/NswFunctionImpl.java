package vn.gov.moit.service.custom.handlerFunction.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import com.google.common.base.Strings;
import jakarta.persistence.EntityManager;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FilenameUtils;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;
import vn.gov.moit.domain.enumeration.RequestWithdrawStatusEnum;
import vn.gov.moit.domain.enumeration.StatusSendCVC04Enum;
import vn.gov.moit.p07.Byt07BackendService;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.custom.handlerFunction.INswFunction;
import vn.gov.moit.service.custom.ws.IWebServiceService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.*;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateDocumentDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.request.ws.WsDocumentDto;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
import vn.gov.moit.service.dto.custom.ws.TepTinDto;
import vn.gov.moit.service.mapper.*;
import vn.gov.moit.service.mapper.custom.LicenseCustomMapper;
import vn.gov.moit.service.mapper.custom.LicenseCustomResponseMapper;
import vn.gov.moit.util.*;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;
import vn.gov.moit.util.ws.NswUtil;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendResponseDto;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class NswFunctionImpl implements INswFunction {

    DocumentRepository documentRepository;
    StepDocRepository stepDocRepository;
    DocumentHistoryRepository documentHistoryRepository;
    UserRepository userRepository;
    StatusRepository statusRepository;
    NswStatusRepository nswStatusRepository;
    RequestEditDocRepository requestEditDocRepository;
    RequestWithdrawDocRepository requestWithdrawDocRepository;
    EditLicenseProcessHistoryRepository editLicenseProcessHistoryRepository;
    EditPendingLicenseRepository editPendingLicenseRepository;
    RetrieveLicenseProcessHistoryRepository retrieveLicenseProcessHistoryRepository;
    RequestEditLicenseRepository requestEditLicenseRepository;
    RequestRetrieveLicenseRepository requestRetrieveLicenseRepository;
    UserInDocumentRepository userInDocumentRepository;
    DocumentContentRepository documentContentRepository;
    DocumentAttachmentHistoryRepository documentAttachmentHistoryRepository;
    StepStatusRepository stepStatusRepository;
    GiveBackRequestRepository giveBackRequestRepository;
    ProcessDocRepository processDocRepository;
    DocumentVehicleRepository documentVehicleRepository;
    DocumentDrugPrecursorRepository documentDrugPrecursorRepository;
    DocumentBorderGateRepository documentBorderGateRepository;
    DocumentCustomFormalityRepository documentCustomFormalityRepository;
    DocumentPaymentInfoRepository documentPaymentInfoRepository;
    DocumentPaymentHistoryRepository documentPaymentHistoryRepository;
    BankInfomationRepository bankInfomationRepository;
    SupportDocumentRepository supportDocumentRepository;
    SupportDocumentSignRepository supportDocumentSignRepository;
    UserDocumentSharedRepository userDocumentSharedRepository;

    LicenseRepository licenseRepository;
    LicenseHistoryRepository licenseHistoryRepository;
    LicenseBorderGateRepository licenseBorderGateRepository;
    LicenseDrugPrecursorRepository licenseDrugPrecursorRepository;

    LicenseMapper licenseMapper;
    LicenseCustomMapper licenseCustomMapper;
    LicenseBorderGateMapper licenseBorderGateMapper;
    LicenseDrugPrecursorMapper licenseDrugPrecursorMapper;
    LicenseCustomResponseMapper licenseCustomResponseMapper;
    DocumentVehicleMapper documentVehicleMapper;
    DocumentDrugPrecursorMapper documentDrugPrecursorMapper;
    DocumentBorderGateMapper documentBorderGateMapper;
    DocumentCustomFormalityMapper documentCustomFormalityMapper;
    DocumentPaymentInfoMapper documentPaymentInfoMapper;
    PaymentReceiptRepository paymentReceiptRepository;

    EntityManager entityManager;
    ObjectUtil objectUtil;
    TransactionTemplateUtil transactionTemplateUtil;

    ILicenseCustomService licenseCustomService;
    IWebServiceService webServiceService;
    NswUtil nswUtil;
    JwtService jwtService;
    FileServerUtil fileServerUtil;
    GenerateLicenseNumberUtil generateLicenseNumberUtil;
    Byt07BackendService byt07BackendService;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @NonFinal
    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    @NonFinal
    @Value("${process-document.day-word}")
    protected List<String> DAY_WORD;

    private final String STEP_NAME_HOAN_THANH = "Hoàn Thành"; // tên trạng thái hoàn thành toàn bộ các bước

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.registerModule(new JSR310Module());
    }

    // NSW

    /**
     * Từ chối hồ sơ NSW (két thúc quy trình luôn)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean refuseNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            DocumentHistoryDTO documentHistoryDTO = new DocumentHistoryDTO();
            documentHistoryDTO.setProcessorName(user.getFullName());
            documentHistoryDTO.setReason(reason);

            ResponseDto response = this.byt07BackendService.reject(document, documentHistoryDTO, reason);

            sendMessageResponse = MoitSendResponseDto.builder()
                .isSuccess(ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION.equals(response.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction()))
                .build();

            // gửi danh sách kết quả
            sendMessageResponse.setIsSuccess(
                sendMessageResponse.getIsSuccess() && this.byt07BackendService.returnDocument(document.getNswCode(), null, document.getId())
            );
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.REFUSE_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        processingStepDoc.setIsProcessing(false);
        processingStepDoc.setCompletedTime(now);
        processingStepDoc.setIsActionCompleted(true);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.REFUSE_NSW_DOC.name());
        this.stepDocRepository.save(processingStepDoc);

        document.setIsCompleted(true);
        document.setCompletedTime(now);

        // set lại thông tin chuyên viên xử lý \\
        document.setExpert(user);
        document.setExpertName(user.getFullName());
        document.setExpertCode(user.getUserName());
        document.setExpertProcessDate(now);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus refuseNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.REFUSE_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.REFUSE_NSW_DOC.name())
                );
        document.setNswStatusCode(refuseNswDocStatus.getCode());
        document.setNswStatusName(refuseNswDocStatus.getName());
        document.setNswStatus(refuseNswDocStatus);
        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_REFUSE_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, null, null, false);
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REFUSE_NSW_DOC,
                reason,
                false,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * Yêu cầu chỉnh sửa hồ sơ NSW (hồ sơ sẽ vẫn ở bước này)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean requestEditNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        String action
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // cập nhật thông tin bước
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            sendMessageResponse = this.nswUtil.sendRequestEditMessageToNSW(document, reason, fileBase64Content, fileNameContent);
        } catch (InstantiationException | IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        processingStepDoc.setActiveTime(now);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name());
        processingStepDoc.isHandleNswRequestEdit(true);
        this.stepDocRepository.save(processingStepDoc);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus requestEditNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name())
                );
        document.setNswStatusCode(requestEditNswDocStatus.getCode());
        document.setNswStatusName(requestEditNswDocStatus.getName());
        document.setNswStatus(requestEditNswDocStatus);
        document.setModifiedDate(now);
        document.setIsNswRequestEdit(true);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_REQUEST_EDIT_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, processingStepDoc, user, false);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        return true;
    }

    @Override
    @Transactional
    public boolean remedyRequestNswDoc(Document document, List<StepDoc> stepDocList, StepDoc processingStepDoc, Set<UUID> supportDocumentIds, User user, User nextUser, String reason, String fileBase64Content, String fileNameContent) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // cập nhật thông tin bước
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            List<SupportDocument> supportDocumentList = this.supportDocumentRepository.findAllById(supportDocumentIds);
            ResponseDto response = this.byt07BackendService.remedyDocument(document, supportDocumentList, reason, fileBase64Content, fileNameContent);
            sendMessageResponse =  MoitSendResponseDto.builder()
                .isSuccess(ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION.equals(response.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction()))
                .build(); ;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
            this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REMEDY_REQUEST,
                reason,
                false,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );
            return false;
        }

        processingStepDoc.setActiveTime(now);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.REMEDY_REQUEST.name());
        this.stepDocRepository.save(processingStepDoc);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus requestEditNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.REMEDY_REQUEST.name()).orElseThrow(
                () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.REMEDY_REQUEST.name())
            );
        document.setNswStatusCode(requestEditNswDocStatus.getCode());
        document.setNswStatusName(requestEditNswDocStatus.getName());
        document.setNswStatus(requestEditNswDocStatus);
        document.setModifiedDate(now);
        // ghi trạng thái bước  RemedyRequestNswDoc
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_REMEDY_REQUEST_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, processingStepDoc, user, false);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
            document,
            user,
            ProcessActionDocEnum.REMEDY_REQUEST,
            reason,
            true,
            now,
            activeTimeOfCurrentStep,
            fileBase64Content,
            fileNameContent
        );

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * tiếp nhận xử lý hồ sơ NSW (chuyển sang bước tiếp theo luôn)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean receiveNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        BankInfomation bankInfomation =
            this.bankInfomationRepository.findOneByDocumentType_Id(document.getDocumentType().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        DocumentPaymentInfo documentPaymentInfo =
            this.documentPaymentInfoRepository.findOneByDocument_Id(document.getId())
                .orElse(new DocumentPaymentInfo())
                .code(document.getCode())
                .nswCode(document.getNswCode())
                .bankName(bankInfomation.getBankName())
                .bankAccountName(bankInfomation.getBankAccountName())
                .bankAccountNumber(bankInfomation.getBankAccountNumber())
                .requestPaymentTime(now)
                .companyInfo(document.getCompanyName())
                .amountRePayables(bankInfomation.getAmountRePayables())
                .currencyCode(bankInfomation.getCurrencyCode())
                .currencyName(bankInfomation.getCurrencyName())
                .document(new Document().id(document.getId()))
                .idInFileServer(bankInfomation.getIdInFileServer());
        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            ResponseDto requestPaymentResponse = this.byt07BackendService.paymentRequest(document, documentPaymentInfo, reason);

            sendMessageResponse = MoitSendResponseDto.builder()
                .isSuccess(
                    ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION.equals(requestPaymentResponse.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction())
                )
                .build();
        } catch (RuntimeException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }

        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.RECEIVE_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        int sttNextStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == sttNextStepDoc).findFirst().orElse(null);
        if (nextStepDoc != null) { // nếu chưa là bước cuối
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.RECEIVE_NSW_DOC.name());
            // chuyển nút "Tiếp Nhận Hồ Sơ" về nút "Đồng Ý"
            processingStepDoc.setIsReceiveNswDoc(false);
            processingStepDoc.setIsAcceptDoc(true);
            if (processingStepDoc.getStatusIdAcceptDoc() == null) {
                processingStepDoc.setStatusIdAcceptDoc(processingStepDoc.getStatusIdReceiveNswDoc());
                processingStepDoc.setStatusAcceptDoc(processingStepDoc.getStatusReceiveNswDoc());
            }
            //
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );
            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);
        } else {
            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);
        }

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_RECEIVE_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);
        // set lại thông tin chuyên viên xử lý \\
        document.setExpert(user);
        document.setExpertName(user.getFullName());
        document.setExpertCode(user.getUserName());
        document.setExpertProcessDate(now);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus requestEditNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.RECEIVE_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.RECEIVE_NSW_DOC.name())
                );
        document.setNswStatusCode(requestEditNswDocStatus.getCode());
        document.setNswStatusName(requestEditNswDocStatus.getName());
        document.setNswStatus(requestEditNswDocStatus);
        document.setModifiedDate(now);
        this.documentRepository.save(document);
        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.RECEIVE_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        // generate giấy phép
        this.licenseCustomService.generateLicense(document);

        // tạo thông tin thanh toán và ghi lịch sử thanh toán (lịch sử gửi yêu cầu thanh toán)
        this.documentPaymentInfoRepository.save(documentPaymentInfo);

        this.createPaymentHistory(document, documentPaymentInfo, user, "Yêu cầu nộp phí", false, fileBase64Content, fileNameContent);
        return true;
    }

    /**
     * cấp giấy phép (chuyển sang bước tiếp theo luôn)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean licensingNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String licenseSignedBase64,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        License license =
            this.licenseRepository.findById(document.getLicense().getId()).orElseThrow(
                    () -> new RuntimeException("License: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        // thông tin ngày ký người ký
        Instant oldSignDate = license.getSignDate();
        String oldSignName = license.getSignName();
        Instant oldIssuedDate = license.getIssuedDate();
        Instant oldEffectiveDate = license.getEffectiveDate();
        Instant oldExpiryDate = license.getExpiryDate();

        license.setSignDate(now);
        license.setSignName(user.getFullName());
        // thông tin ngày cấp phép
        license.setIssuedDate(now);
        // thông tin ngày hiệu lực, ngaày hết han
        license.setEffectiveDate(now);
        // ngày hết hạn 6 tháng kể từ ngày cấp phép
        ZoneId zoneIdVietNam = ZoneId.of(DateTimeUtil.VIETNAM_TIMEZONE);
        LocalDateTime date = LocalDateTime.ofInstant(now, zoneIdVietNam).plusMonths(6);
        license.setExpiryDate(date.toInstant(zoneIdVietNam.getRules().getOffset(now)));

        // update và commit luôn để service lấy thông tin gửi sang NSW
        this.licenseCustomService.updateLicenseCommitNow(license);

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            //            SupportDocumentDTO supportDocumentDTO = new SupportDocumentDTO();
            //            supportDocumentDTO.setName(license.getName());
            //            supportDocumentDTO.setCode(license.getCode());
            ////            supportDocumentDTO.setFileBase64Content(fileBase64Content);
            //            supportDocumentDTO.setIdInFileServer(license.getIdInFileServer());
            //            supportDocumentDTO.setReasonEdit(reason);

            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(true).build();

            // gửi danh sách kết quả
            sendMessageResponse.setIsSuccess(
                sendMessageResponse.getIsSuccess() && this.byt07BackendService.returnDocument(document.getNswCode(), null, document.getId())
            );
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.LICENSING_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            // nếu lỗi trả lại dữ liệu cũ của license
            license.setSignDate(oldSignDate);
            license.setSignName(oldSignName);
            license.setIssuedDate(oldIssuedDate);
            license.setEffectiveDate(oldEffectiveDate);
            license.setExpiryDate(oldExpiryDate);
            this.licenseCustomService.updateLicenseCommitNow(license);
            return false;
        }

        // lưu file lên hệ thống file server
        String fileName = "Giay_Phep_" + document.getNswCode() + PdfUtil.PDF_FILE_EXTENSION;
        FileDataResponse fileResponse = this.uploadFileDataCapPhep(document, licenseSignedBase64, fileName);

        license.setIsSendLicense(true);
        license.setIdInFileServer(fileResponse.getId());
        license.setLicenseFileName(fileName);
        this.licenseRepository.save(license);

        int sttNextStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == sttNextStepDoc).findFirst().orElse(null);

        // chuyển bước
        processingStepDoc.setIsProcessing(false);
        processingStepDoc.setCompletedTime(now);
        processingStepDoc.setIsActionCompleted(true);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.LICENSING_NSW_DOC.name());
        this.stepDocRepository.save(processingStepDoc);
        if (nextStepDoc != null) { // nếu chưa là bước cuối
            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );
            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);
        } else {
            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);
        }

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_LICENSING_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);
        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus licensingNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.LICENSING_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.LICENSING_NSW_DOC.name())
                );
        document.setNswStatusCode(licensingNswDocStatus.getCode());
        document.setNswStatusName(licensingNswDocStatus.getName());
        document.setNswStatus(licensingNswDocStatus);

        // cập nhật thông tin các cờ liên quan đến giấy phép
        document.setIsLicensed(true);
        document.setIsEditLicense(false);
        document.setIsRetrieveLicense(false);

        // set thông tin người cấp phép
        document.setIssuedBy(user);
        document.setIssuedByName(user.getFullName());
        document.setIssuedByCode(user.getUserName());
        document.setIssuedDate(now);

        // thông tin số giấy phép
        document.licensedNumber(license.getLicenseNumber());

        document.setModifiedDate(now);
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.LICENSING_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * sửa giấy phép (chỉ chuyển trạng thái ko thay đổi gì đến quy trình)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean sendEditLicenseMessageToNSW(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String licenseSignedBase64,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            sendMessageResponse = this.nswUtil.sendEditLicenseMessageToNSW(document, reason, licenseSignedBase64);
        } catch (InstantiationException | IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        // cập nhật thông tin file trên fileServer;
        License license =
            this.licenseRepository.findById(document.getLicense().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        FileDataDTO fileDataDTO = FileDataDTO.builder()
            .fileName("Giay_Phep_Dieu_Chinh" + PdfUtil.PDF_FILE_EXTENSION)
            .nswCode(document.getNswCode())
            .documentType(document.getDocumentTypeCode())
            .base64Data(licenseSignedBase64)
            .isExportToWord(Boolean.TRUE)
            .build();
        this.fileServerUtil.updateFile(license.getIdInFileServer(), fileDataDTO);

        license.setIsEditLicense(true);
        this.licenseRepository.save(license);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus editLicenseNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC.name())
                );
        document.setNswStatusCode(editLicenseNswDocStatus.getCode());
        document.setNswStatusName(editLicenseNswDocStatus.getName());
        document.setNswStatus(editLicenseNswDocStatus);

        if (processingStepDoc.getSttInProcess() == stepDocList.size()) {
            // cập nhật thông tin các cờ liên quan đến giấy phép
            document.setIsLicensed(true);
            document.setIsEditLicense(true);
            document.setIsProcessingEditLicense(false);
            // ghi thông tin bước đang xử lý và người đang xử lý
            this.setProcessingStepDocAndUser(document, null, null, true);
        }

        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_EDIT_LICENSE_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý -> ko cần thay đổi thông tin
        //this.setProcessingStepDocAndUser(document, null, nextUser, false);
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        return true;
    }

    /**
     * thu hồi giấy phép (chỉ chuyển trạng thái ko thay đổi gì đến quy trình)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean sendRetrieveLicenseMessageToNSW(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = now;

        MoitSendResponseDto sendMessageResponse = null;
        try {
            sendMessageResponse = this.nswUtil.sendRetrieveLicenseMessageToNSW(document, reason);
        } catch (InstantiationException | IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        License license =
            this.licenseRepository.findByDocument_Id(document.getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        license.setIsRetrieveLicense(true);
        license.setIsSendLicense(false);
        this.licenseRepository.save(license);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus editLicenseNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC.name())
                );
        document.setNswStatusCode(editLicenseNswDocStatus.getCode());
        document.setNswStatusName(editLicenseNswDocStatus.getName());
        document.setNswStatus(editLicenseNswDocStatus);

        if (processingStepDoc.getSttInProcess() == stepDocList.size()) {
            // cập nhật thông tin các cờ liên quan đến giấy phép
            document.setIsLicensed(false);
            document.setIsRetrieveLicense(true);
            document.setIsProcessingRetrieveLicense(false);
            // ghi thông tin bước đang xử lý và người đang xử lý
            this.setProcessingStepDocAndUser(document, null, null, true);
        }

        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_RETRIEVE_LICENSE_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý -> ko cần thay đổi thông tin do đã viết ở trên
        //this.setProcessingStepDocAndUser(document, null, nextUser, false);
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        return true;
    }

    /**
     * đồng ý yêu cầu sửa hồ sơ của doanh nghiệp
     *
     * @param document       : thông tin hồ sơ xin sửa
     * @param user           : user thực hiện xử lý
     * @param reason         : lý do thực hiện
     * @param requestEditDoc : thông tin yêu cầu xin sửa
     * @return : TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean acceptRequestEdit(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    ) throws JsonProcessingException {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            sendMessageResponse = this.nswUtil.sendAcceptRequestEditMessageToNSW(document, reason);
        } catch (InstantiationException | IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.ACCEPT_REQUEST_EDIT,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        // update thông tin hồ sơ theo yêu cầu sửa đổi bổ sung hồ sơ
        WsDocumentDto wsDocumentDtoEdit = objectMapper.readValue(requestEditDoc.getDocDataEdit(), WsDocumentDto.class);
        wsDocumentDtoEdit.setMsgType(ProcessActionDocEnum.ACCEPT_REQUEST_EDIT.getMsgType());
        wsDocumentDtoEdit.setMsgFunction(ProcessActionDocEnum.ACCEPT_REQUEST_EDIT.getMsgFunction());
        this.webServiceService.wsUpdateDocument(wsDocumentDtoEdit);

        // cập nhật trạng thái của yêu cầu chỉnh sửa hồ sơ
        requestEditDoc.setStatus(RequestEditStatusEnum.PheDuyet);
        requestEditDoc.setProcessor(user);
        requestEditDoc.setProcessorName(user.getFullName());
        requestEditDoc.setProcessorCode(user.getUserName());
        requestEditDoc.setProcessTime(now);
        requestEditDoc.setProcessReason(reason);
        this.requestEditDocRepository.save(requestEditDoc);

        // cập nhật cờ IsNswRequestEdit trong Document
        document.setIsNswRequestEdit(false);
        // DuowngTora_202410091653: thay đổi khi đồng ý yêu câù SDBS hồ sơ sẽ theo trạng thái đã cấu hình thay vì vè trạng thái trước khi doanh nghieệp gửi yêu cầu SDBS
        // ghi trạng  thái bước (TH đồng ý sửa đổi bổ sung -> sẽ về trạng thái cũ)
        //        if(document.getOldStepStatusId() != null){
        //            StepStatus stepStatus = this.stepStatusRepository.findById(document.getOldStepStatusId()).orElse(null);
        //            if(stepStatus != null){
        //                document.setStepStatus(stepStatus);
        //                document.setStepStatusName(stepStatus.getName());
        //            }
        //        }
        if (document.getProcess().getApproveNSWEditStatus() != null) {
            StepStatus nswEditStatus =
                this.stepStatusRepository.findById(document.getProcess().getApproveNSWEditStatus().getId()).orElseThrow(
                        () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                    );
            document.setStepStatus(nswEditStatus);
            document.setStepStatusName(nswEditStatus.getName());
        }
        // End_DuowngTora_202410091653

        // ghi thông tin bước đang xử lý và người đang xử lý -> không cần thay đổi
        //this.setProcessingStepDocAndUser(document, null, null, false);
//        document.setProductionProvince(null);
//        document.setProductionWard(null);
//        document.setProvince(null);
//        document.setWard(null);
//        document.setStatus(null);
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.ACCEPT_REQUEST_EDIT,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // generate lại giấy phép khi thực hiện đồng ý YCSD hồ sơ// ko câần nữa do trong ham this.webServiceService.wsUpdateDocument(wsDocumentDtoEdit); đã generate rồi
        //        this.licenseCustomService.generateLicense(this.documentRepository.findById(document.getId()).orElseThrow());

        return true;
    }

    /**
     * từ chối yêu cầu sửa hồ sơ của doanh nghiệp
     *
     * @param document       : thông tin hồ sơ xin sửa
     * @param user           : user thực hiện xử lý
     * @param reason         : lý do thực hiện
     * @param requestEditDoc : thông tin yêu cầu xin sửa
     * @return : TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean refuseRequestEdit(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            sendMessageResponse = this.nswUtil.sendRefuseRequestEditMessageToNSW(document, reason);
        } catch (InstantiationException | IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.REFUSE_REQUEST_EDIT,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        // cập nhật trạng thái của yêu cầu chỉnh sửa hồ sơ
        requestEditDoc.setStatus(RequestEditStatusEnum.TuChoi);
        requestEditDoc.setProcessor(user);
        requestEditDoc.setProcessorName(user.getFullName());
        requestEditDoc.setProcessorCode(user.getUserName());
        requestEditDoc.setProcessTime(now);
        requestEditDoc.setProcessReason(reason);
        this.requestEditDocRepository.save(requestEditDoc);

        // khi từ chối cần quay về bước có yêu cầu xin chỉnh sửa hồ sơ lần đầu tiên (trước khi thực hiện chuyển tiếp ...)
        StepDoc stepDocInRequestEditDoc =
            this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                .stream()
                .filter(ele -> ele.getSttInProcess().equals(requestEditDoc.getStepDocStt()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("StepDoc in stepDocInRequestEditDoc not found!"));
        processingStepDoc.setIsProcessing(false);
        processingStepDoc.setCompletedTime(now);
        processingStepDoc.setIsActionCompleted(true);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.REFUSE_REQUEST_EDIT.name());
        this.stepDocRepository.save(processingStepDoc);

        stepDocInRequestEditDoc.setIsProcessing(true);
        stepDocInRequestEditDoc.setActiveTime(now);
        stepDocInRequestEditDoc.setCompletedTime(null);
        this.stepDocRepository.save(stepDocInRequestEditDoc);

        // cập nhật cờ IsNswRequestEdit trong Document
        document.setIsNswRequestEdit(false);
        // cập nhật lại trạng thái của Document
        NswStatus nswStatus =
            this.nswStatusRepository.findById(document.getOldNswStatusId()).orElseThrow(
                    () -> new RuntimeException("NSWStatus Old not found!")
                );
        document.setOldNswStatusId(document.getNswStatus().getId());
        document.setNswStatus(nswStatus);
        document.setNswStatusName(nswStatus.getName());
        document.setNswStatusCode(nswStatus.getCode());

        // ghi trạng  thái bước (TH từ chối sửa đổi bổ sung -> sẽ về trạng thái cũ)
        if (document.getOldStepStatusId() != null) {
            StepStatus stepStatus = this.stepStatusRepository.findById(document.getOldStepStatusId()).orElse(null);
            if (stepStatus != null) {
                document.setStepStatus(stepStatus);
                document.setStepStatusName(stepStatus.getName());
            }
            // set lại giá trị của OldStepStatusId về null
            document.setOldStepStatusId(null);
        }
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(
                document,
                stepDocInRequestEditDoc,
                stepDocInRequestEditDoc.getUserInStepDocs().stream().findFirst().orElse(null),
                false
            );
        document.setModifiedDate(Instant.now());
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REFUSE_REQUEST_EDIT,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        return true;
    }

    /**
     * Chuyến tiếp yêu cầu SBDS hồ sơ đến cho bước khác thực hiện
     *
     * @param document          : thông tin hồ sơ
     * @param stepDocList       : thông tin danh sách bước quy trinnh
     * @param processingStepDoc : bước hiện tại đang xử lý
     * @param user              : người hiện tại đang xử lý
     * @param nextUser          : người chuyển tiếp ở bước sau (người sẽ nhận xử lý ở bước chuyển tiếp đến)
     * @param reason            : lý do
     * @param requestEditDoc    : thông tin yêu cầu SDBS hồ sơ
     * @return: TRUE: thành công | FALSE: thất bại
     */
    @Override
    @Transactional
    public boolean assignRequestEdit(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        StepDoc nextStepDoc,
        User user,
        User nextUser,
        String reason,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // chuyển tiếp sang bước tiếp theo
        processingStepDoc.setIsProcessing(false);
        processingStepDoc.setCompletedTime(now);
        processingStepDoc.setIsActionCompleted(true);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.ASSIGN_REQUEST_EDIT.name());
        this.stepDocRepository.save(processingStepDoc);

        nextStepDoc.setIsProcessing(true);
        nextStepDoc.setActiveTime(now);
        nextStepDoc.setCompletedTime(null);
        // set người xử lý ở bước tiếp theo
        nextStepDoc.setUserInStepDocs(
            Set.of(nextUser)
                .stream()
                .map(ele -> {
                    User user1 = new User();
                    user1.setId(ele.getId());
                    return user1;
                })
                .collect(Collectors.toSet())
        );
        this.stepDocRepository.save(nextStepDoc);

        // ghi lịch sử
        reason = String.format("'%s' chuyển tiếp yêu cầu chỉnh sửa hồ sơ cho '%s': %s", user.getFullName(), nextUser.getFullName(), reason);
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.ASSIGN_REQUEST_EDIT,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);
        document.setModifiedDate(Instant.now());
        this.documentRepository.save(document);

        // nếu là chuyển tiếp đến bước sau thì sẽ thêm vào luồng xử lý hồ sơ
        if (nextStepDoc.getSttInProcess() == processingStepDoc.getSttInProcess() + 1) {
            this.addUserInDocument(document, user);
        }

        return true;
    }

    /**
     * đồng ý yêu cầu rút hồ sơ của doanh nghiệp
     *
     * @param document           : thông tin hồ sơ xin sửa
     * @param user               : user thực hiện xử lý
     * @param reason             : lý do thực hiện
     * @param requestWithdrawDoc : thông tin yêu cầu rút
     * @return : TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean acceptRequestWithDraw(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            sendMessageResponse = this.nswUtil.sendAcceptRequestWithDrawMessageToNSW(document, reason);
        } catch (InstantiationException | IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        // cập nhật trạng thái của yêu cầu chỉnh sửa hồ sơ
        requestWithdrawDoc.setStatus(RequestWithdrawStatusEnum.PheDuyet);
        requestWithdrawDoc.setProcessor(user);
        requestWithdrawDoc.setProcessorName(user.getFullName());
        requestWithdrawDoc.setProcessorCode(user.getUserName());
        requestWithdrawDoc.setProcessTime(now);
        requestWithdrawDoc.setProcessReason(reason);
        this.requestWithdrawDocRepository.save(requestWithdrawDoc);

        // cập nhật cờ IsNswRequestEdit trong Document
        document.setIsNswWithdraw(false);
        // cập nhật trạng thái của hồ sơ
        document.setOldNswStatusId(document.getNswStatus() != null ? document.getNswStatus().getId() : null);
        NswStatus withDrawNswStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.WITHDRAW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.WITHDRAW_DOC.name())
                );
        document.setNswStatusCode(withDrawNswStatus.getCode());
        document.setNswStatusName(withDrawNswStatus.getName());
        document.setNswStatus(withDrawNswStatus);

        // DuowngTora_202410091653: thay đổi khi đồng ý yêu câù rút hồ sơ sẽ theo trạng thái đã cấu hình thay vì vè trạng thái trước khi doanh nghieệp gửi yêu cầu rút
        //        // ghi trạng  thái bước (TH đồng ý sửa đổi bổ sung -> sẽ về trạng thái cũ)
        //        if(document.getOldStepStatusId() != null){
        //            StepStatus stepStatus = this.stepStatusRepository.findById(document.getOldStepStatusId()).orElse(null);
        //            if(stepStatus != null){
        //                document.setStepStatus(stepStatus);
        //                document.setStepStatusName(stepStatus.getName());
        //            }
        //        }
        if (document.getProcess().getApproveNSWWithDrawStatus() != null) {
            StepStatus withDrawStepStatus =
                this.stepStatusRepository.findById(document.getProcess().getApproveNSWWithDrawStatus().getId()).orElseThrow(
                        () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                    );
            document.setStepStatus(withDrawStepStatus);
            document.setStepStatusName(withDrawStepStatus.getName());
        }
        // End_DuowngTora_202410091653

        document.setModifiedDate(Instant.now());
        // ghi thông tin bước đang xử lý và người đang xử lý -> xóa thôn tin bước vào người đang xử lý
        this.setProcessingStepDocAndUser(document, null, null, false);
        //

        this.documentRepository.save(document);

        // bỏ active ở các bước đi
        List<StepDoc> listStepDoc = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId());
        listStepDoc.forEach(ele -> ele.setIsProcessing(false));
        this.stepDocRepository.saveAll(listStepDoc);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        return true;
    }

    /**
     * từ chối yêu cầu rút hồ sơ của doanh nghiệp
     *
     * @param document           : thông tin hồ sơ xin sửa
     * @param user               : user thực hiện xử lý
     * @param reason             : lý do thực hiện
     * @param requestWithdrawDoc : thông tin yêu cầu rút
     * @return : TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean refuseRequestWithDraw(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        try {
            sendMessageResponse = this.nswUtil.sendRefuseRequestWithDrawMessageToNSW(document, reason);
        } catch (InstantiationException | IllegalAccessException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        // cập nhật trạng thái của yêu cầu chỉnh sửa hồ sơ
        requestWithdrawDoc.setStatus(RequestWithdrawStatusEnum.TuChoi);
        requestWithdrawDoc.setProcessor(user);
        requestWithdrawDoc.setProcessorName(user.getFullName());
        requestWithdrawDoc.setProcessorCode(user.getUserName());
        requestWithdrawDoc.setProcessTime(now);
        requestWithdrawDoc.setProcessReason(reason);
        this.requestWithdrawDocRepository.save(requestWithdrawDoc);

        // khi từ chối cần quay về bước có yêu cầu xin rút hồ sơ lần đầu tiên (trước khi thực hiện chuyển tiếp ...)
        StepDoc stepDocInRequestWithdraw =
            this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                .stream()
                .filter(ele -> ele.getSttInProcess() == requestWithdrawDoc.getStepDocStt())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("StepDoc in RequestWithdraw not found!"));
        processingStepDoc.setIsProcessing(false);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW.name());
        stepDocInRequestWithdraw.setIsProcessing(true);
        this.stepDocRepository.save(processingStepDoc);
        this.stepDocRepository.save(stepDocInRequestWithdraw);

        // cập nhật cờ IsNswRequestEdit trong Document
        document.setIsNswWithdraw(false);
        // cập nhật lại trạng thái của Document
        NswStatus nswStatus =
            this.nswStatusRepository.findById(document.getOldNswStatusId()).orElseThrow(
                    () -> new RuntimeException("NSWStatus Old not found!")
                );
        document.setOldNswStatusId(document.getNswStatus().getId());
        document.setNswStatus(nswStatus);
        document.setNswStatusName(nswStatus.getName());
        document.setNswStatusCode(nswStatus.getCode());
        // ghi trạng  thái bước (TH từ chối rút hồ sơ-> sẽ về trạng thái cũ)
        if (document.getOldStepStatusId() != null) {
            StepStatus stepStatus = this.stepStatusRepository.findById(document.getOldStepStatusId()).orElse(null);
            if (stepStatus != null) {
                document.setStepStatus(stepStatus);
                document.setStepStatusName(stepStatus.getName());
            }
            // set lại giá trị của OldStepStatusId về null
            document.setOldStepStatusId(null);
        }

        document.setModifiedDate(Instant.now());
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(
                document,
                stepDocInRequestWithdraw,
                stepDocInRequestWithdraw.getUserInStepDocs().stream().findFirst().orElse(null),
                false
            );
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        return true;
    }

    @Override
    @Transactional
    public boolean assignRequestWithDraw(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        StepDoc nextStepDoc,
        User user,
        User nextUser,
        String reason,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // chuyển tiếp sang bước tiếp theo
        processingStepDoc.setIsProcessing(false);
        processingStepDoc.setCompletedTime(now);
        processingStepDoc.setIsActionCompleted(true);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW.name());
        this.stepDocRepository.save(processingStepDoc);

        nextStepDoc.setIsProcessing(true);
        nextStepDoc.setActiveTime(now);
        nextStepDoc.setCompletedTime(null);
        // set người xử lý ở bước tiếp theo
        nextStepDoc.setUserInStepDocs(
            Set.of(nextUser)
                .stream()
                .map(ele -> {
                    User user1 = new User();
                    user1.setId(ele.getId());
                    return user1;
                })
                .collect(Collectors.toSet())
        );
        this.stepDocRepository.save(nextStepDoc);

        document.setModifiedDate(Instant.now());
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);
        this.documentRepository.save(document);

        // ghi lịch sử
        reason = String.format("'%s' chuyển tiếp yêu cầu rút hồ sơ cho '%s': %s", user.getFullName(), nextUser.getFullName(), reason);
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // nếu là chuyển tiếp đến bước sau thì thêm vào danh sách người đã từng xử lý hồ sơ
        if (nextStepDoc.getSttInProcess() == processingStepDoc.getSttInProcess() + 1) {
            this.addUserInDocument(document, user);
        }

        return true;
    }

    /**
     * đồng ý kết quả thanh toán của doanh nghiệp (chuyển sang bước tiếp theo luôn)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Override
    @Transactional
    public boolean acceptPaymentResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;

        // thời gian tiếp nhận hồ sơ và tính hạn trả kết quả \\
        DocumentType documentType = document.getDocumentType();
        document.setReceiveTime(now);
        document.setProcessDeadlineTime(calculatorProcessDeadlineTimeOfDocument(now, documentType.getDocumentProcessingTime()));
        //

        try {
            List<SupportDocument> supportDocumentList = this.supportDocumentRepository.findAllByDocument_Id(document.getId());
            PaymentReceipt paymentReceipt = paymentReceiptRepository.findByNswCode(document.getNswCode()).orElse(null);
            if(paymentReceipt != null && paymentReceipt.getCode() == null) {
                String soBienLai =  this.generateLicenseNumberUtil.generateNumber("BienLai", "BL${YY}${STT}");
                paymentReceipt.setCode(soBienLai);
                paymentReceipt = paymentReceiptRepository.save(paymentReceipt);
            }
            ResponseDto paymentAccept = this.byt07BackendService.acceptDocument(document.getNswCode(), document, supportDocumentList, reason, documentType.getDocumentProcessingTime(), paymentReceipt);
            sendMessageResponse = MoitSendResponseDto.builder()
                .isSuccess(
                    ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION.equals(paymentAccept.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction())
                )
                .build();
        } catch(Exception ex){
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }


        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        int sttNextStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == sttNextStepDoc).findFirst().orElse(null);
        if (nextStepDoc != null) { // nếu chưa là bước cuối
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC.name());
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );
            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);
        } else {
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.ACCEPT.name());
            this.stepDocRepository.save(processingStepDoc);

            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.ACCEPT.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.ACCEPT.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        }

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_CONFIRM_PAYMENT_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);
        // set lại thông tin chuyên viên xử lý \\
        document.setExpert(user);
        document.setExpertName(user.getFullName());
        document.setExpertCode(user.getUserName());
        document.setExpertProcessDate(now);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus acceptPaymentResultNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC.name())
                );
        document.setNswStatusCode(acceptPaymentResultNswDocStatus.getCode());
        document.setNswStatusName(acceptPaymentResultNswDocStatus.getName());
        document.setNswStatus(acceptPaymentResultNswDocStatus);
        document.setModifiedDate(now);
        this.documentRepository.save(document);
        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // ghi thông tin kết quả: xác nhận thanh toán và lịch sử thanh toán
        DocumentPaymentInfo documentPaymentInfo =
            this.documentPaymentInfoRepository.findOneByDocument_Id(document.getId()).orElseThrow(
                () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
            );
        documentPaymentInfo.setIsPaid(true);

        // lấy file kết quả gần nhất mà doanh nghiệp gửi đến lưu vào PaymentInfo
        DocumentPaymentHistory documentPaymentHistory =
            this.documentPaymentHistoryRepository.findFirstByDocumentPaymentInfo_IdAndIsNSWOrderByActionTimeDesc(
                documentPaymentInfo.getId(),
                true
            ).orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        documentPaymentInfo.setIdInFileServer(documentPaymentHistory.getIdInFileServer());
        documentPaymentInfo.setFileName(documentPaymentHistory.getFileName());
        documentPaymentInfo.setExtension(documentPaymentHistory.getExtension());
        this.documentPaymentInfoRepository.save(documentPaymentInfo);

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        this.createPaymentHistory(document, documentPaymentInfo, user, reason, false, fileBase64Content, fileNameContent);

        return true;
    }

    /**
     * từ chối kết quả thanh toán của doanh nghiệp (vẫn giũ ở bước hiện tại)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Override
    @Transactional
    public boolean refusePaymentResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        // todo code send to NSW
        DocumentPaymentInfo documentPaymentInfo =
            this.documentPaymentInfoRepository.findOneByDocument_Id(document.getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        documentPaymentInfo.setIsPaid(false);

        try {
            ResponseDto requestPaymentResponse = this.byt07BackendService.paymentRequest(document, documentPaymentInfo, reason);

            sendMessageResponse = MoitSendResponseDto.builder()
                .isSuccess(
                    ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION.equals(requestPaymentResponse.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction())
                )
                .build();
        } catch (RuntimeException ex) {
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }

        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        processingStepDoc.setIsActionCompleted(true);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC.name());
        this.stepDocRepository.save(processingStepDoc);

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(
                document,
                processingStepDoc,
                StepDoc_.STATUS_ID_REJECT_PAYMENT_NSW_DOC
                /* TH đặc biệt ko có cờ (IS_REJECT_PAYMENT_NSW_DOC) nên cần dùng STATUS_ID_REJECT_PAYMENT_NSW_DOC*/
            );
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, processingStepDoc, nextUser, false);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus refusePaymentResultNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC.name())
                );
        document.setNswStatusCode(refusePaymentResultNswDocStatus.getCode());
        document.setNswStatusName(refusePaymentResultNswDocStatus.getName());
        document.setNswStatus(refusePaymentResultNswDocStatus);
        document.setModifiedDate(now);
        this.documentRepository.save(document);
        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        // ghi thông tin kết quả: xác nhận thanh toán và lịch sử thanh toán

        this.documentPaymentInfoRepository.save(documentPaymentInfo);

        this.createPaymentHistory(document, documentPaymentInfo, user, reason, false, fileBase64Content, fileNameContent);

        return true;
    }

    /**
     * gửi kết quả cho doanh nghiệp (vẫn giũ ở bước hiện tại)
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Override
    @Transactional
    public boolean sendResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        Set<UUID> supportDocumentIds,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // gửi bản tin sang NSW
        MoitSendResponseDto sendMessageResponse = null;
        // todo send NSW

        try {
            List<SupportDocument> supportDocumentList = this.supportDocumentRepository.findAllById(supportDocumentIds);
            ResponseDto responseDto = this.byt07BackendService.resultReturn(document, supportDocumentList, reason);
            sendMessageResponse = MoitSendResponseDto.builder()
                .isSuccess(
                    ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION.equals(responseDto.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction())
                )
                .build();
        } catch (Exception ex){
            log.error(ex.getMessage(), ex);
            sendMessageResponse = MoitSendResponseDto.builder().isSuccess(false).build();
        }
        // nếu gửi thất bại -> ghi lịch sử thất bại và thoát hàm luôn
        if (sendMessageResponse.getIsSuccess() == null || !sendMessageResponse.getIsSuccess()) {
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.SEND_RESULT_NSW_DOC,
                    reason,
                    false,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
            return false;
        }

        int sttNextStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == sttNextStepDoc).findFirst().orElse(null);
        if (nextStepDoc != null) { // nếu chưa là bước cuối
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.SEND_RESULT_NSW_DOC.name());
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );
            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);
        } else {
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.SEND_RESULT_NSW_DOC.name());
            this.stepDocRepository.save(processingStepDoc);

            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.SEND_RESULT_NSW_DOC.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.SEND_RESULT_NSW_DOC.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        }

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_SEND_RESULT_NSW_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);

        document.setOldNswStatusId(document.getNswStatus().getId());
        NswStatus acceptPaymentResultNswDocStatus =
            this.nswStatusRepository.findByCode(ProcessActionDocEnum.SEND_RESULT_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("NSWStatus not found!" + ProcessActionDocEnum.SEND_RESULT_NSW_DOC.name())
                );
        document.setNswStatusCode(acceptPaymentResultNswDocStatus.getCode());
        document.setNswStatusName(acceptPaymentResultNswDocStatus.getName());
        document.setNswStatus(acceptPaymentResultNswDocStatus);
        document.setModifiedDate(now);
        this.documentRepository.save(document);
        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.SEND_RESULT_NSW_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm user vào danh sách người đã từng xử lý hồ sơ \\
        this.addUserInDocument(document, user);

        return true;
    }

    // nội bộ \\

    @Transactional
    @Override
    public boolean requestEditLicenseNswDoc(
        Document document,
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto,
        List<StepDoc> stepDocList,
        User user,
        User nextUser,
        String reason,
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        if (stepDocList == null) throw new RuntimeException("Not found stepDocList is processing!");

        // cập nhật thông tin bước
        StepDoc firstStepDoc = stepDocList.stream().filter(stepDoc -> stepDoc.getSttInProcess() == 1).findFirst().orElse(null);

        Instant now = Instant.now();
        firstStepDoc.setIsProcessing(true);
        firstStepDoc.setActiveTime(now);
        firstStepDoc.setCompletedTime(null);
        firstStepDoc.setIsFinalStep(firstStepDoc.getSttInProcess() == stepDocList.size());

        // set người xử lý ở bước tiếp theo
        firstStepDoc.setUserInStepDocs(
            Set.of(nextUser)
                .stream()
                .map(ele -> {
                    User user1 = new User();
                    user1.setId(ele.getId());
                    return user1;
                })
                .collect(Collectors.toSet())
        );

        // lưu lại
        this.stepDocRepository.save(firstStepDoc);

        // backup lại dữ liệu gốc của hồ sơ
        CreateOrUpdateDocumentDto createOrUpdateDocument_BAK = this.createBackupDocument(document);

        //        if (this.transactionTemplateUtil.executeCommitNow(() ->
        //            firstStepDoc.getSttInProcess() == stepDocList.size())) {
        //            this.runAsync(() -> {
        //                try {
        //
        //                    // lấy thông tin điều chỉnh trong khi sửa giấy phép gắn tạm vào trong document để fillin data
        //                    this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocumentDto);
        //
        //                    License license = this.licenseCustomMapper.toEntityFullData(createOrUpdateLicenseDto);
        //                    this.fristDocumentContent(document, nextUser, license);
        //                } catch (FileNotFoundException e) {
        //                    throw new RuntimeException(e);
        //                } catch (Docx4JException e) {
        //                    throw new RuntimeException(e);
        //                } finally {
        //                    // trả lại dữ liệu ban đầu của hồ sơ
        //                    this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocument_BAK);
        //                }
        //            });
        //        }

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REQUEST_EDIT_LICENSE_NSW_DOC,
                reason,
                true,
                now,
                now,
                fileBase64Content,
                fileNameContent
            );

        //sự kiện thay đổi license
        License oldLicense =
            this.licenseRepository.findById(createOrUpdateLicenseDto.getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST + " " + License.class.getName()
                        )
                );

        List<LicenseDrugPrecursorDTO> oldLicenseDrugPrecursor =
            this.licenseDrugPrecursorMapper.toDto(this.licenseDrugPrecursorRepository.findAllByLicense_Id(oldLicense.getId()));
        List<LicenseBorderGateDTO> oldLicenseBorderGate =
            this.licenseBorderGateMapper.toDto(this.licenseBorderGateRepository.findAllByLicenses_Id(oldLicense.getId()));
        CreateOrUpdateLicenseDto oldLicenseFullData = this.licenseCustomMapper.toDto(oldLicense);
        oldLicenseFullData.setBorderGateLists(
            oldLicenseBorderGate.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        oldLicenseFullData.setDrugPrecursorLists(
            oldLicenseDrugPrecursor.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );

        String oldInfo = "{}";
        try {
            oldInfo = this.objectMapper.writeValueAsString(oldLicenseFullData);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        String newInfo = "{}";
        try {
            newInfo = this.objectMapper.writeValueAsString(createOrUpdateLicenseDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }

        //sự kiện thay đổi document

        CreateOrUpdateDocumentDto oldDocumentDto = new CreateOrUpdateDocumentDto();
        oldDocumentDto.setPurpose(document.getPurpose());
        oldDocumentDto.setImExportStartDate(document.getImExportStartDate());
        oldDocumentDto.setImExportEndDate(document.getImExportEndDate());
        oldDocumentDto.setImExportNumberOfTimes(document.getImExportNumberOfTimes());
        oldDocumentDto.setDocumentVehicleDTOList(document.getVehicleLists().stream().map(documentVehicleMapper::toDto).toList());
        oldDocumentDto.setDocumentDrugPrecursorDTOList(
            document.getDrugPrecursorLists().stream().map(documentDrugPrecursorMapper::toDto).toList()
        );

        String oldInfoDocument = "{}";
        try {
            oldInfoDocument = this.objectMapper.writeValueAsString(oldDocumentDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        String newInfoDocument = "{}";
        try {
            newInfoDocument = this.objectMapper.writeValueAsString(createOrUpdateDocumentDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }

        // lưu lại thông tin request
        RequestEditLicense requestEditLicense = this.createEditLicense(document, user, now);
        requestEditLicense.setDocDataEdit(newInfo);
        requestEditLicense.setDocData(oldInfo);
        requestEditLicense.setDocumentDataEdit(newInfoDocument);
        requestEditLicense.setDocumentData(oldInfoDocument);
        requestEditLicense.setReason(reason);
        this.requestEditLicenseRepository.save(requestEditLicense);

        // lưu lại chi tiết request
        EditLicenseProcessHistory editLicenseProcessHistory =
            this.createEditLicenseHistory(
                    requestEditLicense,
                    user,
                    ProcessActionDocEnum.REQUEST_EDIT_LICENSE_NSW_DOC,
                    reason,
                    true,
                    now,
                    now
                );
        editLicenseProcessHistory.setSttStep(1);
        this.editLicenseProcessHistoryRepository.save(editLicenseProcessHistory);

        // cập nhật thông tin các cờ liên quan đến giấy phép
        document.setStepStt(1);
        document.isProcessingEditLicense(true);

        // cập nhật thông tin trạng thái nội bộ
        document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
        Status refuseStatus =
            this.statusRepository.findByCode(ProcessActionDocEnum.REQUEST_EDIT_LICENSE_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.REQUEST_EDIT_LICENSE_NSW_DOC.name())
                );
        document.setStatus(refuseStatus);
        document.setStatusCode(refuseStatus.getCode());
        document.setStatusName(refuseStatus.getName());

        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, null, this.SEND_REQUEST_EDIT_LICENSE);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, firstStepDoc, nextUser, true);

        // trả lại dữ liệu gốc của document trước khi lưu
        //        this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocument_BAK);

        this.documentRepository.save(document);

        //        if (firstStepDoc.getSttInProcess() == stepDocList.size() && Boolean.TRUE.equals(firstStepDoc.getIsSignatureDoc())) {
        //
        //            // lấy thông tin điều chỉnh trong khi sửa giấy phép gắn tạm vào trong document để fillin data
        //            this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocumentDto);
        //
        //            License license = this.licenseCustomMapper.toEntityFullData(createOrUpdateLicenseDto);
        //
        //            FileCustomDto fileCustomDto = licenseCustomService.createPdfFile(license, document, nextUser, false);
        //            byte[] filePdfContent = fileCustomDto.getBytes();
        //            String base64 = Base64.getEncoder().encodeToString(filePdfContent);
        //
        //            DocumentContent documentContent = documentContentRepository.findByDocument_Id(document.getId());
        //
        //            if (documentContent == null) {
        //                documentContent = new DocumentContent();
        //                documentContent.setDocument(document);
        //            }
        //
        //            documentContent.setBase64Content(base64);
        //            documentContentRepository.save(documentContent);
        //
        //            // trả lại dữ liệu gốc của document trước hết hàm
        //            this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocumentDto);
        //        }

        return true;
    }

    @Transactional
    @Override
    public boolean requestRetrieveLicenseNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (stepDocList == null) throw new RuntimeException("Not found stepDocList is processing!");

        // cập nhật thông tin bước
        StepDoc firstStepDoc = stepDocList.stream().filter(stepDoc -> stepDoc.getSttInProcess() == 1).findFirst().orElse(null);

        Instant now = Instant.now();
        firstStepDoc.setIsProcessing(true);
        firstStepDoc.setActiveTime(now);
        firstStepDoc.setCompletedTime(null);
        firstStepDoc.setIsFinalStep(firstStepDoc.getSttInProcess() == stepDocList.size());

        // set người xử lý ở bước tiếp theo
        firstStepDoc.setUserInStepDocs(
            Set.of(nextUser)
                .stream()
                .map(ele -> {
                    User user1 = new User();
                    user1.setId(ele.getId());
                    return user1;
                })
                .collect(Collectors.toSet())
        );

        // lưu lại
        this.stepDocRepository.save(firstStepDoc);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC,
                reason,
                true,
                now,
                now,
                fileBase64Content,
                fileNameContent
            );

        // lưu lại request
        RequestRetrieveLicense requestRetrieveLicense = this.createRetrieveLicense(document, user, now, reason);
        this.requestRetrieveLicenseRepository.save(requestRetrieveLicense);

        // lưu lại chi tiết request
        RetrieveLicenseProcessHistory retrieveLicenseHistory =
            this.createRetrieveLicenseHistory(
                    requestRetrieveLicense,
                    user,
                    ProcessActionDocEnum.REQUEST_EDIT_LICENSE_NSW_DOC,
                    reason,
                    true,
                    now,
                    now
                );
        retrieveLicenseHistory.setSttStep(1);
        this.retrieveLicenseProcessHistoryRepository.save(retrieveLicenseHistory);

        // cập nhật thông tin các cờ liên quan đến giấy phép
        document.setStepStt(1);
        document.isProcessingRetrieveLicense(true);

        // cập nhật thông tin trạng thái nội bộ
        document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
        Status refuseStatus =
            this.statusRepository.findByCode(ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC.name()).orElseThrow(
                    () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC.name())
                );
        document.setStatus(refuseStatus);
        document.setStatusCode(refuseStatus.getCode());
        document.setStatusName(refuseStatus.getName());

        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, null, this.SEND_REQUEST_RETRIEVE_LICENSE);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, firstStepDoc, nextUser, true);
        this.documentRepository.save(document);

        return true;
    }

    /**
     * Từ chối nội bộ
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     user thực hiện xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean refuse(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // nếu từ chối -> trả về bước trước đó
        StepDoc previousStepDoc;
        int sttPreviousStepDoc;
        if (processingStepDoc.getSttInProcess() == 1) {
            // nếu đang là bước đầu -> không chuyển bước mà chỉ reset lại bước
            previousStepDoc = processingStepDoc;
            sttPreviousStepDoc = processingStepDoc.getSttInProcess();
        } else {
            sttPreviousStepDoc = processingStepDoc.getSttInProcess() - 1;
            previousStepDoc = stepDocList
                .stream()
                .filter(ele -> ele.getSttInProcess() == sttPreviousStepDoc)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("NSWStatus not found!"));
        }

        // cập nhật thông tin bước
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();
        if (!processingStepDoc.getId().equals(previousStepDoc.getId())) {
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.REFUSE.name());
            this.stepDocRepository.save(processingStepDoc);

            previousStepDoc.setIsProcessing(true);
            previousStepDoc.setActiveTime(now);
            previousStepDoc.setCompletedTime(null);
            // trả lại và từ chối nội bộ sẽ quay lại bước và lấy đúng người đã từng xử lý nên không cần gán lại người
            this.stepDocRepository.save(previousStepDoc);
        } else {
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsActionCompleted(true);
            this.stepDocRepository.save(processingStepDoc);
        }

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.REFUSE,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // cập nhật thông tin hồ sơ
        document.setIsCompleted(false);
        document.setCompletedTime(null);
        document.setStepStt(previousStepDoc.getSttInProcess());

        // cập nhật thông tin trạng thái nội bộ
        document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
        Status refuseStatus =
            this.statusRepository.findByCode(ProcessActionDocEnum.REFUSE.name()).orElseThrow(
                    () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.REFUSE.name())
                );
        document.setStatus(refuseStatus);
        document.setStatusCode(refuseStatus.getCode());
        document.setStatusName(refuseStatus.getName());

        document.setModifiedDate(now);

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_REFUSE_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        StepDoc nextStepDoc = !processingStepDoc.getId().equals(previousStepDoc.getId()) ? previousStepDoc : null;
        this.setProcessingStepDocAndUser(
                document,
                nextStepDoc,
                previousStepDoc.getUserInStepDocs().stream().findFirst().orElse(null),
                false
            );

        this.documentRepository.save(document);

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * Trả lại hồ sơ
     *
     * @param document: Hồ Sơ cần xử lý
     * @param user:     User thực hiện sử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean giveBack(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // trả lại trả về bước theo cấu hình của bước hiện tại(trường SttStepGiveBackDoc của processingStepDoc) nếu ko có cấu hình -> trả về bước 1
        int sttStepGiveBackDoc = processingStepDoc.getSttStepGiveBackDoc() != null ? processingStepDoc.getSttStepGiveBackDoc() : 1;
        StepDoc givebackStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == sttStepGiveBackDoc).findFirst().orElse(null);
        if (givebackStepDoc == null) {
            if (-1 == processingStepDoc.getSttStepGiveBackDoc()) {
                // nêu là -1 và đang trong luồng điều chỉnh và thu hồi -> trả lại yêu cầu điều chỉnh thu hồi nên ko cần chuyển bước mà chỉ cần bỏ bước hiện tại đi
                if (
                    !Boolean.TRUE.equals(document.getIsProcessingEditLicense()) &&
                    !Boolean.TRUE.equals(document.getIsProcessingRetrieveLicense())
                ) {
                    throw new RuntimeException(
                        "SttStepGiveBackDoc = -1 must in process ProcessingEditLicense or ProcessingRetrieveLicense!"
                    );
                }
            } else {
                throw new RuntimeException("GiveBackStepDoc not found!");
            }
        }

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        if (givebackStepDoc == null) {
            // nếu  givebackStepDoc = null -> đang trong luồng điều chỉnh/thu hồi giấy phép và trả lại cho người tạo đơn -> chỉ cần bỏ active bước hiện tại và ghi lịch sử (việc chuyển về luồng chính thực hiện riêng ở ProcessEditLicêseImpl hoặc ProcessRetrieveLicenseImpl)
            document.setStepStt(0);
            processingStepDoc.isProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.GIVEBACK.name());
            this.stepDocRepository.save(processingStepDoc);
        } else {
            if (!givebackStepDoc.getId().equals(processingStepDoc.getId())) {
                processingStepDoc.isProcessing(false);
                processingStepDoc.setCompletedTime(now);
                processingStepDoc.setExecutedActionName(ProcessActionDocEnum.GIVEBACK.name());
                this.stepDocRepository.save(processingStepDoc);
            }
            givebackStepDoc.setIsProcessing(true);
            givebackStepDoc.setActiveTime(now);
            givebackStepDoc.setCompletedTime(null);
            // trả lại và từ chối nội bộ sẽ quay lại bước và lấy đúng người đã từng xử lý nên không cần gán lại người
            this.stepDocRepository.save(givebackStepDoc);

            document.setStepStt(givebackStepDoc.getSttInProcess());

            // ghi thông tin bước đang xử lý và người đang xử lý
            this.setProcessingStepDocAndUser(
                    document,
                    givebackStepDoc,
                    givebackStepDoc.getUserInStepDocs().stream().findFirst().orElse(null),
                    false
                );
        }

        // cập nhật thông tin hồ sơ
        document.setIsCompleted(false);
        document.setCompletedTime(null);

        // cập nhật thông tin trạng thái nội bộ
        document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
        Status givebackStatus =
            this.statusRepository.findByCode(ProcessActionDocEnum.GIVEBACK.name()).orElseThrow(
                    () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.GIVEBACK.name())
                );
        document.setStatus(givebackStatus);
        document.setStatusCode(givebackStatus.getCode());
        document.setStatusName(givebackStatus.getName());

        document.setModifiedDate(now);

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_GIVE_BACK_DOC);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.GIVEBACK,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * Đồng ý hồ sơ
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     User xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean accept(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // đồng ý đến bước tiếp theo
        int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();
        // cập nhật thông tin hồ sơ
        if (nextStepDoc != null) { // nếu chưa phải bước cuối cùng
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.ACCEPT.name());
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            nextStepDoc.setIsFinalStep(nextStepDoc.getSttInProcess() == stepDocList.size());

            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );

            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.ACCEPT.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.ACCEPT.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        } else { // nếu là bước cuối cùng
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.ACCEPT.name());
            this.stepDocRepository.save(processingStepDoc);

            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.ACCEPT.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.ACCEPT.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        }
        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_ACCEPT_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.ACCEPT,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     *  Thẩm xét hồ sơ
     * @param document  : hồ sơ đang thẩm xét
     * @param user  : người thực hiện thẩm xét
     * @return      : True: thực hiện thành công || False: thực hiện thất bại
     */
    @Override
    @Transactional
    public boolean appraise(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        boolean isDocPass,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // Thẩm định hồ sơ
        int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        if (nextStepDoc != null) { // nếu chưa phải là bước cuối
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.APPRAISE_DOC.name());
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            nextStepDoc.setIsFinalStep(nextStepDoc.getSttInProcess() == stepDocList.size());

            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );

            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttStepGiveBackDoc());
            document.setIsCompleted(false);
            document.setCompletedTime(null);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status appraiseStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.APPRAISE_DOC.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.APPRAISE_DOC.name())
                    );
            document.setStatus(appraiseStatus);
            document.setStatusCode(appraiseStatus.getCode());
            document.setStatusName(appraiseStatus.getName());
        } else { // nếu là bước cuối cùng
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.APPRAISE_DOC.name());
            this.stepDocRepository.save(processingStepDoc);

            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status appraiseStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.APPRAISE_DOC.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.APPRAISE_DOC.name())
                    );
            document.setStatus(appraiseStatus);
            document.setStatusCode(appraiseStatus.getCode());
            document.setStatusName(appraiseStatus.getName());
        }
        document.setModifiedDate(now);
        // ghi trạng thái bước (với case thẩm định hồ sơ thì sẽ có 2 trạng thái tuỳ kết quả thẩm định Đạt hay Không Đạt)
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_APPRAISE_DOC + (isDocPass ? "Pass" : "Fail"));
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);
        // set kết quả thẩm định
        document.setIsDocPass(isDocPass);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.APPRAISE_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     *  Phê duyệt kết quả thẩm xét hồ sơ
     * @param document  : hồ sơ đang phê duyệt thẩm xét
     * @param user      : người đang thực hiện phê duyệt thẩm xét
     * @return          : TRUE: thực hiện thành công || FALSE: thực hiện thất bại
     */
    @Override
    @Transactional
    public boolean approveAppraise(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // quay về bước theo cấu hình của bước hiện tại(trường SttStepGiveBackDoc của processingStepDoc) nếu ko có cấu hình -> trả về bước 1
        int sttStepApproveAppraise = processingStepDoc.getSttStepApproveAppraiseDoc() != null
            ? processingStepDoc.getSttStepApproveAppraiseDoc()
            : 1;
        StepDoc approveAppraiseNextStep = stepDocList
            .stream()
            .filter(ele -> ele.getSttInProcess() == sttStepApproveAppraise)
            .findFirst()
            .orElse(null);
        if (approveAppraiseNextStep == null) {
            if (-1 == processingStepDoc.getSttStepGiveBackDoc()) {
                // nêu là -1 và đang trong luồng điều chỉnh và thu hồi -> trả lại yêu cầu điều chỉnh thu hồi nên ko cần chuyển bước mà chỉ cần bỏ bước hiện tại đi
                if (
                    !Boolean.TRUE.equals(document.getIsProcessingEditLicense()) &&
                    !Boolean.TRUE.equals(document.getIsProcessingRetrieveLicense())
                ) {
                    throw new RuntimeException(
                        "sttStepApproveAppraise = -1 must in process ProcessingEditLicense or ProcessingRetrieveLicense!"
                    );
                }
            } else {
                throw new RuntimeException("ApproveAppraiseNextStep not found!");
            }
        }

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        if (approveAppraiseNextStep == null) {
            // nếu  givebackStepDoc = null -> đang trong luồng điều chỉnh/thu hồi giấy phép và trả lại cho người tạo đơn -> chỉ cần bỏ active bước hiện tại và ghi lịch sử (việc chuyển về luồng chính thực hiện riêng ở ProcessEditLicêseImpl hoặc ProcessRetrieveLicenseImpl)
            document.setStepStt(0);
            processingStepDoc.isProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.GIVEBACK.name());
            this.stepDocRepository.save(processingStepDoc);
        } else {
            if (!approveAppraiseNextStep.getId().equals(processingStepDoc.getId())) {
                processingStepDoc.isProcessing(false);
                processingStepDoc.setCompletedTime(now);
                processingStepDoc.setExecutedActionName(ProcessActionDocEnum.APPROVE_APPRAISE_DOC.name());
                this.stepDocRepository.save(processingStepDoc);
            }
            approveAppraiseNextStep.setIsProcessing(true);
            approveAppraiseNextStep.setActiveTime(now);
            approveAppraiseNextStep.setCompletedTime(null);
            // trả lại và từ chối nội bộ sẽ quay lại bước và lấy đúng người đã từng xử lý nên không cần gán lại người
            this.stepDocRepository.save(approveAppraiseNextStep);

            document.setStepStt(approveAppraiseNextStep.getSttInProcess());

            // ghi thông tin bước đang xử lý và người đang xử lý
            this.setProcessingStepDocAndUser(
                    document,
                    approveAppraiseNextStep,
                    approveAppraiseNextStep.getUserInStepDocs().stream().findFirst().orElse(null),
                    false
                );
        }

        // cập nhật thông tin hồ sơ
        document.setIsCompleted(false);
        document.setCompletedTime(null);

        // cập nhật thông tin trạng thái nội bộ
        document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
        Status approveAppraise =
            this.statusRepository.findByCode(ProcessActionDocEnum.APPROVE_APPRAISE_DOC.name()).orElseThrow(
                    () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.APPROVE_APPRAISE_DOC.name())
                );
        document.setStatus(approveAppraise);
        document.setStatusCode(approveAppraise.getCode());
        document.setStatusName(approveAppraise.getName());

        document.setModifiedDate(now);

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_APPROVE_APPRAISE_DOC);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.APPROVE_APPRAISE_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     *  Chia sẻ hồ sơ
     * @param document  : hồ sơ đang xử lý
     * @param user      : người đang thực hiện phê duyệt thẩm xét
     * @return          : TRUE: thực hiện thành công || FALSE: thực hiện thất bại
     */
    @Override
    @Transactional
    public boolean shareDocument(Document document, List<StepDoc> stepDocList, StepDoc processingStepDoc, User user, Set<UUID> sharedUserIds, String reason, String fileBase64Content, String fileNameContent) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // lấy thông tin chia sẻ hiện có trong DB để compare
        List<UserDocumentShared> userDocumentSharedInDB = this.userDocumentSharedRepository.findAllByDocument_Id(document.getId());

        // Map thông tin User để tăng hiệu năng (key: id || value: thông tin user)
        Map<UUID, User> MAP_ID_USER = this.userRepository.findAllByIdIn(sharedUserIds).stream().collect(Collectors.toMap(ele -> ele.getId(), ele -> ele));
        // thêm thông tin chia sẻ hồ sơ
        List<UserDocumentShared> userDocumentShareds = sharedUserIds.stream().map(userId -> {
            if(!MAP_ID_USER.containsKey(userId)) {
                // nếu User ko tồn tại -> throw exception
                throw new RuntimeException("User " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND);
            }
            User sharedUser = MAP_ID_USER.get(userId);
            UserDocumentShared userDocumentShared = new UserDocumentShared();
            userDocumentShared.setDocument(document);
            userDocumentShared.setDocumentCode(document.getCode());
            userDocumentShared.setDocumentNswCode(document.getNswCode());
            userDocumentShared.setUser(new User().id(sharedUser.getId()));
            userDocumentShared.setUserCode(sharedUser.getUserName());
            userDocumentShared.setUserFullName(sharedUser.getFullName());
            userDocumentShared.setShareTime(now);
            return userDocumentShared;
        }).toList();

        // compare userDocumentSharedInDB và userDocumentShareds để lấy danh sách thông tin chia sẻ cần thêm mới và xóa khỏi DB
        List<UserDocumentShared> listAddToDB = userDocumentShareds.stream().filter(ele -> userDocumentSharedInDB.stream().allMatch(ele1 -> !ele.getUser().getId().equals(ele1.getUser().getId()))).toList();
        List<UserDocumentShared> listDeleteFromDB = userDocumentSharedInDB.stream().filter(ele -> userDocumentShareds.stream().allMatch(ele1 -> !ele.getUser().getId().equals(ele1.getUser().getId()))).toList();

        this.userDocumentSharedRepository.deleteAll(listDeleteFromDB);
        this.userDocumentSharedRepository.saveAll(listAddToDB);

//        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_SHARE_DOC);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
            document,
            user,
            ProcessActionDocEnum.SHARE_DOC,
            reason,
            true,
            now,
            activeTimeOfCurrentStep,
            fileBase64Content,
            fileNameContent
        );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ: người được chia sẻ thì không cần thêm vào danh sách này
//        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * Phân công người cho bước hiện tại (chuyển người xử lý cho bước hiện tại)
     *
     * @param document:          hồ sơ cần xử lý
     * @param user:              User thực hiện xử lý
     * @param nextUser:          id của User muốn phân công cho bước tiếp theo
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean assigment(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );
        // chuyển người xử lý phân công cho bước tiếp theo
        int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // cập nhật thông tin hồ sơ
        if (nextStepDoc != null) {
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.ASSIGNMENT.name());
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            nextStepDoc.setIsFinalStep(nextStepDoc.getSttInProcess() == stepDocList.size());

            // set người được phân công cho bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );

            this.stepDocRepository.save(nextStepDoc);

            // update thông tin trong Document
            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);

            // Cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status assigmentStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.ASSIGNMENT.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.ACCEPT.name())
                    );
            document.setStatus(assigmentStatus);
            document.setStatusCode(assigmentStatus.getCode());
            document.setStatusName(assigmentStatus.getName());
        } else { // nếu là bước cuối thì không cho phép phân công
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.ASSIGN_STEPDOC_IS_NOT_CORRECT);
        }

        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_ASSIGNMENT_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.ASSIGNMENT,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * ký số
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     User xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean signature(
        Document document,
        List<StepDoc> stepDocList,
        User user,
        User nextUser,
        StepDoc processingStepDoc,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        List<FileBase64CustomDto> supportDocumentSignedDataList
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // danh sách văn bản tài liệu liên quan của document
        Map<UUID, SupportDocument> MAP_ID_SupportDocument =
            this.supportDocumentRepository.findAllByDocument_Id(document.getId())
                .stream()
                .collect(Collectors.toMap(SupportDocument::getId, ele -> ele));

        for (FileBase64CustomDto fileBase64CustomSignData : supportDocumentSignedDataList) {
            if (MAP_ID_SupportDocument.containsKey(fileBase64CustomSignData.getId())) {
                if (Strings.isNullOrEmpty(fileBase64CustomSignData.getBase64Content())) {
                    throw new RuntimeException(
                        "Base64SignedContent" + AppConstant.ExceptionConstant.ExceptionMessage.MUST_NOT_BE_NULL_OR_EMPTY
                    );
                }

                SupportDocument supportDocument = MAP_ID_SupportDocument.get(fileBase64CustomSignData.getId());

                String fileSignedName =
                    FilenameUtils.removeExtension(FileNameUtils.getBaseName(supportDocument.getFileName())) + PdfUtil.PDF_FILE_EXTENSION;

                FileDataDTO fileDataDTO = FileDataDTO.builder()
                    .fileName(fileSignedName)
                    .nswCode(document.getNswCode())
                    .documentType(document.getDocumentTypeCode())
                    .base64Data(fileBase64CustomSignData.getBase64Content())
                    .build();

                FileDataResponse fileDataResponse = this.fileServerUtil.updateFile(supportDocument.getIdInFileServer(), fileDataDTO);

                supportDocument.setFileName(fileSignedName);
                supportDocument.setExtension(FileNameUtils.getExtension(fileSignedName));
                supportDocument.setIdInFileServer(fileDataResponse.getId());

                this.supportDocumentRepository.save(supportDocument);
            } else { // nếu không có thông tin file -> ko cho phép thực hiện
                throw new RuntimeException("Signature data " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND);
            }
        }

        int sttNextStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == sttNextStepDoc).findFirst().orElse(null);
        if (nextStepDoc != null) { // nếu chưa là bước cuối
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.SIGNATURE.name());
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );
            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.SIGNATURE.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.SIGNATURE.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        } else {
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.SIGNATURE.name());
            this.stepDocRepository.save(processingStepDoc);

            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.SIGNATURE.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.SIGNATURE.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        }

        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_SIGNATURE_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);

        document.setModifiedDate(now);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.SIGNATURE,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * phê duyệt
     *
     * @param document: phê duyệt hồ sơ
     * @param user:     User xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional //(propagation = Propagation.REQUIRES_NEW)
    @Override
    public boolean approve(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        // đồng ý đến bước tiếp theo
        int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();
        // cập nhật thông tin hồ sơ
        if (nextStepDoc != null) { // nếu chưa phải bước cuối cùng
            // chuyển bước
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            processingStepDoc.setExecutedActionName(ProcessActionDocEnum.APPROVE.name());
            this.stepDocRepository.save(processingStepDoc);

            nextStepDoc.setIsProcessing(true);
            nextStepDoc.setActiveTime(now);
            nextStepDoc.setCompletedTime(null);
            nextStepDoc.setIsFinalStep(nextStepDoc.getSttInProcess() == stepDocList.size());

            // set người xử lý ở bước tiếp theo
            nextStepDoc.setUserInStepDocs(
                Set.of(nextUser)
                    .stream()
                    .map(ele -> {
                        User user1 = new User();
                        user1.setId(ele.getId());
                        return user1;
                    })
                    .collect(Collectors.toSet())
            );

            this.stepDocRepository.save(nextStepDoc);

            document.setStepStt(nextStepDoc.getSttInProcess());
            document.setIsCompleted(false);
            document.setCompletedTime(null);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.APPROVE.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.APPROVE.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        } else { // nếu là bước cuối cùng
            processingStepDoc.setIsProcessing(false);
            processingStepDoc.setCompletedTime(now);
            processingStepDoc.setIsFinalStep(false);
            processingStepDoc.setIsActionCompleted(true);
            this.stepDocRepository.save(processingStepDoc);

            document.setStepStt(null);
            document.setIsCompleted(true);
            document.setCompletedTime(now);

            // cập nhật thông tin trạng thái nội bộ
            document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
            Status acceptStatus =
                this.statusRepository.findByCode(ProcessActionDocEnum.APPROVE.name()).orElseThrow(
                        () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.APPROVE.name())
                    );
            document.setStatus(acceptStatus);
            document.setStatusCode(acceptStatus.getCode());
            document.setStatusName(acceptStatus.getName());
        }
        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_APPROVE_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.APPROVE,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, user);

        return true;
    }

    /**
     * xin ý kiến
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     User xử lý
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean consult(Document document, User user, String reason) {
        // todo code
        return true;
    }

    /**
     * soạn giấy phép | soạn và gửi giấy phép
     *
     * @param document: hồ sơ cần xử lý
     * @param user:     User xử lý
     * @param reason:   lý do thực hiện
     * @return: TRUE: thực hiện thành công | FALSE: thực hiện thất bại
     */
    @Transactional
    @Override
    public boolean prepareLicense(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto,
        String reason,
        ProcessActionDocEnum action,
        String fileBase64Content,
        String fileNameContent
    ) {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        if (document.getLicense() == null && createOrUpdateLicenseDto.getId() == null) {
            // nếu document.getLicense() == null -> chưa có giấy phép  và id createOrUpdateLicenseDto.getId() là null -> là tạo mới
            this.licenseCustomService.create(createOrUpdateLicenseDto);
        } else if (document.getLicense() != null && document.getLicense().getId().equals(createOrUpdateLicenseDto.getId())) {
            // nếu document.getLicense() != null -> đã có giấy phép  và id createOrUpdateLicenseDto.getId() == document.getLicense().getId() -> là sửa giấy phép
            this.licenseCustomService.update(createOrUpdateLicenseDto);
        } else {
            // tham số license trong request không đúng
            throw new RuntimeException("License is not correct!");
        }

        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        if (ProcessActionDocEnum.PREPARE_LICENSE.equals(action)) { // nếu là soạn giấy phép thì chỉ cần ghi lịch sử
            // ghi lịch sử
            document.setModifiedDate(now);
            this.documentRepository.save(document);
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.PREPARE_LICENSE,
                    reason,
                    true,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );
        } else if (ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND.equals(action)) { // nếu là soạn giấy phép và gửi -> chuyển bước và ghi lịch sử
            // đồng ý đến bước tiếp theo
            int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

            // cập nhật thông tin hồ sơ
            if (nextStepDoc != null) { // nếu chưa phải bước cuối cùng
                // chuyển bước
                processingStepDoc.setIsProcessing(false);
                processingStepDoc.setCompletedTime(now);
                processingStepDoc.setIsFinalStep(false);
                processingStepDoc.setIsActionCompleted(true);
                processingStepDoc.setExecutedActionName(action.name());
                this.stepDocRepository.save(processingStepDoc);

                nextStepDoc.setIsProcessing(true);
                nextStepDoc.setActiveTime(now);
                nextStepDoc.setCompletedTime(null);
                nextStepDoc.setIsFinalStep(nextStepDoc.getSttInProcess() == stepDocList.size());

                // set người xử lý ở bước tiếp theo
                nextStepDoc.setUserInStepDocs(
                    Set.of(nextUser)
                        .stream()
                        .map(ele -> {
                            User user1 = new User();
                            user1.setId(ele.getId());
                            return user1;
                        })
                        .collect(Collectors.toSet())
                );

                this.stepDocRepository.save(nextStepDoc);

                document.setStepStt(nextStepDoc.getSttInProcess());
                document.setIsCompleted(false);
                document.setCompletedTime(null);
            } else { // nếu là bước cuối cùng
                processingStepDoc.setIsProcessing(false);
                processingStepDoc.setCompletedTime(now);
                processingStepDoc.setIsActionCompleted(true);
                processingStepDoc.setExecutedActionName(action.name());
                this.stepDocRepository.save(processingStepDoc);

                document.setStepStt(null);
                document.setIsCompleted(true);
                document.setCompletedTime(now);
            }
            document.setModifiedDate(now);
            // ghi trạng thái bước
            this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_PREPARE_LICENSE_DOC);
            // ghi thông tin bước đang xử lý và người đang xử lý
            this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);

            this.documentRepository.save(document);

            // ghi lịch sử
            this.createHistory(document, user, action, reason, true, now, activeTimeOfCurrentStep, fileBase64Content, fileNameContent);
        } else {
            throw new RuntimeException("action must be in ['PREPARE_LICENSE', 'PREPARE_LICENSE_AND_SEND']");
        }
        return true;
    }

    @Override
    @Transactional
    public boolean updateResultC04(
        Document document,
        User user,
        StatusSendCVC04Enum statusSendCVC04,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        // có thể update kết quả ngay cả khi đã qua bước nên ko cần check gì
        Instant now = Instant.now();

        if (statusSendCVC04 == null) statusSendCVC04 = StatusSendCVC04Enum.ChuaGui;
        document.setStatusSendCVC04(statusSendCVC04);
        document.setReasonCVC04(reason);
        document.setModifiedDate(now);
        // ko cần thay đổi trạng thái cuủa hồ sơ
        // không cần thay đổi thông tin bước đang xử lý và người đang xử lý
        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                user,
                ProcessActionDocEnum.UPDATE_RESULT_C04,
                reason,
                true,
                now,
                now,
                fileBase64Content,
                fileNameContent
            );

        return true;
    }

    @Transactional
    public boolean prepareLicenseToEditLicense(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto,
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto,
        String reason,
        ProcessActionDocEnum action,
        String licenseSignedBase64,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        RequestEditLicense requestEditLicense = this.requestEditLicenseByDocumentAndChoXuLy(document.getId());

        if (document.getLicense() != null && document.getLicense().getId().equals(createOrUpdateLicenseDto.getId())) {
            // nếu document.getLicense() != null -> đã có giấy phép  và id createOrUpdateLicenseDto.getId() == document.getLicense().getId() -> là sửa giấy phép
            this.updateLicense(requestEditLicense, user, action, reason, true, now, activeTimeOfCurrentStep, createOrUpdateLicenseDto);
        } else {
            // tham số license trong request không đúng
            throw new RuntimeException("License is not correct!");
        }

        EditLicenseProcessHistory editLicenseProcessHistory = null;

        // backup lại thông tin gốc của document
        CreateOrUpdateDocumentDto createOrUpdateDocument_BAK = this.createBackupDocument(document);

        if (ProcessActionDocEnum.PREPARE_LICENSE.equals(action)) { // nếu là soạn giấy phép thì chỉ cần ghi lịch sử
            // ghi lịch sử
            document.setModifiedDate(now);
            this.documentRepository.save(document);
            this.createHistory(
                    document,
                    user,
                    ProcessActionDocEnum.PREPARE_LICENSE,
                    reason,
                    true,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );

            editLicenseProcessHistory = this.createEditLicenseHistory(
                    requestEditLicense,
                    user,
                    ProcessActionDocEnum.PREPARE_LICENSE,
                    reason,
                    true,
                    now,
                    activeTimeOfCurrentStep
                );
        } else if (ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND.equals(action)) { // nếu là soạn giấy phép và gửi -> chuyển bước và ghi lịch sử
            // đồng ý đến bước tiếp theo
            int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
            StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

            // cập nhật thông tin hồ sơ
            if (nextStepDoc != null) { // nếu chưa phải bước cuối cùng
                // chuyển bước
                processingStepDoc.setIsProcessing(false);
                processingStepDoc.setCompletedTime(now);
                processingStepDoc.setIsFinalStep(false);
                processingStepDoc.setIsActionCompleted(true);
                processingStepDoc.setExecutedActionName(action.name());
                this.stepDocRepository.save(processingStepDoc);

                nextStepDoc.setIsProcessing(true);
                nextStepDoc.setActiveTime(now);
                nextStepDoc.setCompletedTime(null);
                nextStepDoc.setIsFinalStep(nextStepDoc.getSttInProcess() == stepDocList.size());

                // set người xử lý ở bước tiếp theo
                nextStepDoc.setUserInStepDocs(
                    Set.of(nextUser)
                        .stream()
                        .map(ele -> {
                            User user1 = new User();
                            user1.setId(ele.getId());
                            return user1;
                        })
                        .collect(Collectors.toSet())
                );

                this.stepDocRepository.save(nextStepDoc);

                document.setStepStt(nextStepDoc.getSttInProcess());
                document.setIsCompleted(false);
                document.setCompletedTime(null);

                editLicenseProcessHistory = this.createEditLicenseHistory(
                        requestEditLicense,
                        user,
                        ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND,
                        reason,
                        true,
                        now,
                        activeTimeOfCurrentStep
                    );

                this.runAsync(() -> {
                        try {
                            License license = this.licenseCustomMapper.toEntityFullData(createOrUpdateLicenseDto);

                            //lấy thông tin điều chỉnh điều chỉnh trong khi sửa giấy phép gắn tạm vào trong document để fillin data
                            this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocumentDto);

                            this.addOrUpdateEditDocumentContent(document, stepDocList, processingStepDoc, nextUser, license);
                        } catch (FileNotFoundException e) {
                            throw new RuntimeException(e);
                        } catch (Docx4JException e) {
                            throw new RuntimeException(e);
                        } finally {
                            // trả lại dữ liêu gốc của document
                            this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocument_BAK);
                        }
                    });
            } else { // nếu là bước cuối cùng
                processingStepDoc.setIsProcessing(false);
                processingStepDoc.setCompletedTime(now);
                processingStepDoc.setIsFinalStep(false);
                processingStepDoc.setIsActionCompleted(true);
                processingStepDoc.setExecutedActionName(action.name());
                this.stepDocRepository.save(processingStepDoc);

                document.setStepStt(null);
                document.setIsCompleted(true);
                document.setCompletedTime(now);

                CreateOrUpdateLicenseDto initialLicenseData;

                RequestEditLicense res = this.requestEditLicenseByDocumentAndChoXuLy(document.getId());

                try {
                    initialLicenseData = objectMapper.readValue(res.getDocDataEdit(), CreateOrUpdateLicenseDto.class);
                } catch (JsonProcessingException e) {
                    log.error("Không thể chuyển đổi docDataEdit thành CreateOrUpdateLicenseDto: " + e.getMessage(), e);
                    throw new RuntimeException(
                        "Không thể chuyển đổi oldData thành CreateOrUpdateLicenseDto cho Request EditLicense ID: " +
                        requestEditLicense.getId(),
                        e
                    );
                }

                this.updateLicense(initialLicenseData, user);

                editLicenseProcessHistory = this.createEditLicenseHistory(
                        requestEditLicense,
                        user,
                        ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND_AND_APPROVE,
                        reason,
                        true,
                        now,
                        activeTimeOfCurrentStep
                    );
            }
            document.setModifiedDate(now);
            // ghi trạng thái bước
            this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_PREPARE_LICENSE_DOC);
            // ghi thông tin bước đang xử lý và người đang xử lý
            this.setProcessingStepDocAndUser(document, nextStepDoc, nextUser, false);

            // restore lại dữ liệu gốc của hồ sơ
            this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocument_BAK);

            this.documentRepository.save(document);

            // ghi lịch sử
            this.createHistory(document, user, action, reason, true, now, activeTimeOfCurrentStep, fileBase64Content, fileNameContent);

            // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
            this.addUserInDocument(document, user);

            editLicenseProcessHistory.setSttStep(this.maxSttStepToEdit(requestEditLicense));
            editLicenseProcessHistoryRepository.save(editLicenseProcessHistory);
        } else {
            throw new RuntimeException(
                "action must be in ['" +
                ProcessActionDocEnum.PREPARE_LICENSE +
                "', '" +
                ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND +
                "']"
            );
        }

        // restore lại dữ liệu gốc của hồ sơ
        this.updateDocumentFromCreateUpdateDocumentDto(document, createOrUpdateDocument_BAK);

        return true;
    }

    @Override
    @Transactional
    public boolean recallDoc(
        Document document,
        StepDoc processingStepDoc,
        StepDoc recallDoc,
        User currentUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        processingStepDoc.setIsProcessing(false);
        processingStepDoc.setCompletedTime(now);
        processingStepDoc.setIsFinalStep(false);
        processingStepDoc.setIsActionCompleted(false);
        processingStepDoc.setExecutedActionName(ProcessActionDocEnum.RECALL_DOC.name());
        this.stepDocRepository.save(processingStepDoc);

        recallDoc.setIsProcessing(true);
        recallDoc.setActiveTime(now);
        recallDoc.setCompletedTime(null);
        this.stepDocRepository.save(recallDoc);

        document.setStepStt(recallDoc.getSttInProcess());
        document.setIsCompleted(false);
        document.setCompletedTime(null);

        // cập nhật thông tin trạng thái nội bộ
        document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
        Status acceptStatus =
            this.statusRepository.findByCode(ProcessActionDocEnum.RECALL_DOC.name()).orElseThrow(
                    () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.RECALL_DOC.name())
                );
        document.setStatus(acceptStatus);
        document.setStatusCode(acceptStatus.getCode());
        document.setStatusName(acceptStatus.getName());

        document.setModifiedDate(now);
        // ghi trạng thái bước
        this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_RECALL_DOC);
        // ghi thông tin bước đang xử lý và người đang xử lý
        this.setProcessingStepDocAndUser(document, recallDoc, currentUser, false);

        this.documentRepository.save(document);

        // ghi lịch sử
        this.createHistory(
                document,
                currentUser,
                ProcessActionDocEnum.RECALL_DOC,
                reason,
                true,
                now,
                activeTimeOfCurrentStep,
                fileBase64Content,
                fileNameContent
            );

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, currentUser);

        return true;
    }

    @Override
    @Transactional
    public boolean giveBackRequest(
        Document document,
        StepDoc processingStepDoc,
        StepDoc lastStepDoc,
        UUID giveBackRequestId,
        GiveBackRequestStatusEnum statusGiveBack,
        User currentUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    ) {
        Instant now = Instant.now();
        Instant activeTimeOfCurrentStep = processingStepDoc.getActiveTime();

        // ghi lịch sử
        DocumentHistory documentHistory =
            this.createHistory(
                    document,
                    currentUser,
                    ProcessActionDocEnum.GIVE_BACK_REQUEST,
                    reason,
                    true,
                    now,
                    activeTimeOfCurrentStep,
                    fileBase64Content,
                    fileNameContent
                );

        DocumentAttachmentHistory documentAttachmentHistory = documentAttachmentHistoryRepository.findByDocumentHistory_Id(
            documentHistory.getId()
        );

        if (giveBackRequestId == null) {
            this.createGiveBackRequest(document, currentUser, reason, now, documentAttachmentHistory);
        } else {
            GiveBackRequest giveBackRequest = giveBackRequestRepository
                .findById(giveBackRequestId)
                .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

            this.updateGiveBackRequest(giveBackRequest, currentUser, now, statusGiveBack);

            if (statusGiveBack.equals(GiveBackRequestStatusEnum.DongY)) {
                processingStepDoc.setIsProcessing(false);
                processingStepDoc.setCompletedTime(now);
                processingStepDoc.setIsFinalStep(false);
                processingStepDoc.setIsActionCompleted(false);
                processingStepDoc.setExecutedActionName(ProcessActionDocEnum.GIVE_BACK_REQUEST.name());
                this.stepDocRepository.save(processingStepDoc);

                lastStepDoc.setIsProcessing(true);
                lastStepDoc.setActiveTime(now);
                lastStepDoc.setCompletedTime(null);
                this.stepDocRepository.save(lastStepDoc);

                // update các bước đã từng xử lý qua
                this.updateActionCompletedForStepsInRange(lastStepDoc.getSttInProcess(), processingStepDoc.getSttInProcess());

                document.setStepStt(lastStepDoc.getSttInProcess());
                document.setIsCompleted(false);
                document.setCompletedTime(null);

                // cập nhật thông tin trạng thái nội bộ
                document.setOldStatusId(document.getStatus() != null ? document.getStatus().getId() : null);
                Status acceptStatus =
                    this.statusRepository.findByCode(ProcessActionDocEnum.RECALL_DOC.name()).orElseThrow(
                            () -> new RuntimeException("Status not found!" + ProcessActionDocEnum.RECALL_DOC.name())
                        );
                document.setStatus(acceptStatus);
                document.setStatusCode(acceptStatus.getCode());
                document.setStatusName(acceptStatus.getName());

                document.setModifiedDate(now);
                // ghi trạng thái bước
                this.setStatusStepNameOfDocument(document, processingStepDoc, StepDoc_.IS_RECALL_DOC);
                // ghi thông tin bước đang xử lý và người đang xử lý
                this.setProcessingStepDocAndUser(document, lastStepDoc, currentUser, false);

                this.documentRepository.save(document);
            }
        }

        // thêm người dùng vào danh sách người đã từng xử lý hồ sơ
        this.addUserInDocument(document, currentUser);

        return true;
    }

    @Transactional
    public LicenseDTO updateLicense(
        RequestEditLicense requestEditLicense,
        User user,
        ProcessActionDocEnum action,
        String reason,
        boolean isSuccess,
        Instant processingTime,
        Instant activeTimeOfStep,
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto
    ) {
        log.debug("update(createOrUpdateLicenseDto: {}): ", createOrUpdateLicenseDto);

        License oldLicense =
            this.licenseRepository.findById(createOrUpdateLicenseDto.getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST + " " + License.class.getName()
                        )
                );

        List<LicenseDrugPrecursorDTO> oldLicenseDrugPrecursor =
            this.licenseDrugPrecursorMapper.toDto(this.licenseDrugPrecursorRepository.findAllByLicense_Id(oldLicense.getId()));
        List<LicenseBorderGateDTO> oldLicenseBorderGate =
            this.licenseBorderGateMapper.toDto(this.licenseBorderGateRepository.findAllByLicenses_Id(oldLicense.getId()));
        CreateOrUpdateLicenseDto oldLicenseFullData = this.licenseCustomMapper.toDto(oldLicense);
        oldLicenseFullData.setBorderGateLists(
            oldLicenseBorderGate.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        oldLicenseFullData.setDrugPrecursorLists(
            oldLicenseDrugPrecursor.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );

        String oldInfo = "{}";
        try {
            oldInfo = this.objectMapper.writeValueAsString(oldLicenseFullData);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        String newInfo = "{}";
        try {
            newInfo = this.objectMapper.writeValueAsString(createOrUpdateLicenseDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }

        // lưu lại thông tin request
        requestEditLicense.setDocDataEdit(newInfo);
        this.requestEditLicenseRepository.save(requestEditLicense);

        ///

        EditPendingLicense editPendingLicense = EditPendingLicense.builder()
            .title(this.MAP_ACTION_TITLE.get(action))
            .content(reason.isBlank() ? this.MAP_ACTION_TITLE.get(action) : reason)
            .reason(reason)
            .action(action.name())
            .isSuccess(isSuccess)
            .startProcessingTime(activeTimeOfStep)
            .processingTime(processingTime)
            .requestEditLicense(requestEditLicense)
            .oldData(oldInfo)
            .newData(newInfo)
            .processor(user)
            .build();

        // Tính toán và thiết lập totalTimeProcess nếu activeTimeOfStep và processingTime không null
        if (activeTimeOfStep != null && processingTime != null) {
            double totalTimeHours = ((double) (processingTime.getEpochSecond() - activeTimeOfStep.getEpochSecond())) / 60 / 60;
            editPendingLicense.setTotalTimeProcess(totalTimeHours);
        }

        editPendingLicense.setSttStep(this.maxSttStepToEditPendingLicense(requestEditLicense));
        editPendingLicenseRepository.save(editPendingLicense);

        return this.licenseMapper.toDto(oldLicense);
    }

    // utils \\

    /**
     * Kiểm tra user có quyền thực hiện xử lý Bước hay không (user có trong danh sách UserInStep hay không)
     *
     * @param user          : user cần kiểm tra
     * @param userInStepDoc : danh sách user trong bước
     * @return : TRUE: có quyền xử lý | FALSE: không có quyền xử lý
     */
    @Transactional
    @Override
    public boolean checkPermitProcessStepDoc(User user, Set<User> userInStepDoc) {
        if (user != null && userInStepDoc != null && !userInStepDoc.isEmpty()) {
            return userInStepDoc.stream().anyMatch(ele -> user.getId().equals(ele.getId()));
        }
        return false;
    }

    @Transactional
    @Override
    public boolean isUserInProcessDocUserGroups(User user, ProcessDoc processDoc) {
        // Kiểm tra điều kiện đầu vào
        if (user != null && processDoc != null && !processDoc.getUserGroups().isEmpty()) {
            // Kiểm tra xem người dùng có nằm trong bất kỳ UserGroup nào của ProcessDoc không
            boolean isUserInGroup = processDoc.getUserGroups().stream().anyMatch(group -> group.getUsers().contains(user));

            return isUserInGroup;
        }
        return false;
    }

    // ds chức năng giao tiếp với NSW
    private final List<ProcessActionDocEnum> ACTION_SEND_TO_NSW = Arrays.asList(
        ProcessActionDocEnum.REFUSE_NSW_DOC,
        ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC,
        ProcessActionDocEnum.RECEIVE_NSW_DOC,
        ProcessActionDocEnum.LICENSING_NSW_DOC,
        ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC,
        ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC
    );
    // maping action với title để ghi lịch sử
    private final Map<ProcessActionDocEnum, String> MAP_ACTION_TITLE = Map.ofEntries(
        // nsw \\
        Map.entry(ProcessActionDocEnum.REFUSE_NSW_DOC, "Từ Chối Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC, "Yêu Cầu Chỉnh Sửa, Bổ Sung Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.RECEIVE_NSW_DOC, "Tiếp Nhận Xử Lý Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.LICENSING_NSW_DOC, "Cấp Giấy Phép Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC, "Chỉnh Sửa Giấy Phép Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC, "Thu Hồi Giấy Phép Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.ACCEPT_REQUEST_EDIT, "Đồng Ý Yêu Cầu Chỉnh Sửa Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.REFUSE_REQUEST_EDIT, "Từ Chối Yêu Cầu Chỉnh Sửa Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.ASSIGN_REQUEST_EDIT, "Chuyển tiếp Yêu Cầu Chỉnh Sửa Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW, "Đồng Ý Yêu Cầu Rút Hồ Sơ NSW"),
        Map.entry(ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW, "Từ Chối Yêu Cầu Rút Hồ Sơ NSW"),
        Map.entry(ProcessActionDocEnum.ASSIGN_REQUEST_WITHDRAW, "Chuyển Tiếp Yêu Cầu Chỉnh Sửa Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC, "Xác Nhận Kết Quả Thanh Toán Của Doanh Nghiệp"),
        Map.entry(ProcessActionDocEnum.REFUSE_PAYMENT_RESULT_NSW_DOC, "Từ Chối Kết Quả Thanh Toán Của Doanh Nghiệp"),
        Map.entry(ProcessActionDocEnum.SEND_RESULT_NSW_DOC, "Gửi Kết Quả Cho Doanh Nghiệp"),
        // nội bộ \\
        Map.entry(ProcessActionDocEnum.REQUEST_EDIT_LICENSE_NSW_DOC, "Gửi Yêu Cầu Chỉnh Sửa Hồ Sơ"),
        Map.entry(ProcessActionDocEnum.REQUEST_RETRIEVE_LICENSE_NSW_DOC, "Gửi Yêu Cầu Thu Hồi Hồ Sơ"),
        //        Map.entry(ProcessActionDocEnum.REFUSE, "Từ Chối"),
        //        Map.entry(ProcessActionDocEnum.GIVEBACK, "Trả Lại"),
        Map.entry(ProcessActionDocEnum.REFUSE, "Trả Lại"), // đổi lại text của từ chối và trả lại cho nhau
        Map.entry(ProcessActionDocEnum.GIVEBACK, "Từ Chối"),
        Map.entry(ProcessActionDocEnum.ACCEPT, "Đồng Ý"),
        Map.entry(ProcessActionDocEnum.APPROVE, "Phê Duyệt"),
        Map.entry(ProcessActionDocEnum.ASSIGNMENT, "Phân Công"),
        Map.entry(ProcessActionDocEnum.SIGNATURE, "Ký Số"),
        Map.entry(ProcessActionDocEnum.CONSULT, "Xin Ý Kiến"),
        Map.entry(ProcessActionDocEnum.PREPARE_LICENSE, "Soạn Giấy Phép"),
        Map.entry(ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND, "Soạn Giấy Phép Và Gửi"),
        Map.entry(ProcessActionDocEnum.PREPARE_LICENSE_AND_SEND_AND_APPROVE, "Soạn Giấy Phép, Gửi Và Phê Duyệt"),
        Map.entry(ProcessActionDocEnum.UPDATE_RESULT_C04, "Cập Nhật Kết Quả C04(BCA)"),
        Map.entry(ProcessActionDocEnum.GIVE_BACK_REQUEST, "Xử lý phiếu trình"),
        Map.entry(ProcessActionDocEnum.RECALL_DOC, "Thu hồi"),
        Map.entry(ProcessActionDocEnum.APPRAISE_DOC, "Thẩm xét hồ sơ"),
        Map.entry(ProcessActionDocEnum.APPROVE_APPRAISE_DOC, "Phê duyệt"), // đổi từ: "Phê duyệt kết quả thẩm xét" -> "Phê duyệt"
        Map.entry(ProcessActionDocEnum.SHARE_DOC, "Chia sẻ hồ sơ"),
        Map.entry(ProcessActionDocEnum.REMEDY_REQUEST, "Yêu cầu khắc phục")
    );

    @Transactional
    public DocumentHistory createHistory(
        Document document,
        User user,
        ProcessActionDocEnum action,
        String reason,
        boolean isSuccess,
        Instant processingTime,
        Instant activeTimeOfStep,
        String fileBase64Content,
        String fileNameContent
    ) {
        DocumentHistory documentHistory = new DocumentHistory();
        documentHistory.setDocument(document);
        documentHistory.setTitle(this.MAP_ACTION_TITLE.get(action));
        documentHistory.setContent(reason.isBlank() ? this.MAP_ACTION_TITLE.get(action) : reason);
        documentHistory.setReason(reason);
        documentHistory.setAction(action.name());
        documentHistory.setIsSuccess(isSuccess);
        documentHistory.setIsCallNsw(ACTION_SEND_TO_NSW.stream().anyMatch(ele -> ele == action));
        documentHistory.setStartProcessingTime(activeTimeOfStep);
        documentHistory.setProcessingTime(processingTime);
        if (activeTimeOfStep != null && processingTime != null) {
            // tính tổng thời gian xử lý (tính theo giờ)
            documentHistory.setTotalTimeProcess(((double) (processingTime.getEpochSecond() - activeTimeOfStep.getEpochSecond())) / 60 / 60);
        }
        documentHistory.setProcessor(user);
        if (user != null) {
            documentHistory.setProcessorName(user.getFullName());
            documentHistory.setProcessorCode(user.getUserName());
        }

        this.documentHistoryRepository.save(documentHistory);

        this.createDocumentAttachmentHistory(document, documentHistory, fileBase64Content, fileNameContent);

        return documentHistory;
    }

    @Transactional
    public DocumentAttachmentHistory createDocumentAttachmentHistory(
        Document document,
        DocumentHistory documentHistory,
        String fileBase64Content,
        String fileNameContent
    ) {
        log.debug(
            "createDocumentAttachmentHistory(document: {}, documentHistory: {}, fileBase64Content: {}, fileNameContent: {})",
            document,
            documentHistory,
            fileBase64Content,
            fileNameContent
        );
        DocumentAttachmentHistory documentAttachmentHistory = new DocumentAttachmentHistory();

        if (fileBase64Content != null && !fileBase64Content.isEmpty()) {
            FileDataResponse fileResponse;
            fileResponse = this.uploadFileData(document, fileBase64Content, fileNameContent);

            documentAttachmentHistory.setFileName(fileNameContent);
            documentAttachmentHistory.setExtension(fileResponse.getFileExtension());
            documentAttachmentHistory.setIdInFileServer(fileResponse.getId());

            String link = this.BASE_URL_FILE_SERVICE + FileServerUtil.GET_FILE_API + "?id=" + fileResponse.getId();
            documentAttachmentHistory.setLink(link);

            documentAttachmentHistory.setDocumentHistory(documentHistory);
            documentAttachmentHistoryRepository.save(documentAttachmentHistory);
        }

        return documentAttachmentHistory;
    }

    @Transactional
    public RequestEditLicense createEditLicense(Document document, User user, Instant processingTime) {
        RequestEditLicense requestEditLicense = RequestEditLicense.builder()
            .action(ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC.name())
            .sttExecution(this.maxSttExecutionToEdit(document))
            .requestUser(user)
            .processingTimeRequest(processingTime)
            .status(RequestEditStatusEnum.ChoXuLy)
            .document(document)
            .build();
        return requestEditLicense;
    }

    @Transactional
    public RequestRetrieveLicense createRetrieveLicense(Document document, User user, Instant processingTime, String reason) {
        RequestRetrieveLicense requestRetrieveLicense = RequestRetrieveLicense.builder()
            .action(ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC.name())
            .sttExecution(this.maxSttExecutionToRetrieve(document))
            .requestUser(user)
            .processingTimeRequest(processingTime)
            .status(RequestEditStatusEnum.ChoXuLy)
            .reason(reason)
            .document(document)
            .build();
        return requestRetrieveLicense;
    }

    @Transactional
    public EditLicenseProcessHistory createEditLicenseHistory(
        RequestEditLicense requestEditLicense,
        User user,
        ProcessActionDocEnum action,
        String reason,
        boolean isSuccess,
        Instant processingTime,
        Instant activeTimeOfStep
    ) {
        EditLicenseProcessHistory editLicenseProcessHistory = EditLicenseProcessHistory.builder()
            .title(this.MAP_ACTION_TITLE.get(action))
            .content(reason.isBlank() ? this.MAP_ACTION_TITLE.get(action) : reason)
            .reason(reason)
            .action(action.name())
            .isSuccess(isSuccess)
            .startProcessingTime(activeTimeOfStep)
            .processingTime(processingTime)
            .requestEditLicense(requestEditLicense)
            .processor(user)
            .build();

        // Tính toán và thiết lập totalTimeProcess nếu activeTimeOfStep và processingTime không null
        if (activeTimeOfStep != null && processingTime != null) {
            double totalTimeHours = ((double) (processingTime.getEpochSecond() - activeTimeOfStep.getEpochSecond())) / 60 / 60;
            editLicenseProcessHistory.setTotalTimeProcess(totalTimeHours);
        }
        return editLicenseProcessHistory;
    }

    @Override
    public RetrieveLicenseProcessHistory createRetrieveLicenseHistory(
        RequestRetrieveLicense requestRetrieveLicense,
        User user,
        ProcessActionDocEnum action,
        String reason,
        boolean isSuccess,
        Instant processingTime,
        Instant activeTimeOfStep
    ) {
        RetrieveLicenseProcessHistory retrieveLicenseProcessHistory = RetrieveLicenseProcessHistory.builder()
            .title(this.MAP_ACTION_TITLE.get(action))
            .content(reason.isBlank() ? this.MAP_ACTION_TITLE.get(action) : reason)
            .reason(reason)
            .action(action.name())
            .isSuccess(isSuccess)
            .startProcessingTime(activeTimeOfStep)
            .processingTime(processingTime)
            .requestRetrieveLicense(requestRetrieveLicense)
            .processor(user)
            .build();

        // Tính toán và thiết lập totalTimeProcess nếu activeTimeOfStep và processingTime không null
        if (activeTimeOfStep != null && processingTime != null) {
            double totalTimeHours = ((double) (processingTime.getEpochSecond() - activeTimeOfStep.getEpochSecond())) / 60 / 60;
            retrieveLicenseProcessHistory.setTotalTimeProcess(totalTimeHours);
        }
        return retrieveLicenseProcessHistory;
    }

    /**
     * Hàm thực hiện kiểm tra rằng buộc trước khi xử lý hồ sơ
     *
     * @param document    : thông tin hồ sơ
     * @param msgType     : type
     * @param action      : action thực hiện
     * @param msgFunction : function
     */
    public static void validProcessDocument(Document document, String msgType, String msgFunction, ProcessActionDocEnum action) {
        // hồ sơ ở trạng thái 'đã rút hồ sơ' (withdraw_doc) thì không được phép thực hiện nữa
        if (document.getNswStatus() != null && (ProcessActionDocEnum.WITHDRAW_DOC.name().equals(document.getNswStatus().getCode()))) {
            throw new RuntimeException(
                String.format(
                    "NswStatus: %s can not execute Type: %s - Function: %s",
                    document.getNswStatus().getName(),
                    msgType != null ? msgType : "",
                    msgFunction != null ? msgFunction : ""
                )
            );
        }
        // hồ sơ đã tiếp nhận/từ chối -> ko thể tiếp nhận/ từ chối lần nữa  // 202408091420: bỏ valid này
        //        if (document.getExpert() != null && (ProcessActionDocEnum.RECEIVE_NSW_DOC.equals(action) || ProcessActionDocEnum.REFUSE_NSW_DOC.equals(action))) {
        //            throw new RuntimeException(String.format("Document has already been processed by an expert and cannot be received or refused again. Type: %s - Function: %s",
        //                msgType != null ? msgType : "", msgFunction != null ? msgFunction : ""));
        //        }

        // hồ sơ đã tiếp nhận ->mới yêu cầu sửa đổi bổ sung // 202408091420: bỏ valid này
        //        if ((ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.equals(action)) && document.getExpert() == null) {
        //            throw new RuntimeException(String.format("Document must be received by an expert before requesting edits. Type: %s - Function: %s",
        //                msgType != null ? msgType : "", msgFunction != null ? msgFunction : ""));
        //        }
    }

    public RequestRetrieveLicense retrieveLicenseByDocumentAndChoXuLy(UUID documentId) {
        return requestRetrieveLicenseRepository.findByDocumentIdAndChoXuLy(documentId);
    }

    public RequestEditLicense requestEditLicenseByDocumentAndChoXuLy(UUID documentId) {
        return requestEditLicenseRepository.findByDocumentIdAndChoXuLy(documentId);
    }

    public Integer maxSttExecutionToEdit(Document document) {
        int stt;

        Integer sttExecution = requestEditLicenseRepository.findMaxSttExecutionByDocument_Id(document.getId());
        if (sttExecution == null) {
            stt = 0;
        } else {
            stt = sttExecution;
        }
        return stt + 1;
    }

    public Integer maxSttStepToEdit(RequestEditLicense requestEditLicense) {
        return editLicenseProcessHistoryRepository.findMaxSttExecutionByRequestEditLicense_Id(requestEditLicense.getId()) + 1;
    }

    public Integer maxSttStepToEditPendingLicense(RequestEditLicense requestEditLicense) {
        int sttStep;

        Integer sttStepStr = editPendingLicenseRepository.findMaxSttExecutionByRequestEditLicense_Id(requestEditLicense.getId());
        if (sttStepStr == null) {
            sttStep = 0;
        } else {
            sttStep = sttStepStr;
        }

        return sttStep + 1;
    }

    public Integer maxSttExecutionToRetrieve(Document document) {
        int stt;

        Integer sttExecution = requestRetrieveLicenseRepository.findMaxSttExecutionByDocument_Id(document.getId());
        if (sttExecution == null) {
            stt = 0;
        } else {
            stt = sttExecution;
        }
        return stt + 1;
    }

    public Integer maxSttStepToRetrieve(RequestRetrieveLicense requestRetrieveLicense) {
        return retrieveLicenseProcessHistoryRepository.findMaxSttExecutionByRequestRetrieveLicense_Id(requestRetrieveLicense.getId()) + 1;
    }

    @Transactional
    public void updateLicense(CreateOrUpdateLicenseDto createOrUpdateLicenseDto, User currentUser) {
        log.debug("update(createOrUpdateLicenseDto: {}): ", createOrUpdateLicenseDto);

        // lấy thông tin cũ trong DB để ghi lịch sử
        License oldLicense =
            this.licenseRepository.findById(createOrUpdateLicenseDto.getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST + " " + License.class.getName()
                        )
                );
        List<LicenseDrugPrecursorDTO> oldLicenseDrugPrecursor =
            this.licenseDrugPrecursorMapper.toDto(this.licenseDrugPrecursorRepository.findAllByLicense_Id(oldLicense.getId()));
        List<LicenseBorderGateDTO> oldLicenseBorderGate =
            this.licenseBorderGateMapper.toDto(this.licenseBorderGateRepository.findAllByLicenses_Id(oldLicense.getId()));
        CreateOrUpdateLicenseDto oldLicenseFullData = this.licenseCustomMapper.toDto(oldLicense);
        oldLicenseFullData.setBorderGateLists(
            oldLicenseBorderGate.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        oldLicenseFullData.setDrugPrecursorLists(
            oldLicenseDrugPrecursor.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );

        String oldInfo = "{}";
        try {
            oldInfo = this.objectMapper.writeValueAsString(oldLicenseFullData);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        String newInfo = "{}";
        try {
            newInfo = this.objectMapper.writeValueAsString(createOrUpdateLicenseDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        LicenseHistory licenseHistory = new LicenseHistory();
        licenseHistory.setOldInfo(oldInfo);
        licenseHistory.setNewInfo(newInfo);
        licenseHistory.setLicense(oldLicense);
        licenseHistory.setAction("Điều Chỉnh Giấy Phép");
        licenseHistory.setTitle("Điều Chỉnh Giấy Phép");
        // todo code compare
        licenseHistory.setChangeInfo(this.licenseCustomService.diffLicense(createOrUpdateLicenseDto, oldLicenseFullData).toString());
        // end todo code compare
        licenseHistory.setActionTime(Instant.now());
        licenseHistory.setContent(createOrUpdateLicenseDto.getReasonEdit());

        this.licenseHistoryRepository.save(licenseHistory);

        // cập nhật dữ liệu mới \\
        License license = this.licenseCustomMapper.toEntity(createOrUpdateLicenseDto);
        license.setIssuedByName(currentUser.getOrganizationName());
        license.setIssuedBy(currentUser);
        license.setModifiedDate(Instant.now());
        license.setIdInFileServer(oldLicense.getIdInFileServer());
        // Bỏ thông tin cửa khẩu và tiền chất trên giấy phép để lưu riêng
        license.setBorderGateLists(new HashSet<>());
        license.setDrugPrecursorLists(new HashSet<>());
        this.licenseRepository.save(license);

        // thông tin của khẩu \\
        // xóa thông tin của khẩu cũ \\
        if (!oldLicenseBorderGate.isEmpty()) {
            this.licenseBorderGateRepository.deleteAllById(
                    oldLicenseBorderGate.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getBorderGateLists() != null && !createOrUpdateLicenseDto.getBorderGateLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseBorderGate> licenseBorderGateList = createOrUpdateLicenseDto
                .getBorderGateLists()
                .stream()
                .map(licenseBorderGateDto -> {
                    LicenseBorderGate licenseBorderGate = this.licenseBorderGateMapper.toEntity(licenseBorderGateDto);
                    licenseBorderGate.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseBorderGate.setLicenses(license);
                    licenseBorderGate.setId(null);
                    return licenseBorderGate;
                })
                .collect(Collectors.toList());
            this.licenseBorderGateRepository.saveAll(licenseBorderGateList);
        }

        // thông tin tiền chất \\
        // xóa thông tin tiền chất cũ \\
        if (!oldLicenseDrugPrecursor.isEmpty()) {
            this.licenseDrugPrecursorRepository.deleteAllById(
                    oldLicenseDrugPrecursor.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getDrugPrecursorLists() != null && !createOrUpdateLicenseDto.getDrugPrecursorLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseDrugPrecursor> drugPrecursorList = createOrUpdateLicenseDto
                .getDrugPrecursorLists()
                .stream()
                .map(ele -> {
                    LicenseDrugPrecursor licenseDrugPrecursor = this.licenseDrugPrecursorMapper.toEntity(ele);
                    licenseDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseDrugPrecursor.setLicense(license);
                    licenseDrugPrecursor.setId(null);
                    return licenseDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.licenseDrugPrecursorRepository.saveAll(drugPrecursorList);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateLicenseByEditLicenseProcessCommitNow(CreateOrUpdateLicenseDto createOrUpdateLicenseDto, User currentUser) {
        log.debug("update(createOrUpdateLicenseDto: {}): ", createOrUpdateLicenseDto);

        // lấy thông tin cũ trong DB để ghi lịch sử
        License oldLicense =
            this.licenseRepository.findById(createOrUpdateLicenseDto.getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST + " " + License.class.getName()
                        )
                );
        List<LicenseDrugPrecursorDTO> oldLicenseDrugPrecursor =
            this.licenseDrugPrecursorMapper.toDto(this.licenseDrugPrecursorRepository.findAllByLicense_Id(oldLicense.getId()));
        List<LicenseBorderGateDTO> oldLicenseBorderGate =
            this.licenseBorderGateMapper.toDto(this.licenseBorderGateRepository.findAllByLicenses_Id(oldLicense.getId()));
        CreateOrUpdateLicenseDto oldLicenseFullData = this.licenseCustomMapper.toDto(oldLicense);
        oldLicenseFullData.setBorderGateLists(
            oldLicenseBorderGate.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        oldLicenseFullData.setDrugPrecursorLists(
            oldLicenseDrugPrecursor.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );

        String oldInfo = "{}";
        try {
            oldInfo = this.objectMapper.writeValueAsString(oldLicenseFullData);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        String newInfo = "{}";
        try {
            newInfo = this.objectMapper.writeValueAsString(createOrUpdateLicenseDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        LicenseHistory licenseHistory = new LicenseHistory();
        licenseHistory.setOldInfo(oldInfo);
        licenseHistory.setNewInfo(newInfo);
        licenseHistory.setLicense(oldLicense);
        licenseHistory.setAction("Điều Chỉnh Giấy Phép");
        licenseHistory.setTitle("Điều Chỉnh Giấy Phép");
        // todo code compare
        licenseHistory.setChangeInfo(this.licenseCustomService.diffLicense(createOrUpdateLicenseDto, oldLicenseFullData).toString());
        // end todo code compare
        licenseHistory.setActionTime(Instant.now());
        licenseHistory.setContent(createOrUpdateLicenseDto.getReasonEdit());

        this.licenseHistoryRepository.save(licenseHistory);

        // cập nhật dữ liệu mới \\
        // chỉ update những thông tin sau: expiryDate, purpose, transportationInfo, imExportStartDate, imExportEndDate, imExportNumberOfTimes, imExportDateAndNumberOfTimes, borderGateLists, drugPrecursorLists
        oldLicense.setExpiryDate(createOrUpdateLicenseDto.getExpiryDate());
        oldLicense.setPurpose(createOrUpdateLicenseDto.getPurpose());
        oldLicense.setTransportationInfo(createOrUpdateLicenseDto.getTransportationInfo());
        oldLicense.setImExportStartDate(createOrUpdateLicenseDto.getImExportStartDate());
        oldLicense.setImExportEndDate(createOrUpdateLicenseDto.getImExportEndDate());
        oldLicense.setImExportNumberOfTimes(createOrUpdateLicenseDto.getImExportNumberOfTimes());
        // tạo string: Nhập/Xuất khẩu từ ngày ... đến ngày ...
        if (Strings.isNullOrEmpty(createOrUpdateLicenseDto.getImExportDateAndNumberOfTimes())) {
            DateTimeFormatter dateTimeFormatter = DateTimeUtil.getDateTimeFormatterFactory()
                .createDateTimeFormatter(DateTimeUtil.NGAYTHANGNAM_FORMATTER, DateTimeUtil.VIETNAM_TIMEZONE);
            if (createOrUpdateLicenseDto.getImExportNumberOfTimes() != null) {
                oldLicense.setImExportDateAndNumberOfTimes(
                    String.format(
                        "từ ngày %s đến ngày %s với số lần là %s lần",
                        dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportStartDate()),
                        dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportEndDate()),
                        createOrUpdateLicenseDto.getImExportNumberOfTimes()
                    )
                );
            } else {
                oldLicense.setImExportDateAndNumberOfTimes("Theo yêu cầu của công ty");
            }
        } else {
            oldLicense.setImExportDateAndNumberOfTimes(createOrUpdateLicenseDto.getImExportDateAndNumberOfTimes());
        }

        oldLicense.setExpiryDate(createOrUpdateLicenseDto.getExpiryDate());
        oldLicense.setIssuedByName(currentUser.getOrganizationName());
        oldLicense.setIssuedBy(currentUser);
        oldLicense.setSignName(currentUser.getFullName());
        oldLicense.setModifiedDate(Instant.now());
        oldLicense.setModified(currentUser);
        oldLicense.setModifiedName(currentUser.getFullName());
        oldLicense.setIdInFileServer(oldLicense.getIdInFileServer());

        // Bỏ thông tin cửa khẩu và tiền chất trên giấy phép để lưu riêng
        oldLicense.setBorderGateLists(new HashSet<>());
        oldLicense.setDrugPrecursorLists(new HashSet<>());
        this.licenseRepository.save(oldLicense);

        // thông tin của khẩu \\
        // xóa thông tin của khẩu cũ \\
        if (!oldLicenseBorderGate.isEmpty()) {
            this.licenseBorderGateRepository.deleteAllById(
                    oldLicenseBorderGate.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getBorderGateLists() != null && !createOrUpdateLicenseDto.getBorderGateLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseBorderGate> licenseBorderGateList = createOrUpdateLicenseDto
                .getBorderGateLists()
                .stream()
                .map(licenseBorderGateDto -> {
                    LicenseBorderGate licenseBorderGate = this.licenseBorderGateMapper.toEntity(licenseBorderGateDto);
                    licenseBorderGate.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseBorderGate.setLicenses(oldLicense);
                    licenseBorderGate.setId(null);
                    return licenseBorderGate;
                })
                .collect(Collectors.toList());
            this.licenseBorderGateRepository.saveAll(licenseBorderGateList);
        }

        // thông tin tiền chất \\
        // xóa thông tin tiền chất cũ \\
        if (!oldLicenseDrugPrecursor.isEmpty()) {
            this.licenseDrugPrecursorRepository.deleteAllById(
                    oldLicenseDrugPrecursor.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getDrugPrecursorLists() != null && !createOrUpdateLicenseDto.getDrugPrecursorLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseDrugPrecursor> drugPrecursorList = createOrUpdateLicenseDto
                .getDrugPrecursorLists()
                .stream()
                .map(ele -> {
                    LicenseDrugPrecursor licenseDrugPrecursor = this.licenseDrugPrecursorMapper.toEntity(ele);
                    licenseDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseDrugPrecursor.setLicense(oldLicense);
                    licenseDrugPrecursor.setId(null);
                    return licenseDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.licenseDrugPrecursorRepository.saveAll(drugPrecursorList);
        }
    }

    @Override
    @Transactional
    public void updateLicenseByEditLicenseProcess(CreateOrUpdateLicenseDto createOrUpdateLicenseDto, User currentUser) {
        log.debug("update(createOrUpdateLicenseDto: {}): ", createOrUpdateLicenseDto);

        // lấy thông tin cũ trong DB để ghi lịch sử
        License oldLicense =
            this.licenseRepository.findById(createOrUpdateLicenseDto.getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST + " " + License.class.getName()
                        )
                );
        List<LicenseDrugPrecursorDTO> oldLicenseDrugPrecursor =
            this.licenseDrugPrecursorMapper.toDto(this.licenseDrugPrecursorRepository.findAllByLicense_Id(oldLicense.getId()));
        List<LicenseBorderGateDTO> oldLicenseBorderGate =
            this.licenseBorderGateMapper.toDto(this.licenseBorderGateRepository.findAllByLicenses_Id(oldLicense.getId()));
        CreateOrUpdateLicenseDto oldLicenseFullData = this.licenseCustomMapper.toDto(oldLicense);
        oldLicenseFullData.setBorderGateLists(
            oldLicenseBorderGate.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        oldLicenseFullData.setDrugPrecursorLists(
            oldLicenseDrugPrecursor.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );

        String oldInfo = "{}";
        try {
            oldInfo = this.objectMapper.writeValueAsString(oldLicenseFullData);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        String newInfo = "{}";
        try {
            newInfo = this.objectMapper.writeValueAsString(createOrUpdateLicenseDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        LicenseHistory licenseHistory = new LicenseHistory();
        licenseHistory.setOldInfo(oldInfo);
        licenseHistory.setNewInfo(newInfo);
        licenseHistory.setLicense(oldLicense);
        licenseHistory.setAction("Điều Chỉnh Giấy Phép");
        licenseHistory.setTitle("Điều Chỉnh Giấy Phép");
        // todo code compare
        licenseHistory.setChangeInfo(this.licenseCustomService.diffLicense(createOrUpdateLicenseDto, oldLicenseFullData).toString());
        // end todo code compare
        licenseHistory.setActionTime(Instant.now());
        licenseHistory.setContent(createOrUpdateLicenseDto.getReasonEdit());

        this.licenseHistoryRepository.save(licenseHistory);

        // cập nhật dữ liệu mới \\
        // chỉ update những thông tin sau: expiryDate, purpose, transportationInfo, imExportStartDate, imExportEndDate, imExportNumberOfTimes, imExportDateAndNumberOfTimes, borderGateLists, drugPrecursorLists
        oldLicense.setExpiryDate(createOrUpdateLicenseDto.getExpiryDate());
        oldLicense.setPurpose(createOrUpdateLicenseDto.getPurpose());
        oldLicense.setTransportationInfo(createOrUpdateLicenseDto.getTransportationInfo());
        oldLicense.setImExportStartDate(createOrUpdateLicenseDto.getImExportStartDate());
        oldLicense.setImExportEndDate(createOrUpdateLicenseDto.getImExportEndDate());
        oldLicense.setImExportNumberOfTimes(createOrUpdateLicenseDto.getImExportNumberOfTimes());
        // tạo string: Nhập/Xuất khẩu từ ngày ... đến ngày ...
        if (Strings.isNullOrEmpty(createOrUpdateLicenseDto.getImExportDateAndNumberOfTimes())) {
            DateTimeFormatter dateTimeFormatter = DateTimeUtil.getDateTimeFormatterFactory()
                .createDateTimeFormatter(DateTimeUtil.NGAYTHANGNAM_FORMATTER, DateTimeUtil.VIETNAM_TIMEZONE);
            if (createOrUpdateLicenseDto.getImExportNumberOfTimes() != null) {
                oldLicense.setImExportDateAndNumberOfTimes(
                    String.format(
                        "từ ngày %s đến ngày %s với số lần là %s lần",
                        dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportStartDate()),
                        dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportEndDate()),
                        createOrUpdateLicenseDto.getImExportNumberOfTimes()
                    )
                );
            } else {
                oldLicense.setImExportDateAndNumberOfTimes("Theo yêu cầu của công ty");
            }
        } else {
            oldLicense.setImExportDateAndNumberOfTimes(createOrUpdateLicenseDto.getImExportDateAndNumberOfTimes());
        }

        oldLicense.setIssuedByName(currentUser.getOrganizationName());
        oldLicense.setIssuedBy(currentUser);
        oldLicense.setModifiedDate(Instant.now());
        oldLicense.setModified(currentUser);
        oldLicense.setModifiedName(currentUser.getFullName());
        oldLicense.setIdInFileServer(oldLicense.getIdInFileServer());

        // Bỏ thông tin cửa khẩu và tiền chất trên giấy phép để lưu riêng
        oldLicense.setBorderGateLists(new HashSet<>());
        oldLicense.setDrugPrecursorLists(new HashSet<>());
        this.licenseRepository.save(oldLicense);

        // thông tin của khẩu \\
        // xóa thông tin của khẩu cũ \\
        if (!oldLicenseBorderGate.isEmpty()) {
            this.licenseBorderGateRepository.deleteAllById(
                    oldLicenseBorderGate.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getBorderGateLists() != null && !createOrUpdateLicenseDto.getBorderGateLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseBorderGate> licenseBorderGateList = createOrUpdateLicenseDto
                .getBorderGateLists()
                .stream()
                .map(licenseBorderGateDto -> {
                    LicenseBorderGate licenseBorderGate = this.licenseBorderGateMapper.toEntity(licenseBorderGateDto);
                    licenseBorderGate.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseBorderGate.setLicenses(oldLicense);
                    licenseBorderGate.setId(null);
                    return licenseBorderGate;
                })
                .collect(Collectors.toList());
            this.licenseBorderGateRepository.saveAll(licenseBorderGateList);
        }

        // thông tin tiền chất \\
        // xóa thông tin tiền chất cũ \\
        if (!oldLicenseDrugPrecursor.isEmpty()) {
            this.licenseDrugPrecursorRepository.deleteAllById(
                    oldLicenseDrugPrecursor.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getDrugPrecursorLists() != null && !createOrUpdateLicenseDto.getDrugPrecursorLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseDrugPrecursor> drugPrecursorList = createOrUpdateLicenseDto
                .getDrugPrecursorLists()
                .stream()
                .map(ele -> {
                    LicenseDrugPrecursor licenseDrugPrecursor = this.licenseDrugPrecursorMapper.toEntity(ele);
                    licenseDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseDrugPrecursor.setLicense(oldLicense);
                    licenseDrugPrecursor.setId(null);
                    return licenseDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.licenseDrugPrecursorRepository.saveAll(drugPrecursorList);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateDocumentByEditLicenseProcessCommitNow(Document document, CreateOrUpdateDocumentDto createOrUpdateDocumentDto) {
        //        Document document = this.documentRepository.findById(documentId)
        //            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        document.setPurpose(createOrUpdateDocumentDto.getPurpose());
        document.setImExportStartDate(createOrUpdateDocumentDto.getImExportStartDate());
        document.setImExportEndDate(createOrUpdateDocumentDto.getImExportEndDate());
        document.setImExportNumberOfTimes(createOrUpdateDocumentDto.getImExportNumberOfTimes());

        // Xóa dữ liệu phương tiện cũ
        if (document.getVehicleLists() != null) {
            Set<UUID> docVehicleIdsDelete = document.getVehicleLists().stream().map(DocumentVehicle::getId).collect(Collectors.toSet());
            this.documentVehicleRepository.deleteAllById(docVehicleIdsDelete);
        }

        Set<DocumentVehicle> newVehicleList = createOrUpdateDocumentDto
            .getDocumentVehicleDTOList()
            .stream()
            .map(ele -> {
                DocumentVehicle documentVehicle = this.documentVehicleMapper.toEntity(ele);
                documentVehicle.setId(null);
                documentVehicle.setDocument(document);
                return documentVehicle;
            })
            .collect(Collectors.toSet());

        document.setVehicleLists(newVehicleList);
        this.documentVehicleRepository.saveAll(newVehicleList);

        // thông tin cũ \\
        List<DocumentDrugPrecursorDTO> oldDocumentDrugPrecursorDTOS =
            this.documentDrugPrecursorMapper.toDto(this.documentDrugPrecursorRepository.findAllByDocument_Id(document.getId()));

        //thông tin tiền chất\\
        // xóa thông tin tiền chất\\
        if (!oldDocumentDrugPrecursorDTOS.isEmpty()) {
            this.documentDrugPrecursorRepository.deleteAllById(
                    oldDocumentDrugPrecursorDTOS.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (
            createOrUpdateDocumentDto.getDocumentDrugPrecursorDTOList() != null &&
            !createOrUpdateDocumentDto.getDocumentDrugPrecursorDTOList().isEmpty()
        ) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<DocumentDrugPrecursor> documentDrugPrecursorList = createOrUpdateDocumentDto
                .getDocumentDrugPrecursorDTOList()
                .stream()
                .map(DocumentDrugPrecursorDTO -> {
                    DocumentDrugPrecursor DocumentDrugPrecursor = this.documentDrugPrecursorMapper.toEntity(DocumentDrugPrecursorDTO);
                    DocumentDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    DocumentDrugPrecursor.setDocument(document);
                    DocumentDrugPrecursor.setId(null);
                    return DocumentDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.documentDrugPrecursorRepository.saveAll(documentDrugPrecursorList);
        }

        // Lưu lại document
        this.documentRepository.save(document);
    }

    @Override
    @Transactional
    public void updateDocumentByEditLicenseProcess(UUID documentId, CreateOrUpdateDocumentDto createOrUpdateDocumentDto) {
        Document document =
            this.documentRepository.findById(documentId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        document.setPurpose(createOrUpdateDocumentDto.getPurpose());
        document.setImExportStartDate(createOrUpdateDocumentDto.getImExportStartDate());
        document.setImExportEndDate(createOrUpdateDocumentDto.getImExportEndDate());
        document.setImExportNumberOfTimes(createOrUpdateDocumentDto.getImExportNumberOfTimes());

        // Xóa dữ liệu phương tiện cũ
        if (document.getVehicleLists() != null) {
            Set<UUID> docVehicleIdsDelete = document.getVehicleLists().stream().map(DocumentVehicle::getId).collect(Collectors.toSet());
            this.documentVehicleRepository.deleteAllById(docVehicleIdsDelete);
        }

        Set<DocumentVehicle> newVehicleList = createOrUpdateDocumentDto
            .getDocumentVehicleDTOList()
            .stream()
            .map(ele -> {
                DocumentVehicle documentVehicle = this.documentVehicleMapper.toEntity(ele);
                documentVehicle.setId(null);
                documentVehicle.setDocument(document);
                return documentVehicle;
            })
            .collect(Collectors.toSet());

        document.setVehicleLists(newVehicleList);
        this.documentVehicleRepository.saveAll(newVehicleList);

        // thông tin cũ \\
        List<DocumentDrugPrecursorDTO> oldDocumentDrugPrecursorDTOS =
            this.documentDrugPrecursorMapper.toDto(this.documentDrugPrecursorRepository.findAllByDocument_Id(document.getId()));

        //thông tin tiền chất\\
        // xóa thông tin tiền chất\\
        if (!oldDocumentDrugPrecursorDTOS.isEmpty()) {
            this.documentDrugPrecursorRepository.deleteAllById(
                    oldDocumentDrugPrecursorDTOS.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (
            createOrUpdateDocumentDto.getDocumentDrugPrecursorDTOList() != null &&
            !createOrUpdateDocumentDto.getDocumentDrugPrecursorDTOList().isEmpty()
        ) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<DocumentDrugPrecursor> documentDrugPrecursorList = createOrUpdateDocumentDto
                .getDocumentDrugPrecursorDTOList()
                .stream()
                .map(DocumentDrugPrecursorDTO -> {
                    DocumentDrugPrecursor DocumentDrugPrecursor = this.documentDrugPrecursorMapper.toEntity(DocumentDrugPrecursorDTO);
                    DocumentDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    DocumentDrugPrecursor.setDocument(document);
                    DocumentDrugPrecursor.setId(null);
                    return DocumentDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.documentDrugPrecursorRepository.saveAll(documentDrugPrecursorList);
        }

        // Lưu lại document
        this.documentRepository.save(document);
    }

    // update thong tin license vaf docuemnt theo yêu cầu đièu chỉnh giấy phép
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateDataByRequestEditLicense(RequestEditLicense requestEditLicense, User currentUser) throws JsonProcessingException {
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto =
            this.objectMapper.readValue(requestEditLicense.getDocDataEdit(), CreateOrUpdateLicenseDto.class);
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto =
            this.objectMapper.readValue(requestEditLicense.getDocumentDataEdit(), CreateOrUpdateDocumentDto.class);

        // cập nhật thông tin giấy phép

        // lấy thông tin giấy phép cũ đ ghi lịch sử \\
        License oldLicense =
            this.licenseRepository.findById(createOrUpdateLicenseDto.getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        List<LicenseDrugPrecursorDTO> oldLicenseDrugPrecursor =
            this.licenseDrugPrecursorMapper.toDto(this.licenseDrugPrecursorRepository.findAllByLicense_Id(oldLicense.getId()));
        List<LicenseBorderGateDTO> oldLicenseBorderGate =
            this.licenseBorderGateMapper.toDto(this.licenseBorderGateRepository.findAllByLicenses_Id(oldLicense.getId()));
        CreateOrUpdateLicenseDto oldLicenseFullData = this.licenseCustomMapper.toDto(oldLicense);
        oldLicenseFullData.setBorderGateLists(
            oldLicenseBorderGate.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        oldLicenseFullData.setDrugPrecursorLists(
            oldLicenseDrugPrecursor.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        String oldInfo = "{}";
        try {
            oldInfo = this.objectMapper.writeValueAsString(oldLicenseFullData);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }

        String newInfo = "{}";
        try {
            newInfo = this.objectMapper.writeValueAsString(createOrUpdateLicenseDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        LicenseHistory licenseHistory = new LicenseHistory();
        licenseHistory.setOldInfo(oldInfo);
        licenseHistory.setNewInfo(newInfo);
        licenseHistory.setLicense(oldLicense);
        licenseHistory.setAction("Điều Chỉnh Giấy Phép");
        licenseHistory.setTitle("Điều Chỉnh Giấy Phép");
        licenseHistory.setChangeInfo(this.licenseCustomService.diffLicense(createOrUpdateLicenseDto, oldLicenseFullData).toString());
        licenseHistory.setActionTime(Instant.now());
        licenseHistory.content(createOrUpdateLicenseDto.getReasonEdit());

        this.licenseHistoryRepository.save(licenseHistory);

        // update dữ liệu mới \\
        // chỉ update những thông tin sau: expiryDate, purpose, transportationInfo, imExportStartDate, imExportEndDate, imExportNumberOfTimes, imExportDateAndNumberOfTimes, borderGateLists, drugPrecursorLists
        oldLicense.setExpiryDate(createOrUpdateLicenseDto.getExpiryDate());
        oldLicense.setPurpose(createOrUpdateLicenseDto.getPurpose());
        oldLicense.setTransportationInfo(createOrUpdateLicenseDto.getTransportationInfo());
        oldLicense.setImExportStartDate(createOrUpdateLicenseDto.getImExportStartDate());
        oldLicense.setImExportEndDate(createOrUpdateLicenseDto.getImExportEndDate());
        oldLicense.setImExportNumberOfTimes(createOrUpdateLicenseDto.getImExportNumberOfTimes());
        // tạo string: Nhập/Xuất khẩu từ ngày ... đến ngày ...
        if (Strings.isNullOrEmpty(createOrUpdateLicenseDto.getImExportDateAndNumberOfTimes())) {
            DateTimeFormatter dateTimeFormatter = DateTimeUtil.getDateTimeFormatterFactory()
                .createDateTimeFormatter(DateTimeUtil.NGAYTHANGNAM_FORMATTER, DateTimeUtil.VIETNAM_TIMEZONE);
            if (createOrUpdateLicenseDto.getImExportNumberOfTimes() != null) {
                oldLicense.setImExportDateAndNumberOfTimes(
                    String.format(
                        "từ ngày %s đến ngày %s với số lần là %s lần",
                        dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportStartDate()),
                        dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportEndDate()),
                        createOrUpdateLicenseDto.getImExportNumberOfTimes()
                    )
                );
            } else {
                oldLicense.setImExportDateAndNumberOfTimes("Theo yêu cầu của công ty");
            }
        } else {
            oldLicense.setImExportDateAndNumberOfTimes(createOrUpdateLicenseDto.getImExportDateAndNumberOfTimes());
        }

        oldLicense.setIssuedByName(currentUser.getOrganizationName());
        oldLicense.setSignName(currentUser.getFullName());
        oldLicense.setIssuedBy(currentUser);
        oldLicense.setModifiedDate(Instant.now());
        oldLicense.setModified(currentUser);
        oldLicense.setModifiedName(currentUser.getFullName());
        oldLicense.setIdInFileServer(oldLicense.getIdInFileServer());

        // Bỏ thông tin cửa khẩu và tiền chất trên giấy phép để lưu riêng
        oldLicense.setBorderGateLists(new HashSet<>());
        oldLicense.setDrugPrecursorLists(new HashSet<>());
        this.licenseRepository.save(oldLicense);

        //  lưu thông tin của khẩu và tiền chát của giấy phép \\
        // xóa thông của khẩu cũ tin cũ \\
        if (!oldLicenseBorderGate.isEmpty()) {
            this.licenseBorderGateRepository.deleteAllById(
                    oldLicenseBorderGate.stream().map(LicenseBorderGateDTO::getId).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getBorderGateLists() != null && !createOrUpdateLicenseDto.getBorderGateLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseBorderGate> licenseBorderGateList = createOrUpdateLicenseDto
                .getBorderGateLists()
                .stream()
                .map(licenseBorderGateDto -> {
                    LicenseBorderGate licenseBorderGate = this.licenseBorderGateMapper.toEntity(licenseBorderGateDto);
                    licenseBorderGate.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseBorderGate.setLicenses(oldLicense);
                    licenseBorderGate.setId(null);
                    return licenseBorderGate;
                })
                .collect(Collectors.toList());
            this.licenseBorderGateRepository.saveAll(licenseBorderGateList);
        }
        // xóa thông tin tiền chất cũ \\
        if (!oldLicenseDrugPrecursor.isEmpty()) {
            this.licenseDrugPrecursorRepository.deleteAllById(
                    oldLicenseDrugPrecursor.stream().map(LicenseDrugPrecursorDTO::getId).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getDrugPrecursorLists() != null && !createOrUpdateLicenseDto.getDrugPrecursorLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseDrugPrecursor> drugPrecursorList = createOrUpdateLicenseDto
                .getDrugPrecursorLists()
                .stream()
                .map(ele -> {
                    LicenseDrugPrecursor licenseDrugPrecursor = this.licenseDrugPrecursorMapper.toEntity(ele);
                    licenseDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseDrugPrecursor.setLicense(oldLicense);
                    licenseDrugPrecursor.setId(null);

                    // tính lại min và max của hàm lượng
                    try {
                        String[] hamluongTienChats = licenseDrugPrecursor.getConcentration().split("-");
                        licenseDrugPrecursor.setConcentrationMin(Double.valueOf(hamluongTienChats[0]));
                        if (hamluongTienChats.length < 2) {
                            licenseDrugPrecursor.setConcentrationMax(Double.valueOf(hamluongTienChats[0]));
                        } else {
                            licenseDrugPrecursor.setConcentrationMax(Double.valueOf(hamluongTienChats[1]));
                        }
                    } catch (Exception ex) {
                        log.error("Sai thông tin hàm lượng tiền chất!");
                        log.error(ex.getMessage(), ex);
                        throw new RuntimeException("Sai thông tin hàm lượng tiền chất!");
                    }

                    return licenseDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.licenseDrugPrecursorRepository.saveAll(drugPrecursorList);
        }

        // lưu thông tin hồ sơ \\
        Document document = documentRepository
            .findById(createOrUpdateDocumentDto.getId() != null ? createOrUpdateDocumentDto.getId() : oldLicense.getDocument().getId())
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        // lấy thông phương tiên, của khẩu, tiền chát cũ \\
        Set<UUID> oldVehicleIds =
            this.documentVehicleRepository.findAllByDocument_Id(createOrUpdateDocumentDto.getId())
                .stream()
                .map(DocumentVehicle::getId)
                .collect(Collectors.toSet());
        Set<UUID> oldBorderGateIds =
            this.documentBorderGateRepository.findAllByDocument_Id(createOrUpdateDocumentDto.getId())
                .stream()
                .map(DocumentBorderGate::getId)
                .collect(Collectors.toSet());
        Set<UUID> oldDrugPrecursorIds =
            this.documentDrugPrecursorRepository.findAllByDocument_Id(createOrUpdateDocumentDto.getId())
                .stream()
                .map(DocumentDrugPrecursor::getId)
                .collect(Collectors.toSet());

        document.setPurpose(createOrUpdateDocumentDto.getPurpose());
        document.setImExportStartDate(createOrUpdateDocumentDto.getImExportStartDate());
        document.setImExportEndDate(createOrUpdateDocumentDto.getImExportEndDate());
        document.setImExportNumberOfTimes(createOrUpdateDocumentDto.getImExportNumberOfTimes());

        // bỏ thông tin tiền chất,phương tiện, của khẩu để lưu riêng
        document.setBorderGateLists(new HashSet<>());
        document.setVehicleLists(new HashSet<>());
        document.setDrugPrecursorLists(new HashSet<>());
        this.documentRepository.save(document);

        // lưu thông tin tiền chất, phương tiện, cửa khẩu \\
        // xóa thông tin phươgn tiện cũ \\
        if (!oldVehicleIds.isEmpty()) {
            this.documentVehicleRepository.deleteAllById(oldVehicleIds);
        }
        if (
            createOrUpdateDocumentDto.getDocumentVehicleDTOList() != null &&
            !createOrUpdateDocumentDto.getDocumentVehicleDTOList().isEmpty()
        ) {
            Set<DocumentVehicle> newVehicleList = createOrUpdateDocumentDto
                .getDocumentVehicleDTOList()
                .stream()
                .map(ele -> {
                    DocumentVehicle documentVehicle = this.documentVehicleMapper.toEntity(ele);
                    documentVehicle.setId(null);
                    documentVehicle.setDocument(document);
                    return documentVehicle;
                })
                .collect(Collectors.toSet());
            this.documentVehicleRepository.saveAll(newVehicleList);
        }
        // xóa thông tin cửa khẩu cũ \\
        if (!oldBorderGateIds.isEmpty()) {
            this.documentBorderGateRepository.deleteAllById(oldBorderGateIds);
        }
        if (createOrUpdateLicenseDto.getBorderGateLists() != null && !createOrUpdateLicenseDto.getBorderGateLists().isEmpty()) {
            Set<DocumentBorderGate> newBorderGateList = createOrUpdateLicenseDto
                .getBorderGateLists()
                .stream()
                .map(ele -> {
                    DocumentBorderGate borderGate = new DocumentBorderGate();
                    BeanUtils.copyProperties(ele, borderGate, DocumentBorderGate_.ID, DocumentBorderGate_.DOCUMENT);
                    borderGate.setId(null);
                    borderGate.setDocument(document);
                    return borderGate;
                })
                .collect(Collectors.toSet());
            this.documentBorderGateRepository.saveAll(newBorderGateList);
        }
        // xóa thông tin tiền chát cũ \\
        if (!oldDrugPrecursorIds.isEmpty()) {
            this.documentDrugPrecursorRepository.deleteAllById(oldDrugPrecursorIds);
        }
        if (
            createOrUpdateDocumentDto.getDocumentDrugPrecursorDTOList() != null &&
            !createOrUpdateDocumentDto.getDocumentDrugPrecursorDTOList().isEmpty()
        ) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<DocumentDrugPrecursor> documentDrugPrecursorList = createOrUpdateDocumentDto
                .getDocumentDrugPrecursorDTOList()
                .stream()
                .map(DocumentDrugPrecursorDTO -> {
                    DocumentDrugPrecursor DocumentDrugPrecursor = this.documentDrugPrecursorMapper.toEntity(DocumentDrugPrecursorDTO);
                    DocumentDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    DocumentDrugPrecursor.setDocument(document);
                    DocumentDrugPrecursor.setId(null);
                    return DocumentDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.documentDrugPrecursorRepository.saveAll(documentDrugPrecursorList);
        }
    }

    // DuowwngTora cần tối ưu lại \\
    @Override
    @Transactional
    public boolean updateRequestEditLicense(
        UUID requestEditLicenseId,
        User currentUser,
        boolean isFinalStep,
        String reason,
        Instant activeTimeOfStep
    ) {
        Instant now = Instant.now();

        RequestEditLicense requestEditLicense =
            this.requestEditLicenseRepository.findById(requestEditLicenseId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        if (isFinalStep) requestEditLicense.setStatus(RequestEditStatusEnum.PheDuyet);
        requestEditLicense.setProcessingTimeApprove(now);
        requestEditLicense.setApproveUser(currentUser);
        this.requestEditLicenseRepository.save(requestEditLicense);

        // lưu lịch sử
        EditLicenseProcessHistory editLicenseProcessHistory = EditLicenseProcessHistory.builder()
            .title(this.MAP_ACTION_TITLE.get(ProcessActionDocEnum.APPROVE))
            .content(reason.isBlank() ? this.MAP_ACTION_TITLE.get(ProcessActionDocEnum.APPROVE) : reason)
            .reason(reason)
            .action(ProcessActionDocEnum.APPROVE.name())
            .isSuccess(true)
            .startProcessingTime(activeTimeOfStep)
            .processingTime(now)
            .requestEditLicense(requestEditLicense)
            .processor(currentUser)
            .build();
        editLicenseProcessHistory.setSttStep(this.maxSttStepToEdit(requestEditLicense));

        // Tính toán và thiết lập totalTimeProcess nếu activeTimeOfStep và processingTime không null
        if (activeTimeOfStep != null) {
            double totalTimeHours = ((double) (now.getEpochSecond() - activeTimeOfStep.getEpochSecond())) / 60 / 60;
            editLicenseProcessHistory.setTotalTimeProcess(totalTimeHours);
        }
        this.editLicenseProcessHistoryRepository.save(editLicenseProcessHistory);

        return true;
    }

    // thêm User vào danh sách người đã từng xử lý của hồ sơ
    @Override
    @Transactional
    public void addUserInDocument(Document document, User user) {
        // nếu chưa có danh sách user đã từng xử lý hồ sơ thì thêm mới vào
        if (!this.userInDocumentRepository.existsByDocumentIdAndUserId(document.getId(), user.getId())) {
            Document documentRef = new Document();
            documentRef.setId(document.getId());
            User userRef = new User();
            userRef.setId(user.getId());

            UserInDocument userInDocument = new UserInDocument();
            userInDocument.setDocumentCode(document.getCode());
            userInDocument.setDocumentNswCode(document.getNswCode());
            userInDocument.setDocument(documentRef);
            userInDocument.setUser(userRef);
            userInDocument.setUserCode(user.getUserName());
            userInDocument.setUserFullName(user.getFullName());
            userInDocument.setJoinTime(Instant.now());
            this.userInDocumentRepository.save(userInDocument);
        }
    }

    // thêm hoặc cập nhật vào nội dung hồ sơ
    @Transactional
    public void addOrUpdateDocumentContent(Document document, List<StepDoc> stepDocList, StepDoc processingStepDoc, User nextUser)
        throws FileNotFoundException, Docx4JException {
        log.debug("addOrUpdateDocumentContent(document: {}): ", document);
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

        if (nextStepDoc != null && Boolean.TRUE.equals(nextStepDoc.getIsSignatureDoc())) {
            License license = this.licenseRepository.findByDocument_Id(document.getId()).orElse(null);
            log.debug("addOrUpdateDocumentContent(license: {}): ", license);
            if (license != null) {
                FileCustomDto fileCustomDto = licenseCustomService.createPdfFile(license, nextUser, false);
                byte[] filePdfContent = fileCustomDto.getBytes();
                String base64 = Base64.getEncoder().encodeToString(filePdfContent);

                DocumentContent documentContent = documentContentRepository.findByDocument_Id(document.getId());

                if (documentContent == null) {
                    documentContent = new DocumentContent();
                    documentContent.setDocument(document);
                }

                documentContent.setBase64Content(base64);
                documentContentRepository.save(documentContent);

                // xóa sự thay đổi khi findin user vào license
                this.entityManager.detach(license);
            }
        }
    }

    @Transactional
    public void addOrUpdateEditDocumentContent(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User nextUser,
        License license
    ) throws FileNotFoundException, Docx4JException {
        if (processingStepDoc == null) throw new RuntimeException(
            AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND
        );

        int nextSttStepDoc = processingStepDoc.getSttInProcess() + 1;
        StepDoc nextStepDoc = stepDocList.stream().filter(ele -> ele.getSttInProcess() == nextSttStepDoc).findFirst().orElse(null);

        if (nextStepDoc != null && Boolean.TRUE.equals(nextStepDoc.getIsApproveDoc())) {
            FileCustomDto fileCustomDto = licenseCustomService.createPdfFile(license, document, nextUser, false);
            byte[] filePdfContent = fileCustomDto.getBytes();
            String base64 = Base64.getEncoder().encodeToString(filePdfContent);

            DocumentContent documentContent = documentContentRepository.findByDocument_Id(document.getId());

            if (documentContent == null) {
                documentContent = new DocumentContent();
                documentContent.setDocument(document);
            }

            documentContent.setBase64Content(base64);
            documentContentRepository.save(documentContent);

            // xóa sự thay đổi khi findin user vào license
            this.entityManager.detach(license);
        }
    }

    @Transactional
    public void backUpDocumentContent(Document document, User nextUser, License license) throws FileNotFoundException, Docx4JException {
        FileCustomDto fileCustomDto = licenseCustomService.createPdfFile(license, nextUser, false);
        byte[] filePdfContent = fileCustomDto.getBytes();
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);

        DocumentContent documentContent = documentContentRepository.findByDocument_Id(document.getId());

        if (documentContent == null) {
            documentContent = new DocumentContent();
            documentContent.setDocument(document);
        }

        documentContent.setBase64Content(base64);
        documentContentRepository.save(documentContent);
    }

    @Transactional
    public void fristDocumentContent(Document document, User nextUser, License license) throws FileNotFoundException, Docx4JException {
        FileCustomDto fileCustomDto = licenseCustomService.createPdfFile(license, document, nextUser, false);
        byte[] filePdfContent = fileCustomDto.getBytes();
        String base64 = Base64.getEncoder().encodeToString(filePdfContent);

        DocumentContent documentContent = documentContentRepository.findByDocument_Id(document.getId());

        if (documentContent == null) {
            documentContent = new DocumentContent();
            documentContent.setDocument(document);
        }

        documentContent.setBase64Content(base64);
        documentContentRepository.save(documentContent);
    }

    @Override
    public void runAsync(Runnable task) {
        executor.submit(task);
    }

    /**
     * nhập nhật lại thông tin trên trạng thái bước xử lý của hồ sơ StepStatus, StepStatusName, OldStepStatusId)
     * @param document          : dữ liệu  hồ sơ càn cập nhập
     * @param flagButtonName    : trên cờ tương ứng (vd: isAcceptDoc | gửi yêu cầu điều chỉnh kết quả sẽ là : "Yêu Cầu Điều Chỉnh Kết Quả" | gửi yêu cầu thu hồi kết quả sẽ là: "Yêu Cầu Thu Hồi Kết Quả")
     */
    private final String SEND_REQUEST_EDIT_LICENSE = "__Yêu Cầu Điều Chỉnh Kết Quả__"; // gửi yêu cầu điều chỉnh kết quả
    private final String SEND_REQUEST_RETRIEVE_LICENSE = "__Yêu Cầu Thu Hồi Kết Quả__"; // gửi yêu cầu thu hồi kết quả
    public static final String CHO_XU_LY = "__Chờ Tiếp Nhận__"; // trạng thái mặc định khi doanh nghiệp gửi hồ sơ mới đến

    @NonFinal
    private Map<String, Field> MAP_FIELDNAME_FIELD_OFDOCUMENT = new HashMap<>();

    private void setStatusStepNameOfDocument(Document document, StepDoc currentStepDoc, String flagButtonName) {
        if (document != null) {
            if (MAP_FIELDNAME_FIELD_OFDOCUMENT != null && MAP_FIELDNAME_FIELD_OFDOCUMENT.isEmpty()) {
                this.MAP_FIELDNAME_FIELD_OFDOCUMENT = Arrays.stream(StepDoc.class.getDeclaredFields()).collect(
                    Collectors.toMap(Field::getName, ele -> ele)
                );
            }

            StepStatus stepStatus = document.getStepStatus();
            if (this.SEND_REQUEST_EDIT_LICENSE.equals(flagButtonName)) {
                document.setOldStepStatusId(stepStatus != null ? stepStatus.getId() : null);
                //                document.setStepStatusName(this.SEND_REQUEST_EDIT_LICENSE);
                ProcessDoc editLicenseProcess = processDocRepository.findById(document.getEditLicenseProcess().getId()).orElseThrow();
                if (editLicenseProcess.getInitStepStatus() != null) {
                    StepStatus editLicenseStepStatus =
                        this.stepStatusRepository.findById(editLicenseProcess.getInitStepStatus().getId()).orElse(null);
                    if (editLicenseStepStatus != null) {
                        document.setStepStatus(editLicenseStepStatus);
                        document.setStepStatusName(editLicenseStepStatus.getName());
                    }
                }
            } else if (this.SEND_REQUEST_RETRIEVE_LICENSE.equals(flagButtonName)) {
                document.setOldStepStatusId(stepStatus != null ? stepStatus.getId() : null);
                //                document.setStepStatusName(this.SEND_REQUEST_RETRIEVE_LICENSE);
                ProcessDoc retrieveLicenseProcess = processDocRepository
                    .findById(document.getRetrieveLicenseProcess().getId())
                    .orElseThrow();
                if (retrieveLicenseProcess.getInitStepStatus() != null) {
                    StepStatus retrieveLicenseStepStatus =
                        this.stepStatusRepository.findById(retrieveLicenseProcess.getInitStepStatus().getId()).orElse(null);
                    if (retrieveLicenseStepStatus != null) {
                        document.setStepStatus(retrieveLicenseStepStatus);
                        document.setStepStatusName(retrieveLicenseStepStatus.getName());
                    }
                }
            } else {
                if (currentStepDoc != null) {
                    String statusIdFlagButtonField = flagButtonName.replaceFirst("is", "statusId");
                    if (this.MAP_FIELDNAME_FIELD_OFDOCUMENT.containsKey(statusIdFlagButtonField)) {
                        Field field = this.MAP_FIELDNAME_FIELD_OFDOCUMENT.get(statusIdFlagButtonField);
                        if (field != null) {
                            field.setAccessible(true);
                            try {
                                Object stepStatusObject = field.get(currentStepDoc);
                                UUID stepStatusId = stepStatusObject != null ? (UUID) stepStatusObject : null;
                                if (stepStatusId != null) {
                                    // 202409091515: DuowngTora: bỏ để chỉ khi chuyển luồng mới lưu lại trạng thái cũ (phục vụ chuyển trạng thái khi luồng phụ kết thúc)
                                    //                                    document.setOldStepStatusId(stepStatus != null ? stepStatus.getId() : null);
                                    // 202410011715: DuowngTora: Th BCT yêu cầu sửa đổi bổ sung cũng cần lưu lại trạng thái cũ để có thể chuyển về khi DN bổ sung
                                    if (StepDoc_.IS_REQUEST_EDIT_NSW_DOC.equals(flagButtonName)) {
                                        document.setOldStepStatusId(stepStatus != null ? stepStatus.getId() : null);
                                    }

                                    StepStatus newStepStatus = this.stepStatusRepository.findById(stepStatusId).orElse(null);
                                    if (newStepStatus != null) {
                                        document.setStepStatus(newStepStatus);
                                        document.setStepStatusName(newStepStatus.getName());
                                    }
                                }
                            } catch (IllegalAccessException ex) {
                                log.error(ex.getMessage(), ex);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     *  hàm thực hiện update thông tin bước quy trình và người đang xử lý hồ sơ
     * @param document  : thông tin hồ sơ cần update
     * @param stepDoc   : thông tin bước đang xử lý của hồ sơ
     * @param user      : thông tin người đang xử lý của hồ sơ
     * @param isChangeProcess: cờ đánh dấu là có chuyển quy trình
     */
    @Transactional(readOnly = true)
    public void setProcessingStepDocAndUser(Document document, StepDoc stepDoc, User user, boolean isChangeProcess) {
        if (document != null) {
            if (stepDoc == null) {
                if (isChangeProcess) { // nếu không còn bước đang xử lý và có cờ isBackToProcess(chuyển quy trình) -> lấy lại thông tin cũ
                    StepDoc processingStepDoc = document.getOldStepDocId() == null
                        ? null
                        : this.stepDocRepository.findById(document.getOldStepDocId()).orElse(null);
                    if (processingStepDoc != null) {
                        document.setProcessingStepDocId(processingStepDoc.getId());
                        document.setProcessingStepDocName(processingStepDoc.getName());
                        if (!processingStepDoc.getUserInStepDocs().isEmpty()) {
                            User processer = processingStepDoc.getUserInStepDocs().stream().findFirst().orElseThrow();
                            document.setProcesserId(processer.getId());
                            document.setProcesserName(processer.getFullName());
                        }
                    } else {
                        document.setProcessingStepDocId(null);
                        document.setProcessingStepDocName(null);
                        document.setProcesserId(null);
                        document.setProcesserName(null);
                    }
                } else {
                    document.setProcessingStepDocId(null);
                    document.setProcessingStepDocName(null);
                    if (user != null) {
                        document.setProcesserId(user.getId());
                        document.setProcesserName(user.getFullName());
                    } else {
                        document.setProcesserId(null);
                        document.setProcesserName(null);
                    }
                }
            } else {
                if (isChangeProcess) { // nếu isBackToProcess(chuyển quy trình)
                    document.setOldStepDocId(document.getProcessingStepDocId());
                }

                document.setProcessingStepDocId(stepDoc.getId());
                document.setProcessingStepDocName(stepDoc.getName());

                if (user != null) {
                    document.setProcesserId(user.getId());
                    document.setProcesserName(user.getFullName());
                } else {
                    document.setProcesserId(null);
                    document.setProcesserName(null);
                }
            }
        }
    }

    public FileDataResponse uploadFileData(Document document, String dataBase64, String fileName) {
        try {
            return this.fileServerUtil.uploadFile(
                    FileDataDTO.builder()
                        .nswCode(document.getNswCode())
                        .base64Data(dataBase64)
                        .documentType(document.getDocumentTypeCode())
                        .fileName(fileName)
                        .build()
                );
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file to file server!");
        }
    }

    public FileDataResponse uploadFileDataCapPhep(Document document, String dataBase64, String fileName) {
        try {
            return this.fileServerUtil.uploadFile(
                    FileDataDTO.builder()
                        .nswCode(document.getNswCode())
                        .base64Data(dataBase64)
                        .documentType(document.getDocumentTypeCode())
                        .fileName(fileName)
                        .isExportToWord(Boolean.TRUE)
                        .build()
                );
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file to file server!");
        }
    }

    // lấy ra bước gần nhất của người dùng truyền vào
    public Optional<StepDoc> findLastStepByUserAndProcess(UUID processDocId, UUID userId, Integer currentStep) {
        List<StepDoc> steps = stepDocRepository.findLastStepBeforeCurrent(processDocId, userId, currentStep);
        return steps.isEmpty() ? Optional.empty() : Optional.of(steps.get(0));
    }

    @Override
    public Optional<StepDoc> findNextStepAfterCurrent(UUID processDocId, UUID userId, Integer currentStep) {
        List<StepDoc> steps = stepDocRepository.findNextStepAfterCurrent(processDocId, userId, currentStep);
        return steps.isEmpty() ? Optional.empty() : Optional.of(steps.get(0));
    }

    @Transactional
    public GiveBackRequest createGiveBackRequest(
        Document document,
        User user,
        String reason,
        Instant sendDate,
        DocumentAttachmentHistory documentAttachmentHistory
    ) {
        GiveBackRequest giveBackRequest = new GiveBackRequest();
        giveBackRequest.setReason(reason);
        giveBackRequest.setSendDate(sendDate);
        giveBackRequest.setSenderName(user.getFullName());
        giveBackRequest.setSenderCode(user.getUserName());
        if (documentAttachmentHistory != null) {
            giveBackRequest.setOriginalFileName(documentAttachmentHistory.getFileName());
            giveBackRequest.setExtension(documentAttachmentHistory.getExtension());
            giveBackRequest.setIdInFileServer(documentAttachmentHistory.getIdInFileServer());
            giveBackRequest.setLink(documentAttachmentHistory.getLink());
        }
        giveBackRequest.setStatus(GiveBackRequestStatusEnum.DaGui);
        giveBackRequest.setDocument(document);
        giveBackRequest.setSender(user);

        giveBackRequestRepository.save(giveBackRequest);

        return giveBackRequest;
    }

    @Transactional
    public GiveBackRequest updateGiveBackRequest(
        GiveBackRequest giveBackRequest,
        User user,
        Instant processDate,
        GiveBackRequestStatusEnum statusGiveback
    ) {
        giveBackRequest.setProcessDate(processDate);
        giveBackRequest.setProcesserName(user.getFullName());
        giveBackRequest.setProcesserCode(user.getUserName());
        giveBackRequest.setProcesser(user);
        giveBackRequest.setStatus(statusGiveback);
        giveBackRequestRepository.save(giveBackRequest);

        return giveBackRequest;
    }

    public void updateActionCompletedForStepsInRange(Integer startStep, Integer endStep) {
        List<StepDoc> stepsInRange = stepDocRepository.findAllInRangeExclusive(startStep, endStep);

        // Kiểm tra nếu không có kết quả thì không cần thực hiện cập nhật
        if (stepsInRange == null || stepsInRange.isEmpty()) {
            return;
        }

        for (StepDoc step : stepsInRange) {
            step.setIsActionCompleted(false);
        }

        stepDocRepository.saveAll(stepsInRange);
    }

    /**
     * Hàm thực hiện lấy thông tin backup của Document và lưu vào trong CreateOrUpdateDocumentDto (backup các trường dữ dữ liệu có trong CreateOrUpdateDocumentDto)
     * @param document  : thông tin docuemtn cần update
     * @return  : CreateOrUpdateDocumentDto chứa thông tin update
     *
     * ps: viết ở 2 chỗ khi sửa cần xem set sửa cả ở trong file ProcessEditLicenseServiceImpl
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
     * ps: viết ở 2 chỗ khi sửa cần xem set sửa cả ở trong file ProcessEditLicenseServiceImpl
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

    private DocumentPaymentHistory createPaymentHistory(
        Document document,
        DocumentPaymentInfo documentPaymentInfo,
        User user,
        String reason,
        boolean isNSW,
        String fileBase64Content,
        String fileNameContent
    ) {
        DocumentPaymentHistory documentPaymentHistory = new DocumentPaymentHistory();
        documentPaymentHistory.setActionName(
            isNSW ? (!Strings.isNullOrEmpty(document.getCompanyName()) ? document.getCompanyName() : "Doanh Nghiệp") : user.getFullName()
        );
        documentPaymentHistory.setReason(reason);
        documentPaymentHistory.setActionTime(Instant.now());
        documentPaymentHistory.setDocumentPaymentInfo(documentPaymentInfo);
        documentPaymentHistory.setIsNSW(isNSW);

        if (!Strings.isNullOrEmpty(fileBase64Content)) {
            FileDataResponse fileResponse;
            fileResponse = this.uploadFileData(document, fileBase64Content, fileNameContent);

            documentPaymentHistory.setIdInFileServer(fileResponse.getId());
            documentPaymentHistory.setFileName(fileNameContent);
            documentPaymentHistory.setExtension(FileNameUtils.getExtension(fileNameContent));
        }

        return this.documentPaymentHistoryRepository.save(documentPaymentHistory);
    }

    /**
     *  hàm thực hiện tính toán thời gian hạn trả kết quả xử lý hồ sơ
     * @param now   : thời gian bắt đầu tính
     * @param documentProcessingTimeNumber  : thời gian được phép xử lý hồ sơ (số ngày tối đa để xử lý hồ sơ)
     * @return      : thời gian hạn trả kết quả
     */
    private Instant calculatorProcessDeadlineTimeOfDocument(Instant now, Double documentProcessingTimeNumber) {
        if (documentProcessingTimeNumber == null || documentProcessingTimeNumber < 0) return null;
        List<String> DAY_WORD_UPPERCASE = this.DAY_WORD.stream().map(ele -> ele.toUpperCase()).collect(Collectors.toList());
        Instant result = now;
        Instant tempTime = now;
        while (documentProcessingTimeNumber > 0) {
            if (documentProcessingTimeNumber < 1) {
                long addMinute = (long) (documentProcessingTimeNumber * 24 * 60);
                tempTime = tempTime.plus(addMinute, ChronoUnit.MINUTES);
            } else {
                tempTime = tempTime.plus(1, ChronoUnit.DAYS);
            }
            String dayString = tempTime.atOffset(ZoneOffset.UTC).getDayOfWeek().name().toUpperCase();
            if (DAY_WORD_UPPERCASE.stream().anyMatch(ele -> ele.equals(dayString))) {
                documentProcessingTimeNumber--;
                result = tempTime;
            }
        }
        return result;
    }
}
