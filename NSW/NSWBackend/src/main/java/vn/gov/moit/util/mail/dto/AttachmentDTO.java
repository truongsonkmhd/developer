package vn.gov.moit.util.mail.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AttachmentDTO {
    private String fileName;
    private String fileData; // là byte[]
    private String contentType;
}
