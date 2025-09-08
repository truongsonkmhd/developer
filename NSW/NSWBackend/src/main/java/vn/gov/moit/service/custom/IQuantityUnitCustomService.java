package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.QuantityUnitDTO;

public interface IQuantityUnitCustomService {

    QuantityUnitDTO getByCode(String code);
}
