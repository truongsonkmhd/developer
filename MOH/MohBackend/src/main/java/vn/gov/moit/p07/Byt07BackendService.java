package vn.gov.moit.p07;

import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentPaymentInfo;
import vn.gov.moit.domain.PaymentReceipt;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.service.dto.DocumentHistoryDTO;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
//import vn.gov.moit.service.dto.custom.request.ws.RequestUpdateDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface Byt07BackendService {

    Boolean returnDocument(String nswCode, String nswStatusCode, UUID documentId); // cần xóa sau

    ResponseDto paymentRequest(Document document, DocumentPaymentInfo documentPaymentInfo, String reason);

    ResponseDto acceptDocument(String nswCode, Document document, List<SupportDocument> supportDocumentList, String reason, Double processingTime, PaymentReceipt paymentReceipt);

    ResponseDto reschedulingDocumentReturn(String nswCode, UUID documentId, String reason, Instant newDate);

    ResponseDto reject(Document document, DocumentHistoryDTO documentHistoryDTO, String reason);

    ResponseDto resultReturn(Document document, List<SupportDocument> supportDocumentList, String reason);

    ResponseDto remedyDocument(Document document,List<SupportDocument> supportDocumentList, String reason, String fileBase64Content, String fileNameContent);
}
