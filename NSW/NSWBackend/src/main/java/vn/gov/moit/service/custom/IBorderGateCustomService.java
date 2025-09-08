package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.BorderGateDTO;

import java.util.List;
import java.util.UUID;

public interface IBorderGateCustomService {

    BorderGateDTO getByCode(String code);
    List<BorderGateDTO> getAll();
    List<BorderGateDTO> getAllByLicense(UUID licenseId);
}
