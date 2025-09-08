package vn.gov.moit.p07;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.compress.utils.FileNameUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.enumeration.SyncActionType;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.SyncDVCHistoryRepository;
import vn.gov.moit.service.custom.dvc.QueueService;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.InvoiceDto;
import vn.gov.moit.service.dto.custom.*;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.FieldMappingUtil;
import vn.gov.moit.util.MappingDetail;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

import java.text.MessageFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Log4j2
public class Nsw07BackendServiceImpl implements Nsw07BackendService {

    @Value("${back-end-util.base-url}")
    public String Byt_Backend_Url;

    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    private final CallApiUtil callApiUtil;

    private final FieldMappingUtil fieldMappingUtil;

    private final RabbitTemplate rabbitTemplate;

    private final SyncDVCHistoryRepository syncDVCHistoryRepository;

    private final QueueService queueService;

    @Value("${queue.main_exchange}")
    private String MAIN_EXCHANGE;
    @Value("${queue.dvc}")
    private String DVC_ROUTING_KEY = "dvc";
    public static final String FUNCTION_SUCCESS = "99";
    public static final String FUNCTION_FAILED = "00";


    public Nsw07BackendServiceImpl(CallApiUtil callApiUtil, FieldMappingUtil fieldMappingUtil, RabbitTemplate rabbitTemplate, DocumentRepository documentRepository, SyncDVCHistoryRepository syncDVCHistoryRepository, QueueService queueService) {
        this.callApiUtil = callApiUtil;
        this.fieldMappingUtil = fieldMappingUtil;
        this.rabbitTemplate = rabbitTemplate;
        this.documentRepository = documentRepository;
        this.syncDVCHistoryRepository = syncDVCHistoryRepository;
        this.queueService = queueService;
    }

    private static ObjectMapper OBJECTMAPPER = new ObjectMapper();
    private final DocumentRepository documentRepository;

    static {
        OBJECTMAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        OBJECTMAPPER.registerModule(new JSR310Module());
    }

    @Transactional(readOnly = true)
    @Override
    public ResponseDto sendDocument04(DocumentDetailDto documentDetailDto) {
        String retryQueueMessage = "document04.send.retry";
        try {
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            HSMoi04Dto hsMoi04Dto = new HSMoi04Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi04Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi04Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi04Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi04Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi04Dto.setPhuong_xa(documentProcessorDto.getWard().getName());
            hsMoi04Dto.setMa_tinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getCode());
            hsMoi04Dto.setTinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getName());
            hsMoi04Dto.setMa_phuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getCode());
            hsMoi04Dto.setPhuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getName());

            hsMoi04Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi04Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi04Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi04Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());
            hsMoi04Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());

            List<DocumentAttachmentDTO> documentAttachmentDTOList = documentProcessorDto.getDocAttachmentLists().stream().toList();
            List<TepTinDto> DS_Teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentAttachmentDTOList) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                DS_Teptin.add(tepTinDto);
            }

            hsMoi04Dto.setDs_teptin(DS_Teptin);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Gui ho so 04", "10", "01", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), documentProcessorDto.getNswCode());
            envelopeDto.getBody().getContent().setHoso(hsMoi04Dto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);

            String apiUrl = Byt07BackendConstant.API_POST_SEND_DOCUMENT04;
            HttpMethod method = HttpMethod.POST;

            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            if (responseDto == null) {
                rabbitTemplate.convertAndSend(retryQueueMessage, new RetryMessageDto(documentDetailDto, 1));
            }
            String function = responseDto.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction();

            if (FUNCTION_SUCCESS.equals(function)) {
                queueService.sendMessageToQueue(documentProcessorDto.getNswCode(), SyncActionType.NOP_HO_SO_MOI);
            }
            return responseDto;
        } catch (Exception ex) {
            rabbitTemplate.convertAndSend(retryQueueMessage, new RetryMessageDto(documentDetailDto, 1));
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto updateDocument04(DocumentDetailDto documentDetailDto, String reason) {
        try {
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            String nswCode = documentProcessorDto.getNswCode();

            HSMoi04Dto hsMoi04Dto = new HSMoi04Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi04Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi04Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi04Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi04Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi04Dto.setPhuong_xa(documentProcessorDto.getWard().getName());
            hsMoi04Dto.setMa_tinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getCode());
            hsMoi04Dto.setTinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getName());
            hsMoi04Dto.setMa_phuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getCode());
            hsMoi04Dto.setPhuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getName());

            hsMoi04Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi04Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi04Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi04Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());
            hsMoi04Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());

            List<TepTinDto> DS_Teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentProcessorDto.getDocAttachmentLists().stream().toList()) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                DS_Teptin.add(tepTinDto);
            }

            hsMoi04Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());
            hsMoi04Dto.setDs_teptin(DS_Teptin);

            HoSoSuaDto hoSoSuaDto = new HoSoSuaDto();
            hoSoSuaDto.setHoso(hsMoi04Dto);
            hoSoSuaDto.setNgay_sua(Instant.now());
            hoSoSuaDto.setLy_do_sua(reason);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Sua ho so 04", "10", "01", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), nswCode);
            envelopeDto.getBody().getContent().setHoso_sua(hoSoSuaDto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);
            String apiUrl = Byt07BackendConstant.API_PUT_UPDATE_DOCUMENT04;
            HttpMethod method = HttpMethod.PUT;
            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            return responseDto;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto sendDocument01(DocumentDetailDto documentDetailDto) {
        try {
            String nswCode = documentDetailDto.getDocument().getNswCode();
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            HSMoi01Dto hsMoi01Dto = new HSMoi01Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi01Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi01Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi01Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi01Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi01Dto.setPhuong_xa(documentProcessorDto.getWard().getName());


            Object detailData = documentDetailDto.getDetailData();
            Document01Dto document01Dto = Nsw07BackendServiceImpl.OBJECTMAPPER.convertValue(detailData, Document01Dto.class);
            fieldMappingUtil.mappingField(document01Dto, hsMoi01Dto, MappingDetail.Document01ToHSMoi01_Map);
            hsMoi01Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());
            hsMoi01Dto.setMa_tinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getCode());
            hsMoi01Dto.setTinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getName());
            hsMoi01Dto.setMa_phuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getCode());
            hsMoi01Dto.setPhuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getName());

            hsMoi01Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi01Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi01Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi01Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());

            // chỉ tiêu chất lượng
            if(!document01Dto.getQualityIndicators().isEmpty()) {
                List<ChiTieuChatLuongDto> chiTieuChatLuongDtos = new ArrayList<>();
                for(QualityIndicatorsDto qualityIndicatorsDto : document01Dto.getQualityIndicators()){
                    ChiTieuChatLuongDto chiTieuChatLuongDto = new ChiTieuChatLuongDto();
                    fieldMappingUtil.mappingField(qualityIndicatorsDto, chiTieuChatLuongDto, MappingDetail.QualityIndicatorsToChiTieuChatLuong_Map);
                    chiTieuChatLuongDtos.add(chiTieuChatLuongDto);
                }
                hsMoi01Dto.setDs_chi_tieu_chat_luong(chiTieuChatLuongDtos);
            }


            List<TepTinDto> DS_Teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentProcessorDto.getDocAttachmentLists().stream().toList()) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                DS_Teptin.add(tepTinDto);
            }

            hsMoi01Dto.setDs_teptin(DS_Teptin);

            List<MauNhanSPDto> DS_NhanSP = new ArrayList<MauNhanSPDto>();
            for (DocumentDetailAttachmentsDto dto : document01Dto.getDocumentDetailAttachmentsDto()) {
                MauNhanSPDto mauNhanSPDto = new MauNhanSPDto();
                fieldMappingUtil.mappingField(dto, mauNhanSPDto, MappingDetail.DocumentDetailAttachmentToMauNhanSP_Map);
                DS_NhanSP.add(mauNhanSPDto);
            }

            hsMoi01Dto.setDs_nhan_sp(DS_NhanSP);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Gui ho so 01", "10", "01", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), nswCode);
            envelopeDto.getBody().getContent().setHoso(hsMoi01Dto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);

            String apiUrl = Byt07BackendConstant.API_POST_SEND_DOCUMENT01;
            HttpMethod method = HttpMethod.POST;

            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            return responseDto;
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto updateDocument01(DocumentDetailDto documentDetailDto, String reason) {
        try {
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            String nswCode = documentProcessorDto.getNswCode();

            HSMoi01Dto hsMoi01Dto = new HSMoi01Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi01Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi01Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi01Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi01Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi01Dto.setPhuong_xa(documentProcessorDto.getWard().getName());
            hsMoi01Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi01Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi01Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi01Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());
            hsMoi01Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());
            hsMoi01Dto.setMa_tinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getCode());
            hsMoi01Dto.setTinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getName());
            hsMoi01Dto.setMa_phuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getCode());
            hsMoi01Dto.setPhuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getName());


            Object detailData = documentDetailDto.getDetailData();
            Document01Dto document01Dto = Nsw07BackendServiceImpl.OBJECTMAPPER.convertValue(detailData, Document01Dto.class);
            fieldMappingUtil.mappingField(document01Dto, hsMoi01Dto, MappingDetail.Document01ToHSMoi01_Map);
            hsMoi01Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());

            // chỉ tiêu chất lượng
            if(!document01Dto.getQualityIndicators().isEmpty()) {
                List<ChiTieuChatLuongDto> chiTieuChatLuongDtos = new ArrayList<>();
                for(QualityIndicatorsDto qualityIndicatorsDto : document01Dto.getQualityIndicators()){
                    ChiTieuChatLuongDto chiTieuChatLuongDto = new ChiTieuChatLuongDto();
                    fieldMappingUtil.mappingField(qualityIndicatorsDto, chiTieuChatLuongDto, MappingDetail.QualityIndicatorsToChiTieuChatLuong_Map);
                    chiTieuChatLuongDtos.add(chiTieuChatLuongDto);
                }
                hsMoi01Dto.setDs_chi_tieu_chat_luong(chiTieuChatLuongDtos);
            }


            List<TepTinDto> DS_Teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentProcessorDto.getDocAttachmentLists().stream().toList()) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                DS_Teptin.add(tepTinDto);
            }

            hsMoi01Dto.setDs_teptin(DS_Teptin);

            List<MauNhanSPDto> DS_NhanSP = new ArrayList<MauNhanSPDto>();
            for (DocumentDetailAttachmentsDto dto : document01Dto.getDocumentDetailAttachmentsDto()) {
                MauNhanSPDto mauNhanSPDto = new MauNhanSPDto();
                fieldMappingUtil.mappingField(dto, mauNhanSPDto, MappingDetail.DocumentDetailAttachmentToMauNhanSP_Map);
                DS_NhanSP.add(mauNhanSPDto);
            }
            hsMoi01Dto.setDs_nhan_sp(DS_NhanSP);

            HoSoSuaDto hoSoSuaDto = new HoSoSuaDto();
            hoSoSuaDto.setHoso(hsMoi01Dto);
            hoSoSuaDto.setNgay_sua(Instant.now());
            hoSoSuaDto.setLy_do_sua(reason);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Sua ho so 01", "10", "01", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), nswCode);
            envelopeDto.getBody().getContent().setHoso_sua(hoSoSuaDto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);
            String apiUrl = Byt07BackendConstant.API_PUT_UPDATE_DOCUMENT01;
            HttpMethod method = HttpMethod.PUT;
            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            return responseDto;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }


    @Transactional
    @Override
    public ResponseDto updateDocument09(DocumentDetailDto documentDetailDto, String reason) {
        try {
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            String nswCode = documentProcessorDto.getNswCode();

            HSMoi09Dto hsMoi09Dto = new HSMoi09Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi09Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi09Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi09Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi09Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi09Dto.setPhuong_xa(documentProcessorDto.getWard().getName());

            hsMoi09Dto.setMa_tinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getCode());
            hsMoi09Dto.setTinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getName());
            hsMoi09Dto.setMa_phuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getCode());
            hsMoi09Dto.setPhuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getName());

            hsMoi09Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi09Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi09Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi09Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());
            hsMoi09Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());


            Object detailData = documentDetailDto.getDetailData();
            Document09Dto document09Dto = Nsw07BackendServiceImpl.OBJECTMAPPER.convertValue(detailData, Document09Dto.class);
            fieldMappingUtil.mappingField(document09Dto, hsMoi09Dto, MappingDetail.Document09ToHSMoi09_Map);
            hsMoi09Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());

            // chỉ tiêu chất lượng
            if(!document09Dto.getQualityIndicators().isEmpty()) {
                List<ChiTieuChatLuongDto> chiTieuChatLuongDtos = new ArrayList<>();
                for(QualityIndicatorsDto qualityIndicatorsDto : document09Dto.getQualityIndicators()){
                    ChiTieuChatLuongDto chiTieuChatLuongDto = new ChiTieuChatLuongDto();
                    fieldMappingUtil.mappingField(qualityIndicatorsDto, chiTieuChatLuongDto, MappingDetail.QualityIndicatorsToChiTieuChatLuong_Map);
                    chiTieuChatLuongDtos.add(chiTieuChatLuongDto);
                }
                hsMoi09Dto.setDs_chi_tieu_chat_luong(chiTieuChatLuongDtos);
            }

            List<TepTinDto> DS_Teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentProcessorDto.getDocAttachmentLists().stream().toList()) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                DS_Teptin.add(tepTinDto);
            }
            hsMoi09Dto.setDs_teptin(DS_Teptin);

            List<MauNhanSPDto> DS_NhanSP = new ArrayList<MauNhanSPDto>();
            for (DocumentDetailAttachmentsDto dto : document09Dto.getDocumentDetailAttachmentsDto()) {
                MauNhanSPDto mauNhanSPDto = new MauNhanSPDto();
                fieldMappingUtil.mappingField(dto, mauNhanSPDto, MappingDetail.DocumentDetailAttachmentToMauNhanSP_Map);
                DS_NhanSP.add(mauNhanSPDto);
            }
            hsMoi09Dto.setDs_nhan_sp(DS_NhanSP);

            HoSoSuaDto hoSoSuaDto = new HoSoSuaDto();
            hoSoSuaDto.setNgay_sua(Instant.now());
            hoSoSuaDto.setLy_do_sua(reason);
            hoSoSuaDto.setHoso(hsMoi09Dto);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Sua ho so 09", "10", "01", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), nswCode);
            envelopeDto.getBody().getContent().setHoso_sua(hoSoSuaDto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);
            String apiUrl = Byt07BackendConstant.API_PUT_UPDATE_DOCUMENT09;
            HttpMethod method = HttpMethod.PUT;
            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            return responseDto;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto sendDocument09(DocumentDetailDto documentDetailDto) {
        try {
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            HSMoi09Dto hsMoi09Dto = new HSMoi09Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi09Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi09Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi09Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi09Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi09Dto.setPhuong_xa(documentProcessorDto.getWard().getName());

            hsMoi09Dto.setMa_tinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getCode());
            hsMoi09Dto.setTinh_thanhpho_co_so_sx(documentProcessorDto.getProductionProvince().getName());
            hsMoi09Dto.setMa_phuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getCode());
            hsMoi09Dto.setPhuong_xa_co_so_sx(documentProcessorDto.getProductionWard().getName());

            hsMoi09Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi09Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi09Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi09Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());
            hsMoi09Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());

            Object detailData = documentDetailDto.getDetailData();
            Document09Dto document09Dto = Nsw07BackendServiceImpl.OBJECTMAPPER.convertValue(detailData, Document09Dto.class);
            fieldMappingUtil.mappingField(document09Dto, hsMoi09Dto, MappingDetail.Document09ToHSMoi09_Map);
            hsMoi09Dto.setTen_dia_chi_co_so_sx(documentProcessorDto.getProductionAddress());

            // chỉ tiêu chất lượng
            if(!document09Dto.getQualityIndicators().isEmpty()) {
                List<ChiTieuChatLuongDto> chiTieuChatLuongDtos = new ArrayList<>();
                for(QualityIndicatorsDto qualityIndicatorsDto : document09Dto.getQualityIndicators()){
                    ChiTieuChatLuongDto chiTieuChatLuongDto = new ChiTieuChatLuongDto();
                    fieldMappingUtil.mappingField(qualityIndicatorsDto, chiTieuChatLuongDto, MappingDetail.QualityIndicatorsToChiTieuChatLuong_Map);
                    chiTieuChatLuongDtos.add(chiTieuChatLuongDto);
                }
                hsMoi09Dto.setDs_chi_tieu_chat_luong(chiTieuChatLuongDtos);
            }

            List<TepTinDto> DS_Teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentProcessorDto.getDocAttachmentLists().stream().toList()) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                DS_Teptin.add(tepTinDto);
            }

            hsMoi09Dto.setDs_teptin(DS_Teptin);

            List<MauNhanSPDto> DS_NhanSP = new ArrayList<MauNhanSPDto>();
            for (DocumentDetailAttachmentsDto dto : document09Dto.getDocumentDetailAttachmentsDto()) {
                MauNhanSPDto mauNhanSPDto = new MauNhanSPDto();
                fieldMappingUtil.mappingField(dto, mauNhanSPDto, MappingDetail.DocumentDetailAttachmentToMauNhanSP_Map);
                DS_NhanSP.add(mauNhanSPDto);
            }

            hsMoi09Dto.setDs_nhan_sp(DS_NhanSP);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Gui ho so 09", "10", "09", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), documentProcessorDto.getNswCode());
            envelopeDto.getBody().getContent().setHoso(hsMoi09Dto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);

            String apiUrl = Byt07BackendConstant.API_POST_SEND_DOCUMENT09;
            HttpMethod method = HttpMethod.POST;

            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            return responseDto;
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto sendDocument03(DocumentDetailDto documentDetailDto) {
        try {
            String nswCode = documentDetailDto.getDocument().getNswCode();
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            HSMoi03Dto hsMoi03Dto = new HSMoi03Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi03Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi03Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi03Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi03Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi03Dto.setPhuong_xa(documentProcessorDto.getWard().getName());

            hsMoi03Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi03Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi03Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi03Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());
            hsMoi03Dto.setSo_dang_ky(documentDetailDto.getDocument().getCompanyNameSymbol());

            Object detailData = documentDetailDto.getDetailData();
            Document03Dto document03Dto = Nsw07BackendServiceImpl.OBJECTMAPPER.convertValue(detailData, Document03Dto.class);
            fieldMappingUtil.mappingField(document03Dto, hsMoi03Dto, MappingDetail.Document03ToHSMoi03_Map);

            List<TepTinDto> ds_teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentProcessorDto.getDocAttachmentLists().stream().toList()) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                ds_teptin.add(tepTinDto);
            }

            hsMoi03Dto.setDs_teptin(ds_teptin);

            // Map sản phẩm quảng cáo
            List<NoiDungQCDto> ds_noidungqc = new ArrayList<NoiDungQCDto>();
            for (AdvertisingProductsDto advertisingProductsDto : document03Dto.getAdvertisingProducts().stream().toList()) {
                NoiDungQCDto noiDungQCDto = new NoiDungQCDto();
                fieldMappingUtil.mappingField(advertisingProductsDto, noiDungQCDto, MappingDetail.AdvertisingProductToNoiDungQC_Map);
                ds_noidungqc.add(noiDungQCDto);
            }

            hsMoi03Dto.setDs_noidung_qc(ds_noidungqc);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Gui ho so 03", "10", "03", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), documentProcessorDto.getNswCode());
            envelopeDto.getBody().getContent().setHoso(hsMoi03Dto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);

            String apiUrl = Byt07BackendConstant.API_POST_SEND_DOCUMENT03;
            HttpMethod method = HttpMethod.POST;

            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            return responseDto;
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto updateDocument03(DocumentDetailDto documentDetailDto, String reason) {
        try {
            DocumentProcessorDto documentProcessorDto = documentDetailDto.getDocument();
            String nswCode = documentProcessorDto.getNswCode();

            HSMoi03Dto hsMoi03Dto = new HSMoi03Dto();

            fieldMappingUtil.mappingField(documentProcessorDto, hsMoi03Dto, MappingDetail.DocumentProcessorToHSMoi_Map);
            hsMoi03Dto.setMa_tinh_thanhpho(documentProcessorDto.getProvince().getCode());
            hsMoi03Dto.setTinh_thanhpho(documentProcessorDto.getProvince().getName());
            hsMoi03Dto.setMa_phuong_xa(documentProcessorDto.getWard().getCode());
            hsMoi03Dto.setPhuong_xa(documentProcessorDto.getWard().getName());

            hsMoi03Dto.setTen_nguoi_ky(documentDetailDto.getDocument().getSigner());
            hsMoi03Dto.setChuc_danh(documentDetailDto.getDocument().getSignerPosition());
            hsMoi03Dto.setDia_diem_ky(documentDetailDto.getDocument().getSignPlace());
            hsMoi03Dto.setNgay_ky(documentDetailDto.getDocument().getSignDate());
            hsMoi03Dto.setSo_dang_ky(documentDetailDto.getDocument().getCompanyNameSymbol());

            Object detailData = documentDetailDto.getDetailData();
            Document03Dto document03Dto = Nsw07BackendServiceImpl.OBJECTMAPPER.convertValue(detailData, Document03Dto.class);
            fieldMappingUtil.mappingField(document03Dto, hsMoi03Dto, MappingDetail.Document03ToHSMoi03_Map);

            List<TepTinDto> DS_Teptin = new ArrayList<TepTinDto>();
            for (DocumentAttachmentDTO documentAttachmentDTO : documentProcessorDto.getDocAttachmentLists().stream().toList()) {
                TepTinDto tepTinDto = new TepTinDto();
                fieldMappingUtil.mappingField(documentAttachmentDTO, tepTinDto, MappingDetail.DocumentAttachmentToTeptin_Map);
                DS_Teptin.add(tepTinDto);
            }

            hsMoi03Dto.setDs_teptin(DS_Teptin);

            // Map sản phẩm quảng cáo
            List<NoiDungQCDto> ds_noidungqc = new ArrayList<NoiDungQCDto>();
            for (AdvertisingProductsDto advertisingProductsDto : document03Dto.getAdvertisingProducts().stream().toList()) {
                NoiDungQCDto noiDungQCDto = new NoiDungQCDto();
                fieldMappingUtil.mappingField(advertisingProductsDto, noiDungQCDto, MappingDetail.AdvertisingProductToNoiDungQC_Map);
                ds_noidungqc.add(noiDungQCDto);
            }

            hsMoi03Dto.setDs_noidung_qc(ds_noidungqc);

            HoSoSuaDto hoSoSuaDto = new HoSoSuaDto();
            hoSoSuaDto.setNgay_sua(Instant.now());
            hoSoSuaDto.setLy_do_sua(reason);
            hoSoSuaDto.setHoso(hsMoi03Dto);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Sua ho so 03", "10", "01", documentProcessorDto.getCompanyName(), documentProcessorDto.getCompanyCode(), documentProcessorDto.getLoaiThuTuc(), nswCode);
            envelopeDto.getBody().getContent().setHoso_sua(hoSoSuaDto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);
            String apiUrl = Byt07BackendConstant.API_PUT_UPDATE_DOCUMENT03;
            HttpMethod method = HttpMethod.PUT;
            ResponseDto responseDto = this.postDto(apiUrl, method, requestDto, null);
            return responseDto;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto payment(String nswCode, InvoiceDto invoiceDto) {
        try {
            Document document = documentRepository.findByNswCode(nswCode).orElseThrow();
            DNNopPhiDto dnNopPhiDto = new DNNopPhiDto();
            TepTinDto tepTinDto = new TepTinDto();

            tepTinDto.setLoai(FileNameUtils.getExtension(invoiceDto.getFileName()));
            tepTinDto.setTen(invoiceDto.getFileName());
            tepTinDto.setNoi_dung(invoiceDto.getFileBase64Content());

            dnNopPhiDto.setNoi_dung_nop_phi(invoiceDto.getMessage());
            dnNopPhiDto.setNgay_thanh_toan(invoiceDto.getPaymentDate());
            dnNopPhiDto.setNguoi_nop_tien(invoiceDto.getHandler());
            dnNopPhiDto.setSo_dien_thoai(invoiceDto.getPhone());
            dnNopPhiDto.setMa_giao_dich(invoiceDto.getInvoiceNumber());
            dnNopPhiDto.setMa(invoiceDto.getCode());
            dnNopPhiDto.setTen_le_phi(invoiceDto.getPaymentInfor().getAmountRePayables().get(0).getName());
            dnNopPhiDto.setSo_tien(invoiceDto.getPaymentInfor().getAmountRePayables().get(0).getAmount());
            dnNopPhiDto.setTep_tin(tepTinDto);

            String apiUrl = Byt07BackendConstant.API_POST_PAYMENT;
            HttpMethod method = HttpMethod.POST;

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Thanh toan", "11", "05", document.getCompanyName(), document.getCompanyCode(), document.getDocumentTypeCode(), nswCode);
            envelopeDto.getBody().getContent().setDn_nop_phi(dnNopPhiDto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);

            return postDto(apiUrl, method, requestDto, null);
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }


    @Transactional
    @Override
    public ResponseDto reportFix(ProcessDocumentDto processDocumentDto, FileDataResponse fileDataResponse) {
        try {
            Document document = documentRepository.findById(processDocumentDto.getDocumentId()).orElseThrow();
            YCKhacPhucDto ycKhacPhucDto = new YCKhacPhucDto();
            ycKhacPhucDto.setNoi_dung(processDocumentDto.getReason());
            ycKhacPhucDto.setNgay_yeu_cau(Instant.now());

            TepTinDto tepTinDto = new TepTinDto();
            if(processDocumentDto.getDocumentAttachmentHistoryDTO() != null) {
                tepTinDto.setNoi_dung(processDocumentDto.getDocumentAttachmentHistoryDTO().getFileBase64Content());
                tepTinDto.setTen(processDocumentDto.getDocumentAttachmentHistoryDTO().getFileName());
                tepTinDto.setLoai(fileDataResponse.getFileExtension());
                tepTinDto.setLink(BASE_URL_FILE_SERVICE + "/files/get?id=" + fileDataResponse.getId());
                tepTinDto.setIdFileServer(fileDataResponse.getId());
            }

            ycKhacPhucDto.setDs_teptin(List.of(tepTinDto));

            String apiUrl = Byt07BackendConstant.API_POST_REPORT_FIX;
            HttpMethod method = HttpMethod.POST;

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Thanh toan", "11", "05", document.getCompanyName(), document.getCompanyCode(), document.getDocumentTypeCode(), document.getNswCode());
            envelopeDto.getBody().getContent().setYc_khac_phuc(ycKhacPhucDto);
            PayloadDto requestPayloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(requestPayloadDto);

            return postDto(apiUrl, method, requestDto, null);
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }


    public <T> List<T> getListDto(String url, T tclass, HttpMethod method, Map<String, Object> requestParams, Object... params) {
        List<T> listResult = new ArrayList<>();
        StringBuilder builder = new StringBuilder();
        builder.append(Byt_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), null, method, requestParams, SuccessResponseMessage.class);
        JavaType typeFactory = Nsw07BackendServiceImpl.OBJECTMAPPER.getTypeFactory().constructCollectionType(List.class, tclass.getClass());
        listResult = OBJECTMAPPER.convertValue(response.getData(), typeFactory);
        return listResult;
    }

    public <T> T getOneDto(String url, T tclass, HttpMethod method, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        T result = (T) tclass.getClass().newInstance();
        StringBuilder builder = new StringBuilder();
        builder.append(Byt_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), null, method, requestParams, SuccessResponseMessage.class);
        result = OBJECTMAPPER.convertValue(response.getData(), (Class<T>) tclass.getClass());
        return result;
    }

    public Boolean postOneDto(String url, HttpMethod method, Object body, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        StringBuilder builder = new StringBuilder();
        builder.append(Byt_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), body, method, requestParams, SuccessResponseMessage.class);
        return response.getStatusCode() == HttpStatus.OK.value();
    }

    public ResponseDto postDto(String url, HttpMethod method, Object body, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        StringBuilder builder = new StringBuilder();
        builder.append(Byt_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), body, method, requestParams, SuccessResponseMessage.class);
        ResponseDto responseDto = OBJECTMAPPER.convertValue(response.getData(), ResponseDto.class);
        return responseDto;
    }

    public <T, E> T postOneDto(String url, Class<T> tclass, HttpMethod method, E body, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        StringBuilder builder = new StringBuilder();
        builder.append(Byt_Backend_Url);
        builder.append(url);
        SuccessResponseMessage responseMessage = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), body, method, requestParams, SuccessResponseMessage.class);
        T result = OBJECTMAPPER.convertValue(responseMessage.getData(), tclass);
        return result;
    }


    private String createURL(String restURL, Object... params) {
        return new MessageFormat(restURL).format(params);
    }

}
