package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.UUID;

public interface IGiveBackrequestService {
    IResponseMessage getGiveBackRequestsByDocumentAndProcesser(UUID documentId, Pageable pageable);
    String getFileOfGiveBack(UUID giveBackId);
    long countByDocumentIdAndStatus(UUID documentId);
    boolean checkGiveBackRequests(UUID documentId);
}
