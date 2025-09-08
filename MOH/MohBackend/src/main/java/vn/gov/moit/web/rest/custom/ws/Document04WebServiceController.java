package vn.gov.moit.web.rest.custom.ws;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import vn.gov.moit.repository.documentDetail.Document04Repository;
import vn.gov.moit.service.DocumentService;
import vn.gov.moit.service.custom.ws.IDocument04ServiceService;
import vn.gov.moit.service.custom.ws.impl.Document04ServiceImpl;
import vn.gov.moit.service.dto.Document04Dto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.ws.*;

import java.net.URI;
import java.net.URISyntaxException;

@RestController
@RequestMapping("/api/ws/document04")
public class Document04WebServiceController {

    private final Logger log = LoggerFactory.getLogger(Document04WebServiceController.class);

    private static final String ENTITY_NAME = "bytBackendDocument";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DocumentService documentService;

    private final IDocument04ServiceService iDocument04ServiceService;
    private final Document04Repository document04Repository;

    public Document04WebServiceController(DocumentService documentService, IDocument04ServiceService iDocument04ServiceService,
                                          Document04Repository document04Repository) {
        this.documentService = documentService;
        this.iDocument04ServiceService = iDocument04ServiceService;
        this.document04Repository = document04Repository;
    }

    @PutMapping("")
    public ResponseEntity<IResponseMessage> updateDocument04(@RequestBody RequestDto requestDto){
        ContentDto contentDto = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HoSoSuaDto hoSoSuaDto = Document04ServiceImpl.objectMapper.convertValue(contentDto, HoSoSuaDto.class);

        ResponseDto responseDto = this.iDocument04ServiceService.wsUpdateDocument04(hoSoSuaDto, requestDto);
        return ResponseEntity.ok().body(SuccessResponseMessage.UpdatedSuccess(responseDto));
    }

    @PostMapping("/send")
    public ResponseEntity<IResponseMessage> sendDocument04(@RequestBody @Valid RequestDto requestDto) {
        ContentDto content = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HSMoi04Dto hsMoi04Dto = Document04ServiceImpl.objectMapper.convertValue(content.getHoso(), HSMoi04Dto.class);

        ResponseDto responseDto = this.iDocument04ServiceService.wsSendDocument04(hsMoi04Dto, requestDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(responseDto));
    }


}
