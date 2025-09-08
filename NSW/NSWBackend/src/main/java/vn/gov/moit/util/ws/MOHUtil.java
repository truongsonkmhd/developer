package vn.gov.moit.util.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.groupdocs.conversion.internal.c.a.w.internal.Bo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.RequestEditDocDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.ws.constant.MoitWebServiceConstant;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component

@RequiredArgsConstructor
@Slf4j
public class MOHUtil {

    private final JwtService jwtService;
    private final CallApiUtil callApiUtil;
    private final ObjectMapper objectMapper;

    @Value("${back-end-util.base-url}")
    private String MOH_URL_SERVICE;


    //ThanhQN: gửi tt req edit doc sang moh để lưu
    @Transactional
    public Boolean sendReqEditDoctoMOH(RequestEditDocDTO requestEditDocDTO) throws InstantiationException, IllegalAccessException {

        String apiSendUrl = MoitWebServiceConstant.UrlConstant.SAVE_REQ_EDIT_DOC;
        Object response = this.postToWebService(apiSendUrl, Object.class, requestEditDocDTO, new HashMap<>());
        Map<String, Object> map = objectMapper.convertValue(response, Map.class);
        if (Boolean.parseBoolean(map.get("status").toString())) {
            return true;
        } else {
            return false;
        }

    }


    //ThanhQN: lấy thông tin Document MOH bằng nswCode
    @Transactional
    public UUID getDocByNSWCode(String nswCode) throws InstantiationException, IllegalAccessException {

        String apiSendUrl = MoitWebServiceConstant.UrlConstant.GET_DOC_BY_NSWCODE;

        Object response = this.getFromWebService(
            apiSendUrl,
            Object.class,
            new HashMap<>(),
            nswCode
        );
        Map<String, Object> map = objectMapper.convertValue(response, Map.class);

        return UUID.fromString(map.get("data").toString());
    }

    // utils \\
    private <T, E> T postToWebService(String url, Class<T> tclass, E body, Map<String, Object> requestParams, Object... urlParams) throws InstantiationException, IllegalAccessException {
        T result = tclass.newInstance();
        StringBuilder builder = new StringBuilder();
        builder.append(MOH_URL_SERVICE);
        builder.append(url);
        result = this.callApiUtil.createRestTemplate(this.createURL(builder.toString(), urlParams), body, HttpMethod.POST, requestParams, tclass);
        return result;
    }

    private <T> T getFromWebService(String url,
                                    Class<T> tclass,
                                    Map<String, Object> requestParams,
                                    Object... urlParams) throws InstantiationException, IllegalAccessException {
        T result = tclass.newInstance();
        StringBuilder builder = new StringBuilder();
        builder.append(MOH_URL_SERVICE);
        builder.append(url);
        result = this.callApiUtil.createRestTemplate(
            this.createURL(builder.toString(), urlParams),
            null, // GET thì không có body
            HttpMethod.GET,
            requestParams,
            tclass
        );
        return result;
    }


    private String createURL(String restURL, Object... params) {
        return new MessageFormat(restURL).format(params);
    }


}
