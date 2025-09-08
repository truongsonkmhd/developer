package vn.gov.moit.service.custom.impl;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.text.MessageFormat;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.domain.TemplateSupportDocument;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.SupportDocumentRepository;
import vn.gov.moit.repository.TemplateSupportDocumentRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ISupportDocumentCustomService;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.dto.custom.request.CreateUpdateSupportDocumentDto;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.reactive.SupportDocumentPdfReactiveResDto;
import vn.gov.moit.service.mapper.SupportDocumentMapper;
import vn.gov.moit.util.OnlyOfficeUtil;
import vn.gov.moit.util.PdfUtil;
import vn.gov.moit.util.WordUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class SupportDocumentCustomServiceImpl implements ISupportDocumentCustomService {

    DocumentRepository documentRepository;
    TemplateSupportDocumentRepository templateSupportDocumentRepository;
    SupportDocumentRepository supportDocumentRepository;
    SupportDocumentMapper supportDocumentMapper;

    JwtService jwtService;
    FileServerUtil fileServerUtil;
    PdfUtil pdfUtil;
    OnlyOfficeUtil onlyOfficeUtil;

    @NonFinal
    @Value("${temp-folder-path:.\\temp\\}")
    private String FOLDER_TEMP;

    @NonFinal
    @Value("${only-office.secret-key:}")
    private String ONLY_OFFICE_SECRET_KEY;

    private static final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    private final String DOWNLOAD_FILE_URL = "/api/public/only-office/file-service/download/{0}?fileName={1}";

    private final String EDIT_SUPPORTDOCUMENT = "/api/public/only-office/support-documents/edit";

    @Override
    @Transactional
    public SupportDocumentDTO customCreateOrUpdate(CreateUpdateSupportDocumentDto createUpdateSupportDocumentDto) {
        log.debug("customCreateOrUpdate(CreateUpdateSupportDocumentDto: {}): ", createUpdateSupportDocumentDto);
        Instant now = Instant.now();
        User currentUser = this.jwtService.getCurrentUser();

        SupportDocument supportDocument = new SupportDocument();
        if (createUpdateSupportDocumentDto.getId() != null) { // nếu là sửa -> lấy lại dữ liệu trong DB
            supportDocument = this.supportDocumentRepository.findById(createUpdateSupportDocumentDto.getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

            Document document = supportDocument.getDocument();

            supportDocument.setFileName(createUpdateSupportDocumentDto.getFileName());
            supportDocument.setExtension(FileNameUtils.getExtension(createUpdateSupportDocumentDto.getFileName()));

            //sửa thì update lại file hiện có
            FileDataDTO fileDataDTO = FileDataDTO.builder()
                .fileName(supportDocument.getFileName())
                .nswCode(document.getNswCode())
                .documentType(document.getDocumentTypeCode())
                .base64Data(createUpdateSupportDocumentDto.getFileBase64Content())
                .isExportToWord(Boolean.FALSE)
                .build();
            this.fileServerUtil.updateFile(supportDocument.getIdInFileServer(), fileDataDTO);
        } else { // nếu là tạo mới thì cần thêm thông tin người tạo, thời gian tạo
            supportDocument.setCreated(currentUser);
            supportDocument.setCreatedName(currentUser.getFullName());
            supportDocument.setCreatedDate(now);

            supportDocument.setFileName(createUpdateSupportDocumentDto.getFileName());
            supportDocument.setExtension(FileNameUtils.getExtension(createUpdateSupportDocumentDto.getFileName()));
            supportDocument.setReasonEdit(createUpdateSupportDocumentDto.getReasonEdit());

            // lấy thông tin document
            Document document =
                this.documentRepository.findById(createUpdateSupportDocumentDto.getDocumentId()).orElseThrow(
                        () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                    );
            supportDocument.setDocument(document);

            // thông tin biểu mẫu văn bản
            TemplateSupportDocument templateSupportDocument =
                this.templateSupportDocumentRepository.findById(createUpdateSupportDocumentDto.getTemplateSupportDocumentId()).orElseThrow(
                        () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                    );
            supportDocument.setTemplateCode(templateSupportDocument.getCode());
            supportDocument.setTemplateName(templateSupportDocument.getName());

            // tạo mới thì upload file mới
            FileDataResponse fileDataResponse =
                this.fileServerUtil.uploadFile(
                        FileDataDTO.builder()
                            .nswCode(document.getNswCode())
                            .base64Data(createUpdateSupportDocumentDto.getFileBase64Content())
                            .documentType(document.getDocumentTypeCode())
                            .fileName(supportDocument.getFileName())
                            .build()
                    );

            supportDocument.setIdInFileServer(fileDataResponse.getId());
        }

        supportDocument.setModified(currentUser);
        supportDocument.setModifiedName(currentUser.getFullName());
        supportDocument.setModifiedDate(now);
        supportDocument.setFileName(createUpdateSupportDocumentDto.getFileName());

        this.supportDocumentRepository.save(supportDocument);

        return this.supportDocumentMapper.toDto(supportDocument);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportDocumentDTO> getAllByDocumentId(UUID documentId) {
        log.debug("getAllByDocumentId(UUID {}): ", documentId);
        return this.supportDocumentMapper.toDto(this.supportDocumentRepository.findAllByDocument_Id(documentId));
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto getSupportDocumentFile(UUID id) throws IOException {
        log.debug("getSupportDocumentFile(id: {}): ", id);
        SupportDocument supportDocument =
            this.supportDocumentRepository.findById(id).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        ByteArrayResource byteArrayResource = fileServerUtil.ByteArrayResourceById(supportDocument.getIdInFileServer());

        return FileCustomDto.builder().fileName(supportDocument.getFileName()).bytes(byteArrayResource.getByteArray()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileBase64CustomDto> getPdfFilesByIds(List<UUID> ids) {
        log.debug("getPdfFileByIds(ids: {}): ", ids);
        List<SupportDocument> supportDocumentDTOS = this.supportDocumentRepository.findAllById(ids);

        String currentMillisTime = System.currentTimeMillis() + Strings.EMPTY;
        String tempFolderName = this.FOLDER_TEMP + PATH_SEPARATOR + currentMillisTime;
        File tempFolder = new File(tempFolderName);
        try {
            if (!tempFolder.exists()) {
                tempFolder.mkdir();
            }

            AtomicInteger stt = new AtomicInteger(1);
            return supportDocumentDTOS
                .stream()
                .map(ele -> {
                    String base64Content;
                    if (!PdfUtil.PDF_EXTENSION.equalsIgnoreCase(ele.getExtension())) { // nếu ko phải là file PDF -> cần convert về file pdf
                        String fileTempName =
                            tempFolder +
                            this.FOLDER_TEMP +
                            PATH_SEPARATOR +
                            currentMillisTime +
                            "_" +
                            stt.getAndIncrement() +
                            PdfUtil.PDF_FILE_EXTENSION;
                        File fileTemp = new File(fileTempName);
                        try {
                            byte[] bytes = this.fileServerUtil.ByteArrayResourceById(ele.getIdInFileServer()).getByteArray();
                            FileUtils.writeByteArrayToFile(fileTemp, bytes);
                            base64Content = Base64.getEncoder().encodeToString(this.pdfUtil.convertDocxToPdf(fileTemp.getAbsolutePath()));
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        } finally {
                            fileTemp.delete();
                        }
                    } else {
                        base64Content = this.fileServerUtil.base64File(ele.getIdInFileServer());
                    }

                    return FileBase64CustomDto.builder().id(ele.getId()).base64Content(base64Content).build();
                })
                .toList();
        } finally {
            try {
                FileUtils.deleteDirectory(tempFolder);
            } catch (IOException e) {}
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportDocumentPdfReactiveResDto> getPdfFilesByDocumentIds(List<UUID> documentIds) {
        log.debug("getPdfFilesByDocumentIds(documentIds: {}): ", documentIds);

        String currentMillisTime = System.currentTimeMillis() + Strings.EMPTY;
        String tempFolderName = this.FOLDER_TEMP + PATH_SEPARATOR + currentMillisTime;
        File tempFolder = new File(tempFolderName);
        try {
            return documentIds
                .stream()
                .map(documentId -> {
                    List<SupportDocument> listSupportDocument = supportDocumentRepository.findAllByDocument_Id(documentId);
                    List<FileBase64CustomDto> supportDocumentPdfList = listSupportDocument
                        .stream()
                        .filter(
                            supportDocument ->
                                PdfUtil.PDF_EXTENSION.equalsIgnoreCase(supportDocument.getExtension()) ||
                                WordUtil.DOCX_EXTENSION.equalsIgnoreCase(supportDocument.getExtension())
                        )
                        .map(supportDocument -> {
                            String base64Content;
                            if (!PdfUtil.PDF_EXTENSION.equalsIgnoreCase(supportDocument.getExtension())) { // nếu ko phải là PDF thì cần convert về PDF
                                String fileTempName =
                                    tempFolder + this.FOLDER_TEMP + PATH_SEPARATOR + UUID.randomUUID() + PdfUtil.PDF_FILE_EXTENSION;
                                File fileTemp = new File(fileTempName);
                                try {
                                    byte[] bytes =
                                        this.fileServerUtil.ByteArrayResourceById(supportDocument.getIdInFileServer()).getByteArray();
                                    FileUtils.writeByteArrayToFile(fileTemp, bytes);
                                    base64Content = Base64.getEncoder()
                                        .encodeToString(this.pdfUtil.convertDocxToPdf(fileTemp.getAbsolutePath()));
                                } catch (IOException ex) {
                                    log.error(ex.getMessage(), ex);
                                    base64Content = null;
                                } finally {
                                    fileTemp.delete();
                                }
                            } else {
                                base64Content = this.fileServerUtil.base64File(supportDocument.getIdInFileServer());
                            }
                            return FileBase64CustomDto.builder().id(supportDocument.getId()).base64Content(base64Content).build();
                        })
                        .toList();

                    return SupportDocumentPdfReactiveResDto.builder()
                        .documentId(documentId)
                        .supportDocumentPdfList(supportDocumentPdfList)
                        .build();
                })
                .toList();
        } finally {
            try {
                FileUtils.deleteDirectory(tempFolder);
            } catch (IOException ignore) {}
        }
    }

    // MAP extension file và loại tương ứng trong Only Office
    private final Map<String, String> MAP_ONLY_OFFICE_FILE_TYPE = Map.ofEntries(
            Map.entry("docx", "word"),
            Map.entry("xlsx", "cell"),
            Map.entry("cell", "slide"),
            Map.entry("doc", "word"),
            Map.entry("rtf", "word"),
            Map.entry("xls", "cell"),
            Map.entry("ppt", "slide"),
            Map.entry("pdf", "pdf"),
            Map.entry("txt", "text")
    );

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getEditorConfig(UUID id, String baseUrl) {
        log.debug("getEditorConfig(id: {}): ", id);

        SupportDocument supportDocument = this.supportDocumentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SupportDocument " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        Map<String, Object> config = new HashMap<>();
        config.put(
            "document", Map.of(
            "fileType", supportDocument.getExtension(), //this.MAP_ONLY_OFFICE_FILE_TYPE.getOrDefault(supportDocument.getExtension(), "unknown"),
                "key", supportDocument.getId(),
                "title", supportDocument.getFileName(),
            "url", baseUrl + new MessageFormat(this.DOWNLOAD_FILE_URL).format(this.DOWNLOAD_FILE_URL, supportDocument.getIdInFileServer().toString(), URLEncoder.encode(supportDocument.getFileName(), StandardCharsets.UTF_8)))
            );

        config.put(
            "editorConfig", Map.of(
            "callbackUrl", baseUrl + this.EDIT_SUPPORTDOCUMENT,
            "lang", "en",
            "customization", Map.of("autosave", true,
                                        "forcesave", true
                                )
        ));

        String token = this.onlyOfficeUtil.generateToken(new HashMap<>());
        config.put("token", token);
        config.put("documentServerSecret", ONLY_OFFICE_SECRET_KEY);

        return config;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean editSupportDocument(Map<String, Object> payload) {

        if(payload.containsKey("status")){
            int status = (int) payload.getOrDefault("status", 1);
            switch (status) {
                case 1 :    // load document và thông báo là đang sửa -> ko cần tác động gì
                    return true;
                case 2,6 :  // thực hiện thay đổi và lưu document
                    UUID supportDocumentId = UUID.fromString((String) payload.get("key"));
                    SupportDocument supportDocument = this.supportDocumentRepository.findById(supportDocumentId)
                        .orElseThrow(() -> new RuntimeException("SupportDocument " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                    String urlDownload = (String) payload.get("url");
                    RestTemplate restTemplate = new RestTemplate();
                    byte[] fileContent = restTemplate.getForObject(urlDownload, byte[].class);
                    FileDataDTO fileDataDTO = FileDataDTO.builder()
                        .fileName(supportDocument.getFileName())
                        .nswCode(supportDocument.getDocument().getNswCode())
                        .documentType(supportDocument.getDocument().getDocumentTypeCode())
                        .base64Data(Base64.getEncoder().encodeToString(fileContent))
                        .isExportToWord(Boolean.FALSE)
                        .build();
                    this.fileServerUtil.updateFile(supportDocument.getIdInFileServer(), fileDataDTO);
                    return true;
                case 3 :        // lỗi khi lưu
                    return false;
                case 4 :        // không thực hiện thay đổi nào
                    return true;
                default:
                    log.error("status {} not supported.", status);
                    return false;
            }
        }
        return true;
    }
}
