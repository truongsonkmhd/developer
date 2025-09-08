package vn.gov.moit.service.custom;

import java.util.List;
import java.util.UUID;
import vn.gov.moit.service.dto.DocumentPaymentHistoryDTO;

public interface IDocumentPaymentHistoryCustomService {
    List<DocumentPaymentHistoryDTO> getAllByDocument(UUID documentId);
}
