package vn.gov.moit.util.ws;

import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.Document;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.gov.moit.domain.User;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendRequestDto;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendResponseDto;
import vn.gov.moit.util.ws.constant.MoitWebServiceConstant;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component

@RequiredArgsConstructor
@Slf4j
public class NswUtil {

    private final JwtService jwtService;
    private final CallApiUtil callApiUtil;

//    @Value("${web-service-util.call-api.base-url}")
    @Value("${back-end-util.base-url}")
    private String BASE_URL_MOIT_SERVICE;


    // từ chối hồ sơ \\
    @Transactional
    public MoitSendResponseDto sendRefuseMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.REFUSE_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.REFUSE_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT yêu cầu chỉnh sửa hồ sơ \\
    public MoitSendResponseDto sendRequestEditMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .nswCode(document.getNswCode())
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SUPPLIMENT_REQ;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    //ThanhQN: gửi yêu cầu bổ sung hồ sơ
    public MoitSendResponseDto sendRequestEditMessageToNSW(Document document, String reason, String fileBase64Content, String fileNameContent ) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .nswCode(document.getNswCode())
            .base64FileContent(fileBase64Content)
            .fileName(fileNameContent)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SUPPLIMENT_REQ;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT tiếp nhận hồ sơ \\
    public MoitSendResponseDto sendReceiveMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.RECEIVE_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.RECEIVE_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT cấp giấy phép \\
    public MoitSendResponseDto sendLicensingMessageToNSW(Document document, String reason, String licenseSignedBase64) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.LICENSING_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.LICENSING_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .licenseSignedBase64(licenseSignedBase64)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT điều chỉnh giấy phép \\
    public MoitSendResponseDto sendEditLicenseMessageToNSW(Document document, String reason, String licenseSignedBase64) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.EDIT_LICENSE_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .licenseSignedBase64(licenseSignedBase64)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT đồng ý yêu cầu sửa hồ sơ \\
    public MoitSendResponseDto sendAcceptRequestEditMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();
        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.ACCEPT_REQUEST_EDIT.getMsgType())
            ._function(ProcessActionDocEnum.ACCEPT_REQUEST_EDIT.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.ACCEPT_SUPPLIMENT_REQ;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT từ chối yêu cầu sửa hồ sơ \\
    public MoitSendResponseDto sendRefuseRequestEditMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();
        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.REFUSE_REQUEST_EDIT.getMsgType())
            ._function(ProcessActionDocEnum.REFUSE_REQUEST_EDIT.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT đồng ý yêu cầu rút hồ sơ \\
    public MoitSendResponseDto sendAcceptRequestWithDrawMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();
        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW.getMsgType())
            ._function(ProcessActionDocEnum.ACCEPT_REQUEST_WITHDRAW.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT từ chối yêu cầu rút hồ sơ \\
    public MoitSendResponseDto sendRefuseRequestWithDrawMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();
        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW.getMsgType())
            ._function(ProcessActionDocEnum.REFUSE_REQUEST_WITHDRAW.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
            .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    // BCT đồng ý yêu cầu thu hồi hồ sơ \\
    public MoitSendResponseDto sendRetrieveLicenseMessageToNSW(Document document, String reason) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.RETRIEVE_LICENSE_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .noiDung(reason)
        .build();

        String apiSendUrl =  MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }

    //// Đồng Bộ Danh Mục \\\\
    public MoitSendResponseDto sendSyncDrugPrecursorToNSW(Document document) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.SYNC_DRUGPRECURSOR_NSW_DOC.getMsgType())
            ._function(ProcessActionDocEnum.SYNC_DRUGPRECURSOR_NSW_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .build();

        String apiSendUrl = MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }


    // BCT gửi đồng bộ thông tin điều khoản cam kết
    public MoitSendResponseDto sendSyncTermsToNSW(Document document, UUID termsId) throws InstantiationException, IllegalAccessException {
        User currentUser = jwtService.getCurrentUser();

        MoitSendRequestDto moitSendRequestDto = MoitSendRequestDto.builder()
            .idHoSo(document.getId())
            .chuyenVienXuLy(currentUser.getFullName())
            .type(ProcessActionDocEnum.SYNC_TERMS_NWS_DOC.getMsgType())
            ._function(ProcessActionDocEnum.SYNC_TERMS_NWS_DOC.getMsgFunction())
            .donViXuLy("MOIT")
            .termsId(termsId)
            .maThuTuc(getMaThuTucFromDocumentTypeCode(document.getDocumentTypeCode()))
            .build();

        String apiSendUrl = MoitWebServiceConstant.UrlConstant.SEND;
        MoitSendResponseDto response = this.postToWebService(apiSendUrl, MoitSendResponseDto.class, moitSendRequestDto, new HashMap<>());

        return response;
    }


    // utils \\
    private <T, E> T postToWebService(String url, Class<T> tclass, E body, Map<String, Object> requestParams, Object ... urlParams) throws InstantiationException, IllegalAccessException {
        T result = tclass.newInstance();
        StringBuilder builder = new StringBuilder();
        builder.append(BASE_URL_MOIT_SERVICE);
        builder.append(url);
        result = this.callApiUtil.createRestTemplate(this.createURL(builder.toString(), urlParams), body, HttpMethod.POST, requestParams, tclass);
        return result;
    }

    private String createURL (String restURL, Object ... params) {
        return new MessageFormat(restURL).format(params);
    }

    private String getMaThuTucFromDocumentTypeCode(String documentTypeCode){
        if(Strings.isNullOrEmpty(documentTypeCode)) return StringUtils.EMPTY;
        return documentTypeCode.split("_")[0];
    }
}
