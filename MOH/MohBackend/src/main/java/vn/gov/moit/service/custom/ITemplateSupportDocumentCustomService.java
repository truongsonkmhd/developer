package vn.gov.moit.service.custom;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.dto.TemplateSupportDocumentDTO;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;

public interface ITemplateSupportDocumentCustomService {
    List<TemplateSupportDocumentDTO> getAll(Boolean isActivated);

    List<TemplateSupportDocumentDTO> getAllByDocumentTypeCode(String documentTypeCode, Boolean isActivated);

    FileCustomDto getTempLateFile(UUID id) throws IOException;

    FileCustomDto downloadSupportDocumentByTemplate(UUID templateId, UUID documentId) throws IOException, Docx4JException;

    SupportDocumentDTO createSupportDocumentByTemplate(UUID templateId, UUID documentId) throws IOException, Docx4JException;
}
