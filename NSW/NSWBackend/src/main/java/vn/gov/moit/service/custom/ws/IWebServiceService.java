package vn.gov.moit.service.custom.ws;

import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.request.ws.RequestUpdateDto;
import vn.gov.moit.service.dto.custom.request.ws.WsDocumentDto;
import vn.gov.moit.service.dto.custom.request.ws.WsProcessDocumentDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;

import java.time.Instant;

public interface IWebServiceService {

    // tạo hồ sơ theo dữ liệu từ service gửi đến \\
    DocumentDTO wsCreateDocument(WsDocumentDto wsDocumentDto);

    // Update hồ sơ theo dữ liệu từ service gửi đến \\
    DocumentDTO wsUpdateDocument(WsDocumentDto wsDocumentDto);

    // lấy thông tin hồ sơ theo mã nswCode \\
    DocumentDTO getByNswCode(String nswCode);

    boolean ProcessDoc(WsProcessDocumentDto wsProcessDocDto);

    boolean wsReject(String nswCode, Object data); // đã update lại sẽ xóa sau

    boolean wsPaymentAlert(String nswCode, String nswStatusCode, Instant resultDeadline, Object data); // đã update lại sẽ xóa sau

    boolean wsDocumentResultReturn(String nswCode, String nswStatusCode, Object data); // đã update lại sẽ xóa sau

    boolean wsRequestUpdate(RequestUpdateDto requestUpdateDto); // đã update lại sẽ xóa sau

    ResponseDto wsRequestPayment(RequestDto requestDto);

    ResponseDto wsDocumentAccept(RequestDto requestDto);

    ResponseDto wsReschedulingDocumentReturn(RequestDto requestDto);

    ResponseDto wsRejectDocument(RequestDto requestDto);

    ResponseDto wsResultReturn(RequestDto requestDto);

    ResponseDto wsRemedyRequest(RequestDto requestDto);

}
