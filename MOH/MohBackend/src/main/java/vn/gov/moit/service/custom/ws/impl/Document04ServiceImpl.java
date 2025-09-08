package vn.gov.moit.service.custom.ws.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.documentDetail.Document04;
import vn.gov.moit.repository.*;
import vn.gov.moit.repository.documentDetail.Document04Repository;
import vn.gov.moit.service.custom.ICompanyInfoCustomService;
import vn.gov.moit.service.custom.ws.IDocument04ServiceService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.Document04Dto;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.custom.ws.HSMoi04Dto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.service.mapper.Document04Mapper;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;
import vn.gov.moit.service.mapper.DocumentMapper;
import vn.gov.moit.util.FieldMappingUtil;
import vn.gov.moit.util.MappingDetail;
import vn.gov.moit.util.exception.WSRuntimeException;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("Document_04")
@Slf4j
public class Document04ServiceImpl extends AbstractDocumentService implements IDocument04ServiceService {

    private final Document04Mapper document04Mapper;

    private final DocumentMapper documentMapper;

    private final Document04Repository document04Repository;

    private final DocumentRepository documentRepository;

    private final NswStatusRepository nswStatusRepository;

    private final StatusRepository statusRepository;

    private final LicenseRepository licenseRepository;

    private final StepStatusRepository stepStatusRepository;

    private final FieldMappingUtil fieldMappingUtil;

    public static ObjectMapper objectMapper = new ObjectMapper();
    static {
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.registerModule(new JSR310Module());
    }

    public Document04ServiceImpl(FileServerUtil fileServerUtil, ICompanyInfoCustomService companyInfoCustomService, DocumentAttachmentRepository documentAttachmentRepository, DocumentAttachmentMapper documentAttachmentMapper, DocumentHistoryRepository documentHistoryRepository, DocumentTypeRepository documentTypeRepository, NswStatusRepository nswStatusRepository, UserRepository userRepository, StepInProcessRepository stepInProcessRepository, ProcessRepository processRepository, ProcessDocRepository processDocRepository, StepDocRepository stepDocRepository, DocumentRepository documentRepository, Document04Mapper document04Mapper, DocumentMapper documentMapper, Document04Repository document04Repository,
                                 StatusRepository statusRepository, LicenseRepository licenseRepository, StepStatusRepository stepStatusRepository, FieldMappingUtil fieldMappingUtil, ProvinceRepository provinceRepository, WardRepository wardRepository) {
        super(fileServerUtil, companyInfoCustomService, documentAttachmentRepository, documentAttachmentMapper, documentHistoryRepository, documentTypeRepository, nswStatusRepository, userRepository, stepInProcessRepository, processRepository, processDocRepository, stepDocRepository, documentRepository, statusRepository, provinceRepository, wardRepository);
        this.document04Mapper = document04Mapper;
        this.documentMapper = documentMapper;
        this.document04Repository = document04Repository;
        this.documentRepository = documentRepository;
        this.nswStatusRepository = nswStatusRepository;
        this.statusRepository = statusRepository;
        this.licenseRepository = licenseRepository;
        this.stepStatusRepository = stepStatusRepository;
        this.fieldMappingUtil = fieldMappingUtil;
    }

    @Transactional
    @Override
    public ResponseDto wsSendDocument04(@Valid HSMoi04Dto hsMoi04Dto, RequestDto requestDto){
        try {
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            Document document = documentRepository.findByNswCode(nswCode).orElse(null);
            Document04 document04 = new Document04();

            if(document == null){
                document = new Document();
            }
            else {
                document04 = this.document04Repository.findOneByDocument_Id(document.getId()).orElseThrow();
            }

            fieldMappingUtil.mappingField(hsMoi04Dto, document, MappingDetail.HSMoiToDocument_Map);
            this.setAddressInfoToDocument(document, document.getProvinceCode(), document.getWardCode(), document.getProductionProvinceCode(), document.getProductionWardCode());    // set quan hệ với các danh mục địa chỉ


            document.setNswCode(nswCode);
            document.setDocumentTypeCode(requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getDocumentType());
            document = this.documentRepository.save(document);
            document04.setDocument(document);

            document04 = this.document04Repository.save(document04);

            List<DocumentAttachmentDTO> documentAttachmentDTOList = new ArrayList<DocumentAttachmentDTO>();
            for (TepTinDto docAttachment: hsMoi04Dto.getDs_teptin()){
                DocumentAttachmentDTO newDocAttach = new DocumentAttachmentDTO();
                fieldMappingUtil.mappingField(docAttachment, newDocAttach, MappingDetail.DSTepTinToDocumentAttachment_Map);
                documentAttachmentDTOList.add(newDocAttach);
            }

            document.setDocAttachmentLists(documentAttachmentDTOList.stream().map(documentAttachmentMapper::toEntity).collect(Collectors.toSet()));
            document = this.documentRepository.save(document);

            this.wsInitDocument(document, documentAttachmentDTOList);

            NswStatus nswStatus = this.nswStatusRepository.findByCode(ProcessActionDocEnum.WAIT_FOR_APPROVE.name()).orElse(null);
            document.setNswStatus(nswStatus);

            if(nswStatus != null){
                document.setNswStatusName((nswStatus.getName()));
                document.setNswStatusCode(nswStatus.getCode());
            }

            document04.setDocument(document);
            this.document04Repository.save(document04);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Da nhan ho so 04", "10", ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());

            ThongBaoNhanDuocDto thongBaoNhanDuocDto = new ThongBaoNhanDuocDto(Instant.now());
            envelopeDto.getBody().getContent().setThongbao(thongBaoNhanDuocDto);
            PayloadDto responsePayloadDto = new PayloadDto(envelopeDto);

            return new ResponseDto(responsePayloadDto);
        }
        catch (Exception ex){
            log.error(ex.getMessage());
            String companyName = requestDto.getRequestPayload().getEnvelope().getHeader().getTo().getName();
            String companyCode = requestDto.getRequestPayload().getEnvelope().getHeader().getTo().getIdentity();
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            String documentTypeCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getDocumentType();
            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Khong nhan duoc ho so 04", "10", ServiceMessageConstant.MsgFunction.RESPONSE_ERROR_FUNCTION, companyName, companyCode, nswCode, documentTypeCode);
            throw new WSRuntimeException(AppConstant.ExceptionConstant.WebServiceExceptionMessage.SYSTEM_ERROR, envelopeDto);
        }
    }

    @Transactional
    @Override
    public ResponseDto wsUpdateDocument04(@Valid HoSoSuaDto hoSoSuaDto, RequestDto requestDto){
        try {
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            Document oldDocument = this.documentRepository.findByNswCode(nswCode).orElseThrow();
            Document04 document04 = this.document04Repository.findOneByDocument_Id(oldDocument.getId()).orElseThrow();
            HSMoi04Dto hsMoi04Dto = Document04ServiceImpl.objectMapper.convertValue(hoSoSuaDto.getHoso(), HSMoi04Dto.class);

            Document document = new Document();
            fieldMappingUtil.mappingField(hsMoi04Dto, document, MappingDetail.HSMoiToDocument_Map);
            this.setAddressInfoToDocument(document, document.getProvinceCode(), document.getWardCode(), document.getProductionProvinceCode(), document.getProductionWardCode());    // set quan hệ với các danh mục địa chỉ

            document.setId(oldDocument.getId());
            document.setOldNswStatusId(oldDocument.getNswStatus() != null ? oldDocument.getNswStatus().getId(): null);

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

            document.setSoHuuLoaiGiayToMuaBan(WebServiceImpl.getTextSoHuuLoaiGiayToMuaBan(document.getLoaiGiayToMuaBan()));

            // set lại thông tin giấy phép cũ
            if(oldDocument.getLicense() != null){
                document.setLicense(this.licenseRepository.findById(oldDocument.getLicense().getId()).orElse(null));
            }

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

            document.setProcesserId(oldDocument.getProcesserId());
            document.setProcesserName(oldDocument.getProcesserName());
            document.setProcessingStepDocId(oldDocument.getProcessingStepDocId());
            document.setProcessingStepDocName(oldDocument.getProcessingStepDocName());
            document.setStepStt(oldDocument.getStepStt());

            this.documentRepository.save(document);

            document04.setDocument(document);
            this.document04Repository.save(document04);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("cap nhat ho so 04", "10", ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());
            ThongBaoNhanDuocDto thongBaoNhanDuocDto = new ThongBaoNhanDuocDto(Instant.now());
            envelopeDto.getBody().getContent().setThongbao(thongBaoNhanDuocDto);
            PayloadDto payloadDto = new PayloadDto(envelopeDto);

            return new ResponseDto(payloadDto);
        }
        catch (Exception ex){
            log.error(ex.getMessage(), ex);
            String companyName = requestDto.getRequestPayload().getEnvelope().getHeader().getTo().getName();
            String companyCode = requestDto.getRequestPayload().getEnvelope().getHeader().getTo().getIdentity();
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            String documentTypeCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getDocumentType();
            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("cap nhat ho so 04 that bai", "10", ServiceMessageConstant.MsgFunction.RESPONSE_ERROR_FUNCTION, companyName, companyCode, nswCode, documentTypeCode);
            throw new WSRuntimeException(AppConstant.ExceptionConstant.WebServiceExceptionMessage.SYSTEM_ERROR, envelopeDto);
        }
    }


}
