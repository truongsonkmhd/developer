package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.custom.request.search.StepStatusSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface IStepStatusCustomService {

    StepStatusDTO create(StepStatusDTO stepStatusDTO);
    StepStatusDTO update(StepStatusDTO stepStatusDTO);
    boolean delete(UUID id);
    boolean restore(UUID id);
    List<StepStatusDTO> getAll(Boolean isDeleted);
    StepStatusDTO getById(UUID id);
    IResponseMessage search(StepStatusSearchDto stepStatusSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAll(StepStatusSearchDto stepStatusSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
}
