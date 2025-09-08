package vn.gov.moit.service.dto.custom;

import java.util.List;

public interface HasDetailAttachmentDto {
    List<DocumentDetailAttachmentsDto> getDocumentDetailAttachmentsDto();
    void setDocumentDetailAttachmentsDto(List<DocumentDetailAttachmentsDto> attachments);
}
