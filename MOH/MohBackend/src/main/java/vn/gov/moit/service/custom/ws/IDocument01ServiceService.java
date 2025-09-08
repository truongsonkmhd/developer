package vn.gov.moit.service.custom.ws;

import jakarta.validation.Valid;
import vn.gov.moit.service.dto.Document01Dto;
import vn.gov.moit.service.dto.custom.ws.HSMoi01Dto;
import vn.gov.moit.service.dto.custom.ws.HoSoSuaDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;

public interface IDocument01ServiceService {

    ResponseDto wsSendDocument01(@Valid HSMoi01Dto hsMoi01Dto, RequestDto requestDto);

    ResponseDto wsUpdateDocument01(@Valid HoSoSuaDto hoSoSuaDto, RequestDto requestDto);

}
