package vn.gov.moit.util;

import com.aspose.words.Document;
import com.groupdocs.conversion.Converter;
import com.groupdocs.conversion.options.convert.PdfConvertOptions;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfReader;
import java.io.*;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.docx4j.Docx4J;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import vn.gov.moit.service.dto.custom.response.file.PdfPageInfoDto;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Component
public class PdfUtil {

    @NonFinal
    @Value("${temp-folder-path:.\\temp\\}")
    private String FOLDER_TEMP;

    private static final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    public static final String PDF_FILE_EXTENSION = ".pdf";
    public static final String PDF_EXTENSION = "pdf";

    //    public byte[] convertDocxToPdf(){
    //        try{
    //            String fileDocxName = "C:\\Users\\DuowngTora\\Desktop\\1729262138824_2.docx";
    //            String filePDFName = "C:\\Users\\DuowngTora\\Desktop\\1729262138824_2.pdf";
    //            Document doc = new Document(fileDocxName);
    //            doc.save(filePDFName);
    //            return Files.readAllBytes(Path.of(filePDFName));
    //        }catch (Exception ex){
    //            log.error(ex.getMessage(), ex);
    //            throw new RuntimeException(ex.getMessage());
    //        }
    //    }

    // dùng apose -> crack
    /**
     *  lấy thông tin file (dạng bytep[]) của file pdf (convert từ file đầu vào)
     * @param fileName  : đường dẫn file đầu vào
     * @return  : byte[] của file pdf kết quả
     */
    public byte[] convertDocxToPdf(String fileName) {
        String filePdfTempPath = FOLDER_TEMP + System.currentTimeMillis() + PDF_FILE_EXTENSION;
        File filePdfTemp = new File(filePdfTempPath);
        try {
            Document doc = new Document(fileName);
            doc.save(filePdfTempPath);
            return Files.readAllBytes(filePdfTemp.toPath());
        } catch (IOException ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (filePdfTemp.exists()) filePdfTemp.delete();
        }
    }

    // Dùng GroupDoc bản free chỉ có thể convert được 3 trang đầu tiên
    /**
     *  lấy thông tin file (dạng bytep[]) của file pdf (convert từ file đầu vào)
     * @param fileName  : đường dẫn file đầu vào
     * @return  : byte[] của file pdf kết quả
     */
    public byte[] convertDocxToPdf_bak_GroupDocConverter(String fileName) {
        String filePdfTempPath = FOLDER_TEMP + System.currentTimeMillis() + PDF_FILE_EXTENSION;
        File filePdfTemp = new File(filePdfTempPath);
        try {
            Converter converter = new Converter(fileName);
            converter.convert(filePdfTempPath, new PdfConvertOptions());
            //            return FileUtils.readFileToByteArray(filePdfTemp);
            return Files.readAllBytes(filePdfTemp.toPath());
        } catch (IOException ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        } finally {
            if (filePdfTemp.exists()) filePdfTemp.delete();
        }
    }

    public List<PdfPageInfoDto> getPdfPageInformation(byte[] pdfByteContent) throws IOException {
        PdfReader pdfReader = new PdfReader(pdfByteContent);
        Rectangle pageSize;
        int n = pdfReader.getNumberOfPages();
        List<PdfPageInfoDto> result = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            pageSize = pdfReader.getPageSize(i);
            result.add(PdfPageInfoDto.builder().pageNumber(i).pageWidth(pageSize.getWidth()).pageHeight(pageSize.getHeight()).build());
        }
        return result;
    }

    public byte[] convertDocxToPdfUsingDocx4j(String fileName) {
        String filePdfTempPath = FOLDER_TEMP + System.currentTimeMillis() + PDF_FILE_EXTENSION;

        fileName = "C:\\Users\\DuowngTora\\Desktop\\1729262138824_2.docx";
        filePdfTempPath = "C:\\Users\\DuowngTora\\Desktop\\1729262138824_2" + PDF_FILE_EXTENSION;
        File filePdfTemp = new File(filePdfTempPath);
        try {
            InputStream templateInputStream = new FileInputStream(fileName);
            WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(templateInputStream);
            MainDocumentPart documentPart = wordMLPackage.getMainDocumentPart();
            FileOutputStream os = new FileOutputStream(filePdfTempPath);
            Docx4J.toPDF(wordMLPackage, os);
            os.flush();
            os.close();
            return Files.readAllBytes(filePdfTemp.toPath());
        } catch (IOException ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        } catch (Docx4JException ex) {
            throw new RuntimeException(ex);
        } finally {
            //            if(filePdfTemp.exists())
            //                filePdfTemp.delete();
        }
    }

    public List<String> splitDocFileByPage(String fileSource, int numberPage) throws Exception {
        List<String> result = new ArrayList<>();
        Document document = new Document(fileSource);
        int n = document.getPageCount();
        int page = 0;
        int startPage = 0;
        for (int i = 0; i < n; i++) {
            page++;
            if (page >= numberPage) {
                Document extractedPage = document.extractPages(startPage, numberPage);
                String fileName = String.format("C:\\Users\\DuowngTora\\Desktop\\DuowngTora_%d.docx", i);
                extractedPage.save(fileName);
                result.add(fileName);
                startPage = i;
                page = 0;
            }
        }
        if (page != 0) {
            Document extractedPage = document.extractPages(startPage, page);
            String fileName = String.format("C:\\Users\\DuowngTora\\Desktop\\DuowngTora_final.docx");
            extractedPage.save(fileName);
            result.add(fileName);
        }

        return result;
    }
}
