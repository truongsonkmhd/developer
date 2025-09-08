package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DrugPrecursorDTO;
import vn.gov.moit.service.dto.custom.request.search.DrugPrecursorSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.CompanyInfoStatisticSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.statistic.DrugPrecursorDetailStatisticResponseDto;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface IDrugPrecursorCustomService {

    DrugPrecursorDTO create(DrugPrecursorDTO drugPrecursorDTO);
    DrugPrecursorDTO update(DrugPrecursorDTO drugPrecursorDTO);
    boolean delete(UUID id);
    boolean restore(UUID id);

    List<DrugPrecursorDTO> getAll();

    IResponseMessage search(DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchAll(DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    boolean syncToNSW() throws InstantiationException, IllegalAccessException;
    IResponseMessage statisticSearch(DrugPrecursorStatisticSearchDto drugPrecursorSearchDto, Pageable pageable, String ...explainFields);
    DrugPrecursorDetailStatisticResponseDto getDetailDrugPrecursorById(UUID id, CompanyInfoStatisticSearchDto companyInfoSearchDto);
}
