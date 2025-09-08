package vn.gov.moit.p07;

import vn.gov.moit.service.dto.InvoiceDto;
import vn.gov.moit.service.dto.custom.Document01Dto;
import vn.gov.moit.service.dto.custom.Document04Dto;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;
import vn.gov.moit.service.dto.custom.ws.RequestDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

public interface Nsw07BackendService {

    ResponseDto updateDocument01(DocumentDetailDto documentDetailDto, String reason);

    ResponseDto updateDocument03(DocumentDetailDto documentDetailDto, String reason);


    ResponseDto updateDocument04(DocumentDetailDto documentDetailDto, String reason);


    ResponseDto updateDocument09(DocumentDetailDto documentDetailDto, String reason);

    ResponseDto sendDocument04(DocumentDetailDto documentDetailDto);

    ResponseDto payment(String nswCode, InvoiceDto invoiceDto);

    ResponseDto sendDocument01(DocumentDetailDto documentDetailDto);

    ResponseDto sendDocument03(DocumentDetailDto documentDetailDto);

    ResponseDto sendDocument09(DocumentDetailDto documentDetailDto);

    ResponseDto reportFix(ProcessDocumentDto processDocumentDto, FileDataResponse fileDataResponse);
}
