package vn.gov.moit.service.dto.custom.request.processDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LicenseDocumentDTO {

    private UUID documentId;
    private String reason;
    private Boolean acceptDoc;
    private Boolean refuseDoc;

}
