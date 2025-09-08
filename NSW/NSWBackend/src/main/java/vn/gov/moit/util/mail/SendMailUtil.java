package vn.gov.moit.util.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.mail.dto.BodyDTO;
import vn.gov.moit.util.mail.dto.EmailDTO;
import vn.gov.moit.util.mail.dto.EmailResponse;
import vn.gov.moit.util.mail.tempalte.EmailTemplates;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Component

@RequiredArgsConstructor
@Slf4j
public class SendMailUtil {

    @Value("${executor.thread-pool:5}")
    public int THREAD_POOL;

    private final CallApiUtil callApiUtil;

    @Value("${mail-server-util.call-api.base-url}")
    private String BASE_URL_MAIL_SERVICE;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public EmailResponse sendEmail(EmailDTO emailDTO) {

        String url =  BASE_URL_MAIL_SERVICE + "/email/send";

        EmailResponse response = this.callApiUtil.createRestTemplate(url, emailDTO, HttpMethod.POST, null, EmailResponse.class);

        return response;
    }
}
