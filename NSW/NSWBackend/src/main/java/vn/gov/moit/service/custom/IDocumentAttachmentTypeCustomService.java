package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;

import java.util.List;

public interface IDocumentAttachmentTypeCustomService {

    DocumentAttachmentTypeDTO getByCode(String code);
    List<DocumentAttachmentTypeDTO> getAll();
}
