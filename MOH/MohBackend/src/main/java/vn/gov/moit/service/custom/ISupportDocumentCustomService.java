package vn.gov.moit.service.custom;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.dto.custom.request.CreateUpdateSupportDocumentDto;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.reactive.SupportDocumentPdfReactiveResDto;

public interface ISupportDocumentCustomService {
    SupportDocumentDTO customCreateOrUpdate(CreateUpdateSupportDocumentDto createUpdateSupportDocumentDto);
    List<SupportDocumentDTO> getAllByDocumentId(UUID documentId);
    FileCustomDto getSupportDocumentFile(UUID id) throws IOException;

    // thực hiện lấy thông tin file pdf theo danh sách id và trả về dạng base64
    List<FileBase64CustomDto> getPdfFilesByIds(List<UUID> ids);

    List<SupportDocumentPdfReactiveResDto> getPdfFilesByDocumentIds(List<UUID> documentIds);

    Map<String, Object> getEditorConfig(UUID id, String baseUrl);

    boolean editSupportDocument(Map<String, Object> payload);
}
