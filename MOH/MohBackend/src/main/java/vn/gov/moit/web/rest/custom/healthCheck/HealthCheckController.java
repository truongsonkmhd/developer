package vn.gov.moit.web.rest.custom.healthCheck;

import com.google.common.base.Strings;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.jhipster.web.util.HeaderUtil;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.License;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.LicenseRepository;
import vn.gov.moit.service.custom.word.IWordCustomService;
import vn.gov.moit.service.custom.word.impl.WordCustomServiceImpl;
import vn.gov.moit.service.dto.custom.request.excel.ImportExcelOption;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.util.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/api/health-checks")
public class HealthCheckController {

    private final HibernateUtil hibernateUtil;
    private final ExcelUtil excelUtil;
    private final WordUtil wordUtil;
    private final ObjectUtil objectUtil;
    private final DocumentRepository documentRepository;
    private final LicenseRepository licenseRepository;
    private final IWordCustomService wordCustomService;
    private final PdfUtil pdfUtil;
    private final CallApiUtil callApiUtil;
    private final MinioUtil minioUtil;

    //    public HealthCheckController(HibernateUtil hibernateUtil) {
    //        this.hibernateUtil = hibernateUtil;
    //    }

    @GetMapping("")
    public ResponseEntity<String> helloWorld() {
        return ResponseEntity.ok().body("Moit Backend is running...");
    }

    @GetMapping("/test-wait")
    public ResponseEntity<IResponseMessage> testWait(@RequestParam("waitTime") long waitTime) {
        try {
            Thread.sleep(waitTime * 1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess("wait " + waitTime + " seconds."));
    }

    @PostMapping("/test-import-excel/province")
    public ResponseEntity<IResponseMessage> testImportExcel(@RequestParam("file") MultipartFile file, ImportExcelOption importExcelOption)
        throws IOException, ClassNotFoundException {
        InputStream inputStream = new BufferedInputStream(file.getInputStream());
        Class<?> tclass = Class.forName("vn.gov.moit.domain." + importExcelOption.getClassName());
        List<?> result = this.excelUtil.readExcelFile(inputStream, importExcelOption.getMapFieldNameAndColumnNumber(), tclass);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(result));
    }

    @GetMapping("/test-bind-data-to-word-template-file/{licenseId}")
    public ResponseEntity<Object> testBindDataToWordTemplateFile(@PathVariable(value = "licenseId") UUID licenseId)
        throws FileNotFoundException, Docx4JException {
        //        this.wordCustomService.fillDataLicenseToTemplate(licenseId);

        //        OutputStream outputStream = this.wordCustomService.fillDataLicenseToTemplate(licenseId);
        //
        //        byte[] fileContent = ((ByteArrayOutputStream) outputStream).toByteArray();
        //        ByteArrayResource resource = new ByteArrayResource(fileContent);

        Map<String, Object> requestParam = new HashMap<>();
        requestParam.put("id", "5c63bd24-966c-4a51-b9ae-fa3e39bb66f8");
        ByteArrayResource byteArrayResource =
            this.callApiUtil.createRestTemplateDownloadFile(
                    "http://192.168.100.14:8101/api/files/get",
                    null,
                    HttpMethod.GET,
                    requestParam,
                    ByteArrayResource.class
                );
        String fileName = byteArrayResource.getFilename();
        ByteArrayResource resource = new ByteArrayResource(byteArrayResource.getByteArray());

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }

    @PostMapping("/test-convert-docx-to-pdf")
    public ResponseEntity<Object> testConvertDocxToPDF() {
        //        this.pdfUtil.convertDocxToPdf();
        return ResponseEntity.ok(SuccessResponseMessage.LoadedSuccess(true));
    }

    @GetMapping("/test-convert-docx-to-pdf")
    public ResponseEntity<Object> testConvertDocxToPdf() throws IOException {
        byte[] filePdfContent = this.pdfUtil.convertDocxToPdf("C:\\Users\\DuowngTora\\Downloads\\result.docx");

        ByteArrayResource resource = new ByteArrayResource(filePdfContent);

        HttpHeaders header = new HttpHeaders();
        header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=result.docx");
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }

    @GetMapping("/test-compare-object")
    public ResponseEntity<IResponseMessage> testCompareObject() {
        Document document1 = new Document();
        document1.setNswCode("DuowngTora123");
        Document document2 = new Document();
        document2.setNswCode("DuowngTora");
        List<ObjectUtil.ObjectDiffResult> fieldDiff = this.objectUtil.comparingObject(document1, null, List.of("nswCode", "name", "code"));
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(fieldDiff));
    }

    @PostMapping("/upload")
    public ResponseEntity<Boolean> upLoadFile(@RequestParam("file") MultipartFile multipartFile) throws IOException {
        return ResponseEntity.ok()
            .body(
                this.minioUtil.uploadFile(
                        UUID.randomUUID(),
                        multipartFile.getOriginalFilename(),
                        Base64.getEncoder().encodeToString(multipartFile.getBytes())
                    )
            );
    }

    @GetMapping("/download")
    public ResponseEntity<Object> upLoadFile(
        @RequestParam("id") UUID id,
        @RequestParam(value = "fileName", required = false) String fileName
    ) throws IOException {
        ByteArrayResource resource = new ByteArrayResource(this.minioUtil.getBytesFile(id));
        HttpHeaders header = new HttpHeaders();
        header.add(
            HttpHeaders.CONTENT_DISPOSITION,
            HttpHeaderUtil.encodeFilename(!Strings.isNullOrEmpty(fileName) ? fileName : "download.pdf")
        );
        header.add("Cache-Control", "no-cache, no-store, must-revalidate");
        header.add("Pragma", "no-cache");
        header.add("Expires", "0");
        header.add("Access-Control-Expose-Headers", "Content-Disposition");

        return ResponseEntity.ok().headers(header).contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
    }
}
