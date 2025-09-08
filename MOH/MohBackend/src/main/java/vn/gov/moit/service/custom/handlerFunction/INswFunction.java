package vn.gov.moit.service.custom.handlerFunction;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.FileNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import javax.print.Doc;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;
import vn.gov.moit.domain.enumeration.StatusSendCVC04Enum;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateDocumentDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;

public interface INswFunction {
    boolean refuseNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean requestEditNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        String action
    );

    boolean remedyRequestNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        Set<UUID> supportDocumentIds,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean receiveNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean licensingNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String licenseSignedBase64,
        String fileBase64Content,
        String fileNameContent
    );

    boolean sendEditLicenseMessageToNSW(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String licenseSignedBase64,
        String fileBase64Content,
        String fileNameContent
    );

    boolean sendRetrieveLicenseMessageToNSW(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean acceptRequestEdit(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    ) throws JsonProcessingException;

    boolean refuseRequestEdit(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestEditDoc requestEditDoc,
        String fileBase64Content,
        String fileNameContent
    );

    boolean assignRequestEdit(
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
    );

    boolean acceptRequestWithDraw(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    );

    boolean refuseRequestWithDraw(
        Document document,
        User user,
        StepDoc processingStepDoc,
        String reason,
        RequestWithdrawDoc requestWithdrawDoc,
        String fileBase64Content,
        String fileNameContent
    );

    boolean requestEditLicenseNswDoc(
        Document document,
        CreateOrUpdateDocumentDto createOrUpdateDocumentDto,
        List<StepDoc> stepDocList,
        User user,
        User nextUser,
        String reason,
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto,
        String fileBase64Content,
        String fileNameContent
    ) throws FileNotFoundException, Docx4JException;

    boolean requestRetrieveLicenseNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean assignRequestWithDraw(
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
    );

    boolean acceptPaymentResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean refusePaymentResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean sendResultNswDoc(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        Set<UUID> supportDocumentIds,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    // nội bộ \\
    boolean refuse(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean giveBack(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean accept(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean appraise(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        boolean isDocPass,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean approveAppraise(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean shareDocument(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        Set<UUID> sharedUserIds,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean assigment(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean signature(
        Document document,
        List<StepDoc> stepDocList,
        User user,
        User nextUser,
        StepDoc processingStepDoc,
        String reason,
        String fileBase64Content,
        String fileNameContent,
        List<FileBase64CustomDto> supportDocumentSignedDataList
    );

    boolean approve(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User user,
        User nextUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean consult(Document document, User user, String reason);

    boolean prepareLicense(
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
    );

    boolean updateResultC04(
        Document document,
        User user,
        StatusSendCVC04Enum statusSendCVC04,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );

    boolean prepareLicenseToEditLicense(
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
    ) throws FileNotFoundException, Docx4JException;
    boolean recallDoc(
        Document document,
        StepDoc processingStepDoc,
        StepDoc assignStepDoc,
        User currentUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );
    boolean giveBackRequest(
        Document document,
        StepDoc processingStepDoc,
        StepDoc lastStepDoc,
        UUID giveBackRequestId,
        GiveBackRequestStatusEnum statusGiveBack,
        User currentUser,
        String reason,
        String fileBase64Content,
        String fileNameContent
    );
    // check \\
    boolean checkPermitProcessStepDoc(User currentUser, Set<User> userInStepDoc);

    boolean isUserInProcessDocUserGroups(User user, ProcessDoc processDoc);

    EditLicenseProcessHistory createEditLicenseHistory(
        RequestEditLicense requestEditLicense,
        User user,
        ProcessActionDocEnum action,
        String reason,
        boolean isSuccess,
        Instant processingTime,
        Instant activeTimeOfStep
    );

    RetrieveLicenseProcessHistory createRetrieveLicenseHistory(
        RequestRetrieveLicense requestRetrieveLicense,
        User user,
        ProcessActionDocEnum action,
        String reason,
        boolean isSuccess,
        Instant processingTime,
        Instant activeTimeOfStep
    );

    RequestRetrieveLicense retrieveLicenseByDocumentAndChoXuLy(UUID documentId);

    RequestEditLicense requestEditLicenseByDocumentAndChoXuLy(UUID documentId);

    Integer maxSttExecutionToEdit(Document document);

    Integer maxSttStepToEdit(RequestEditLicense requestEditLicense);

    Integer maxSttStepToEditPendingLicense(RequestEditLicense requestEditLicense);

    Integer maxSttExecutionToRetrieve(Document document);

    Integer maxSttStepToRetrieve(RequestRetrieveLicense requestRetrieveLicense);

    void updateLicense(CreateOrUpdateLicenseDto initialLicenseData, User currentUser);

    // hàm thực hiện update thông tin license trong luồng điều chỉnh giấy phép (chỉ update thông tin 1 số trường dữ liệu) \\
    void updateLicenseByEditLicenseProcessCommitNow(CreateOrUpdateLicenseDto createOrUpdateLicenseDto, User currentUser);
    void updateLicenseByEditLicenseProcess(CreateOrUpdateLicenseDto createOrUpdateLicenseDto, User currentUser);
    // hàm thực hiện update thông tin document trong luồng điều chỉnh giấy phép (chỉ update thông tin 1 số trường dữ liệu) \\
    void updateDocumentByEditLicenseProcessCommitNow(Document document, CreateOrUpdateDocumentDto createOrUpdateDocumentDto);
    void updateDocumentByEditLicenseProcess(UUID documentId, CreateOrUpdateDocumentDto createOrUpdateDocumentDto);

    // hàm thực hieện update thông tin hồ sơ và giấy phép theo thng tin của RequestEditLicnse (thiwcj hiện commit ngay)
    void updateDataByRequestEditLicense(RequestEditLicense requestEditLicense, User currentUser) throws JsonProcessingException;
    boolean updateRequestEditLicense(
        UUID requestEditLicenseId,
        User currentUser,
        boolean isFinalStep,
        String reason,
        Instant activeTimeOfStep
    );

    void addUserInDocument(Document document, User user);

    void addOrUpdateDocumentContent(Document document, List<StepDoc> stepDocList, StepDoc processingStepDoc, User nextUser)
        throws FileNotFoundException, Docx4JException;
    void addOrUpdateEditDocumentContent(
        Document document,
        List<StepDoc> stepDocList,
        StepDoc processingStepDoc,
        User nextUser,
        License license
    ) throws FileNotFoundException, Docx4JException;

    void backUpDocumentContent(Document document, User user, License license) throws FileNotFoundException, Docx4JException;

    void runAsync(Runnable task);
    void setProcessingStepDocAndUser(Document document, StepDoc stepDoc, User user, boolean isChangeProcess);
    Optional<StepDoc> findLastStepByUserAndProcess(UUID processDocId, UUID userId, Integer currentStep);
    Optional<StepDoc> findNextStepAfterCurrent(UUID processDocId, UUID userId, Integer currentStep);
}
