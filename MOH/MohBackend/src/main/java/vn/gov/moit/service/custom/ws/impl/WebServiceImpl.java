package vn.gov.moit.service.custom.ws.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import com.google.common.base.Strings;
import jakarta.persistence.Column;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.Process;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.*;
import vn.gov.moit.repository.*;
import vn.gov.moit.service.custom.ICompanyInfoCustomService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.custom.handlerFunction.Impl.NswFunctionImpl;
import vn.gov.moit.service.custom.ws.IWebServiceService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.*;
import vn.gov.moit.service.dto.custom.InvoiceDto;
//import vn.gov.moit.service.dto.custom.request.ws.RequestUpdateDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.request.ws.WsDocumentDto;
import vn.gov.moit.service.dto.custom.request.ws.WsProcessDocumentDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.service.mapper.*;
import vn.gov.moit.service.mapper.custom.WsDocumentCustomMapper;
import vn.gov.moit.util.FieldMappingUtil;
import vn.gov.moit.util.ObjectUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service

@RequiredArgsConstructor
@Slf4j

public class WebServiceImpl implements IWebServiceService {


    private final DocumentMapper documentMapper;
    private final WsDocumentCustomMapper wsDocumentCustomMapper;
    private final DocumentBorderGateMapper documentBorderGateMapper;
    private final DocumentVehicleMapper documentVehicleMapper;
    private final DocumentCustomFormalityMapper documentCustomFormalityMapper;
    private final DocumentDrugPrecursorMapper documentDrugPrecursorMapper;
    private final DocumentAttachmentMapper documentAttachmentMapper;

    private final DocumentRepository documentRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final NswStatusRepository nswStatusRepository;
    private final StatusRepository statusRepository;
    private final LicenseRepository licenseRepository;
    private final DocumentBorderGateRepository documentBorderGateRepository;
    private final DocumentVehicleRepository documentVehicleRepository;
    private final DocumentCustomFormalityRepository documentCustomFormalityRepository;
    private final DocumentDrugPrecursorRepository drugPrecursorRepository;
    private final DocumentAttachmentRepository documentAttachmentRepository;
    private final DocumentAttachmentTypeRepository documentAttachmentTypeRepository;
    private final DocumentHistoryRepository documentHistoryRepository;
    private final ProcessDocRepository processDocRepository;
    private final StepDocRepository stepDocRepository;
    private final StepInProcessRepository stepInProcessRepository;
    private final ProcessRepository processRepository;
    private final RequestWithdrawDocRepository requestWithdrawDocRepository;
    private final RequestEditDocRepository requestEditDocRepository;
    private final UserRepository userRepository;
    private final StepStatusRepository stepStatusRepository;
    private final DocumentPaymentInfoRepository documentPaymentInfoRepository;
    private final DocumentPaymentHistoryRepository documentPaymentHistoryRepository;
    private final DocumentAttachmentHistoryRepository documentAttachmentHistoryRepository;

    private final ILicenseCustomService licenseCustomService;
    private final ICompanyInfoCustomService companyInfoCustomService;

    private final PaymentReceiptRepository paymentReceiptRepository;

    private final ObjectUtil objectUtil;
    private final FileServerUtil fileServerUtil;
    private final FieldMappingUtil fieldMappingUtil;

    public static ObjectMapper objectMapper = new ObjectMapper();
    static {
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.registerModule(new JSR310Module());
    }

    @Value("${process-document.day-word}")
    private List<String> DAY_WORD;          // danh sách ngày làm việc trong tuần

    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;


    @Transactional
    @Override
    public DocumentDTO wsCreateDocument(WsDocumentDto wsDocumentDto) {
        log.debug("wsCreateDocument(WsDocumentDto: {}): ", wsDocumentDto);
        try
        {
            // tạo hồ sơ \\
            Document document = this.wsDocumentCustomMapper.toEntity(wsDocumentDto);
            // set lại mục đích (nếu có đấu . ở cuối -> xóa dâú chấm)
            String purpose = document.getPurpose();
            if(Strings.isNullOrEmpty(purpose)){
                purpose = purpose.trim();
                if(purpose.endsWith(".")){
                    purpose = purpose.substring(0, purpose.length() - 1);
                }
                document.setPurpose(purpose);
            }

            // set trạng thái (chờ duyệt)
            NswStatus nswStatus = this.nswStatusRepository.findByCode(ProcessActionDocEnum.WAIT_FOR_APPROVE.name()).orElse(null);
            document.setNswStatus(nswStatus);
            if(nswStatus != null){
                document.setNswStatusName(nswStatus.getName());
                document.setNswStatusCode(nswStatus.getCode());
            }
            document.setStepStt(1);
            document.setIsCompleted(false);
            document.setIsLicensed(false);
            document.setIsEditLicense(false);
            document.setIsRetrieveLicense(false);
            document.setIsNswWithdraw(false);
            document.setIsNswRequestEdit(false);
            document.setIsProcessingEditLicense(false);
            document.setIsProcessingRetrieveLicense(false);

            Instant now = Instant.now();
            document.setModifiedDate(now);
            document.setLastModifiedTime(now);
            document.setCreatedDate(now);

            // get text sở hữu loại giấy tờ mua bán
            document.setSoHuuLoaiGiayToMuaBan(WebServiceImpl.getTextSoHuuLoaiGiayToMuaBan(document.getLoaiGiayToMuaBan()));

            // tính thời hạn trả kết quả xử lý hồ sơ \\
            DocumentType documentType = this.documentTypeRepository.findById(document.getDocumentType().getId()).orElseThrow(() -> new RuntimeException("DocumentType not found!"));
            document.setProcessDeadlineTime(this.calculatorProcessDeadlineTimeOfDocument(now, documentType.getDocumentProcessingTime()));

            document.setStatusSendCVC04(StatusSendCVC04Enum.ChuaGui);
            document.setIsSendGPC04(false);

            this.documentRepository.save(document);

            // tạo các dữ liệu con của Hồ Sơ (Ds cửa khẩu, Ds phương tiện, Ds thủ tục Hải Quan, Ds tiền chất, Ds file đính kèm)
            this.createDataInDocument(wsDocumentDto, document);

            // tạo quy trình \\
            // quy trình xử lý hồ sơ \\
            Process process = this.processRepository.findById(documentType.getProcess().getId()).orElseThrow(() -> new RuntimeException("Can not find Process!"));
            document.setProcess(this.cloneProcessAndStepInProcess(process));
            // quy trình điều chỉnh giấy phép
            Process processEditLicense = this.processRepository.findById(documentType.getEditLicenseProcess().getId()).orElseThrow(() -> new RuntimeException("Can not find EditLicenseProcess!"));
            document.setEditLicenseProcess(this.cloneProcessAndStepInProcess(processEditLicense));
            // quy trình thu hồi giấy phép
            Process processRetrieveLicense = this.processRepository.findById(documentType.getRetrieveLicenseProcess().getId()).orElseThrow(() -> new RuntimeException("Can not find RetrieveLicenseProcess!"));
            document.setRetrieveLicenseProcess(this.cloneProcessAndStepInProcess(processRetrieveLicense));

            // set trạng thái cho hồ sơ \\
            if(document.getProcess().getInitStepStatus() != null){
                document.setStepStatus(document.getProcess().getInitStepStatus());
                document.setStepStatusName(document.getProcess().getInitStepStatus().getName());
            }
            // set thông tin quy trình (bước đang xử lý và nguời đang xử lý)
            StepDoc firstStepDoc = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId()).stream().filter(ele -> ele.getSttInProcess() == 1L).findFirst().orElse(null);
            if(firstStepDoc != null){
                document.setProcessingStepDocId(firstStepDoc.getId());
                document.setProcessingStepDocName(firstStepDoc.getName());
                if(firstStepDoc.getDefaultUser() != null){
                    document.setProcesserId(firstStepDoc.getDefaultUser().getId());
                    document.setProcesserName(firstStepDoc.getDefaultUser().getFullName());
                }
            }
            this.documentRepository.save(document);

            // ghi lịch sử \\
            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setDocument(document);
            documentHistory.setAction(ProcessActionDocEnum.WAIT_FOR_APPROVE.name());
            documentHistory.setTitle("NSW gửi hồ sơ đề nghị cấp phép");
            documentHistory.setContent("NSW gửi hồ sơ đề nghị cấp phép");
            documentHistory.setReason("");
            documentHistory.setIsCallNsw(false);
            documentHistory.setIsSuccess(true);
            documentHistory.setProcessingTime(Instant.now());
            documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
            this.documentHistoryRepository.save(documentHistory);

            // cập nhật thông tin doanh nghiệp (CompanyInfo)
            this.companyInfoCustomService.updateCompanyInfoAsync(document);

            return this.documentMapper.toDto(document);
        }catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    @Transactional
    @Override
    public DocumentDTO wsUpdateDocument(WsDocumentDto wsDocumentDto) {
        log.debug("wsUpdateDocument(wsDocumentDto: {}): ", wsDocumentDto);

        Document oldDocument = this.documentRepository.findById(wsDocumentDto.getId())
            .orElseThrow(() -> new RuntimeException(AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST
                + ": " + Document.class.getName()));

        WsDocumentDto oldDocumentFullData = this.getOldDataFromDB(oldDocument);

        // nếu không phải TH BCT đồng ý yêu cầu sửa đổi bổ sung hồ sơ -> ghi lịch sử
        if(!(ServiceMessageConstant.MsgType.TYPE_14.equals(wsDocumentDto.getMsgType()) && ServiceMessageConstant.MsgFunction.FUNCTION_09.equals(wsDocumentDto.getMsgFunction()))){
            String oldData = "{}";
            try {
                oldData = objectMapper.writeValueAsString(oldDocumentFullData);
            } catch (JsonProcessingException ex) {
                log.error(ex.getMessage(), ex);
            }
            String newData = "{}";
            try {
                newData = objectMapper.writeValueAsString(wsDocumentDto);
            } catch (JsonProcessingException ex) {
                log.error(ex.getMessage(), ex);
            }

            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setDocument(oldDocument);
            String content = "Cập nhật thông tin hồ sơ" +
                ((ServiceMessageConstant.MsgType.TYPE_10.equals(wsDocumentDto.getMsgType())
                    && ServiceMessageConstant.MsgFunction.FUNCTION_04.equals(wsDocumentDto.getMsgFunction())) ?
                    " theo yêu cầu của BCT" : "");
            documentHistory.setTitle(content);
            documentHistory.setContent(content);
            documentHistory.setAction("Cập nhật thông tin hồ sơ");
            documentHistory.setProcessingTime(Instant.now());
            documentHistory.setOldData(oldData);
            documentHistory.setNewData(newData);
            documentHistory.setProcessorName(oldDocumentFullData.getCompanyName());
            documentHistory.setIsSuccess(true);
            this.documentHistoryRepository.save(documentHistory);
        }

        // update thông tin mới
        Document document = this.wsDocumentCustomMapper.toEntity(wsDocumentDto);
        document.setId(oldDocument.getId());
        document.setOldNswStatusId(oldDocument.getNswStatus() != null ? oldDocument.getNswStatus().getId() : null);

        // sửa hổ sơ không được chuyển trạng thái của nswStatus
        document.setNswStatus(oldDocument.getNswStatus());
        if(oldDocument.getNswStatus() != null){
            document.setNswStatusName(oldDocument.getNswStatus().getName());
            document.setNswStatusCode(oldDocument.getNswStatus().getCode());
        }

        if(oldDocument.getStatus() != null && oldDocument.getStatus().getId() != null){
            Status status = this.statusRepository.findById(oldDocument.getStatus().getId()).orElse(null);
            document.setStatus(status);
            if(status != null){
                document.setStatusName(status.getName());
                document.setStatusCode(status.getCode());
            }
        }


        // get text sở hữu loại giấy tờ mua bán
        document.setSoHuuLoaiGiayToMuaBan(WebServiceImpl.getTextSoHuuLoaiGiayToMuaBan(document.getLoaiGiayToMuaBan()));

        // set lại thông tin giấy phép cũ
        if(oldDocument.getLicense() != null){
            document.setLicense(this.licenseRepository.findById(oldDocument.getLicense().getId()).orElse(null));
        }

        // set lại ngày tạo cũ
        document.setCreatedDate(oldDocument.getCreatedDate());

        // lấy lại thông tin điều khoản cũ
        document.setTermsContent(oldDocument.getTermsContent());

        document.setIsCompleted(oldDocument.getIsCompleted());
        document.setIsLicensed(oldDocument.getIsLicensed());
        document.setIsEditLicense(oldDocument.getIsEditLicense());
        document.setIsRetrieveLicense(oldDocument.getIsRetrieveLicense());
        document.setReceiveTime(oldDocument.getReceiveTime());
        document.setLastModifiedTime(Instant.now());
        document.setProcess(oldDocument.getProcess());
        document.setEditLicenseProcess(oldDocument.getEditLicenseProcess());
        document.setRetrieveLicenseProcess(oldDocument.getRetrieveLicenseProcess());

        document.setRequestEditLicenseTime(oldDocument.getRequestEditLicenseTime());
        document.setRequestEditLicenseUser(oldDocument.getRequestEditLicenseUser());
        document.setRequestEditLicenseUserCode(oldDocument.getRequestEditLicenseUserCode());
        document.setRequestEditLicenseUserName(oldDocument.getRequestEditLicenseUserName());
        document.setApproveEditLicenseTime(oldDocument.getApproveEditLicenseTime());
        document.setApproveEditLicenseUser(oldDocument.getApproveEditLicenseUser());
        document.setApproveEditLicenseUserCode(oldDocument.getApproveEditLicenseUserCode());
        document.setApproveEditLicenseUserName(oldDocument.getApproveEditLicenseUserName());
        document.setIsProcessingEditLicense(oldDocument.getIsProcessingEditLicense());

        document.setRequestRetrieveLicenseTime(oldDocument.getRequestRetrieveLicenseTime());
        document.setRequestRetrieveLicenseUser(oldDocument.getRequestRetrieveLicenseUser());
        document.setRequestRetrieveLicenseUserCode(oldDocument.getRequestRetrieveLicenseUserCode());
        document.setRequestRetrieveLicenseUserName(oldDocument.getRequestRetrieveLicenseUserName());
        document.setApproveRetrieveLicenseTime(oldDocument.getApproveRetrieveLicenseTime());
        document.setApproveRetrieveLicenseUser(oldDocument.getApproveRetrieveLicenseUser());
        document.setApproveRetrieveLicenseUserCode(oldDocument.getApproveRetrieveLicenseUserCode());
        document.setApproveRetrieveLicenseUserName(oldDocument.getApproveRetrieveLicenseUserName());
        document.setIsProcessingRetrieveLicense(oldDocument.getIsProcessingRetrieveLicense());

        document.setExpert(oldDocument.getExpert());
        document.setExpertCode(oldDocument.getExpertCode());
        document.setExpertName(oldDocument.getExpertName());
        document.setIssuedBy(oldDocument.getIssuedBy());
        document.setIssuedByCode(oldDocument.getIssuedByCode());
        document.setIssuedByName(oldDocument.getIssuedByName());
        document.setIssuedDate(oldDocument.getIssuedDate());
        document.setModifiedDate(Instant.now());
        document.setLastModifiedTime(document.getLastModifiedTime());

        document.setIsNswRequestEdit(false);
        document.setIsNswWithdraw(oldDocument.getIsNswWithdraw());

        // kết quả gửi C04(BCA)
        document.setStatusSendCVC04(oldDocument.getStatusSendCVC04());
        document.setReasonCVC04(oldDocument.getReasonCVC04());
        document.setIsSendGPC04(oldDocument.getIsSendGPC04());
        document.setDispatchNumberCVC04(oldDocument.getDispatchNumberCVC04());

        // kết quả thẩm định hồ sơ
        document.setIsDocPass(oldDocument.getIsDocPass());

        // hạn xử lý của hồ sơ
        document.setProcessDeadlineTime(oldDocument.getProcessDeadlineTime());

        // trạng thái hồ sơ \\
        if(ServiceMessageConstant.MsgType.TYPE_10.equals(wsDocumentDto.getMsgType()) && ServiceMessageConstant.MsgFunction.FUNCTION_04.equals(wsDocumentDto.getMsgFunction())){
            // Th gửi 10-04: gửi sửa theo yêu cầu của BCT ->
            // nếu bước hiện tại có cấu hình trạng thái cho việc doanh nghiệp sửa hồ sơ theo yêu cầu của BCT
            // -> update theo trạng thái đã cấu hình còn ko có thì sẽ giữ nguyên trạng thái

            // lấy trạng thái hiện tại
            document.setStepStatus(oldDocument.getStepStatus());
            document.setStepStatusName(oldDocument.getStepStatusName());

            // kiểm tra xem có cần thay đổi trạng thái hay không
            StepDoc currentStepDoc = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId()).stream()
                .filter(ele -> ele.getIsProcessing()).findFirst().orElse(null);
            if(currentStepDoc != null && currentStepDoc.getStatusIdEditAsRequiredNswDoc() != null){
                StepStatus stepStatus = this.stepStatusRepository.findById(currentStepDoc.getStatusIdEditAsRequiredNswDoc()).orElse(null);
                if(stepStatus != null){
                    document.setStepStatus(stepStatus);
                    document.setStepStatusName(stepStatus.getName());
                }
            }

        }else{
            document.setStepStatus(oldDocument.getStepStatus());
            document.setStepStatusName(oldDocument.getStepStatusName());
        }

        // thông tin quy trình và người xử lý \\
        document.setProcesserId(oldDocument.getProcesserId());
        document.setProcesserName(oldDocument.getProcesserName());
        document.setProcessingStepDocId(oldDocument.getProcessingStepDocId());
        document.setProcessingStepDocName(oldDocument.getProcessingStepDocName());
        document.setStepStt(oldDocument.getStepStt());


        this.documentRepository.save(document);

        // xóa các dữ liệu con cũ của Hồ Sơ (Ds cửa khẩu, Ds phương tiện, Ds thủ tục Hải Quan, Ds tiền chất, Ds file đính kèm)
        if(oldDocumentFullData.getBorderGateLists() != null && !oldDocumentFullData.getBorderGateLists().isEmpty()){
            this.documentBorderGateRepository.deleteAllById(oldDocumentFullData.getBorderGateLists().stream().map(ele -> ele.getId()).collect(Collectors.toSet()));
        }
        if(oldDocumentFullData.getVehicleLists() != null && !oldDocumentFullData.getVehicleLists().isEmpty()){
            this.documentVehicleRepository.deleteAllById(oldDocumentFullData.getVehicleLists().stream().map(ele -> ele.getId()).collect(Collectors.toSet()));
        }
        if(oldDocumentFullData.getCustomFormalityLists() != null && !oldDocumentFullData.getCustomFormalityLists().isEmpty()){
            this.documentCustomFormalityRepository.deleteAllById(oldDocumentFullData.getCustomFormalityLists().stream().map(ele -> ele.getId()).collect(Collectors.toSet()));
        }
        if(oldDocumentFullData.getDrugPrecursorLists() != null && !oldDocumentFullData.getDrugPrecursorLists().isEmpty()){
            this.drugPrecursorRepository.deleteAllById(oldDocumentFullData.getDrugPrecursorLists().stream().map(ele -> ele.getId()).collect(Collectors.toSet()));
        }
        if(oldDocumentFullData.getDocumentAttachmentLists() != null && !oldDocumentFullData.getDocumentAttachmentLists().isEmpty()){
            this.documentAttachmentRepository.deleteAllById(oldDocumentFullData.getDocumentAttachmentLists().stream().map(ele -> ele.getId()).collect(Collectors.toSet()));
        }

        // tạo các dữ liệu con của Hồ Sơ (Ds cửa khẩu, Ds phương tiện, Ds thủ tục Hải Quan, Ds tiền chất, Ds file đính kèm)
        this.createDataInDocument(wsDocumentDto, document);

        // nếu là TH doanh nghiệp sửa theo yêu cầu của BCT và BCT đồng ý yêu cầu SDBD (khi dđồng ý sẽ gọi hàm này) -> generate lại giấy phép
        this.licenseCustomService.generateLicense(document);

        // cập nhật thông tin doanh nghiệp (CompanyInfo)
        this.companyInfoCustomService.updateCompanyInfoAsync(document);

        return this.documentMapper.toDto(document);
    }

    @Transactional(readOnly = true)
    @Override
    public DocumentDTO getByNswCode(String nswCode) {
        log.debug("getByNswCode(nswCode: {}): ", nswCode);
        return  this.documentMapper.toDto(this.documentRepository.findByNswCode(nswCode).orElse(null));
    }

    @Transactional
    @Override
    public boolean ProcessDoc(WsProcessDocumentDto wsProcessDocDto) {
        log.debug("ProcessDoc(wsProcessDocDto: {}): ", wsProcessDocDto);
        Document document = this.documentRepository.findById(wsProcessDocDto.getDocumentId())
            .orElseThrow(() -> new RuntimeException(AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST
                + ": " + Document.class.getName()));
        String msgType = wsProcessDocDto.getMsgType();
        String msgFunction = wsProcessDocDto.getMsgFunction();
        String reason = wsProcessDocDto.getReason() != null ? wsProcessDocDto.getReason() : "";
        Instant requestDate = wsProcessDocDto.getDate() != null ? wsProcessDocDto.getDate() : Instant.now();

        // valid trạng thái hồ sơ \\
        NswFunctionImpl.validProcessDocument(document, msgType, msgFunction, null);

        switch (msgType){
            case ServiceMessageConstant.MsgType.TYPE_12:
                switch (msgFunction){
                    case ServiceMessageConstant.MsgFunction.FUNCTION_08:            // 12-08: DN gửi yêu cầu chỉnh sửa hồ sơ sau khi BCT xét duyệt hồ sơ
                        // lấy thông tin điều khoản cam kết cũ trong DB
                        wsProcessDocDto.getWsDocumentDto().setTermsContent(document.getTermsContent());

                        this.editDocAfterBctReceive(document, wsProcessDocDto.getWsDocumentDto(), reason, requestDate, msgType, msgFunction);
                        break;
                    default:
                        this.throwTypeAndFunctionNotDefine(msgType, msgFunction);
                }
                break;
            case ServiceMessageConstant.MsgType.TYPE_15:
                switch (msgFunction){
                    case ServiceMessageConstant.MsgFunction.FUNCTION_03:            // 15-03: DN gửi yêu cầu rút trước khi BCT xét duyệt hồ sơ
                        this.withDrawDocBeforeBctReceive(document, reason, requestDate, msgType, msgFunction);
                        break;
                    case ServiceMessageConstant.MsgFunction.FUNCTION_12:            // 15-12: DN gửi yêu cầu rút sau khi BCT xét duyệt hồ sơ
                        this.withDrawDocAfterBctReceive(document, reason, requestDate, msgType, msgFunction);
                        break;
                    default:
                        this.throwTypeAndFunctionNotDefine(msgType, msgFunction);
                }
                break;
            default:
                this.throwTypeAndFunctionNotDefine(msgType, msgFunction);
        }
        return true;
    }


    // utils \\
    private StepDoc convertToStepDoc(StepInProcess stepInProcess, String... ignoreField){
        StepDoc result = new StepDoc();
        BeanUtils.copyProperties(stepInProcess, result, ignoreField);
        return result;
    }

    /**
     *  Hàm thực hiện clone lại dữ liệu Quy Trình (bao gồm cả bước quy trình) -> sang quy trình cho hồ sơ
     * @param process : Quy trình cần clone
     */
    private ProcessDoc cloneProcessAndStepInProcess(Process process){
        ProcessDoc processDoc = new ProcessDoc();
        processDoc.setName(process.getName());
        processDoc.setCode(process.getCode());
        processDoc.setLoaiQuyTrinh(process.getLoaiQuyTrinh());
        processDoc.setInitStepStatus(process.getInitStepStatus());  // thông tin trạng thái khởi tạo
        processDoc.setInitNSWWithDrawStatus(process.getInitNSWWithDrawStatus());    // thông tin trạng thái khi doanh nghiệp gửi yêu cầu rút hồ sơ
        processDoc.setApproveNSWWithDrawStatus(process.getApproveNSWWithDrawStatus());  // thông tin trạng thái khi doanh nghiêp gửi yêu cầu rút hồ sơ trước khi tiếp nhận hoặc là khi cán bộ BCT đồng ý yêu cầu rút (TH gửi yêu cầu rút sau khi BCT tiép nhận hồ sơ)
        processDoc.setInitNSWEditStatus(process.getInitNSWEditStatus());        // thông tin trạng thái khi doanh nghiệp guửi yêu cầu SDBS hồ sơ sau khi tiếp nhận hồ sơ
        processDoc.setApproveNSWEditStatus(process.getApproveNSWEditStatus());  // thông tin trạng thái khi cán bộ BCT đồng ý yêu cầu SDBS của doanh nghiêpp (TH gửi yêu cầu SDBS sau khi BCT tiép nhận hồ sơ)
        if(!LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(process.getLoaiQuyTrinh())){       // nếu là
            processDoc.setUserGroups(process.getUserGroups().stream().map(ele -> {
                UserGroup userGroup = new UserGroup();
                userGroup.setId(ele.getId());
                return userGroup;
            }).collect(Collectors.toSet()));
        }
        processDoc = this.processDocRepository.save(processDoc);

        List<StepInProcess> stepInProcessList = this.stepInProcessRepository.findAllByProcess_Id(process.getId())
            .stream().sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess()).toList();

        ProcessDoc finalProcessDoc = processDoc;
        List<StepDoc> stepDocList = stepInProcessList.stream().map(stepInProcess -> {
            StepDoc stepDoc = this.convertToStepDoc(stepInProcess);
            stepDoc.setId(null);
            if(stepDoc.getSttInProcess() == 1 && LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(process.getLoaiQuyTrinh())){
                // nếu là bước đầu tiên của quy trình xử lý hồ sơ thì gắn người vào luôn (lấy từ nhóm người dùng ra)
                stepDoc.setIsProcessing(true);
                stepDoc.setUserInStepDocs(this.userRepository.findAllByUserGroups_Id(stepDoc.getUserGroup().getId()).stream().map(ele -> {
                    User user = new User();
                    user.setId(ele.getId());
                    return user;
                }).collect(Collectors.toSet()));
            }
            else
                stepDoc.setIsProcessing(false);

            stepDoc.setProcessDoc(finalProcessDoc);
            stepDoc.setUserGroup(stepInProcess.getUserGroup());
            stepDoc.setDefaultUser(stepInProcess.getDefaultUser());
            stepDoc.setIsActionCompleted(false);

            return stepDoc;
        }).collect(Collectors.toList());
        this.stepDocRepository.saveAll(stepDocList);
        return processDoc;
    }

    /**
     *  hàm thực hiện tính toán thời gian hạn trả kết quả xử lý hồ sơ
     * @param now   : thời gian bắt đầu tính
     * @param documentProcessingTimeNumber  : thời gian được phép xử lý hồ sơ (số ngày tối đa để xử lý hồ sơ)
     * @return      : thời gian hạn trả kết quả
     */
    public Instant calculatorProcessDeadlineTimeOfDocument(Instant now, Double documentProcessingTimeNumber){
        if(documentProcessingTimeNumber == null || documentProcessingTimeNumber < 0) return null;
        List<String> DAY_WORD_UPPERCASE = this.DAY_WORD.stream().map(ele -> ele.toUpperCase()).collect(Collectors.toList());
        Instant result = now;
        Instant tempTime = now;
        while(documentProcessingTimeNumber > 0){
            if(documentProcessingTimeNumber < 1){
                long addMinute = (long)(documentProcessingTimeNumber * 24 * 60);
                tempTime = tempTime.plus(addMinute, ChronoUnit.MINUTES);
            }else{
                tempTime = tempTime.plus(1, ChronoUnit.DAYS);
            }
            String dayString = tempTime.atOffset(ZoneOffset.UTC).getDayOfWeek().name().toUpperCase();
            if(DAY_WORD_UPPERCASE.stream().anyMatch(ele -> ele.equals(dayString))){
                documentProcessingTimeNumber--;
                result = tempTime;
            }
        }
        return result;
    }

    /**
     *  Hàm thực hiện lấy thông tin dữ liệu WsDocumentDto (hồ sơ và các thông tin liên quan mà Service cần) hiện tại đang có trong DB
     * @param oldDocument : thông tin Document (hồ sơ) cũ trong DB
     * @return  : thông tin WsDocumentDto (hồ sơ và các thông tin liên quan mà Service cần) hiện có trong DB
     */
    private WsDocumentDto getOldDataFromDB(Document oldDocument){
        // lấy dữ liệu cũ ra để ghi lịch sử \\
        List<DocumentBorderGateDTO> oldBorderGateDTOList = this.documentBorderGateMapper.toDto(
            this.documentBorderGateRepository.findAllByDocument_Id(oldDocument.getId())
                .stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        List<DocumentVehicleDTO> oldVehicleDTOList = this.documentVehicleMapper.toDto(
            this.documentVehicleRepository.findAllByDocument_Id(oldDocument.getId())
                .stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        List<DocumentCustomFormalityDTO> oldDocumentCustomFormalityDTOSList = this.documentCustomFormalityMapper.toDto(
            this.documentCustomFormalityRepository.findAllByDocument_Id(oldDocument.getId())
                .stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        List<DocumentDrugPrecursorDTO> oldDrugPrecursorDTOList = this.documentDrugPrecursorMapper.toDto(
            this.drugPrecursorRepository.findAllByDocument_Id(oldDocument.getId())
                .stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        List<DocumentAttachmentDTO> oldDocumentAttachmentDTOList = this.documentAttachmentMapper.toDto(
            this.documentAttachmentRepository.findAllByDocument_Id(oldDocument.getId())
                .stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        WsDocumentDto oldDocumentFullData = this.wsDocumentCustomMapper.toDto(oldDocument);
        oldDocumentFullData.setBorderGateLists(oldBorderGateDTOList);
        oldDocumentFullData.setVehicleLists(oldVehicleDTOList);
        oldDocumentFullData.setCustomFormalityLists(oldDocumentCustomFormalityDTOSList);
        oldDocumentFullData.setDrugPrecursorLists(oldDrugPrecursorDTOList);
        oldDocumentFullData.setDocumentAttachmentLists(oldDocumentAttachmentDTOList);

        return oldDocumentFullData;
    }

    /**
     * Tạo các dữ liệu liên quan của Document: Danh sách cửa khẩu (DocumentBorderGate) | Danh sánh phương tiện (DocumentVehicle) |
     *  Danh sách thủ tục Hải Quan (DocumentCustomFormality) | Danh sách Tiền chất (DrugPrecursor) | Danh sách tài liệu đính kèm (DocumentAttachment)
     * @param wsDocumentDto
     * @param document
     */
    private void createDataInDocument(WsDocumentDto wsDocumentDto, Document document){

        // tạo dữ liêu ds cửa khẩu \\
        if(wsDocumentDto.getBorderGateLists() != null && !wsDocumentDto.getBorderGateLists().isEmpty()){
            List<DocumentBorderGate> documentBorderGateList = new ArrayList<>();
            int stt = 1;
            for (DocumentBorderGateDTO borderGateDto : wsDocumentDto.getBorderGateLists()) {
                DocumentBorderGate documentBorderGate = this.documentBorderGateMapper.toEntity(borderGateDto);
                documentBorderGate.setStt(stt++);
                documentBorderGate.setDocument(document);
                documentBorderGate.setId(null);
                documentBorderGateList.add(documentBorderGate);
            }
            document.setBorderGateLists(new HashSet<>(this.documentBorderGateRepository.saveAll(documentBorderGateList)));
        }

        // tạo dữ liệu phương tiện \\
        if(wsDocumentDto.getVehicleLists() != null && !wsDocumentDto.getVehicleLists().isEmpty()){
            List<DocumentVehicle> documentVehicleList = new ArrayList<>();
            int stt = 1;
            for (DocumentVehicleDTO vehicleDTO : wsDocumentDto.getVehicleLists()){
                DocumentVehicle documentVehicle = this.documentVehicleMapper.toEntity(vehicleDTO);
                documentVehicle.setStt(stt++);
                documentVehicle.setDocument(document);
                documentVehicle.setId(null);
                documentVehicleList.add(documentVehicle);
            }
            document.setVehicleLists(new HashSet<>(this.documentVehicleRepository.saveAll(documentVehicleList)));
        }

        // tạo dữ liêu thủ tục haỉ quan \\
        if(wsDocumentDto.getCustomFormalityLists() != null && !wsDocumentDto.getCustomFormalityLists().isEmpty()){
            List<DocumentCustomFormality> documentCustomFormalityList = new ArrayList<>();
            int stt = 1;
            for (DocumentCustomFormalityDTO customFormalityDTO : wsDocumentDto.getCustomFormalityLists()){
                DocumentCustomFormality documentCustomFormality = this.documentCustomFormalityMapper.toEntity(customFormalityDTO);
                documentCustomFormality.setStt(stt++);
                documentCustomFormality.setDocument(document);
                documentCustomFormality.setId(null);
                documentCustomFormalityList.add(documentCustomFormality);
            }
            document.setCustomFormalityLists(new HashSet<>(this.documentCustomFormalityRepository.saveAll(documentCustomFormalityList)));
        }

        // tạo dữ liệu ds tiền chất ma túy \\
        if(wsDocumentDto.getDrugPrecursorLists() != null && !wsDocumentDto.getDrugPrecursorLists().isEmpty()){
            List<DocumentDrugPrecursorDTO> drugPrecursorDTOList = wsDocumentDto.getDrugPrecursorLists();
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<DocumentDrugPrecursor> drugPrecursorList = drugPrecursorDTOList.stream().map(drugPrecursorDTO -> {
                DocumentDrugPrecursor drugPrecursor = this.documentDrugPrecursorMapper.toEntity(drugPrecursorDTO);
                drugPrecursor.setDocument(document);
                drugPrecursor.setStt(sttAtomic.get());
                sttAtomic.set(sttAtomic.get() + 1);
                return drugPrecursor;
            }).collect(Collectors.toList());
            document.setDrugPrecursorLists(new HashSet<>(this.drugPrecursorRepository.saveAll(drugPrecursorList)));
        }

        // tạo dữ liệu ds tài liệu đính kèm \\
        if(wsDocumentDto.getDocumentAttachmentLists() != null && !wsDocumentDto.getDocumentAttachmentLists().isEmpty()){
            List<DocumentAttachmentDTO> documentAttachmentDTOList = wsDocumentDto.getDocumentAttachmentLists();
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<DocumentAttachment> documentAttachmentList = documentAttachmentDTOList.stream().map(documentAttachmentDTO -> {
                DocumentAttachment documentAttachment = this.documentAttachmentMapper.toEntity(documentAttachmentDTO);
                documentAttachment.setExtension(FileNameUtils.getExtension(documentAttachment.getFileName()));
                documentAttachment.setDocument(document);
                documentAttachment.setStt(sttAtomic.get());

                FileDataDTO fileDataDTO = FileDataDTO.builder()
                    .documentType(document.getDocumentTypeCode())
                    .nswCode(document.getNswCode())
                    .base64Data(documentAttachmentDTO.getFileBase64Content())
                    .fileName(documentAttachmentDTO.getFileName())
                    .build();

                FileDataResponse fileResponse = this.fileServerUtil.uploadFile(fileDataDTO);
                // update base 64: lấy về link preview và id trên file server
                documentAttachment.setLink(BASE_URL_FILE_SERVICE + "/files/get?id=" + fileResponse.getId());
                documentAttachment.setIdInFileServer(fileResponse.getId());
                sttAtomic.set(sttAtomic.get() + 1);
                if(documentAttachment.getDocAttachmentType().getId() != null){
                    DocumentAttachmentType documentAttachmentType = this.documentAttachmentTypeRepository.findById(documentAttachment.getDocAttachmentType().getId()).orElse(null);
                    if(documentAttachmentType != null){
                        documentAttachment.setDocAttachmentTypeCode(documentAttachmentType.getCode());
                        documentAttachment.setDocAttachmentTypeName(documentAttachmentType.getName());
                    }
                }

                return documentAttachment;
            }).collect(Collectors.toList());
            document.setDocAttachmentLists(new HashSet<>(this.documentAttachmentRepository.saveAll(documentAttachmentList)));
        }
    }

    private void throwTypeAndFunctionNotDefine(String msgType, String msgFunction){
        log.error("MessageType: {}, MessageFunction: {}. not define!", msgType, msgFunction);
        throw new RuntimeException(String.format("MessageType: %s, MessageFunction: %s. not define!", msgType, msgFunction));
    }


    // danh sách các trạng thái có thể thực hện rút luôn mà không cần BCT phê duyệt
    List<ProcessActionDocEnum> LIST_NSWSTATUS_CAN_BE_WITHDRAW_DOCUMENT_WITHOUT_BCT_APPROVE = List.of(
            ProcessActionDocEnum.WAIT_FOR_APPROVE
        );
    /**
     * Thực hiện rút hồ sơ trước khi BCT xét duyệt
     * @param document      : thông tin hồ sơ
     * @param reason        : lý do xin rút
     * @param msgType       : type
     * @param msgFunction   : function
     */
    private void withDrawDocBeforeBctReceive(Document document, String reason, Instant requestDate, String msgType, String msgFunction){
        if(document.getNswStatus() == null || LIST_NSWSTATUS_CAN_BE_WITHDRAW_DOCUMENT_WITHOUT_BCT_APPROVE
            .stream().anyMatch(ele -> ele.name().equals(document.getNswStatus().getCode()))){

            NswStatus withdrawStatus = this.nswStatusRepository.findByCode(ProcessActionDocEnum.WITHDRAW_DOC.name())
                .orElseThrow(() -> new RuntimeException("NswStatus not found!"));

            document.setOldNswStatusId(document.getNswStatus() != null ? document.getNswStatus().getId() : null);
            document.setNswStatus(withdrawStatus);
            document.setNswStatusName(withdrawStatus.getName());
            document.setNswStatusCode(withdrawStatus.getCode());
            // hồ sơ đã rút cũng coi như là đã hoàn thành
            document.setIsCompleted(true);
            document.setStepStt(0);

            // rút hồ sơ trước khi BCT tiếp nhận hồ sơ sẽ rút luôn được hồ sơ và lấy trạng thái giống BCT đồng ý yêu cầu rút hồ sơ
            if(document.getProcess() != null && document.getProcess().getApproveNSWWithDrawStatus() != null){
                StepStatus withDrawStepStatus = this.stepStatusRepository.findById(document.getProcess().getApproveNSWWithDrawStatus().getId())
                    .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                document.setStepStatus(withDrawStepStatus);
                document.setStepStatusName(withDrawStepStatus.getName());
                // xóa thông tin bước quy trình và người xử lý hiện tại
                document.setProcessingStepDocId(null);
                document.setProcessingStepDocName(null);
                document.setProcesserId(null);
                document.setProcesserName(null);
            }

            this.documentRepository.save(document);
            // bỏ active ở các bước đi
            List<StepDoc> listStepDoc = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId());
            listStepDoc.forEach(ele -> ele.setIsProcessing(false));
            this.stepDocRepository.saveAll(listStepDoc);

            // ghi lịch sử
            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setTitle(document.getCompanyName() + " thực hiện rút hồ sơ");
            documentHistory.setContent(document.getCompanyName() + " thực hiện rút hồ sơ" + ( Strings.isNullOrEmpty(reason) ? "" : (": " + reason) ));
            documentHistory.setReason(reason);
            documentHistory.setAction(ProcessActionDocEnum.WITHDRAW_DOC.name());
            documentHistory.setProcessingTime(requestDate);
            documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
            documentHistory.setDocument(document);
            documentHistory.setIsSuccess(true);
            this.documentHistoryRepository.save(documentHistory);
        }else{
            throw new RuntimeException(String.format("Current NswStatus: ''%s'' can not execute Type: ''%s'' - Function: ''%s''",
                document.getNswStatus().getName(), msgType, msgFunction));
        }
    }

    /**
     * Thực hiện rút hồ sơ sau khi BCT xét duyệt
     * @param document      : thông tin hồ sơ
     * @param reason        : lý do xin rút
     * @param msgType       : type
     * @param msgFunction   : function
     */
    private void withDrawDocAfterBctReceive(Document document, String reason, Instant requestDate, String msgType, String msgFunction){
        if(document.getNswStatus() != null && LIST_NSWSTATUS_CAN_BE_WITHDRAW_DOCUMENT_WITHOUT_BCT_APPROVE       // nếu NswStatus != null và không nằm trong danh sách trạng thái được rút luôn mà không cần phê duyệt thì tạo yêu cầu rút để xử lý
            .stream().allMatch(ele -> !ele.name().equals(document.getNswStatus().getCode()))){

            // tạo yêu cầu rút hồ sơ \\
            RequestWithdrawDoc requestWithdrawDoc = new RequestWithdrawDoc();
            requestWithdrawDoc.setReceiveTime(requestDate);
            requestWithdrawDoc.setReason(reason);
            requestWithdrawDoc.setStatus(RequestWithdrawStatusEnum.ChoXuLy);
            requestWithdrawDoc.setDocument(document);
            requestWithdrawDoc.setStepDocStt(this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                .stream().filter(ele -> ele.getIsProcessing()).findFirst()
                .orElseThrow(() -> new RuntimeException("Processing StepDoc is not found!")).getSttInProcess());
            this.requestWithdrawDocRepository.save(requestWithdrawDoc);

            // cập nhật cờ IsNswRecall để đánh dấu bên phía NSW đang yêu cầu xin rút hồ sơ
            document.setIsNswWithdraw(true);
            // update trạng thái
            NswStatus nswRequestingWithDraw = this.nswStatusRepository.findByCode(ProcessActionDocEnum.NSW_REQUESTING_WITHDRAW.name())
                .orElseThrow(() -> new RuntimeException("NswStastus not found!"));
            document.setOldNswStatusId(document.getNswStatus().getId());
            document.setNswStatus(nswRequestingWithDraw);
            document.setNswStatusCode(nswRequestingWithDraw.getCode());
            document.setNswStatusName(nswRequestingWithDraw.getName());

            // yêu cầu rút hồ sơ sau khi BCT tiếp nhận hồ sơ sẽ cần được phê duyệt và lấy trạng thái initWithDrawStatus
            if(document.getProcess() != null && document.getProcess().getInitNSWWithDrawStatus() != null){
                // lưu lại trạng thái hiện tại của hồ sơ để khi cán bộ BCT từ chối có thể quay lại
                if(document.getOldStepStatusId() == null && document.getStepStatus() != null){
                    StepStatus currentStepstatus = this.stepStatusRepository.findById(document.getStepStatus().getId())
                        .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                    document.setOldStepStatusId(currentStepstatus.getId());
                }

                StepStatus withDrawStepStatus = this.stepStatusRepository.findById(document.getProcess().getInitNSWWithDrawStatus().getId())
                    .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                document.setStepStatus(withDrawStepStatus);
                document.setStepStatusName(withDrawStepStatus.getName());
            }

            this.documentRepository.save(document);

            // ghi lịch sử
            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setTitle(document.getCompanyName() + " yêu cầu rút hồ sơ");
            documentHistory.setContent(document.getCompanyName() + " yêu cầu rút hồ sơ" + ( Strings.isNullOrEmpty(reason) ? "" : (": " + reason) ));
            documentHistory.setReason(reason);
            documentHistory.setAction(ProcessActionDocEnum.WITHDRAW_DOC.name());
            documentHistory.setProcessingTime(requestDate);
            documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
            documentHistory.setDocument(document);
            documentHistory.setIsSuccess(true);
            this.documentHistoryRepository.save(documentHistory);
        }else{
            throw new RuntimeException(String.format("Current NswStatus: ''%s'' can not execute Type: ''%s'' - Function: ''%s''",
                document.getNswStatus().getName(), msgType, msgFunction));
        }
    }


    // danh sách các trạng thái có thể thực hện sửa luôn mà không cần BCT phê duyệt
    List<ProcessActionDocEnum> LIST_NSWSTATUS_CAN_BE_EDIT_DOCUMENT_WITHOUT_BCT_APPROVE = List.of(
        ProcessActionDocEnum.WAIT_FOR_APPROVE,
        ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC
    );

    private void editDocAfterBctReceive(Document document, WsDocumentDto wsDocumentDtoEdit, String reason, Instant requestDate, String msgType, String msgFunction){
        if(document.getNswStatus() != null && LIST_NSWSTATUS_CAN_BE_EDIT_DOCUMENT_WITHOUT_BCT_APPROVE.stream().anyMatch(
            ele -> !ele.name().equals(document.getNswStatus().getCode())
        )){             // nếu NswStatus != null và không nằm trong danh sách trạng thái được sửa luôn mà không cần phê duyệt thì tạo yêu cầu rút để xử lý

            // tạo yêu cầu chỉnh sửa hồ sơ \\
            RequestEditDoc requestEditDoc = new RequestEditDoc();
            requestEditDoc.setReceiveTime(requestDate);
            requestEditDoc.setReason(reason);
            String docDataEdit = "{}";
            try {
                // Th sửa sau khi tiếp nhận tạo thêm ID cho file đính kèm -> phục vụ yêu cầu download file
                if(wsDocumentDtoEdit.getDocumentAttachmentLists() != null && !wsDocumentDtoEdit.getDocumentAttachmentLists().isEmpty()){
                    wsDocumentDtoEdit.getDocumentAttachmentLists().forEach(ele -> {
                        ele.setId(UUID.randomUUID());
                    });
                }
                docDataEdit = objectMapper.writeValueAsString(wsDocumentDtoEdit);
            } catch (JsonProcessingException ex) {
                log.error(ex.getMessage(), ex);
            }
            String dataInDBStr = "{}";
            WsDocumentDto dataInDB = this.getOldDataFromDB(document);
            try {
                dataInDBStr = objectMapper.writeValueAsString(dataInDB);
            }catch (Exception ex){
                log.error(ex.getMessage(), ex);
            }
            requestEditDoc.setDocDataEdit(docDataEdit);
            requestEditDoc.setDocData(dataInDBStr);
            requestEditDoc.setChangeInfo(this.diffDocument(wsDocumentDtoEdit, dataInDB).toString());
            requestEditDoc.setStatus(RequestEditStatusEnum.ChoXuLy);
            requestEditDoc.setDocument(document);
            requestEditDoc.setStepDocStt(this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                .stream().filter(ele -> ele.getIsProcessing()).findFirst()
                .orElseThrow(() -> new RuntimeException("Processing StepDoc is not found!")).getSttInProcess());
            this.requestEditDocRepository.save(requestEditDoc);


            // cập nhật cờ IsNswRequestEdit để đánh dấu bên phía NSW đang yêu cầu xin chỉnh sửa hồ sơ
            document.setIsNswRequestEdit(true);
            // update trạng thái
            NswStatus nswRequestingEdit = this.nswStatusRepository.findByCode(ProcessActionDocEnum.NSW_REQUESTING_EDIT.name())
                .orElseThrow(() -> new RuntimeException("NswStastus not found!"));
            document.setOldNswStatusId(document.getNswStatus().getId());
            document.setNswStatus(nswRequestingEdit);
            document.setNswStatusCode(nswRequestingEdit.getCode());
            document.setNswStatusName(nswRequestingEdit.getName());

            // tính thời hạn trả kết quả xử lý hồ sơ \\
            DocumentType documentType = this.documentTypeRepository.findById(document.getDocumentType().getId()).orElseThrow(() -> new RuntimeException("DocumentType not found!"));
            document.setProcessDeadlineTime(this.calculatorProcessDeadlineTimeOfDocument(Instant.now(), documentType.getDocumentProcessingTime()));

            // cập nhật cờ IsNswRequestEdit trong Document
            document.setIsNswRequestEdit(true);

            // yêu cầu SDBS hồ sơ sau khi BCT tiếp nhận sẽ cần được phê duyệt, khi gửi yêu cầu sẽ lâấy trạng thái trong initNSWEDITStatus
            // sửa hồ sơ trước khi BCT tiếp nhận hồ sơ sẽ sửa luôn được hồ sơ và lấy trạng thái giống BCT đồng ý yêu cầu rút hồ sơ
            if(document.getProcess() != null && document.getProcess().getInitNSWEditStatus() != null){
                // lưu lại trạng thái hiện tại của hồ sơ để khi cán bộ BCT từ chối có thể quay lại
                if(document.getOldStepStatusId() == null && document.getStepStatus() != null){
                    StepStatus currentStepstatus = this.stepStatusRepository.findById(document.getStepStatus().getId())
                        .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                    document.setOldStepStatusId(currentStepstatus.getId());
                }

                StepStatus nswEditStatus = this.stepStatusRepository.findById(document.getProcess().getInitNSWEditStatus().getId())
                    .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                document.setStepStatus(nswEditStatus);
                document.setStepStatusName(nswEditStatus.getName());
            }
            this.documentRepository.save(document);

            // ghi lịch sử
            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setTitle(document.getCompanyName() + " yêu cầu chỉnh sửa hồ sơ");
            documentHistory.setContent(document.getCompanyName() + " yêu cầu chỉnh sửa hồ sơ" + ( Strings.isNullOrEmpty(reason) ? "" : (": " + reason) ));
            documentHistory.setReason(reason);
            documentHistory.setAction(ProcessActionDocEnum.NSW_REQUESTING_EDIT.name());
            documentHistory.setProcessingTime(requestDate);
            documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
            documentHistory.setDocument(document);
            documentHistory.setIsSuccess(true);
            this.documentHistoryRepository.save(documentHistory);
        }else{
            throw new RuntimeException(String.format("Current NswStatus: ''%s'' can not execute Type: ''%s'' - Function: ''%s''",
                document.getNswStatus().getName(), msgType, msgFunction));
        }
    }


    // danh sách các trường dữ liệu cần so sánh trong Document
    private List<String> DOCUMENT_FIELDS_COMPARE = List.of(
        WsDocumentDto.Fields.nswCode, WsDocumentDto.Fields.documentTypeName, WsDocumentDto.Fields.taxCode,
        WsDocumentDto.Fields.companyName, WsDocumentDto.Fields.address, WsDocumentDto.Fields.companyPhoneNumber,
        WsDocumentDto.Fields.companyFax, WsDocumentDto.Fields.companyEmail, WsDocumentDto.Fields.provinceName,
        WsDocumentDto.Fields.provinceName, WsDocumentDto.Fields.districtCode, WsDocumentDto.Fields.districtName,
        WsDocumentDto.Fields.wardCode, WsDocumentDto.Fields.wardName, WsDocumentDto.Fields.productionFax,
        WsDocumentDto.Fields.productionPhoneNumber, WsDocumentDto.Fields.productionAddress, WsDocumentDto.Fields.productionProvinceName,
        WsDocumentDto.Fields.productionProvinceName, WsDocumentDto.Fields.productionDistrictName, WsDocumentDto.Fields.productionDistrictCode,
        WsDocumentDto.Fields.productionWardName, WsDocumentDto.Fields.productionWardCode,
        WsDocumentDto.Fields.certBussinessRegistryNumber,
        WsDocumentDto.Fields.certBussinessRegistryIssuedBy, WsDocumentDto.Fields.certBussinessRegistryIssuedDate,
        WsDocumentDto.Fields.loaiHinh, WsDocumentDto.Fields.purpose, WsDocumentDto.Fields.imExportStartDate, WsDocumentDto.Fields.imExportEndDate,
        WsDocumentDto.Fields.imExportNumberOfTimes, WsDocumentDto.Fields.hinhThuc, WsDocumentDto.Fields.loaiHoSo, /*WsDocumentDto.Fields.licensedNumber,*/
        WsDocumentDto.Fields.loaiGiayToMuaBan, WsDocumentDto.Fields.contractNumber, WsDocumentDto.Fields.contractSignedDate,
        WsDocumentDto.Fields.contractCompanyName, WsDocumentDto.Fields.representativeName
    );
    // danh sách các trường dữ liệu cần so sánh trong BorderGate
    private final List<String> BORDERGATE_FIELDS_COMPARE = List.of(
        DocumentBorderGateDTO.Fields.name/*, DocumentBorderGateDTO.Fields.code*/
    );
    // danh sách các trường dữ liệu cần so sánh trong VEHICLE
    private final List<String> VEHICLE_FIELDS_COMPARE = List.of(
        DocumentVehicleDTO.Fields.name/*, DocumentVehicleDTO.Fields.code*/
    );
    // danh sách các trường dữ liệu cần so sánh trong CustomFormality
    private final List<String> CUSTOMFORMALITY_FIELDS_COMPARE = List.of(
        DocumentCustomFormalityDTO.Fields.name/*, DocumentCustomFormalityDTO.Fields.code*/
    );
    // danh sách các trường dữ liệu cần so sánh trong DrugPrecursor
    private final List<String> DRUGPRECURSOR_FIELDS_COMPARE = List.of(
        DocumentDrugPrecursorDTO.Fields.casCode, DocumentDrugPrecursorDTO.Fields.hsCode, DocumentDrugPrecursorDTO.Fields.hsCodeMix,
        DocumentDrugPrecursorDTO.Fields.vietNameseName, DocumentDrugPrecursorDTO.Fields.englishName, DocumentDrugPrecursorDTO.Fields.iupacName,
        DocumentDrugPrecursorDTO.Fields.traceName, DocumentDrugPrecursorDTO.Fields.formulaChemical, DocumentDrugPrecursorDTO.Fields.concentration,
        DocumentDrugPrecursorDTO.Fields.stastus, DocumentDrugPrecursorDTO.Fields.quantity, /*DocumentDrugPrecursorDTO.Fields.customQuantity, DocumentDrugPrecursorDTO.Fields.remainingQuantity,*/
        DocumentDrugPrecursorDTO.Fields.quantityUnitName, DocumentDrugPrecursorDTO.Fields.quantityUnitCode, DocumentDrugPrecursorDTO.Fields.describe, DocumentDrugPrecursorDTO.Fields.originCountryName,
        DocumentDrugPrecursorDTO.Fields.originCountryCode, DocumentDrugPrecursorDTO.Fields.contractCompanyName
    );

    // danh sách các trường dữ liệu cần so sánh trong DrugPrecursor
    private final List<String> DOCUMENT_ATTACHMENT_FIELDS_COMPATE = List.of(
        DocumentAttachmentDTO.Fields.fileName
    );

    /**
     * Hàm thực hiện liệt kê các trường dữ liệu thay đổi giá trị trên hồ sơ (Document)
     * @param newDocument   : Dữ liệu hồ sơ mới
     * @param oldDocument   : Dữ liệu hồ sơ cũ
     * @return  :   JSONObject với key là các trường dữ liệu có giá trị bị thay đổi
     */
    public JSONObject diffDocument(WsDocumentDto newDocument, WsDocumentDto oldDocument){
        JSONObject result = new JSONObject();
        if(newDocument != oldDocument){
            List<ObjectUtil.ObjectDiffResult> listDifferenceFiled = this.objectUtil.comparingObject(newDocument, oldDocument, DOCUMENT_FIELDS_COMPARE);
            result = this.createJSonObjectFromList(listDifferenceFiled, result);

                // so sánh ds cửa khẩu (borderGate)
            List<List<ObjectUtil.ObjectDiffResult>> borderGateDifferenceFields = this.objectUtil.comparingArrayIncludeSameElement(
                newDocument != null ? newDocument.getBorderGateLists() : null,
                oldDocument != null ? oldDocument.getBorderGateLists() : null,
                BORDERGATE_FIELDS_COMPARE);
            if(borderGateDifferenceFields != null && !borderGateDifferenceFields.isEmpty()){
                try{
                    JSONArray jsonArray = new JSONArray();
                    for (List<ObjectUtil.ObjectDiffResult> borderGateDiff : borderGateDifferenceFields){
                        JSONObject borderGateDiffJSONObject = this.createJSonObjectFromList(borderGateDiff, null);
                        jsonArray.put(borderGateDiffJSONObject);
                    }
                    result.put(WsDocumentDto.Fields.borderGateLists, jsonArray);
                }catch (Exception ex){
                    log.error(ex.getMessage(), ex);
                }
            }

                // so sánh ds phương tiện (vehicle)
            List<List<ObjectUtil.ObjectDiffResult>> vehicleDifferenceFields = this.objectUtil.comparingArrayIncludeSameElement(
                newDocument != null ? newDocument.getVehicleLists() : null,
                oldDocument != null ? oldDocument.getVehicleLists() : null,
                VEHICLE_FIELDS_COMPARE);
            if(vehicleDifferenceFields != null && !vehicleDifferenceFields.isEmpty()){
                try{
                    JSONArray jsonArray = new JSONArray();
                    for (List<ObjectUtil.ObjectDiffResult> vehicleDiff : vehicleDifferenceFields){
                        JSONObject vehicleDiffJSONObject = this.createJSonObjectFromList(vehicleDiff, null);
                        jsonArray.put(vehicleDiffJSONObject);
                    }
                    result.put(WsDocumentDto.Fields.vehicleLists, jsonArray);
                }catch (Exception ex){
                    log.error(ex.getMessage(), ex);
                }
            }

            // so sánh ds thủ tục hải quan (customFormality)
            List<List<ObjectUtil.ObjectDiffResult>> customFormalityDifferenceFields = this.objectUtil.comparingArrayIncludeSameElement(
                newDocument != null ? newDocument.getCustomFormalityLists() : null,
                oldDocument != null ? oldDocument.getCustomFormalityLists() : null,
                CUSTOMFORMALITY_FIELDS_COMPARE);
            if(customFormalityDifferenceFields != null && !customFormalityDifferenceFields.isEmpty()){
                try{
                    JSONArray jsonArray = new JSONArray();
                    for (List<ObjectUtil.ObjectDiffResult> customFormalityDiff : customFormalityDifferenceFields){
                        JSONObject customFormalityJSONObject = this.createJSonObjectFromList(customFormalityDiff, null);
                        jsonArray.put(customFormalityJSONObject);
                    }
                    result.put(WsDocumentDto.Fields.customFormalityLists, jsonArray);
                }catch (Exception ex){
                    log.error(ex.getMessage(), ex);
                }
            }

            // so sánh ds tiền chất (drugPrecursor)
            List<List<ObjectUtil.ObjectDiffResult>> drugPrecursorDifferenceFields = this.objectUtil.comparingArrayIncludeSameElement(
                newDocument != null ? newDocument.getDrugPrecursorLists() : null,
                oldDocument != null ? oldDocument.getDrugPrecursorLists() : null,
                DRUGPRECURSOR_FIELDS_COMPARE);
            if(drugPrecursorDifferenceFields != null && !drugPrecursorDifferenceFields.isEmpty()){
                try{
                    JSONArray jsonArray = new JSONArray();
                    for (List<ObjectUtil.ObjectDiffResult> drugPrecursorDiff : drugPrecursorDifferenceFields){
                        JSONObject drugPrecursorJSONObject = this.createJSonObjectFromList(drugPrecursorDiff, null);
                        jsonArray.put(drugPrecursorJSONObject);
                    }
                    result.put(WsDocumentDto.Fields.drugPrecursorLists, jsonArray);
                }catch (Exception ex){
                    log.error(ex.getMessage(), ex);
                }
            }

            // so sánh ds file đính kèm (documentAttachment): file đính kèm phải so sánh theo loại file
            try {
                List<DocumentAttachmentType> documentAttachmentTypes = this.documentAttachmentTypeRepository.findAll().stream()
                    .sorted((e1, e2) -> e1.getStt() - e2.getStt()).toList();
                JSONArray jsonArray = new JSONArray();
                List<DocumentAttachmentDTO> newAttachmentList = newDocument != null ? newDocument.getDocumentAttachmentLists() : new ArrayList<>();
                List<DocumentAttachmentDTO> oldAttachmentList = oldDocument != null ? oldDocument.getDocumentAttachmentLists() : new ArrayList<>();
                // tránh TH null
                newAttachmentList = newAttachmentList != null ? newAttachmentList : new ArrayList<>();
                oldAttachmentList = oldAttachmentList != null ? oldAttachmentList : new ArrayList<>();
                // so sánh theo loại file
                for (DocumentAttachmentType documentAttachmentType : documentAttachmentTypes) {
                    List<DocumentAttachmentDTO> newAttachmentsOfType = newAttachmentList.stream().
                        filter(ele -> documentAttachmentType.getCode().equals(ele.getDocAttachmentTypeCode()))
                        .sorted((e1, e2) -> {
                            int stt1 = e1.getStt() != null ? e1.getStt() : 0;
                            int stt2 = e2.getStt() != null ? e2.getStt() : 0;
                            return stt1 - stt2;
                        }).toList();
                    List<DocumentAttachmentDTO> oldAttachmentsOfType = oldAttachmentList.stream().
                        filter(ele -> documentAttachmentType.getCode().equals(ele.getDocAttachmentTypeCode()))
                        .sorted((e1, e2) -> {
                            int stt1 = e1.getStt() != null ? e1.getStt() : 0;
                            int stt2 = e2.getStt() != null ? e2.getStt() : 0;
                            return stt1 - stt2;
                        }).toList();
                    if(!newAttachmentsOfType.isEmpty() || !oldAttachmentsOfType.isEmpty()){
                        List<JSONObject> newValue = newAttachmentsOfType.stream().map(ele -> {
                            JSONObject eleJSON = new JSONObject();
                            eleJSON.put("fileName", ele.getFileName());
                            eleJSON.put("fileChangeId", ele.getId());   // giá trị này ko lưu ở file server -> cần đổi key để frontEnd call api khác để tải file
                            eleJSON.put("fileExtension", ele.getExtension());
                            return eleJSON;
                        }).toList();

                        List<JSONObject> oldValue = oldAttachmentsOfType.stream().map(ele -> {
                            JSONObject eleJSON = new JSONObject();
                            eleJSON.put("fileName", ele.getFileName());
                            eleJSON.put("fileId", ele.getIdInFileServer());   //  có lưu ở file server -> tải từ file server về
                            eleJSON.put("fileExtension", ele.getExtension());
                            return eleJSON;
                        }).toList();
                        // tạo json so sánh
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("isEdit", true);
                        jsonObject.put("newValue", newValue);
                        jsonObject.put("oldValue", oldValue);
                        jsonObject.put("fieldName", documentAttachmentType.getName());
                        // thêm vào trong json kêt quả để hiển thị
                        jsonArray.put(jsonObject);
                    }
                    result.put(WsDocumentDto.Fields.documentAttachmentLists, jsonArray);
                }
            }catch (Exception ex){
                log.error(ex.getMessage(), ex);
            }
        }
        return result;
    }

    /**
     *  hàm thực hiện thêm field vào JSONObject có sẵn (nếu ko có thì tạo JSONObjet mới)
     * @param fields    : danh sách trường cần thêm vào JSONObject
     * @param jsonObject: JSONObject có sẵn
     * @return  : JSONObject sau khi thêm các trường dữ liệu cần thiết (nếu ko JSONObject có sẵn thì trả về JSONObject mới)
     */
    private JSONObject createJSonObjectFromList(List<ObjectUtil.ObjectDiffResult> fields, JSONObject jsonObject){
        if(jsonObject == null)
            jsonObject = new JSONObject();
        boolean isEdit = false;
        if(fields != null && !fields.isEmpty()){
            isEdit = true;
            for(ObjectUtil.ObjectDiffResult fieldDifference : fields){
                try{
                    JSONObject fieldDifferenceJSONOBject = new JSONObject(fieldDifference);
                    jsonObject.put(fieldDifference.getFieldName(), fieldDifferenceJSONOBject);
                }catch (Exception ex){
                    log.error(ex.getMessage(), ex);
                }
            }
        }
        jsonObject.put("isEdit", isEdit);
        return jsonObject;
    }

    public static String getTextSoHuuLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum loaiGiayToMuaBan){
        if(LoaiGiayToMuaBanEnum.HopDong.equals(loaiGiayToMuaBan)){
            return "ký với";
        }else{
            return "của";
        }
    }

    @Transactional
    @Override
    public ResponseDto wsPay(RequestDto requestDto){
        try {
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            Object data = requestDto.getRequestPayload().getEnvelope().getBody().getContent().getDn_nop_phi();
            DNNopPhiDto dnNopPhiDto = WebServiceImpl.objectMapper.convertValue(data, DNNopPhiDto.class);
            Document document = documentRepository.findByNswCode(nswCode).orElse(null);
            ProcessDoc processDoc = document.getProcess();

            // kiểm tra nếu bước hiện tại ko cho phép xử lý thanh toán thì trả về lỗi
            boolean isDocPass = document.getIsDocPass() == null || document.getIsDocPass();
            StepDoc processingDoc = this.stepDocRepository.findAllByProcessDoc_Id(processDoc.getId())
                .stream().filter(ele -> {
                    return (ele.getIsProcessing() == true) && (ele.getIsDocPass() == null || ele.getIsDocPass() == isDocPass);
                }).findFirst()
                .orElseThrow(() -> new RuntimeException("StepDoc " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
//            if(!processingDoc.getIsConfirmPaymentNswDoc()){
//                throw new RuntimeException(ProcessActionDocEnum.ACCEPT_PAYMENT_RESULT_NSW_DOC.name() + " function is not found in StepDoc!");
//            }

            // khi nhận được kết quả thanh toán của doanh nghiệp gửi thì kiểm tra xem có cấu hình trạng thái hay không -> nếu có thì cần update trạng thái tương ứng
            if(processDoc.getRecievePaidInfoNswStatus() != null){
                StepStatus receivePaymentResultStepStatus = this.stepStatusRepository.findById(processDoc.getRecievePaidInfoNswStatus().getId())
                    .orElseThrow(() -> new RuntimeException("StepDoc " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                // ko cần lưu lại trạng thái cũ do không chuyển luồng
//                document.setOldStepStatusId(document.getStepStatus().getId());
                document.setStepStatus(receivePaymentResultStepStatus);
                document.setStepStatusName(receivePaymentResultStepStatus.getName());
                this.documentRepository.save(document);
            }

            // ghi lịch sử thanh toán \\
            DocumentPaymentInfo documentPaymentInfo = this.documentPaymentInfoRepository.findOneByDocument_Id(document.getId())
                .orElseThrow(() -> new RuntimeException("DocumentPaymentInfo " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
            DocumentPaymentHistory documentPaymentHistory = new DocumentPaymentHistory();
            documentPaymentHistory.setActionName(!Strings.isNullOrEmpty(document.getCompanyName()) ? document.getCompanyName() : "Doanh Nghiệp");
            documentPaymentHistory.setActionTime(dnNopPhiDto.getNgay_thanh_toan());
            documentPaymentHistory.setReason(dnNopPhiDto.getNoi_dung_nop_phi());
            documentPaymentHistory.setDocumentPaymentInfo(documentPaymentInfo);
            documentPaymentHistory.setIsNSW(true);
            if(!Strings.isNullOrEmpty(dnNopPhiDto.getTep_tin().getNoi_dung())){
                FileDataResponse fileDataResponse = this.fileServerUtil.uploadFile(
                    FileDataDTO.builder()
                        .nswCode(nswCode)
                        .documentType(document.getDocumentTypeCode())
                        .base64Data(dnNopPhiDto.getTep_tin().getNoi_dung())
                        .fileName(dnNopPhiDto.getTep_tin().getTen())
                        .build()
                );
                documentPaymentHistory.setIdInFileServer(fileDataResponse.getId());
                documentPaymentHistory.setFileName(dnNopPhiDto.getTep_tin().getTen());
                documentPaymentHistory.setExtension(dnNopPhiDto.getTep_tin().getLoai());
            }
            this.documentPaymentHistoryRepository.save(documentPaymentHistory);

            // ghi lịch sử xử lý hồ sơ \\
            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setTitle(document.getCompanyName() + " gửi kết quả thanh toán phí");
            documentHistory.setContent(document.getCompanyName() + " gửi kết quả thanh toán phí" + ( Strings.isNullOrEmpty(dnNopPhiDto.getNoi_dung_nop_phi()) ? "" : (": " + dnNopPhiDto.getNoi_dung_nop_phi()) ));
            documentHistory.setReason(dnNopPhiDto.getNoi_dung_nop_phi());
            documentHistory.setAction("Doanh Nghiệp Gửi Kết Quả Thanh Toán");
            documentHistory.setProcessingTime(dnNopPhiDto.getNgay_thanh_toan());
            documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
            documentHistory.setDocument(document);
            documentHistory.setIsSuccess(true);
            this.documentHistoryRepository.save(documentHistory);

            // Lưu biên lai thanh toán \\
            PaymentReceipt paymentReceipt = paymentReceiptRepository.findByNswCode(document.getNswCode())
                .orElse(new PaymentReceipt());
            if(paymentReceipt.getId() == null) {
                paymentReceipt.setCreatedDate(Instant.now());
            }
            paymentReceipt.setModifiedDate(Instant.now());
            paymentReceipt.setCompanyName(document.getCompanyName());
            paymentReceipt.setCompanyCode(document.getCompanyCode());
            paymentReceipt.setCompanyAddress(document.getAddress());
            paymentReceipt.setAmount(dnNopPhiDto.getSo_tien());
            paymentReceipt.setAmountName(null);
            paymentReceipt.setPayReceiptDate(dnNopPhiDto.getNgay_thanh_toan());
            paymentReceipt.setNswCode(document.getNswCode());
            paymentReceipt.setMoneyCollector(null);
            paymentReceipt.setReceiptName(dnNopPhiDto.getTen_le_phi());
            paymentReceiptRepository.save(paymentReceipt);

            EnvelopeDto envelopeDto = this.createEnvelope("Da nhan ket qua thanh toan", "11", AppConstant.ServiceConstant.MessageFunction.DN_NOP_PHI, document.getCompanyName(), document.getCompanyCode(), document.getDocumentTypeCode(), nswCode);
            ThongBaoNhanDuocDto thongBaoNhanDuocDto = new ThongBaoNhanDuocDto(Instant.now());
            envelopeDto.getBody().getContent().setThongbao(thongBaoNhanDuocDto);
            PayloadDto responsePayloadDto = new PayloadDto(envelopeDto);

            return new ResponseDto(responsePayloadDto);
        }
        catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(AppConstant.ExceptionConstant.WebServiceExceptionMessage.SYSTEM_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseDto wsReportFix(RequestDto requestDto) {
        String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
        Object data = requestDto.getRequestPayload().getEnvelope().getBody().getContent().getYc_khac_phuc();
        YCKhacPhucDto ycKhacPhucDto = WebServiceImpl.objectMapper.convertValue(data, YCKhacPhucDto.class);

        Document document = documentRepository.findByNswCode(nswCode).orElseThrow();

        // ghi lịch sử
        DocumentHistory documentHistory = new DocumentHistory();
        documentHistory.setTitle(document.getCompanyName() + " đã khắc phục hồ sơ");
        documentHistory.setContent(document.getCompanyName() + " đã khắc phục hồ sơ" );
        documentHistory.setAction(ProcessActionDocEnum.REPORT_FIX.name());
        documentHistory.setProcessingTime(Instant.now());
        documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
        documentHistory.setDocument(document);
        documentHistory.setIsSuccess(true);
        DocumentHistory documentHistoryNew = this.documentHistoryRepository.save(documentHistory);

        if (ycKhacPhucDto.getDs_teptin() != null && !ycKhacPhucDto.getDs_teptin().isEmpty()) {
            List<DocumentAttachmentHistory> list = ycKhacPhucDto.getDs_teptin().stream()
                .map(dto -> {
                    DocumentAttachmentHistory entity = new DocumentAttachmentHistory();
                    entity.setExtension(dto.getLoai());
                    entity.setFileName(dto.getTen());
                    entity.setIdInFileServer(dto.getIdFileServer());
                    entity.setLink(dto.getLink());
                    entity.setDocumentHistory(documentHistoryNew);
                    return entity;
                })
                .toList();

            documentAttachmentHistoryRepository.saveAll(list);
        }

        EnvelopeDto envelopeDto = this.createEnvelope("Da nhan bao cao khac phuc", "", "", document.getCompanyName(), document.getCompanyCode(), document.getDocumentTypeCode(), nswCode);
        ThongBaoNhanDuocDto thongBaoNhanDuocDto = new ThongBaoNhanDuocDto(Instant.now());
        envelopeDto.getBody().getContent().setThongbao(thongBaoNhanDuocDto);
        PayloadDto responsePayloadDto = new PayloadDto(envelopeDto);

        return new ResponseDto(responsePayloadDto);
    }

    public static EnvelopeDto createEnvelope(String version, String type, String function, String companyName, String companyCode, String nswCode, String documentTypeCode) {
        ReferenceDto referenceDto = new ReferenceDto(version, UUID.randomUUID());
        FromDto fromDto = new FromDto("CucATTP", "ATTP", "VN", "BYT", "BYT");
        ToDto toDto = new ToDto(companyName, companyCode, "VN", "NSW", "DN");
        SubjectDto subjectDto = new SubjectDto(documentTypeCode, type, function, nswCode, String.valueOf(Instant.now().atZone(ZoneId.systemDefault()).getYear()), nswCode, Instant.now());
        HeaderDto headerDto= new HeaderDto(referenceDto, fromDto, toDto, subjectDto);
        ContentDto contentDto = new ContentDto();
        BodyDto bodyDto = new BodyDto(contentDto, null);

        return new EnvelopeDto(headerDto, bodyDto, null);
    }

}
