package vn.gov.moit.service.custom.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.domain.TemplateSupportDocument;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.SupportDocumentRepository;
import vn.gov.moit.repository.TemplateSupportDocumentRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ITemplateSupportDocumentCustomService;
import vn.gov.moit.service.custom.word.IWordCustomService;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.dto.TemplateSupportDocumentDTO;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.mapper.SupportDocumentMapper;
import vn.gov.moit.service.mapper.TemplateSupportDocumentMapper;
import vn.gov.moit.util.WordUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class TemplateSupportDocumentCustomServiceImpl implements ITemplateSupportDocumentCustomService {

    DocumentRepository documentRepository;
    SupportDocumentRepository supportDocumentRepository;
    TemplateSupportDocumentRepository templateSupportDocumentRepository;
    TemplateSupportDocumentMapper templateSupportDocumentMapper;
    SupportDocumentMapper supportDocumentMapper;

    JwtService jwtService;
    FileServerUtil fileServerUtil;
    IWordCustomService wordCustomService;

    @NonFinal
    @Value("${temp-folder-path:.\\temp\\}")
    public String TEMP_FOLDER_PATH;

    private final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    @Override
    @Transactional(readOnly = true)
    public List<TemplateSupportDocumentDTO> getAll(Boolean isActivated) {
        isActivated = (isActivated == null || isActivated);
        return this.templateSupportDocumentRepository.findAllByIsActivated(isActivated)
            .stream()
            .map(templateSupportDocumentMapper::toDto)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TemplateSupportDocumentDTO> getAllByDocumentTypeCode(String documentTypeCode, Boolean isActivated) {
        isActivated = (isActivated == null || isActivated);
        return this.templateSupportDocumentRepository.findAllByDocumentTypeCodeAndIsActivated(documentTypeCode, isActivated)
            .stream()
            .map(templateSupportDocumentMapper::toDto)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto getTempLateFile(UUID id) throws IOException {
        TemplateSupportDocument templateSupportDocument =
            this.templateSupportDocumentRepository.findById(id).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        byte[] fileContent = Files.readAllBytes(new File(templateSupportDocument.getLink()).toPath());

        return FileCustomDto.builder().fileName(templateSupportDocument.getFileName()).bytes(fileContent).build();
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto downloadSupportDocumentByTemplate(UUID templateId, UUID documentId) throws IOException, Docx4JException {
        TemplateSupportDocument templateSupportDocument =
            this.templateSupportDocumentRepository.findById(templateId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        byte[] fileContent = this.fillInData(documentId, templateSupportDocument.getCode()).getBytes();

        return FileCustomDto.builder().fileName(templateSupportDocument.getFileName()).bytes(fileContent).build();
    }

    @Override
    @Transactional
    public SupportDocumentDTO createSupportDocumentByTemplate(UUID templateId, UUID documentId) throws IOException, Docx4JException {
        log.debug("createSupportDocumentByTemplate(templateId: {}): ", templateId);

        TemplateSupportDocument templateSupportDocument =
            this.templateSupportDocumentRepository.findById(templateId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        Document document =
            this.documentRepository.findById(documentId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        User currentUser = this.jwtService.getCurrentUser();
        Instant now = Instant.now();

        //        byte[] fileContent = Files.readAllBytes(new File(templateSupportDocument.getLink()).toPath());
        byte[] fileContent = this.fillInData(documentId, templateSupportDocument.getCode()).getBytes();
        String fileBase64Content = Base64.getEncoder().encodeToString(fileContent);

        FileDataDTO fileDataDTO = FileDataDTO.builder()
            .fileName(templateSupportDocument.getFileName())
            .nswCode(document.getNswCode())
            .documentType(document.getDocumentTypeCode())
            .base64Data(fileBase64Content)
            .isExportToWord(Boolean.FALSE)
            .build();
        FileDataResponse fileDataResponse = this.fileServerUtil.uploadFile(fileDataDTO);

        SupportDocument supportDocument = new SupportDocument()
            .document(document)
            .created(currentUser)
            .createdName(currentUser.getFullName())
            .createdDate(now)
            .modified(currentUser)
            .modifiedName(currentUser.getFullName())
            .modifiedDate(now)
            .fileName(templateSupportDocument.getFileName())
            .extension(FileNameUtils.getExtension(templateSupportDocument.getFileName()))
            .templateCode(templateSupportDocument.getCode())
            .templateName(templateSupportDocument.getName())
            .idInFileServer(fileDataResponse.getId())
            .name(templateSupportDocument.getName())
            .code(templateSupportDocument.getCode());

        return this.supportDocumentMapper.toDto(this.supportDocumentRepository.save(supportDocument));
    }

    // utils \\

    private FileCustomDto fillInData(UUID documentId, String templateCode) throws IOException, Docx4JException {
        long currentMilliTime = System.currentTimeMillis();
        String tempFolderPath = (TEMP_FOLDER_PATH + currentMilliTime + PATH_SEPARATOR).replace("//", PATH_SEPARATOR);
        File folderTemp = new File(tempFolderPath);
        if (!folderTemp.exists()) folderTemp.mkdirs();

        File fileDocxSupportDocument = null;
        try {
            String fileDocxSupportDocumentName =
                folderTemp.getAbsolutePath() + PATH_SEPARATOR + currentMilliTime + WordUtil.DOCX_FILE_EXTENSION;
            fileDocxSupportDocument = wordCustomService.fillDataToSupportDocumentTemplate(
                fileDocxSupportDocumentName,
                documentId,
                templateCode
            );
            return FileCustomDto.builder()
                .fileName(fileDocxSupportDocumentName)
                .bytes(Files.readAllBytes(fileDocxSupportDocument.toPath()))
                .build();
        } finally {
            if (fileDocxSupportDocument != null && fileDocxSupportDocument.exists()) fileDocxSupportDocument.delete();
            try {
                FileUtils.deleteDirectory(folderTemp);
            } catch (IOException e) {}
        }
    }
}
