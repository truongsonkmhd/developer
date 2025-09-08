package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.custom.request.search.OriginCountrySearchDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface IOriginCountryCustomService {

    OriginCountryDTO getByCode(String code);
    List<OriginCountryDTO> getAll();
    PageResponseMessage search(OriginCountrySearchDTO originCountrySearchDTO, Pageable pageable, String ...explainFields) throws ExecutionException, InterruptedException;
    PageResponseMessage searchAll(OriginCountrySearchDTO originCountrySearchDTO, Pageable pageable, String ...explainFields) throws ExecutionException, InterruptedException;
}
