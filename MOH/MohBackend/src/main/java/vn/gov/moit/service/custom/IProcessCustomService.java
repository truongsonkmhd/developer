package vn.gov.moit.service.custom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.constant.StatusDeleteQueryEnum;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.custom.request.CreateUpdateProcessDto;
import vn.gov.moit.service.dto.custom.request.search.ProcessSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface IProcessCustomService {

    List<ProcessDTO> getAll();
    ProcessDTO createUpdateProcess(CreateUpdateProcessDto createUpdateProcessDto);
    Page<ProcessDTO> customFindAll(StatusDeleteQueryEnum statusDeleted, Pageable pageable);
    void customDelete(UUID id);
    void customRestore(UUID id);

    IResponseMessage search(ProcessSearchDto processSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;

    IResponseMessage searchAll(ProcessSearchDto processSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
}
