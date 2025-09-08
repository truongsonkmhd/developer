package vn.gov.moit.service.custom.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.p07.Nsw07BackendService;
import vn.gov.moit.repository.*;
import vn.gov.moit.service.custom.IDocumentResultService;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.DocumentAttachmentHistoryDTO;
import vn.gov.moit.service.dto.DocumentResultDto;
import vn.gov.moit.service.dto.custom.request.processDocument.ProcessDocumentDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.mapper.DocumentAttachmentHistoryMapper;
import vn.gov.moit.service.mapper.DocumentResultMapper;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentResultServiceImpl implements IDocumentResultService {
    private final FileServerUtil fileServerUtil;
    private final DocumentResultRepository documentResultRepository;
    private final DocumentResultMapper documentResultMapper;
    private final DocumentRepository documentRepository;
    private final DocumentHistoryRepository documentHistoryRepository;
    private final DocumentAttachmentHistoryMapper documentAttachmentHistoryMapper;
    private final DocumentAttachmentHistoryRepository documentAttachmentHistoryRepository;
    private final Nsw07BackendService nsw07BackendService;
    private final StatusRepository statusRepository;

    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResultDto> getDocResults(UUID documentId, String type) {
        List<DocumentResult> documentResults = documentResultRepository.results(documentId).stream().filter(dr -> {
            if (type == null || "".equals(type)) {
                // Lấy tất cả trừ type = remedy
                return !"remedy".equals(dr.getType());
            } else {
                // Lấy đúng theo type được truyền vào
                return type.equals(dr.getType());
            }
        }).toList();

        return documentResultMapper.toDto(documentResults);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentAttachmentDTO getBase64(UUID idFileServer) {
        try {
            String base64File = getBase64File(idFileServer);
            DocumentAttachmentDTO result = new DocumentAttachmentDTO();
            result.setFileBase64Content(base64File);
            return result;
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto downloadFileResult(UUID id) {
        DocumentResult documentResult = documentResultRepository.findById(id).orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        ByteArrayResource byteArrayResource = getByteArray(documentResult.getIdInFileServer());
        return FileCustomDto.builder().fileName(documentResult.getFileName()).bytes(byteArrayResource.getByteArray()).build();
    }

    @Override
    @Transactional
    public Boolean reportFix(ProcessDocumentDto processDocumentDto) {

        Document document = documentRepository.findById(processDocumentDto.getDocumentId()).orElseThrow();

        DocumentHistory documentHistory = new DocumentHistory();
        documentHistory.setDocument(document);
        documentHistory.setAction(ProcessActionDocEnum.REPORT_FIX.name());
        documentHistory.setReason(processDocumentDto.getReason());
        documentHistory.setContent(processDocumentDto.getReason());
        documentHistory.setTitle("Doanh nghiệp báo cáo khắc phục");
        documentHistory.setIsSuccess(true);
        documentHistory.setProcessorName("NSW");
        documentHistory.setProcessingTime(Instant.now());
        FileDataResponse fileDataResponse = new FileDataResponse();
        if (processDocumentDto.getDocumentAttachmentHistoryDTO() != null) {
            DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO = processDocumentDto.getDocumentAttachmentHistoryDTO();

            fileDataResponse = fileServerUtil.uploadFile(FileDataDTO.builder().base64Data(documentAttachmentHistoryDTO.getFileBase64Content()).documentType(document.getLoaiThuTuc()).fileName(documentAttachmentHistoryDTO.getFileName()).nswCode(document.getNswCode()).build());
            DocumentAttachmentHistory documentAttachmentHistory = documentAttachmentHistoryMapper.toEntity(documentAttachmentHistoryDTO);
            documentAttachmentHistory.setFileName(fileDataResponse.getOriginalFileName());
            documentAttachmentHistory.setIdInFileServer(fileDataResponse.getId());
            documentAttachmentHistory.setLink(BASE_URL_FILE_SERVICE + "/files/get?id=" + fileDataResponse.getId());
            documentAttachmentHistory.setDocumentHistory(documentHistory);
            documentAttachmentHistory.setExtension(fileDataResponse.getFileExtension());
            documentAttachmentHistoryRepository.save(documentAttachmentHistory);
            documentHistory.setDocumentAttachmentHistories(Set.of(documentAttachmentHistoryMapper.toEntity(documentAttachmentHistoryDTO)));
        }

        this.documentHistoryRepository.save(documentHistory);

        //gọi sang moh để lưu thông tin
        nsw07BackendService.reportFix(processDocumentDto, fileDataResponse);

        Status status = statusRepository.findByCode(ProcessActionDocEnum.DOCUMENT_CORRECTED.name()).orElseThrow();
        document.setStatus(status);
        documentRepository.save(document);

        return true;
    }

    private String getBase64File(UUID idFileServer) {
        return fileServerUtil.base64File(idFileServer);
    }

    private ByteArrayResource getByteArray(UUID idFileServer) {
        return fileServerUtil.ByteArrayResourceById(idFileServer);
    }
}
