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
import vn.gov.moit.domain.documentDetail.Document03;
import vn.gov.moit.repository.*;
import vn.gov.moit.repository.documentDetail.Document03Repository;
import vn.gov.moit.service.custom.ICompanyInfoCustomService;
import vn.gov.moit.service.custom.ws.IDocument03ServiceService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.AdvertisingProductsDto;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;
import vn.gov.moit.util.FieldMappingUtil;
import vn.gov.moit.util.MappingDetail;
import vn.gov.moit.util.exception.WSRuntimeException;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service("Document_03")
@Slf4j
public class Document03ServiceImpl extends AbstractDocumentService implements IDocument03ServiceService {

    private final DocumentRepository documentRepository;

    private final Document03Repository document03Repository;

    private final FieldMappingUtil fieldMappingUtil;

    private final NswStatusRepository nswStatusRepository;

    private final StepStatusRepository stepStatusRepository;

    private final LicenseRepository licenseRepository;

    public static ObjectMapper objectMapper = new ObjectMapper();
    static {
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.registerModule(new JSR310Module());
    }

    public Document03ServiceImpl(FileServerUtil fileServerUtil, ICompanyInfoCustomService companyInfoCustomService, DocumentAttachmentRepository documentAttachmentRepository, DocumentAttachmentMapper documentAttachmentMapper, DocumentHistoryRepository documentHistoryRepository, DocumentTypeRepository documentTypeRepository, NswStatusRepository nswStatusRepository, UserRepository userRepository, StepInProcessRepository stepInProcessRepository, ProcessRepository processRepository, ProcessDocRepository processDocRepository, StepDocRepository stepDocRepository, DocumentRepository documentRepository, Document03Repository document03Repository, StatusRepository statusRepository, FieldMappingUtil fieldMappingUtil, StepStatusRepository stepStatusRepository1, LicenseRepository licenseRepository1, ProvinceRepository provinceRepository, WardRepository wardRepository) {
        super(fileServerUtil, companyInfoCustomService, documentAttachmentRepository, documentAttachmentMapper, documentHistoryRepository, documentTypeRepository, nswStatusRepository, userRepository, stepInProcessRepository, processRepository, processDocRepository, stepDocRepository, documentRepository, statusRepository, provinceRepository, wardRepository);
        this.documentRepository = documentRepository;
        this.document03Repository = document03Repository;
        this.fieldMappingUtil = fieldMappingUtil;
        this.nswStatusRepository = nswStatusRepository;
        this.stepStatusRepository = stepStatusRepository1;
        this.licenseRepository = licenseRepository1;
    }

    @Transactional
    @Override
    public ResponseDto wsSendDocument03(@Valid HSMoi03Dto hsMoi03Dto, RequestDto requestDto){
        try {
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            Document document = documentRepository.findByNswCode(nswCode).orElse(null);
            Document03 document03 = new Document03();

            if(document == null){
                document = new Document();
            }
            else {
                document03 = this.document03Repository.findOneByDocument_Id(document.getId()).orElseThrow();
            }

            fieldMappingUtil.mappingField(hsMoi03Dto, document, MappingDetail.HSMoiToDocument_Map);
            fieldMappingUtil.mappingField(hsMoi03Dto, document03, MappingDetail.HSMoi03ToDocument03_Map);

            if(!hsMoi03Dto.getDs_noidung_qc().isEmpty()){
                List<AdvertisingProductsDto> advertisingProductsDtos = new ArrayList<>();
                for (NoiDungQCDto noiDungQCDto: hsMoi03Dto.getDs_noidung_qc()){
                    AdvertisingProductsDto advertisingProducts = new AdvertisingProductsDto();
                    fieldMappingUtil.mappingField(noiDungQCDto, advertisingProducts, MappingDetail.NoiDungQCToAdvertisingProduct_Map);
                    advertisingProductsDtos.add(advertisingProducts);
                }
                document03.setAdvertisingProducts(advertisingProductsDtos);
            }

            document.setNswCode(nswCode);
            document.setDocumentTypeCode(requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getDocumentType());
            document.setCompanyNameSymbol(hsMoi03Dto.getSo_dang_ky());
            document = this.documentRepository.save(document);
            document03.setDocument(document);

            List<DocumentAttachmentDTO> documentAttachmentDTOList = new ArrayList<DocumentAttachmentDTO>();
            for (TepTinDto docAttachment: hsMoi03Dto.getDs_teptin()){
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

            document03.setDocument(document);
            this.document03Repository.save(document03);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Da nhan ho so 03", "10", ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());

            ThongBaoNhanDuocDto thongBaoNhanDuocDto = new ThongBaoNhanDuocDto(Instant.now());
            envelopeDto.getBody().getContent().setThongbao(thongBaoNhanDuocDto);
            PayloadDto responsePayloadDto = new PayloadDto(envelopeDto);

            return new ResponseDto(responsePayloadDto);
        }
        catch (Exception ex){
            log.error(ex.getMessage(), ex);
            String companyName = requestDto.getRequestPayload().getEnvelope().getHeader().getTo().getName();
            String companyCode = requestDto.getRequestPayload().getEnvelope().getHeader().getTo().getIdentity();
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            String documentTypeCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getDocumentType();
            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Khong nhan duoc ho so 03", "10", ServiceMessageConstant.MsgFunction.RESPONSE_ERROR_FUNCTION, companyName, companyCode, nswCode, documentTypeCode);
            throw new WSRuntimeException(AppConstant.ExceptionConstant.WebServiceExceptionMessage.SYSTEM_ERROR, envelopeDto);
        }
    }

    @Transactional
    @Override
    public ResponseDto wsUpdateDocument03(@Valid HoSoSuaDto hoSoSuaDto, RequestDto requestDto){
        try {
            String nswCode = requestDto.getRequestPayload().getEnvelope().getHeader().getSubject().getReference();
            Document oldDocument = this.documentRepository.findByNswCode(nswCode).orElseThrow();
            Document03 document03 = this.document03Repository.findOneByDocument_Id(oldDocument.getId()).orElseThrow();
            HSMoi03Dto hsMoi03Dto = Document03ServiceImpl.objectMapper.convertValue(hoSoSuaDto.getHoso(), HSMoi03Dto.class);

            Document document = new Document();

            fieldMappingUtil.mappingField(hsMoi03Dto, document, MappingDetail.HSMoiToDocument_Map);
            fieldMappingUtil.mappingField(hsMoi03Dto, document03, MappingDetail.HSMoi03ToDocument03_Map);

            if(!hsMoi03Dto.getDs_noidung_qc().isEmpty()){
                List<AdvertisingProductsDto> advertisingProductsDtos = new ArrayList<>();
                for (NoiDungQCDto noiDungQCDto: hsMoi03Dto.getDs_noidung_qc()){
                    AdvertisingProductsDto advertisingProducts = new AdvertisingProductsDto();
                    fieldMappingUtil.mappingField(noiDungQCDto, advertisingProducts, MappingDetail.NoiDungQCToAdvertisingProduct_Map);
                    advertisingProductsDtos.add(advertisingProducts);
                }
                document03.setAdvertisingProducts(advertisingProductsDtos);
            }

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

            document03.setDocument(document);
            document.setCompanyNameSymbol(hsMoi03Dto.getSo_dang_ky());
            this.document03Repository.save(document03);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("cap nhat ho so 03", "10", ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());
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
            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Cap nhat ho so that bai", "10", ServiceMessageConstant.MsgFunction.RESPONSE_ERROR_FUNCTION, companyName, companyCode, nswCode, documentTypeCode);
            throw new WSRuntimeException(AppConstant.ExceptionConstant.WebServiceExceptionMessage.SYSTEM_ERROR, envelopeDto);
        }
    }
}
