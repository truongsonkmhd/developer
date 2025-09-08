package vn.gov.moit.service.custom.ws;

import jakarta.validation.Valid;
import vn.gov.moit.service.dto.custom.ws.HSMoi09Dto;
import vn.gov.moit.service.dto.custom.ws.HoSoSuaDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;

public interface IDocument09ServiceService {

    ResponseDto wsSendDocument09(@Valid HSMoi09Dto hsMoi09Dto, RequestDto requestDto);

    ResponseDto wsUpdateDocument09(@Valid HoSoSuaDto hoSoSuaDto, RequestDto requestDto);
}
