package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.WardDTO;
import vn.gov.moit.service.dto.custom.request.search.WardSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import org.springframework.data.domain.Pageable;

public interface IWardCustomService {
    WardDTO getByCode(String code);
    IResponseMessage search(WardSearchDTO wardSearchDTO, Pageable pageable);
}
