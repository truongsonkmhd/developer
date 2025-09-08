package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.DocumentBorderGateDTO;

import java.util.List;
import java.util.UUID;

public interface IDocumentBorderGateCustomService {

    List<DocumentBorderGateDTO> getAllByDocument(UUID documentId);
}
