package vn.gov.moit.service.custom.reactive.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.repository.SupportDocumentRepository;
import vn.gov.moit.service.custom.reactive.ISupportDocumentReactiveService;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;
import vn.gov.moit.service.dto.custom.response.reactive.SupportDocumentPdfReactiveResDto;
import vn.gov.moit.util.PdfUtil;
import vn.gov.moit.util.WordUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class SupportDocumentReactiveServiceImpl implements ISupportDocumentReactiveService {

    SupportDocumentRepository supportDocumentRepository;
    PdfUtil pdfUtil;
    FileServerUtil fileServerUtil;

    @NonFinal
    @Value("${temp-folder-path:.\\temp\\}")
    private String FOLDER_TEMP;

    private static final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    @Override
    @Transactional(readOnly = true)
    public Flux<SupportDocumentPdfReactiveResDto> getAllPdfSupportDocumentPdfByDocumentIds(List<UUID> documentIds) {
        log.debug("getAllPdfSupportDocumentPdfByDocumentIds(documentIds: {}): ", documentIds);

        String currentMillisTime = System.currentTimeMillis() + Strings.EMPTY;
        String tempFolderName = this.FOLDER_TEMP + PATH_SEPARATOR + currentMillisTime;
        File tempFolder = new File(tempFolderName);
        try {
            return Flux.fromStream(
                documentIds
                    .stream()
                    .map(documentId -> {
                        List<SupportDocument> listSupportDocument = supportDocumentRepository.findAllByDocument_Id(documentId);
                        List<FileBase64CustomDto> supportDocumentPdfList = listSupportDocument
                            .stream()
                            .filter(
                                supportDocument ->
                                    PdfUtil.PDF_EXTENSION.equalsIgnoreCase(supportDocument.getExtension()) ||
                                    WordUtil.DOCX_FILE_EXTENSION.equalsIgnoreCase(supportDocument.getExtension())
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
            );
        } finally {
            try {
                FileUtils.deleteDirectory(tempFolder);
            } catch (IOException ignore) {}
        }
    }
}
