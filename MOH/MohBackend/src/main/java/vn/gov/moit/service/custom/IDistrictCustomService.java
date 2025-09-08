package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DistrictDTO;
import vn.gov.moit.service.dto.custom.request.search.DistrictSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

public interface IDistrictCustomService {
    DistrictDTO getByCode(String code);
    IResponseMessage search(DistrictSearchDTO districtSearchDTO, Pageable pageable);
}
