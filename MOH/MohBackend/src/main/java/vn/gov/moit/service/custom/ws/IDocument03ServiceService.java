package vn.gov.moit.service.custom.ws;

import jakarta.validation.Valid;
import vn.gov.moit.service.dto.custom.ws.HSMoi03Dto;
import vn.gov.moit.service.dto.custom.ws.HoSoSuaDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;

public interface IDocument03ServiceService {

    ResponseDto wsSendDocument03(@Valid HSMoi03Dto hsMoi03Dto, RequestDto requestDto);

    ResponseDto wsUpdateDocument03(@Valid HoSoSuaDto hoSoSuaDto, RequestDto requestDto);


}
