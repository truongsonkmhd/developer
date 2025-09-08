package vn.gov.moit.service.custom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentHistoryDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.UUID;

public interface IDocumentHistoryCustomService {

    IResponseMessage getAllByDocument(UUID documentId, Pageable pageable);
    String base64DataByDocumentHistory(UUID documentHistoryId);
}
