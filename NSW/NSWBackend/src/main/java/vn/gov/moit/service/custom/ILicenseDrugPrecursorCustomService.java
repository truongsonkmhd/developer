package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;

import java.util.List;
import java.util.UUID;

public interface ILicenseDrugPrecursorCustomService {

    List<LicenseDrugPrecursorDTO> getAllByLicense(UUID license);
}
