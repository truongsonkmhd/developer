package vn.gov.moit.util;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.util.ws.common.CallApiException;
import vn.gov.moit.util.ws.common.RestTemplateResponseErrorHandler;

@Component
@Slf4j
public class CallApiUtil {

    @Value("${web-service-util.call-api.timeout:88}")
    private long CALL_API_TIMEOUT;

    @Value("${back-end-util.app-token}")
    private String BACK_END_APP_TOKEN;

    private final String HEADER_KEY_APPTOKEN = "AppToken";

    public <T> T createRestTemplate(String uri, Object body, HttpMethod httpMethod, Map<String, Object> params, Class<T> clz) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!ObjectUtils.isEmpty(entry.getValue())) builder.queryParam(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        uri = builder.build().encode().toString();
        System.out.println(uri);
        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        converters.add(new MappingJackson2HttpMessageConverter());
        RestTemplate restTemplate = new RestTemplateBuilder()
            .errorHandler(new RestTemplateResponseErrorHandler())
            .setConnectTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ kết nối : 30s
            .setReadTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ để đọc kết quả : 30s
            .build();
        restTemplate.setMessageConverters(converters);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        //thanhqn: để tạm để không ảnh hướng tới chỗ khác
//        if(uri.contains("supplement-request")){
//            headers.setBearerAuth("eyJhbGciOiJIUzI1NiJ9.eyJmdWxsTmFtZSI6IkRvYW5oIG5naGnhu4dwMDEiLCJ1c2VybmFtZSI6InVzZXIiLCJpZCI6ImY0YmNkYTE2LTEzMDctNDZjNS1iNWQwLWFjOTkyMTE3OTQ4MSIsInN1YiI6InVzZXIiLCJpYXQiOjE3NTUyNTA2NTcsImV4cCI6MTc1NTMzNzA1N30.zQMGOonTEdg_ZVBnZFRm_gz-FxlnkWLW8TIXncBqSmk");
//        }
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        // d Call đến service lấy dữ liệu trả về đổ vào response (kiểu nhận về theo yêu
        // cầu truyền lên 'clz')
        ResponseEntity<T> response = restTemplate.exchange(uri, httpMethod, entity, clz);
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new CallApiException("ERROR: ", response.getBody());
        }
        return response.getBody();
    }

    public <T> T createRestTemplateDownloadFile(String uri, Object body, HttpMethod httpMethod, Map<String, Object> params, Class<T> clz) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!ObjectUtils.isEmpty(entry.getValue())) builder.queryParam(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        uri = builder.build().encode().toString();
        System.out.println(uri);
        //        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        //        converters.add(new MappingJackson2HttpMessageConverter());
        RestTemplate restTemplate = new RestTemplateBuilder()
            .errorHandler(new RestTemplateResponseErrorHandler())
            .setConnectTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ kết nối : 30s
            .setReadTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ để đọc kết quả : 30s
            .build();
        //        restTemplate.setMessageConverters(converters);
        HttpHeaders headers = new HttpHeaders();
        //        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        // d Call đến service lấy dữ liệu trả về đổ vào response (kiểu nhận về theo yêu
        // cầu truyền lên 'clz')
        ResponseEntity<T> response = restTemplate.exchange(uri, httpMethod, entity, clz);
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new CallApiException("ERROR: ", response.getBody());
        }
        return response.getBody();
    }

    public <T> T createRestTemplateService(String uri, Object body, HttpMethod httpMethod, Map<String, Object> params, Class<T> clz) {

        try {
            log.debug("logservice");
            log.debug(WebServiceImpl.objectMapper.writeValueAsString(body));
        } catch (Exception ex){

        }

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!ObjectUtils.isEmpty(entry.getValue())) builder.queryParam(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        uri = builder.build().encode().toString();

        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        converters.add(new MappingJackson2HttpMessageConverter());
        RestTemplate restTemplate = new RestTemplateBuilder()
            .errorHandler(new RestTemplateResponseErrorHandler())
            .setConnectTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ kết nối : 30s
            .setReadTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ để đọc kết quả : 30s
            .build();
        restTemplate.setMessageConverters(converters);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        // thêm AppToken vào headers để có thể call API mà không cần đăng nhập
        headers.add(this.HEADER_KEY_APPTOKEN, this.BACK_END_APP_TOKEN);

        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        // d Call đến service lấy dữ liệu trả về đổ vào response (kiểu nhận về theo yêu
        // cầu truyền lên 'clz')
        ResponseEntity<T> response = restTemplate.exchange(uri, httpMethod, entity, clz);
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new CallApiException("ERROR: ", response.getBody());
        }
        return response.getBody();
    }
}
