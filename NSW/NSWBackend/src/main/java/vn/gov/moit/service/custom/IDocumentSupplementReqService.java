package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.DocumentResultDto;
import vn.gov.moit.service.dto.DocumentSupplementReqDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

import java.util.List;
import java.util.UUID;

public interface IDocumentSupplementReqService {
    List<DocumentSupplementReqDto> getDocResults(UUID documentId);
    DocumentAttachmentDTO getBase64(UUID idFileServer);
    FileCustomDto downloadFileResult(UUID id);
}
