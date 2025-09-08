package vn.gov.moit.service.dto.custom;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO for {@link vn.gov.moit.domain.FileStorage}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileStorageDto implements Serializable {
    private UUID id;
    private String type;
    private String filePath;
    private String originalFileName;
    private String fileExtension;
    private UUID idFileServer;
    private String username;
    private Long fileSize;
    private String name;
    private Instant modifiedDate;
}
