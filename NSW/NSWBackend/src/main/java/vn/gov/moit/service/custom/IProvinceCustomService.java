package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.custom.request.search.ProvinceSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;

import java.util.List;

public interface IProvinceCustomService {

    ProvinceDTO getByCode(String code);
    IResponseMessage search(ProvinceSearchDto provinceSearchDto, Pageable pageable);

    List<ProvinceDTO> category();
}
