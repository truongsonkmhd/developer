package vn.gov.moit.web.rest.custom.statistic;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.repository.CompanyInfoRepository;
import vn.gov.moit.service.CompanyInfoService;
import vn.gov.moit.service.custom.ICompanyInfoCustomService;
import vn.gov.moit.service.dto.custom.request.statistic.CompanyInfoStatisticSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.CompanyInfo}.
 */
@RestController
@RequestMapping("/api/statistic/company-infos")
public class CompanyInfoController {

    private final Logger log = LoggerFactory.getLogger(CompanyInfoController.class);

    private static final String ENTITY_NAME = "bctBackendCompanyInfo";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CompanyInfoService companyInfoService;

    private final CompanyInfoRepository companyInfoRepository;

    private final ICompanyInfoCustomService companyInfoCustomService;

    public CompanyInfoController(CompanyInfoService companyInfoService, CompanyInfoRepository companyInfoRepository, ICompanyInfoCustomService companyInfoCustomService) {
        this.companyInfoService = companyInfoService;
        this.companyInfoRepository = companyInfoRepository;
        this.companyInfoCustomService = companyInfoCustomService;
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody @Valid CompanyInfoStatisticSearchDto companyInfoSearchDto, Pageable pageable,
                                                   @RequestParam(value = "explainFields", required = false) String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("REST request to post search(companyInfoSearchDto: {}, pageable: {}, explainFields: {}): ", companyInfoSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.companyInfoCustomService.search(companyInfoSearchDto, pageable, explainFields));
    }

    @PostMapping("/detail-statistic/{id}")
    public ResponseEntity<IResponseMessage> detailStatistic(@PathVariable("id") UUID id, @RequestBody @Valid DrugPrecursorStatisticSearchDto drugPrecursorSearchDto){
        log.debug("REST request to post detailStatistic(id: {}, drugPrecursorSearchDto: {}): ", id, drugPrecursorSearchDto);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.companyInfoCustomService.getDetailCompanyStatisticById(id, drugPrecursorSearchDto)));
    }
}
