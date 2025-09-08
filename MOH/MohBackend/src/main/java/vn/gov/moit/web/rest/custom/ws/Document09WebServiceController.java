package vn.gov.moit.web.rest.custom.ws;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.service.custom.ws.IDocument09ServiceService;
import vn.gov.moit.service.custom.ws.impl.Document09ServiceImpl;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.ws.*;

@RestController
@RequestMapping("/api/ws/document09")
public class Document09WebServiceController {

    private final IDocument09ServiceService iDocument09ServiceService;

    public Document09WebServiceController(IDocument09ServiceService iDocument09ServiceService) {
        this.iDocument09ServiceService = iDocument09ServiceService;
    }

    @PostMapping("/send")
    public ResponseEntity<IResponseMessage> sendDocument09(@RequestBody RequestDto requestDto){
        ContentDto content = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HSMoi09Dto hsMoi09Dto = Document09ServiceImpl.objectMapper.convertValue(content.getHoso(), HSMoi09Dto.class);

        ResponseDto responseDto = iDocument09ServiceService.wsSendDocument09(hsMoi09Dto, requestDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(responseDto));
    }

    @PutMapping("")
    public ResponseEntity<IResponseMessage> updateDocument09(@RequestBody RequestDto requestDto){
        ContentDto contentDto = requestDto.getRequestPayload().getEnvelope().getBody().getContent();
        HoSoSuaDto hoSoSuaDto = Document09ServiceImpl.objectMapper.convertValue(contentDto, HoSoSuaDto.class);

        ResponseDto responseDto = iDocument09ServiceService.wsUpdateDocument09(hoSoSuaDto, requestDto);

        return ResponseEntity.ok().body(SuccessResponseMessage.UpdatedSuccess(responseDto));
    }
}
