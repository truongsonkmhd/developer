package vn.gov.moit.service.custom;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestParam;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.License;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.LicenseDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.response.LicenseCustomResponseDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.file.PdfFileInfoDto;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ExecutionException;

public interface ILicenseCustomService {

    LicenseDTO create(CreateOrUpdateLicenseDto createOrUpdateLicenseDto);
    LicenseDTO update(CreateOrUpdateLicenseDto createOrUpdateLicenseDto);
    LicenseDTO getCurrentLicenseOfDocument(UUID documentId);

    // thực hiện update thông tin giấy phép và commit ngay
    void updateLicenseCommitNow(License license);

    // lấy thông tin giấy phép của hồ sơ (đầy đủ các field)
    LicenseCustomResponseDto getCurrentLicenseOfDocumentFullField(UUID documentId);

    LicenseDTO licenseNewDataFindByDocument(UUID documentId);

    JSONObject diffLicense(CreateOrUpdateLicenseDto newLicense, CreateOrUpdateLicenseDto oldLicense);

    String changeInfo(UUID documentId);

    FileCustomDto getPdfFileOfLicense(UUID licenseId, boolean isView) throws FileNotFoundException, Docx4JException;
    String getPdfFileOfDocuments(List<UUID> documentIds);
    String getExportWordOfDocuments(List<UUID> documentIds);
    String getExportWordBCAOfDocuments(LocalDate  startDate, LocalDate endDate, UUID user, List<UUID> documentIds);
	String getExportPdfOfDocuments(List<UUID> documentIds);
//    FileCustomDto getExportPdfOfDocuments(List<UUID> documentIds) throws ExecutionException, InterruptedException;
    FileCustomDto getPdfFileOfEditDocument(UUID documentId, boolean isView) throws FileNotFoundException, Docx4JException;
    FileCustomDto getPdfFileOfEditDocumentWithNewData(UUID documentId, boolean isView) throws FileNotFoundException, Docx4JException;

    FileCustomDto createPdfFile(License license, User user, boolean isView) throws FileNotFoundException, Docx4JException;
    FileCustomDto createPdfFile(License license, Document document, User user, boolean isView) throws FileNotFoundException, Docx4JException;

    Map<UUID, PdfFileInfoDto> getPdfFileByDocuments(Set<UUID> documentIds) throws ExecutionException, InterruptedException;

    void generateLicense(Document document);
}
