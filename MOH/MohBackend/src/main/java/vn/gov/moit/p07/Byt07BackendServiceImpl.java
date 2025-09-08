package vn.gov.moit.p07;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentPaymentInfo;
import vn.gov.moit.domain.PaymentReceipt;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.repository.DocumentPaymentHistoryRepository;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.PaymentReceiptRepository;
import vn.gov.moit.repository.SupportDocumentRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.service.dto.DocumentHistoryDTO;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.dto.custom.InvoiceDto;
import vn.gov.moit.service.dto.custom.ResultFileDto;
import vn.gov.moit.service.dto.custom.WsResultDto;
//import vn.gov.moit.service.dto.custom.request.ws.RequestUpdateDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.ws.PayloadDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.service.mapper.DocumentPaymentInfoMapper;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.FieldMappingUtil;
import vn.gov.moit.util.GenerateLicenseNumberUtil;
import vn.gov.moit.util.MappingDetail;
import vn.gov.moit.util.fileServer.FileServerUtil;

import javax.print.Doc;
import java.text.MessageFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

@Service
@Slf4j
public class Byt07BackendServiceImpl implements Byt07BackendService{

    @Value("${back-end-util.base-url}")
    public String Nsw_Backend_Url;

    private final CallApiUtil callApiUtil;

    private final DocumentPaymentHistoryRepository documentPaymentHistoryRepository;

    private final DocumentPaymentInfoMapper documentPaymentInfoMapper;

    private final SupportDocumentRepository supportDocumentRepository;

    private final FileServerUtil fileServerUtil;

    private final FieldMappingUtil fieldMappingUtil;

    private final DocumentRepository documentRepository;

    private final PaymentReceiptRepository paymentReceiptRepository;

    private final JwtService jwtService;

    private final GenerateLicenseNumberUtil generateLicenseNumberUtil;


    public Byt07BackendServiceImpl(CallApiUtil callApiUtil, DocumentPaymentHistoryRepository documentPaymentHistoryRepository, DocumentPaymentInfoMapper documentPaymentInfoMapper, SupportDocumentRepository supportDocumentRepository, FileServerUtil fileServerUtil, FieldMappingUtil fieldMappingUtil, DocumentRepository documentRepository,PaymentReceiptRepository paymentReceiptRepository, JwtService jwtService,GenerateLicenseNumberUtil generateLicenseNumberUtil) {
        this.callApiUtil = callApiUtil;
        this.documentPaymentHistoryRepository = documentPaymentHistoryRepository;
        this.documentPaymentInfoMapper = documentPaymentInfoMapper;
        this.supportDocumentRepository = supportDocumentRepository;
        this.fileServerUtil = fileServerUtil;
        this.fieldMappingUtil = fieldMappingUtil;
        this.documentRepository = documentRepository;
        this.jwtService = jwtService;
        this.paymentReceiptRepository = paymentReceiptRepository;
        this.generateLicenseNumberUtil = generateLicenseNumberUtil;
    }

    private static ObjectMapper OBJECTMAPPER = new ObjectMapper();

    static {
        OBJECTMAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        OBJECTMAPPER.registerModule(new JSR310Module());
    }


    // service gửi yêu cầu thanh toán
    @Transactional
    @Override
    public ResponseDto paymentRequest(Document document, DocumentPaymentInfo documentPaymentInfo, String reason){
        try {
            String nswCode = documentPaymentInfo.getNswCode();

            YCNopPhiDto ycNopPhiDto = new YCNopPhiDto();
            fieldMappingUtil.mappingField(documentPaymentInfo, ycNopPhiDto, MappingDetail.DocumentPaymentInfoToYCNopPhi_Map);
            ycNopPhiDto.setNoi_dung(reason);
            ycNopPhiDto.setNguoi_xu_ly(jwtService.getCurrentUser().getFullName());

            if(documentPaymentInfo.getIdInFileServer()!=null) {
                String base64Qr = this.fileServerUtil.base64File(documentPaymentInfo.getIdInFileServer());
                ycNopPhiDto.setNoi_dung_qr(base64Qr);
            }

            List<LePhiDto> ds_lephi = documentPaymentInfo.getAmountRePayables().stream().map(ele -> {
                LePhiDto lePhiDto = new LePhiDto();
                fieldMappingUtil.mappingField(ele, lePhiDto, MappingDetail.AmountRePayableToLePhi_Map);
                return lePhiDto;
            }).toList();
            ycNopPhiDto.setDs_le_phi(ds_lephi);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Gui yeu cau thanh toan", "11", AppConstant.ServiceConstant.MessageFunction.YC_NOP_PHI, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());
            envelopeDto.getBody().getContent().setYc_nop_phi(ycNopPhiDto);
            PayloadDto payloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(payloadDto);

            String apiUrl = Nsw07BackendConstant.API_POST_PAYMENT_REQUEST;
            HttpMethod method = HttpMethod.POST;

            return this.postDto(apiUrl, method, requestDto, null);

        }
        catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto reschedulingDocumentReturn(String nswCode, UUID documentId, String reason, Instant newDate){
        try {
            Document document = this.documentRepository.findByNswCode(nswCode).orElseThrow();

            List<SupportDocument> supportDocumentList = this.supportDocumentRepository.findAllByDocument_Id(documentId);
            List<TepTinDto> list = supportDocumentList.stream().map(ele -> {
                TepTinDto tepTinDto = new TepTinDto();
                tepTinDto.setTen(ele.getFileName());
                tepTinDto.setNoi_dung(this.fileServerUtil.base64File(ele.getIdInFileServer()));
                tepTinDto.setLoai(ele.getCode());
                return tepTinDto;
            }).toList();

            HenLaiNgayTraKQDto henLaiNgayTraKQDto = new HenLaiNgayTraKQDto();
            henLaiNgayTraKQDto.setLy_do(reason);
            henLaiNgayTraKQDto.setThoigian_hentra_kq(newDate);
            henLaiNgayTraKQDto.setDs_teptin(list);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Hen lai ngay tra ket qua", "12", AppConstant.ServiceConstant.MessageFunction.HEN_TRA_LAI, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());

            envelopeDto.getBody().getContent().setHen_tra_kq(henLaiNgayTraKQDto);
            PayloadDto payloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(payloadDto);

            String apiUrl = Nsw07BackendConstant.API_POST_RESCHEDULING_DOC_RETURN;
            HttpMethod method = HttpMethod.POST;

            return this.postDto(apiUrl, method, requestDto, null);
        } catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto reject(Document document, DocumentHistoryDTO documentHistoryDTO, String reason){
        try{

            String nswCode = document.getNswCode();
            List<SupportDocument> supportDocumentList = this.supportDocumentRepository.findAllByDocument_Id(document.getId());
            List<TepTinDto> list = supportDocumentList.stream().map(ele -> {
                TepTinDto tepTinDto = new TepTinDto();
                tepTinDto.setTen(ele.getFileName());
                tepTinDto.setNoi_dung(this.fileServerUtil.base64File(ele.getIdInFileServer()));
                tepTinDto.setLoai(ele.getCode());
                return tepTinDto;
            }).toList();

            TuChoiDto tuChoiDto = new TuChoiDto();
            tuChoiDto.setLy_do(documentHistoryDTO.getMessageContent());
            tuChoiDto.setNgay_xu_ly(Instant.now());
            tuChoiDto.setDon_vi_xu_ly(AppConstant.ServiceConstant.ORGANIZATION_NAME);
            tuChoiDto.setDs_teptin(list);
            tuChoiDto.setLy_do(reason);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Tu choi", "13", AppConstant.ServiceConstant.MessageFunction.TU_CHOI, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());
            envelopeDto.getBody().getContent().setTu_choi(tuChoiDto);
            PayloadDto payloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(payloadDto);

            String apiUrl = Nsw07BackendConstant.API_POST_REJECT_DOC;
            HttpMethod method = HttpMethod.POST;

            return this.postDto(apiUrl, method, requestDto, null);
        }

        catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto resultReturn(Document document, List<SupportDocument> supportDocumentList, String reason){
        try {
            String nswCode = document.getNswCode();
            List<TepTinDto> list = supportDocumentList.stream().map(ele -> {
                TepTinDto tepTinDto = new TepTinDto();
                tepTinDto.setTen(ele.getFileName());
                tepTinDto.setNoi_dung(this.fileServerUtil.base64File(ele.getIdInFileServer()));
                tepTinDto.setLoai(ele.getCode());
                return tepTinDto;
            }).toList();

            ThongBaoKQDto thongBaoKQDto = new ThongBaoKQDto();
            thongBaoKQDto.setNgay_xu_ly(Instant.now());
            thongBaoKQDto.setDon_vi_xu_ly(AppConstant.ServiceConstant.ORGANIZATION_NAME);
            thongBaoKQDto.setNoi_dung(reason);
            thongBaoKQDto.setDs_teptin(list);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Thong bao ket qua", "14", AppConstant.ServiceConstant.MessageFunction.TBKQ, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());
            envelopeDto.getBody().getContent().setThong_bao_kq(thongBaoKQDto);
            PayloadDto payloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(payloadDto);

            String apiUrl = Nsw07BackendConstant.API_POST_RESULT_RETURN;
            HttpMethod method = HttpMethod.POST;

            return this.postDto(apiUrl, method, requestDto, null);
        } catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Override
    public ResponseDto remedyDocument(Document document,List<SupportDocument> supportDocumentList ,String reason, String fileBase64Content, String fileNameContent) {
        try {
            String nswCode = document.getNswCode();
//            List<TepTinDto> list = supportDocumentList.stream().map(ele -> {
//                TepTinDto tepTinDto = new TepTinDto();
//                tepTinDto.setTen(ele.getFileName());
//                tepTinDto.setNoi_dung(this.fileServerUtil.base64File(ele.getIdInFileServer()));
//                tepTinDto.setLoai(ele.getCode());
//                return tepTinDto;
//            }).toList();

            YCKhacPhucDto ycKhacPhucDto = new YCKhacPhucDto();
            ycKhacPhucDto.setNoi_dung(reason);
            ycKhacPhucDto.setNgay_yeu_cau(Instant.now());
            ycKhacPhucDto.setNguoi_xu_ly(jwtService.getCurrentUser().getFullName());

            if(fileBase64Content != null && fileNameContent != null) {
                List<TepTinDto> list = List.of(
                    new TepTinDto(null,fileBase64Content,fileNameContent,null,null, null)
                );
                ycKhacPhucDto.setDs_teptin(list);
            }
            ycKhacPhucDto.setDon_vi_xu_ly(AppConstant.ServiceConstant.ORGANIZATION_NAME);

            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Yeu cau khac phuc", "15", AppConstant.ServiceConstant.MessageFunction.YC_KHAC_PHUC, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());
            envelopeDto.getBody().getContent().setYc_khac_phuc(ycKhacPhucDto);
            PayloadDto payloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(payloadDto);

            String apiUrl = Nsw07BackendConstant.API_POST_REMEDY_REQUEST;
            HttpMethod method = HttpMethod.POST;

            return this.postDto(apiUrl, method, requestDto, null);
        }  catch (Exception ex){
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public Boolean returnDocument(String nswCode, String nswStatusCode, UUID documentId){
        try {
            List<SupportDocument> supportDocumentList = this.supportDocumentRepository.findAllByDocument_Id(documentId);
            List<ResultFileDto> list = supportDocumentList.stream().map(ele -> {
                ResultFileDto resultFileDto = new ResultFileDto();
                resultFileDto.setFileName(ele.getFileName());
                resultFileDto.setBase64FileContent(this.fileServerUtil.base64File(ele.getIdInFileServer()));
                resultFileDto.setCode(ele.getCode());
                return resultFileDto;
            }).toList();
            String apiUrl = Nsw07BackendConstant.API_POST_RESULT;
            HttpMethod method = HttpMethod.POST;

            WsResultDto dto = new WsResultDto();
            dto.setNswStatusCode(nswStatusCode);

            dto.setData(list);
            Map<String, Object> requestParam = new HashMap<>();
            requestParam.put("nswCode", nswCode);

            return this.postOneDto(apiUrl, method, dto, requestParam);
        }
        catch (Exception ex){
            throw new RuntimeException(ex.getMessage());
        }
    }

    @Transactional
    @Override
    public ResponseDto acceptDocument(String nswCode, Document document, List<SupportDocument> supportDocumentList, String reason, Double processingTime, PaymentReceipt paymentReceipt){
        try{
            List<TepTinDto> list = supportDocumentList.stream().map(ele -> {
                TepTinDto tepTinDto = new TepTinDto();
                tepTinDto.setTen(ele.getFileName());
                tepTinDto.setNoi_dung(this.fileServerUtil.base64File(ele.getIdInFileServer()));
                tepTinDto.setLoai(ele.getCode());
                tepTinDto.setTen_loai(ele.getName());
                return tepTinDto;
            }).toList();

            TiepNhanDto tiepNhanDto = new TiepNhanDto();
            tiepNhanDto.setNoi_dung(reason);
            tiepNhanDto.setDs_teptin(list);
            tiepNhanDto.setThoigian_tra_ketqua(document.getProcessDeadlineTime());
            tiepNhanDto.setThoigian_giaiquyet(processingTime);

            // cấu hình biên lai
            if (paymentReceipt!=null) {
                BienLai bienLai = new BienLai();
                bienLai.setSo(paymentReceipt.getCode());
                bienLai.setDia_chi(paymentReceipt.getCompanyAddress());
                bienLai.setNgay_ky(paymentReceipt.getPayReceiptDate());
                bienLai.setSo_tien(paymentReceipt.getAmount());
                bienLai.setMa_so_thue(paymentReceipt.getCompanyCode());
                bienLai.setHinh_thuc_thanh_toan("CK");
                bienLai.setTen_le_phi(paymentReceipt.getReceiptName());
                bienLai.setMa_ho_so(paymentReceipt.getNswCode());
                bienLai.setTen_nguoi_thu_tien(jwtService.getCurrentUser().getFullName());
                bienLai.setTen_doanh_nghiep(paymentReceipt.getCompanyName());
                tiepNhanDto.setBien_lai(bienLai);
            }


            EnvelopeDto envelopeDto = WebServiceImpl.createEnvelope("Gui xac nhan thanh toan va tiep nhan ho so", "12", AppConstant.ServiceConstant.MessageFunction.TIEP_NHAN, document.getCompanyName(), document.getCompanyCode(), nswCode, document.getDocumentTypeCode());
            envelopeDto.getBody().getContent().setTiep_nhan(tiepNhanDto);
            PayloadDto payloadDto = new PayloadDto(envelopeDto);
            RequestDto requestDto = new RequestDto(payloadDto);

            String apiUrl = Nsw07BackendConstant.API_POST_DOCUMENT_ACCEPT;
            HttpMethod method = HttpMethod.POST;

            return this.postDto(apiUrl, method, requestDto, null);
        }
        catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }

    public <T> List<T> getListDto(String url, T tclass, HttpMethod method, Map<String, Object> requestParams, Object... params){
        List<T> listResult = new ArrayList<>();
        StringBuilder builder = new StringBuilder();
        builder.append(Nsw_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), null, method, requestParams, SuccessResponseMessage.class);
        JavaType typeFactory = Byt07BackendServiceImpl.OBJECTMAPPER.getTypeFactory().constructCollectionType(List.class, tclass.getClass());
        listResult = OBJECTMAPPER.convertValue(response.getData(), typeFactory);
        return listResult;
    }

    public <T> T getOneDto(String url, T tclass, HttpMethod method, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        T result = (T) tclass.getClass().newInstance();
        StringBuilder builder = new StringBuilder();
        builder.append(Nsw_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), null, method, requestParams, SuccessResponseMessage.class);
        result = OBJECTMAPPER.convertValue(response.getData(), (Class<T>)tclass.getClass());
        return result;
    }

    public Boolean postOneDto(String url , HttpMethod method, Object body, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        StringBuilder builder = new StringBuilder();
        builder.append(Nsw_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), body, method, requestParams, SuccessResponseMessage.class);
        return response.getStatusCode() == HttpStatus.OK.value();
    }

    public ResponseDto postDto(String url, HttpMethod method, Object body, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        StringBuilder builder = new StringBuilder();
        builder.append(Nsw_Backend_Url);
        builder.append(url);
        SuccessResponseMessage response = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), body, method, requestParams, SuccessResponseMessage.class);
        ResponseDto responseDto = Byt07BackendServiceImpl.OBJECTMAPPER.convertValue(response.getData(), ResponseDto.class);
        return responseDto;
    }

    public <T, E> T postOneDto(String url, Class<T> tclass, HttpMethod method, E body, Map<String, Object> requestParams, Object... params) throws InstantiationException, IllegalAccessException {
        StringBuilder builder = new StringBuilder();
        builder.append(Nsw_Backend_Url);
        builder.append(url);
        SuccessResponseMessage responseMessage = this.callApiUtil.createRestTemplateService(createURL(builder.toString(), params), body, method, requestParams, SuccessResponseMessage.class);
        T result = OBJECTMAPPER.convertValue(responseMessage.getData(), tclass);
        return result;
    }


    private String createURL (String restURL, Object ... params) {
        return new MessageFormat(restURL).format(params);
    }
}
