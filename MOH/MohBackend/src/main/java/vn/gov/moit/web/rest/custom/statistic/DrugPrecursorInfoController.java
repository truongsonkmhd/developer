package vn.gov.moit.web.rest.custom.statistic;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.repository.CompanyInfoRepository;
import vn.gov.moit.service.CompanyInfoService;
import vn.gov.moit.service.custom.ICompanyInfoCustomService;
import vn.gov.moit.service.custom.IDrugPrecursorCustomService;
import vn.gov.moit.service.custom.statistic.IStatisticCustomService;
import vn.gov.moit.service.dto.custom.request.search.DrugPrecursorSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.CompanyInfoStatisticSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

import java.io.IOException;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

/**
 * REST controller for managing {@link vn.gov.moit.domain.CompanyInfo}.
 */
@RestController
@RequestMapping("/api/statistic/drug-precursor-infos")
public class DrugPrecursorInfoController {

    private final Logger log = LoggerFactory.getLogger(DrugPrecursorInfoController.class);

    private static final String ENTITY_NAME = "bctBackendCompanyInfo";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final IDrugPrecursorCustomService drugPrecursorCustomService;

    private final IStatisticCustomService statisticCustomService;

    public DrugPrecursorInfoController(IDrugPrecursorCustomService drugPrecursorCustomService, IStatisticCustomService statisticCustomService) {
        this.drugPrecursorCustomService = drugPrecursorCustomService;
        this.statisticCustomService = statisticCustomService;
    }

    @PostMapping("/search")
    public ResponseEntity<IResponseMessage> search(@RequestBody @Valid DrugPrecursorStatisticSearchDto drugPrecursorSearchDto, Pageable pageable,
                                                    @RequestParam(value = "explainFields", required = false) String ...explainFields) {
        log.debug("REST request to post search(drugPrecursorSearchDto: {}, pageable: {}, explainFields: {}): ", drugPrecursorSearchDto, pageable, explainFields);
        return ResponseEntity.ok().body(this.drugPrecursorCustomService.statisticSearch(drugPrecursorSearchDto, pageable, explainFields));
    }

    @PostMapping("/detail-statistic/{id}")
    public ResponseEntity<IResponseMessage> detailStatistic(@PathVariable("id") UUID id, @RequestBody @Valid CompanyInfoStatisticSearchDto companyInfoStatisticSearchDto){
        log.debug("REST request to post detailStatistic(id: {}, companyInfoStatisticSearchDto: {}): ", id, companyInfoStatisticSearchDto);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(this.drugPrecursorCustomService.getDetailDrugPrecursorById(id, companyInfoStatisticSearchDto)));
    }

    @PostMapping("/export-file")
    public ResponseEntity<?> exportFileStatistic(@RequestBody @Valid DrugPrecursorStatisticSearchDto drugPrecursorStatisticSearchDto) throws IOException, ExecutionException, InterruptedException {
        log.debug("REST request to get exportFileStatistic(DrugPrecursorStatisticSearchDto: {}): ", drugPrecursorStatisticSearchDto);
        FileCustomDto fileCustomDto = this.statisticCustomService.exportFileStatisticTienChatCongNghiep(drugPrecursorStatisticSearchDto);

        ByteArrayResource resource = new ByteArrayResource(fileCustomDto.getBytes());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileCustomDto.getFileName());
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");

        return ResponseEntity.ok()
            .headers(header)
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(resource);
    }

    @PostMapping("/export-file/base64-data")
    public ResponseEntity<IResponseMessage> exportFileStatisticBase64(@RequestBody @Valid DrugPrecursorStatisticSearchDto drugPrecursorStatisticSearchDto) throws IOException, ExecutionException, InterruptedException {
        log.debug("REST request to get exportFileStatisticBase64(DrugPrecursorStatisticSearchDto: {}): ", drugPrecursorStatisticSearchDto);
        FileCustomDto fileCustomDto = this.statisticCustomService.exportFileStatisticTienChatCongNghiep(drugPrecursorStatisticSearchDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(
            Base64.getEncoder().encodeToString(fileCustomDto.getBytes())
        ));
    }
}
