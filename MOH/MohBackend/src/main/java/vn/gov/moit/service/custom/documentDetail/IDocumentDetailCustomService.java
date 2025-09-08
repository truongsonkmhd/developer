package vn.gov.moit.service.custom.documentDetail;

import java.util.UUID;
import vn.gov.moit.domain.documentDetail.AbstractDocumentDetail;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;

public interface IDocumentDetailCustomService {
    DocumentDetailDto getDetail(String documentTypeCode, UUID documentId);

    AbstractDocumentDetail getDocumentDetail(String documentTypeCode, UUID documentId);
    //    DocumentDetailDto saveDocument(DocumentDetailDto documentDetailDto);
}
