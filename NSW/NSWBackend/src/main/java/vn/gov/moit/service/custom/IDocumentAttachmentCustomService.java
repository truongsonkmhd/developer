package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

import java.util.List;
import java.util.UUID;

public interface IDocumentAttachmentCustomService {

    List<DocumentAttachmentDTO> getAllByDocument(UUID documentId);
    FileCustomDto getFileById(UUID id);

}
