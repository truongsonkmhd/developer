package vn.gov.moit.util.mail.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmailResponse {

    private UUID emailId;
    private String sender;
    private String subject;
    private String type;
    private String body;
    private String sendStatus; // có thể là "SENT", "PENDING"
    private String sendTime;
}

