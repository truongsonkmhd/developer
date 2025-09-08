package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.RequestWithdrawDocDTO;

import java.util.List;
import java.util.UUID;

public interface IRequestWithdrawDocCustomService {

    RequestWithdrawDocDTO getLatestByDocumentId(UUID documentId);

    List<RequestWithdrawDocDTO> getAllByDocumentId(UUID documentId);
}
