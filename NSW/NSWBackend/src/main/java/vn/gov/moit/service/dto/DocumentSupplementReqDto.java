package vn.gov.moit.service.dto;

import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link vn.gov.moit.domain.DocumentResult}
 */
@Value
public class DocumentSupplementReqDto implements Serializable {
    UUID id;
    UUID idInFileServer;
    String link;
    String reason;
    String code;
    String fileName;
    DocumentDTO document;
}
