package vn.gov.moit.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import vn.gov.moit.util.ws.CallApiException;
import vn.gov.moit.util.ws.RestTemplateResponseErrorHandler;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Component
public class CallApiUtil {

    @Value("${web-service-util.call-api.timeout:88}")
    private long CALL_API_TIMEOUT;

    @Value("${back-end-util.app-token}")
    private String BACK_END_APP_TOKEN;

    private final String HEADER_KEY_APPTOKEN = "AppToken";

    public <T> T createRestTemplate(String uri, Object body, HttpMethod httpMethod, Map<String, Object> params,
                                    Class<T> clz) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!ObjectUtils.isEmpty(entry.getValue()))
                    builder.queryParam(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        uri = builder.build().encode().toString();
        System.out.println(uri);
        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        converters.add(new MappingJackson2HttpMessageConverter());
        RestTemplate restTemplate = new RestTemplateBuilder().errorHandler(new RestTemplateResponseErrorHandler())
            .setConnectTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ kết nối : 30s
            .setReadTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS)) // set thời gian chờ để đọc kết quả : 30s
            .build();
        restTemplate.setMessageConverters(converters);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        // d Call đến service lấy dữ liệu trả về đổ vào response (kiểu nhận về theo yêu
        // cầu truyền lên 'clz')
        ResponseEntity<T> response = restTemplate.exchange(uri, httpMethod, entity, clz);
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new CallApiException("ERROR: ", response.getBody());
        }
        return response.getBody();
    }

    public <T> T createRestTemplateDownloadFile(String uri, Object body, HttpMethod httpMethod, Map<String, Object> params,
                                                Class<T> clz) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!ObjectUtils.isEmpty(entry.getValue()))
                    builder.queryParam(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        uri = builder.build().encode().toString();
        System.out.println(uri);
//        List<HttpMessageConverter<?>> converters = new ArrayList<>();
//        converters.add(new MappingJackson2HttpMessageConverter());
        RestTemplate restTemplate = new RestTemplateBuilder().errorHandler(new RestTemplateResponseErrorHandler())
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

    public <T> T createRestTemplateService(String uri, Object body, HttpMethod httpMethod, Map<String, Object> params,
                                           Class<T> clz) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!ObjectUtils.isEmpty(entry.getValue()))
                    builder.queryParam(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        uri = builder.build().encode().toString();

        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        converters.add(new MappingJackson2HttpMessageConverter());
        RestTemplate restTemplate = new RestTemplateBuilder().errorHandler(new RestTemplateResponseErrorHandler())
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

    public <T> T createRestTemplateSupportXml(String uri, Object body, HttpMethod httpMethod, Map<String, Object> params,
                                    Class<T> clz, HttpHeaders customHeaders) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (!ObjectUtils.isEmpty(entry.getValue()))
                    builder.queryParam(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        uri = builder.build().encode().toString();

        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        converters.add(new MappingJackson2HttpMessageConverter()); // Hỗ trợ JSON
        converters.add(new Jaxb2RootElementHttpMessageConverter()); // Hỗ trợ XML

        RestTemplate restTemplate = new RestTemplateBuilder()
            .errorHandler(new RestTemplateResponseErrorHandler())
            .setConnectTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS))
            .setReadTimeout(Duration.of(CALL_API_TIMEOUT, ChronoUnit.SECONDS))
            .build();
        restTemplate.setMessageConverters(converters);

        HttpHeaders headers = customHeaders != null ? customHeaders : new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML)); // Chấp nhận cả JSON và XML

        HttpEntity<Object> entity = new HttpEntity<>(body, headers);

        ResponseEntity<T> response = restTemplate.exchange(uri, httpMethod, entity, clz);
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new CallApiException("ERROR: ", response.getBody());
        }
        return response.getBody();
    }

    public <T> T createRestTemplateFormData(String uri, HttpMethod method, Map<String, Object> formDataParams, String auth, Class<T> clz) throws Exception {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(uri);
        uri = uriBuilder.build().encode().toUriString();
        MultiValueMap<String, Object> bodyMap = new LinkedMultiValueMap<>();
        if (formDataParams != null) formDataParams.keySet().forEach(ele -> bodyMap.add(ele, formDataParams.get(ele)));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        headers.set("Authorization", "Basic " + encodedAuth);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(bodyMap, headers);
        RestTemplate template = new RestTemplate();
        ResponseEntity<T> response = template.exchange(uri, method, requestEntity, clz);
        if (response.getStatusCode() != HttpStatus.OK) {
            throw new Exception(String.format("%s not found: %s", "ERROR:", response.getBody()));
        }
        return response.getBody();
    }
}
