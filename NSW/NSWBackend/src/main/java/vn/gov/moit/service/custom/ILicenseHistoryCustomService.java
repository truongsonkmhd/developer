package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.LicenseHistoryDTO;

import java.util.List;
import java.util.UUID;

public interface ILicenseHistoryCustomService {

    List<LicenseHistoryDTO> getAllByLicense(UUID documentId);
}
