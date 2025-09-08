package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.LicenseBorderGateDTO;

import java.util.List;
import java.util.UUID;

public interface ILicenseBorderGateCustomService {

    List<LicenseBorderGateDTO> getAllByLicense(UUID licenseId);
}
