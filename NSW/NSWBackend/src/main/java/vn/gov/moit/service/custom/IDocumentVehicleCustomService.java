package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.DocumentVehicleDTO;

import java.util.List;
import java.util.UUID;

public interface IDocumentVehicleCustomService {

    List<DocumentVehicleDTO> getAllByDocument(UUID documentId);
}
