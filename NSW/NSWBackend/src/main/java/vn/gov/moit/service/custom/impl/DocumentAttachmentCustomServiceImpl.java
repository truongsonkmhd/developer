package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.DocumentAttachment;
import vn.gov.moit.repository.DocumentAttachmentRepository;
import vn.gov.moit.service.custom.IDocumentAttachmentCustomService;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentAttachmentCustomServiceImpl implements IDocumentAttachmentCustomService {

    DocumentAttachmentRepository documentAttachmentRepository;
    DocumentAttachmentMapper documentAttachmentMapper;
    FileServerUtil fileServerUtil;
    CallApiUtil callApiUtil;

    @NonFinal
    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentAttachmentDTO> getAllByDocument(UUID documentId) {
        log.debug("getALlByDocument(documentId: {}): ", documentId);
        return this.documentAttachmentRepository.findAllByDocument_Id(documentId).stream().map(this.documentAttachmentMapper::toDto)
            .sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto getFileById(UUID id) {
        log.debug("getFileById(id: {}): ", id);
        DocumentAttachment documentAttachment = this.documentAttachmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        Map<String, Object> params = new HashMap<>();
        params.put("id", documentAttachment.getIdInFileServer().toString());
        ByteArrayResource response = this.callApiUtil.createRestTemplateDownloadFile(this.BASE_URL_FILE_SERVICE + FileServerUtil.GET_FILE_API, null, HttpMethod.GET, params, ByteArrayResource.class);

        return FileCustomDto.builder()
            .fileName(documentAttachment.getFileName())
            .bytes(response.getByteArray())
            .build();
    }
}
