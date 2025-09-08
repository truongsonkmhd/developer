package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.CustomFormalityDTO;

import java.util.List;

public interface ICustomFormalityCustomService {

    CustomFormalityDTO getByCode(String code);
    List<CustomFormalityDTO> getAll();

}
