package vn.gov.moit.service.custom;

import java.util.Optional;
import java.util.UUID;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;

public interface IDocumentPaymentInfoCustomService {
    Optional<DocumentPaymentInfoDTO> getOneByDocumentId(UUID documentId);
}
