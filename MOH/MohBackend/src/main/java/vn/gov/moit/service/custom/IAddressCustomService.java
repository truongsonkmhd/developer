package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.custom.request.statistic.AddressSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface IAddressCustomService {

    IResponseMessage searchProvince(AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchDistrict(UUID provinceId, AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchWard(UUID provinceId, UUID districtId, AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
}
