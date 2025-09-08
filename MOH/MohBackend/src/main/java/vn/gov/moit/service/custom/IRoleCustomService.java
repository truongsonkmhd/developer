package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.RoleDTO;
import vn.gov.moit.service.dto.custom.request.search.RoleSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface IRoleCustomService {

    List<RoleDTO> getAll();
    IResponseMessage search(RoleSearchDto roleSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAll(RoleSearchDto roleSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
}
