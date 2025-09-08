package vn.gov.moit.service.custom.excel;

import org.springframework.web.multipart.MultipartFile;
import vn.gov.moit.service.dto.custom.request.excel.ImportExcelOption;

import java.io.IOException;

public interface IExcelCustomService {

    Boolean importProvinceFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException;
    Boolean importDistrictFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException;
    Boolean importWardFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException;
    Boolean importDrugPrecursorFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException;
}
