package vn.gov.moit.service.custom;

import com.groupdocs.conversion.internal.c.a.w.internal.Bo;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.DocumentResultDto;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

import java.util.List;
import java.util.UUID;

public interface IDocumentResultService {
    List<DocumentResultDto> getDocResults(UUID documentId, String type);
    DocumentAttachmentDTO getBase64(UUID idFileServer);
    FileCustomDto downloadFileResult(UUID id);
    Boolean reportFix(ProcessDocumentDto processDocumentDto);
}
