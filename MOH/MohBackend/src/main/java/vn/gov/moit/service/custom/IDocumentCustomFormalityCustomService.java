package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;

import java.util.List;
import java.util.UUID;

public interface IDocumentCustomFormalityCustomService {

    List<DocumentCustomFormalityDTO> getAllByDocument(UUID documentId);
}
