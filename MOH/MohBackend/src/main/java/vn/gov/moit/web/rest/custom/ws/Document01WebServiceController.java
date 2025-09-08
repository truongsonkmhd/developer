package vn.gov.moit.web.rest.custom.ws;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import vn.gov.moit.repository.documentDetail.Document01Repository;
import vn.gov.moit.service.DocumentService;
import vn.gov.moit.service.custom.ws.IDocument01ServiceService;
import vn.gov.moit.service.custom.ws.impl.Document01ServiceImpl;
import vn.gov.moit.service.dto.Document01Dto;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.net.URI;
import java.net.URISyntaxException;

@RestController
@RequestMapping("/api/ws/document01")
public class Document01WebServiceController {

    private final Logger log = LoggerFactory.getLogger(Document04WebServiceController.class);

    private static final String ENTITY_NAME = "bytBackendDocument";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentService documentService;

    private final IDocument01ServiceService iDocument01ServiceService;
    private final Document01Repository document01Repository;


    public Document01WebServiceController(DocumentService documentService, IDocument01ServiceService iDocument01ServiceService, Document01Repository document01Repository) {
        this.documentService = documentService;
        this.iDocument01ServiceService = iDocument01ServiceService;
        this.document01Repository = document01Repository;
    }

    @PutMapping("")
    public ResponseEntity<IResponseMessage> updateDocument01(@RequestBody RequestDto requestDto) {
        ContentDto contentDto = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HoSoSuaDto hoSoSuaDto = Document01ServiceImpl.objectMapper.convertValue(contentDto.getHoso_sua(), HoSoSuaDto.class);
        ResponseDto responseDto = this.iDocument01ServiceService.wsUpdateDocument01(hoSoSuaDto, requestDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.UpdatedSuccess(responseDto));
    }

    @PostMapping("/send")
    public ResponseEntity<IResponseMessage> sendDocument01(@RequestBody RequestDto requestDto){
        ContentDto content = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HSMoi01Dto hsMoi01Dto = Document01ServiceImpl.objectMapper.convertValue(content.getHoso(), HSMoi01Dto.class);
        ResponseDto responseDto = this.iDocument01ServiceService.wsSendDocument01(hsMoi01Dto, requestDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(responseDto));
    }
}
