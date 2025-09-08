package vn.gov.moit.util.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    @Value("${admin.email:hungdev04@gmail.com}")
    private String adminEmail;

    public void notifyAdmin(String subject, String content) {
        // Gửi email/notification đến admin
    }
}
