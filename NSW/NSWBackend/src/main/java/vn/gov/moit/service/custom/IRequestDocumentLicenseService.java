package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.constant.RequestLiscenseEnum;
import vn.gov.moit.service.dto.custom.request.RequestFinderDTO;
import vn.gov.moit.service.dto.RequestEditLicenseDTO;
import vn.gov.moit.service.dto.RequestRetrieveLicenseDTO;
import vn.gov.moit.service.dto.custom.request.RequestFilterDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;

import java.util.UUID;

public interface IRequestDocumentLicenseService {
    RequestFinderDTO finderDTO(UUID documentId, RequestLiscenseEnum requestType);
    PageResponseMessage findAllRequestsByUser(RequestFilterDTO requestFilterDTO, Pageable pageable);
    PageResponseMessage findAllRequestsByDocumentId(UUID documentId, RequestFilterDTO requestFilterDTO, Pageable pageable);
    RequestEditLicenseDTO requestEditFindById(UUID id);
    RequestRetrieveLicenseDTO requestRetrieveFindById(UUID id);
    PageResponseMessage pageEditHistoryByRequest(UUID id, Pageable pageable);
    PageResponseMessage pageRetrieveHistoryByRequest(UUID id, Pageable pageable);
}
