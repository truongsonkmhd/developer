package vn.gov.moit.service.custom.ws;

import jakarta.validation.Valid;
import vn.gov.moit.service.dto.Document04Dto;
import vn.gov.moit.service.dto.custom.ws.HSMoi04Dto;
import vn.gov.moit.service.dto.custom.ws.HoSoSuaDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;

public interface IDocument04ServiceService {

    ResponseDto wsSendDocument04(@Valid HSMoi04Dto hsMoi04Dto, RequestDto requestDto);

    ResponseDto wsUpdateDocument04(@Valid HoSoSuaDto hoSoSuaDto, RequestDto requestDto);
}
