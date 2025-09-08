package vn.gov.moit.util.mail.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmailDTO {

    private UUID id;
    private String subject;
    private String body;
    private String type; // "html" or "plain"
    private List<RecipientDTO> recipients; //recipients (TO, CC, BCC)
    private List<AttachmentDTO> attachments;
    private Instant sendTime;
    private String status;
}
