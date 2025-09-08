package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.DocumentDrugPrecursorDTO;

import java.util.List;
import java.util.UUID;

public interface IDocumentDrugPrecursorCustomService {

    List<DocumentDrugPrecursorDTO> getAllByDocument(UUID documentId);
}
