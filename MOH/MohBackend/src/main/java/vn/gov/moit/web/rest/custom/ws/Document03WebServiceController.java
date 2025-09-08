package vn.gov.moit.web.rest.custom.ws;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.ws.IDocument03ServiceService;
import vn.gov.moit.service.custom.ws.impl.Document01ServiceImpl;
import vn.gov.moit.service.custom.ws.impl.Document03ServiceImpl;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.ws.*;

@RestController
@RequestMapping("/api/ws/document03")
public class Document03WebServiceController {

    private final IDocument03ServiceService iDocument03ServiceService;


    public Document03WebServiceController(IDocument03ServiceService iDocument03ServiceService) {
        this.iDocument03ServiceService = iDocument03ServiceService;
    }

    @PostMapping("/send")
    public ResponseEntity<IResponseMessage> sendDocument03(@RequestBody @Valid RequestDto requestDto){
        ContentDto content = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HSMoi03Dto hsMoi03Dto = Document03ServiceImpl.objectMapper.convertValue(content.getHoso(), HSMoi03Dto.class);
        ResponseDto responseDto = this.iDocument03ServiceService.wsSendDocument03(hsMoi03Dto, requestDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(responseDto));
    }

    @PutMapping("")
    public ResponseEntity<IResponseMessage> updateDocument03(@RequestBody @Valid RequestDto requestDto){
        ContentDto contentDto = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HoSoSuaDto hoSoSuaDto = Document03ServiceImpl.objectMapper.convertValue(contentDto.getHoso_sua(), HoSoSuaDto.class);
        ResponseDto responseDto = this.iDocument03ServiceService.wsUpdateDocument03(hoSoSuaDto, requestDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.UpdatedSuccess(responseDto));
    }
}
