package vn.gov.moit.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import jakarta.xml.bind.JAXBException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import vn.gov.moit.constant.DvcErrorConstants;
import vn.gov.moit.constant.NswBackendConstant;
import vn.gov.moit.constant.SuccessResponseMessage;
import vn.gov.moit.constant.SyncActionType;
import vn.gov.moit.evenlop.common.*;
import vn.gov.moit.evenlop.common.response.Result;
import vn.gov.moit.evenlop.send.ho_so.Body;
import vn.gov.moit.evenlop.send.ho_so.child.*;
import vn.gov.moit.evenlop.send.trang_thai.child.TrangThaiXuLy;
import vn.gov.moit.service.DVCWorkerService;
import vn.gov.moit.service.dto.custom.response.DocumentSyncDvcDto;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.ws.helper.envelopeHelper.impl.EnvelopeHelperImpl;

import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.*;

@Service
@Slf4j
public class DVCWorkerServiceImpl implements DVCWorkerService {

    private static final Set<SyncActionType> DOCUMENT_ACTIONS = EnumSet.of(
            SyncActionType.NOP_HO_SO_MOI,
            SyncActionType.YEU_CAU_BO_SUNG,
            SyncActionType.BO_SUNG_HO_SO
    );

    private static final Set<SyncActionType> STATUS_ACTIONS = EnumSet.of(
            SyncActionType.TU_CHOI_HO_SO,
            SyncActionType.TIEP_NHAN_HO_SO,
            SyncActionType.YEU_CAU_THANH_TOAN,
            SyncActionType.THONG_TIN_THANH_TOAN,
            SyncActionType.YEU_CAU_THANH_TOAN_LAI,
            SyncActionType.TRA_KET_QUA
    );

    @Value("${esb.base-url}")
    private String esbBytUrl;

    @Value("${esb.username}")
    private String esbUsername;

    @Value("${esb.password}")
    private String esbPassword;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final CallApiUtil callApiUtil;
    private final EnvelopeHelperImpl envelopeHelper;

    public DVCWorkerServiceImpl(CallApiUtil callApiUtil, EnvelopeHelperImpl envelopeHelper) {
        this.callApiUtil = callApiUtil;
        this.envelopeHelper = envelopeHelper;
    }

    static {
        OBJECT_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        OBJECT_MAPPER.registerModule(new JSR310Module());
    }

    @Override
    public Result syncToDvc(DocumentSyncDvcDto documentSyncDvcDto, SyncActionType syncActionType) {
        if (!isSupportedAction(syncActionType)) {
            log.warn("TRẠNG THÁI ĐỒNG BỘ KHÔNG ĐƯỢC HỖ TRỢ: {}, nswCode: {}",
                    syncActionType, documentSyncDvcDto.getNswCode());
            return createInternalErrorResult(
                    DvcErrorConstants.INTERNAL_ERROR_UNSUPPORTED_ACTION,
                    "Loại đồng bộ không được hỗ trợ: " + syncActionType
            );
        }

        try {
            String encodedMessage = buildEncodedMessage(documentSyncDvcDto, syncActionType);
            String xmlResponse = sendToEsb(encodedMessage);

            Result result = parseResponse(xmlResponse, documentSyncDvcDto.getNswCode());

            logSyncResult(documentSyncDvcDto.getNswCode(), syncActionType, result);

            return result;

        } catch (JsonProcessingException e) {
            log.error("LỖI SERIALIZE MESSAGE, nswCode={}, actionType={}",
                    documentSyncDvcDto.getNswCode(), syncActionType, e);
            return createInternalErrorResult(
                    DvcErrorConstants.INTERNAL_ERROR_SYSTEM_ERROR,
                    "Lỗi xử lý dữ liệu nội bộ"
            );
        } catch (Exception e) {
            log.error("LỖI TRONG QUÁ TRÌNH ĐỒNG BỘ LÊN DVC, nswCode={}, actionType={}",
                    documentSyncDvcDto.getNswCode(), syncActionType, e);
            return createInternalErrorResult(
                    DvcErrorConstants.INTERNAL_ERROR_SYSTEM_ERROR,
                    "Lỗi trong quá trình đồng bộ lên DVC: " + e.getMessage()
            );
        }
    }

    private void logSyncResult(String nswCode, SyncActionType actionType, Result result) {
        String errorCode = result.getCode();

        if (DvcErrorConstants.isSuccess(errorCode)) {
            log.info("ĐỒNG BỘ DVC THÀNH CÔNG - nswCode: {}, actionType: {}", nswCode, actionType);
        } else if (DvcErrorConstants.isDvcError(errorCode)) {
            if (DvcErrorConstants.requiresUserAction(errorCode)) {
                log.warn("LỖI CẦN CAN THIỆP THỦ CÔNG - nswCode: {}, actionType: {}, errorCode: {}, message: {}",
                        nswCode, actionType, errorCode, result.getDescription());
            } else if (DvcErrorConstants.isRetryableError(errorCode)) {
                log.warn("LỖI CÓ THỂ THỬ LẠI - nswCode: {}, actionType: {}, errorCode: {}, message: {}",
                        nswCode, actionType, errorCode, result.getDescription());
            } else {
                log.error("LỖI DVC KHÔNG XÁC ĐỊNH - nswCode: {}, actionType: {}, errorCode: {}, message: {}",
                        nswCode, actionType, errorCode, result.getDescription());
            }
        } else {
            log.error("LỖI NỘI BỘ - nswCode: {}, actionType: {}, errorCode: {}, message: {}",
                    nswCode, actionType, errorCode, result.getDescription());
        }
    }

    private String sendToEsb(String encodedMessage) throws Exception {
        String auth = esbUsername + ":" + esbPassword;
        String apiUrl = esbBytUrl + NswBackendConstant.API_POST_SYNC_ESP;
        Map<String, Object> formData = Map.of("jsonOrXmlMessage", encodedMessage);

        return callApiUtil.createRestTemplateFormData(
                apiUrl, HttpMethod.POST, formData, auth, String.class
        );
    }

    private Result parseResponse(String xmlResponse, String nswCode) {
        try {
            Result result = envelopeHelper.convertXmlToResult(xmlResponse);

            if (result == null) {
                log.error("DVC TRẢ VỀ KẾT QUẢ NULL, nswCode={}", nswCode);
                return createInternalErrorResult(
                        DvcErrorConstants.INTERNAL_ERROR_INVALID_RESPONSE,
                        "DVC trả về dữ liệu null"
                );
            }

            if (result.getCode() == null) {
                log.error("DVC TRẢ VỀ KẾT QUẢ KHÔNG CÓ MÃ LỖI, nswCode={}", nswCode);
                return createInternalErrorResult(
                        DvcErrorConstants.INTERNAL_ERROR_INVALID_RESPONSE,
                        "DVC trả về dữ liệu không có mã lỗi"
                );
            }

            if (!DvcErrorConstants.isSuccess(result.getCode()) &&
                    (result.getDescription() == null || result.getDescription().trim().isEmpty())) {

                String enhancedMessage = DvcErrorConstants.getErrorMessage(result.getCode());
                result.setDescription(enhancedMessage);
            }

            return result;

        } catch (JAXBException e) {
            log.error("LỖI PHÂN TÍCH XML TỪ DVC, nswCode={}, xmlResponse={}", nswCode, xmlResponse, e);
            return createInternalErrorResult(
                    DvcErrorConstants.INTERNAL_ERROR_INVALID_RESPONSE,
                    "Không thể phân tích phản hồi từ DVC"
            );
        } catch (Exception e) {
            log.error("LỖI XỬ LÝ PHẢN HỒI TỪ DVC, nswCode={}", nswCode, e);
            return createInternalErrorResult(
                    DvcErrorConstants.INTERNAL_ERROR_SYSTEM_ERROR,
                    "Lỗi xử lý phản hồi từ DVC: " + e.getMessage()
            );
        }
    }

    private String buildEncodedMessage(DocumentSyncDvcDto dto, SyncActionType actionType)
            throws JsonProcessingException {
        if (DOCUMENT_ACTIONS.contains(actionType)) {
            return buildBase64EncodedMessageDocumentPacket(dto, actionType);
        } else if (STATUS_ACTIONS.contains(actionType)) {
            return buildBase64EncodedMessageStatusPacket(dto, actionType);
        } else {
            throw new IllegalArgumentException("Loại hành động không được hỗ trợ: " + actionType);
        }
    }

    private String buildBase64EncodedMessageDocumentPacket(DocumentSyncDvcDto dto, SyncActionType actionType)
            throws JsonProcessingException {
        MessagePackage messagePackage = mapDocumentToDocumentPacket(dto, actionType);
        String jsonMessage = OBJECT_MAPPER.writeValueAsString(messagePackage);
        return Base64.getEncoder().encodeToString(jsonMessage.getBytes(StandardCharsets.UTF_8));
    }

    private String buildBase64EncodedMessageStatusPacket(DocumentSyncDvcDto dto, SyncActionType actionType)
            throws JsonProcessingException {
        MessagePackage messagePackage = mapDocumentToStatusPacket(dto, actionType);
        String jsonMessage = OBJECT_MAPPER.writeValueAsString(messagePackage);
        return Base64.getEncoder().encodeToString(jsonMessage.getBytes(StandardCharsets.UTF_8));
    }

    private Result createInternalErrorResult(String errorCode, String customMessage) {
        String message = customMessage != null ? customMessage : DvcErrorConstants.getErrorMessage(errorCode);
        return new Result(errorCode, message);
    }

    private boolean isSupportedAction(SyncActionType actionType) {
        return actionType != null &&
                (DOCUMENT_ACTIONS.contains(actionType) || STATUS_ACTIONS.contains(actionType));
    }

    // Ánh xạ dữ liệu document sang gói tin hồ sơ
    public MessagePackage mapDocumentToDocumentPacket(DocumentSyncDvcDto document, SyncActionType syncActionType) {
        MessagePackage messagePackage = new MessagePackage();
        // Khởi tạo các đối tượng chính
        Message message = new Message();
        Body body = new Body();
        HoSo hoSo = new HoSo();

        // Cấu hình header của gói tin
        Header header = new Header();
        header.setFunction(syncActionType.getValue());
        header.setMessageId(UUID.randomUUID().toString());

        From from = new From();
        from.setCode("000.00.11.G18");
        from.setName("Cục an toàn thực phẩm");

        To to = new To();
        to.setCode("DVC-BYT");
        to.setName("Cổng DVC Bộ y tế");

        Subject subject = new Subject();
        subject.setMaThuTuc(document.getLoaiThuTuc());
        subject.setMaHoSo(document.getNswCode());
        subject.setMaSoBienNhan(null);
        subject.setCoQuanXuLyMa("000.00.11.G18");
        subject.setCoQuanXuLyTen("Cục an toàn thực phẩm");

        header.setFrom(from);
        header.setTo(to);
        header.setSubject(subject);
        message.setHeader(header);

        // Cấu hình header của hồ sơ
        HeaderHoSo headerHoSo = new HeaderHoSo();
        headerHoSo.setLoaiHoSo(0); // Nộp trực tuyến
        headerHoSo.setSoBoHoSo(1);
        headerHoSo.setSoNgayXuLy(null);
        headerHoSo.setTrinhYeu(null);
        headerHoSo.setGhiChu(null);
        headerHoSo.setNgayHenTra(null);
        headerHoSo.setNgayTiepNhan(new Date());
        hoSo.setHeader(headerHoSo);

        // Cấu hình thông tin chủ hồ sơ
        ChuHoSo chuHoSo = new ChuHoSo();
        chuHoSo.setEmail(document.getCompanyEmail());
        chuHoSo.setFax(document.getCompanyFax());
        chuHoSo.setLoai("dn"); // Doanh nghiệp
        chuHoSo.setTen(document.getCompanyName());
        chuHoSo.setMaDinhDanh(document.getCompanyCode());

        DiaChi diaChi = new DiaChi();
        diaChi.setChiTiet(document.getAddress());
        diaChi.setXaMa(document.getWardCode());
        diaChi.setXaTen(document.getWardName());
        diaChi.setTinhMa(document.getProvinceCode());
        diaChi.setTinhTen(document.getProvinceName());
        diaChi.setHuyenMa(null);
        diaChi.setHuyenTen(null);
        chuHoSo.setDiaChi(null);

        NguoiNop nguoiNop = new NguoiNop();
        nguoiNop.setDiaChi(null);
        nguoiNop.setEmail(null);
        nguoiNop.setNgaySinh(null);
        nguoiNop.setHoVaTen(null);
        nguoiNop.setDienThoai(null);
        nguoiNop.setMaDinhDanh(null);
        chuHoSo.setNguoiNop(null);
        hoSo.setChuHoSo(chuHoSo);

        hoSo.setGiayToDinhKems(null);
        hoSo.setPhiLePhis(null);
        hoSo.setNguoiNhanKetQua(null);

        body.setHoSoXml(hoSo);
        message.setBody(body);

        messagePackage.setMessage(message);
        return messagePackage;
    }

    public MessagePackage mapDocumentToStatusPacket(DocumentSyncDvcDto document, SyncActionType syncActionType) {
        MessagePackage messagePackage = new MessagePackage();
        Message message = new Message();

        // Cấu hình header của gói tin
        Header header = new Header();
        header.setFunction(syncActionType.getValue());
        header.setMessageId(UUID.randomUUID().toString());

        From from = new From();
        from.setCode("000.00.11.G18");
        from.setName("Cục an toàn thực phẩm");

        To to = new To();
        to.setCode("DVC-BYT");
        to.setName("Cổng DVC Bộ y tế");

        Subject subject = new Subject();
        subject.setMaThuTuc(document.getLoaiThuTuc());
        subject.setMaHoSo(document.getNswCode());
        subject.setMaSoBienNhan(null);
        subject.setCoQuanXuLyMa("000.00.11.G18");
        subject.setCoQuanXuLyTen("Cục an toàn thực phẩm");

        header.setFrom(from);
        header.setTo(to);
        header.setSubject(subject);
        message.setHeader(header);

        vn.gov.moit.evenlop.send.trang_thai.Body body = new vn.gov.moit.evenlop.send.trang_thai.Body();
        TrangThaiXuLy trangThaiXuLy = new TrangThaiXuLy();
        trangThaiXuLy.setGhiChu(null);
        trangThaiXuLy.setChucVu(null);
        trangThaiXuLy.setHoVaTen("Nguyễn Phi Hùng");
        trangThaiXuLy.setThoiGian(new Date());

        trangThaiXuLy.setDinhKems(null);
        trangThaiXuLy.setThanhToan(null);
        trangThaiXuLy.setPhiLePhis(null);

        body.setTrangThaiXuLy(trangThaiXuLy);
        message.setBody(body);
        message.setHeader(header);

        messagePackage.setMessage(message);
        return messagePackage;
    }
}
