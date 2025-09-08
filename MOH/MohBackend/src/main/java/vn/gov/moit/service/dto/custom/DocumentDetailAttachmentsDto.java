package vn.gov.moit.service.dto.custom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link vn.gov.moit.domain.DocumentDetailAttachments}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentDetailAttachmentsDto implements Serializable {
    private UUID id;
    @Schema(description = "tên tệp tin")
    private String fileName;
    @Schema(description = "đuôi file")
    private String extension;
    @Schema(description = "stt trong document")
    private Integer stt;
    @Schema(description = "id trên hệ thống fileServer")
    private UUID idInFileServer;
    @Schema(description = "nội dung file dạng Bas64")
    @Lob
    @ToString.Exclude
    private String fileBase64Content;
}
