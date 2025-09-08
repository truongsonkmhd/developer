package vn.gov.moit.service.custom;

import vn.gov.moit.service.dto.WardDTO;
import vn.gov.moit.service.dto.custom.request.search.WardSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;

import java.util.List;
import java.util.UUID;

public interface IWardCustomService {
    WardDTO getByCode(String code);
    IResponseMessage search(WardSearchDTO wardSearchDTO, Pageable pageable);
    List<WardDTO> category(UUID idProvince);
}
