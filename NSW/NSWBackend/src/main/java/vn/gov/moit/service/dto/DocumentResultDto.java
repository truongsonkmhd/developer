package vn.gov.moit.service.dto;

import lombok.Value;
import vn.gov.moit.service.dto.DocumentDTO;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link vn.gov.moit.domain.DocumentResult}
 */
@Value
public class DocumentResultDto implements Serializable {
    UUID id;
    UUID idInFileServer;
    String link;
    String note;
    String code;
    String fileName;
    DocumentDTO document;
}
