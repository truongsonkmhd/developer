package vn.gov.moit.service.custom.ws.impl;

import com.google.common.base.Strings;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.Process;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.service.custom.ICompanyInfoCustomService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;
import vn.gov.moit.util.FieldMappingUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

@Slf4j
public abstract class AbstractDocumentService {

    protected DocumentRepository documentRepository;
    protected StepDocRepository stepDocRepository;
    protected ProcessDocRepository processDocRepository;
    protected ProcessRepository processRepository;
    protected StepInProcessRepository stepInProcessRepository;
    protected UserRepository userRepository;
    protected NswStatusRepository nswStatusRepository;
    protected DocumentTypeRepository documentTypeRepository;
    protected DocumentHistoryRepository documentHistoryRepository;
    protected DocumentAttachmentMapper documentAttachmentMapper;
    protected DocumentAttachmentRepository documentAttachmentRepository;
    protected ProvinceRepository provinceRepository;
    protected WardRepository wardRepository;

    @Autowired
    protected StatusRepository statusRepository;

    protected ICompanyInfoCustomService companyInfoCustomService;
    protected final FileServerUtil fileServerUtil;

    @Value("${process-document.day-word}")
    protected List<String> DAY_WORD; // danh sách ngày làm việc trong tuần

    @Value("${file-server-util.call-api.base-url}")
    protected String BASE_URL_FILE_SERVICE;

    public AbstractDocumentService(
        FileServerUtil fileServerUtil,
        ICompanyInfoCustomService companyInfoCustomService,
        DocumentAttachmentRepository documentAttachmentRepository,
        DocumentAttachmentMapper documentAttachmentMapper,
        DocumentHistoryRepository documentHistoryRepository,
        DocumentTypeRepository documentTypeRepository,
        NswStatusRepository nswStatusRepository,
        UserRepository userRepository,
        StepInProcessRepository stepInProcessRepository,
        ProcessRepository processRepository,
        ProcessDocRepository processDocRepository,
        StepDocRepository stepDocRepository,
        DocumentRepository documentRepository,
        StatusRepository statusRepository,
        ProvinceRepository provinceRepository,
        WardRepository wardRepository
    ) {
        this.fileServerUtil = fileServerUtil;
        this.companyInfoCustomService = companyInfoCustomService;
        this.documentAttachmentRepository = documentAttachmentRepository;
        this.documentAttachmentMapper = documentAttachmentMapper;
        this.documentHistoryRepository = documentHistoryRepository;
        this.documentTypeRepository = documentTypeRepository;
        this.nswStatusRepository = nswStatusRepository;
        this.userRepository = userRepository;
        this.stepInProcessRepository = stepInProcessRepository;
        this.processRepository = processRepository;
        this.processDocRepository = processDocRepository;
        this.stepDocRepository = stepDocRepository;
        this.documentRepository = documentRepository;
        this.statusRepository = statusRepository;
        this.provinceRepository = provinceRepository;
        this.wardRepository = wardRepository;
    }

    /**
     * update thêm các thông tin khởi tạo của Hồ Sơ (Trạng thái, quy trình, người xử lý, lich sử, ....)
     * @param document
     */
    @Transactional
    public void wsInitDocument(Document document, List<DocumentAttachmentDTO> documentAttachmentDtoList) {
        try {
            boolean isSupplementReq = false;
            //Nếu đang trạng thai yêu cau bo sung để set lịch sử document
            if(document.getNswStatusCode() != null && document.getNswStatusCode().equals(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name())){
                isSupplementReq = true;
            }

            // set trạng thái (chờ duyệt)
            NswStatus nswStatus = this.nswStatusRepository.findByCode(ProcessActionDocEnum.WAIT_FOR_APPROVE.name()).orElse(null);
            document.setNswStatus(nswStatus);
            Status status = this.statusRepository.findByCode("WAIT_FOR_APPROVE").orElse(null);
            document.setStatus(status);
            if (nswStatus != null) {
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

            // loại hồ sơ (lấy từ loại thủ tục)
            if (document.getDocumentType() == null) {
                String documentTypeCode = !Strings.isNullOrEmpty(document.getDocumentTypeCode())
                    ? document.getDocumentTypeCode()
                    : document.getLoaiThuTuc();
                DocumentType documentType =
                    this.documentTypeRepository.findByCode(documentTypeCode).orElseThrow(
                            () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                        );
                document.setDocumentType(documentType);
                document.setDocumentTypeCode(documentType.getCode());
                document.setDocumentTypeName(documentType.getName());
            }

            // tính thời hạn trả kết quả xử lý hồ sơ \\ // 20250619: thay đổi: khi xác nhận thanh toán phí mới bắt đầu tính thời gian hẹn trả kết quả
            DocumentType documentType =
                this.documentTypeRepository.findById(document.getDocumentType().getId()).orElseThrow(
                        () -> new RuntimeException("DocumentType not found!")
                    );
            //document.setProcessDeadlineTime(calculatorProcessDeadlineTimeOfDocument(now, documentType.getDocumentProcessingTime()));
            document.setReceiveTime(null);
            document.setProcessDeadlineTime(null);

            List<DocumentAttachment> existingAttachments = documentAttachmentRepository.findAllByDocument_Id(document.getId());
            if (!existingAttachments.isEmpty()) {
                documentAttachmentRepository.deleteAll(existingAttachments);
            }

            this.documentRepository.save(document);

            // tạo quy trình \\
            // quy trình xử lý hồ sơ \\
            Process process =
                this.processRepository.findById(documentType.getProcess().getId()).orElseThrow(
                        () -> new RuntimeException("Can not find Process!")
                    );
            document.setProcess(this.cloneProcessAndStepInProcess(process));
            // quy trình điều chỉnh giấy phép
            Process processEditLicense =
                this.processRepository.findById(documentType.getEditLicenseProcess().getId()).orElseThrow(
                        () -> new RuntimeException("Can not find EditLicenseProcess!")
                    );
            document.setEditLicenseProcess(this.cloneProcessAndStepInProcess(processEditLicense));
            // quy trình thu hồi giấy phép
            Process processRetrieveLicense =
                this.processRepository.findById(documentType.getRetrieveLicenseProcess().getId()).orElseThrow(
                        () -> new RuntimeException("Can not find RetrieveLicenseProcess!")
                    );
            document.setRetrieveLicenseProcess(this.cloneProcessAndStepInProcess(processRetrieveLicense));

            // set trạng thái cho hồ sơ \\
            if (document.getProcess().getInitStepStatus() != null) {
                document.setStepStatus(document.getProcess().getInitStepStatus());
                document.setStepStatusName(document.getProcess().getInitStepStatus().getName());
            }
            // set thông tin quy trình (bước đang xử lý và nguời đang xử lý)
            StepDoc firstStepDoc =
                this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
                    .stream()
                    .filter(ele -> ele.getSttInProcess() == 1L)
                    .findFirst()
                    .orElse(null);
            if (firstStepDoc != null) {
                document.setProcessingStepDocId(firstStepDoc.getId());
                document.setProcessingStepDocName(firstStepDoc.getName());
                if (firstStepDoc.getDefaultUser() != null) {
                    document.setProcesserId(firstStepDoc.getDefaultUser().getId());
                    document.setProcesserName(firstStepDoc.getDefaultUser().getFullName());
                }
            }
            this.documentRepository.save(document);

            // lưu thông tin file đính kèm \\
            if (documentAttachmentDtoList != null && !documentAttachmentDtoList.isEmpty()) {
                documentAttachmentDtoList = documentAttachmentDtoList
                    .stream()
                    .sorted((e1, e2) -> {
                        try {
                            return e1.getStt() - e2.getStt();
                        } catch (Exception ignored) {}
                        return 0;
                    })
                    .toList();
                AtomicInteger sttAtomic = new AtomicInteger(1);
                List<DocumentAttachment> documentAttachmentList = documentAttachmentDtoList
                    .stream()
                    .map(documentAttachmentDTO -> {
                        DocumentAttachment documentAttachment = this.documentAttachmentMapper.toEntity(documentAttachmentDTO);
                        documentAttachment.setId(null);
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

                        return documentAttachment;
                    })
                    .toList();

                document.setDocAttachmentLists(new HashSet<>(this.documentAttachmentRepository.saveAll(documentAttachmentList)));
            }

            // ghi lịch sử \\
            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setDocument(document);
            documentHistory.setAction(ProcessActionDocEnum.WAIT_FOR_APPROVE.name());
            documentHistory.setTitle(ServiceMessageConstant.NSW_NAME + (isSupplementReq ? " gửi hồ sơ chỉnh sửa, bổ sung giấy phép" : " gửi hồ sơ đề nghị cấp phép"));
            documentHistory.setContent(ServiceMessageConstant.NSW_NAME + (isSupplementReq ? " gửi hồ sơ chỉnh sửa, bổ sung giấy phép" : " gửi hồ sơ đề nghị cấp phép"));
            documentHistory.setReason("");
            documentHistory.setIsCallNsw(false);
            documentHistory.setIsSuccess(true);
            documentHistory.setProcessingTime(Instant.now());
            documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
            this.documentHistoryRepository.save(documentHistory);

            // cập nhật thông tin doanh nghiệp (CompanyInfo)
            this.companyInfoCustomService.updateCompanyInfoAsync(document);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw ex;
        }
    }

    // utils \\
    private StepDoc convertToStepDoc(StepInProcess stepInProcess, String... ignoreField) {
        StepDoc result = new StepDoc();
        BeanUtils.copyProperties(stepInProcess, result, ignoreField);
        return result;
    }

    /**
     *  Hàm thực hiện clone lại dữ liệu Quy Trình (bao gồm cả bước quy trình) -> sang quy trình cho hồ sơ
     * @param process : Quy trình cần clone
     */
    private ProcessDoc cloneProcessAndStepInProcess(Process process) {
        ProcessDoc processDoc = new ProcessDoc();
        processDoc.setName(process.getName());
        processDoc.setCode(process.getCode());
        processDoc.setLoaiQuyTrinh(process.getLoaiQuyTrinh());
        processDoc.setInitStepStatus(process.getInitStepStatus()); // thông tin trạng thái khởi tạo
        processDoc.setInitNSWWithDrawStatus(process.getInitNSWWithDrawStatus()); // thông tin trạng thái khi doanh nghiệp gửi yêu cầu rút hồ sơ
        processDoc.setApproveNSWWithDrawStatus(process.getApproveNSWWithDrawStatus()); // thông tin trạng thái khi doanh nghiêp gửi yêu cầu rút hồ sơ trước khi tiếp nhận hoặc là khi cán bộ BCT đồng ý yêu cầu rút (TH gửi yêu cầu rút sau khi BCT tiép nhận hồ sơ)
        processDoc.setInitNSWEditStatus(process.getInitNSWEditStatus()); // thông tin trạng thái khi doanh nghiệp guửi yêu cầu SDBS hồ sơ sau khi tiếp nhận hồ sơ
        processDoc.setApproveNSWEditStatus(process.getApproveNSWEditStatus()); // thông tin trạng thái khi cán bộ BCT đồng ý yêu cầu SDBS của doanh nghiêpp (TH gửi yêu cầu SDBS sau khi BCT tiép nhận hồ sơ)
        processDoc.setRecievePaidInfoNswStatus(process.getRecievePaidInfoNswStatus()); // thông tin trạng thái khi doanh nghiệp gửi kết quả thanh toán phí
        if (!LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(process.getLoaiQuyTrinh())) { // nếu là quy trình xử lý thì thêm người active người ở bước đầu tiên
            processDoc.setUserGroups(
                process
                    .getUserGroups()
                    .stream()
                    .map(ele -> {
                        UserGroup userGroup = new UserGroup();
                        userGroup.setId(ele.getId());
                        return userGroup;
                    })
                    .collect(Collectors.toSet())
            );
        }
        processDoc = this.processDocRepository.save(processDoc);

        List<StepInProcess> stepInProcessList =
            this.stepInProcessRepository.findAllByProcess_Id(process.getId())
                .stream()
                .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess())
                .toList();

        ProcessDoc finalProcessDoc = processDoc;
        List<StepDoc> stepDocList = stepInProcessList
            .stream()
            .map(stepInProcess -> {
                StepDoc stepDoc = this.convertToStepDoc(stepInProcess);
                stepDoc.setId(null);
                if (stepDoc.getSttInProcess() == 1 && LoaiQuyTrinhEnum.QuyTrinhXuLyHoSo.equals(process.getLoaiQuyTrinh())) {
                    // nếu là bước đầu tiên của quy trình xử lý hồ sơ thì gắn người vào luôn (lấy từ nhóm người dùng ra)
                    stepDoc.setIsProcessing(true);
                    stepDoc.setUserInStepDocs(
                        this.userRepository.findAllByUserGroups_Id(stepDoc.getUserGroup().getId())
                            .stream()
                            .map(ele -> {
                                User user = new User();
                                user.setId(ele.getId());
                                return user;
                            })
                            .collect(Collectors.toSet())
                    );
                } else stepDoc.setIsProcessing(false);

                stepDoc.setProcessDoc(finalProcessDoc);
                stepDoc.setUserGroup(stepInProcess.getUserGroup());
                stepDoc.setDefaultUser(stepInProcess.getDefaultUser());
                stepDoc.setIsActionCompleted(false);

                return stepDoc;
            })
            .collect(Collectors.toList());
        this.stepDocRepository.saveAll(stepDocList);
        return processDoc;
    }

    /**
     *  hàm thực hiện tính toán thời gian hạn trả kết quả xử lý hồ sơ
     * @param now   : thời gian bắt đầu tính
     * @param documentProcessingTimeNumber  : thời gian được phép xử lý hồ sơ (số ngày tối đa để xử lý hồ sơ)
     * @return      : thời gian hạn trả kết quả
     */
    public Instant calculatorProcessDeadlineTimeOfDocument(Instant now, Double documentProcessingTimeNumber) {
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

    protected void setAddressInfoToDocument(Document document, String provinceCode, String wardCode, String productProvinceCode, String productWardCode){
        if(document == null) return;

        Province province = this.provinceRepository.findByCode(provinceCode).orElse(null);
        document.setProvince(province);
        if(province != null) {
            document.setProvinceName(province.getName());
            document.setProvinceCode(province.getCode());
        }

        Ward ward = this.wardRepository.findByCode(wardCode).orElse(null);
        document.setWard(ward);
        if(ward != null) {
            document.setWardName(ward.getName());
            document.setWardCode(ward.getCode());
        }

        Province productProvince = this.provinceRepository.findByCode(productProvinceCode).orElse(null);
        document.setProductionProvince(productProvince);
        if(productProvince != null) {
            document.setProductionProvinceName(productProvince.getName());
            document.setProductionProvinceCode(productProvince.getCode());
        }

        Ward productWard = this.wardRepository.findByCode(productWardCode).orElse(null);
        document.setProductionWard(productWard);
        if(productWard != null) {
            document.setProductionWardName(productWard.getName());
            document.setProductionWardCode(productWard.getCode());
        }
    }
}
