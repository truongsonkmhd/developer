package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.domain.Document;
import vn.gov.moit.service.dto.custom.request.statistic.CompanyInfoStatisticSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.statistic.CompanyDetailStatisticResponseDto;

import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface ICompanyInfoCustomService {

    void updateCompanyInfoAsync(Document document);
    IResponseMessage search(CompanyInfoStatisticSearchDto companyInfoSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    CompanyDetailStatisticResponseDto getDetailCompanyStatisticById(UUID id, DrugPrecursorStatisticSearchDto drugPrecursorSearchDto);

}
