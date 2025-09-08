package vn.gov.moit.service.custom.ws;

import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.InvoiceDto;
//import vn.gov.moit.service.dto.custom.request.ws.RequestUpdateDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.request.ws.WsDocumentDto;
import vn.gov.moit.service.dto.custom.request.ws.WsProcessDocumentDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;

public interface IWebServiceService {

    // tạo hồ sơ theo dữ liệu từ service gửi đến \\
    DocumentDTO wsCreateDocument(WsDocumentDto wsDocumentDto);

    // Update hồ sơ theo dữ liệu từ service gửi đến \\
    DocumentDTO wsUpdateDocument(WsDocumentDto wsDocumentDto);

    // lấy thông tin hồ sơ theo mã nswCode \\
    DocumentDTO getByNswCode(String nswCode);

    boolean ProcessDoc(WsProcessDocumentDto wsProcessDocDto);

    ResponseDto wsPay(RequestDto requestDto);

    ResponseDto wsReportFix(RequestDto requestDto);

}
