package vn.gov.moit.service.custom;

import com.fasterxml.jackson.core.JsonProcessingException;
import vn.gov.moit.service.dto.RequestEditDocDTO;

import java.util.List;
import java.util.UUID;

public interface IRequestEditDocCustomService {

    RequestEditDocDTO getLatestByDocumentId(UUID documentId);
    List<RequestEditDocDTO> getAllByDocumentId(UUID documentId);
    String getFileBase64ByFileChangeIdAndReqEditDocId(UUID fileChangeId, UUID reqEditDocId) throws JsonProcessingException;
}
