package vn.gov.moit.util.fileServer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileDataDTO {
    private String documentType;
    private String nswCode;
    private String base64Data;
    private String fileName;
    private Boolean isExportToWord;
}
