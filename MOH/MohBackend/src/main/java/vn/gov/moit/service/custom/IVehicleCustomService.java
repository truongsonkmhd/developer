package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.VehicleDTO;

import java.util.List;

public interface IVehicleCustomService {

    VehicleDTO getByCode(String code);
    List<VehicleDTO> getAll();
}
