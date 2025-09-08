package vn.gov.moit.web.rest.custom.statistic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.gov.moit.service.custom.statistic.IStatisticCustomService;
import vn.gov.moit.service.dto.custom.request.search.DocumentStatisticDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.web.rest.custom.DocumentCustomFormalityController;

/**
 * REST controller for managing {@link vn.gov.moit.domain.DocumentCustomFormality}.
 */
@RestController
@RequestMapping("/api/statistic")
public class DocumentCustomStatisticController {
    private final Logger log = LoggerFactory.getLogger(DocumentCustomFormalityController.class);

    private  final IStatisticCustomService statisticCustomService;

    public DocumentCustomStatisticController(IStatisticCustomService statisticCustomService) {
        this.statisticCustomService = statisticCustomService;
    }

    @PostMapping("")
    public ResponseEntity<IResponseMessage> statisticDocument(@RequestBody DocumentStatisticDTO documentStatisticDTO, Pageable pageable){
        log.debug("REST request to get statisticDocument(documentStatisticDTO: {}, pageable: {}) : ", documentStatisticDTO, pageable);
        return ResponseEntity.ok().body(this.statisticCustomService.statistic(documentStatisticDTO, pageable));
    }
}
