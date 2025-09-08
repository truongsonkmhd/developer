package vn.gov.moit.service.custom;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.custom.DocumentProcessorDto;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;

import java.time.Instant;
import java.util.UUID;

public interface IDocumentDetailService {
    PageResponseMessage searchDocument(DocumentProcessorDto documentProcessorDto, Instant receiveDate, Instant reciveDateEnd, Pageable pageable);
    PageResponseMessage searchDocumentNormal(String keyword, Pageable pageable);

    DocumentDetailDto getDetail(String documentTypeCode, UUID documentId) throws Throwable;
    DocumentDetailDto addOrUpdate(String documentTypeCode, DocumentDetailDto documentDetailDto) throws JsonProcessingException, InstantiationException, IllegalAccessException;
    DocumentDetailDto duplicateDocument(UUID originalId);
    Boolean deleteDocument(UUID originalId);
}

