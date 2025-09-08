package vn.gov.moit.service.dto.custom.request.excel;

import java.util.HashMap;
import java.util.Map;

public class ImportExcelOption {
    private String className;
    private Map<String, Integer> mapFieldNameAndColumnNumber = new HashMap<>();

    public ImportExcelOption() {
    }

    public ImportExcelOption(String className, Map<String, Integer> mapColumnNumberAndFieldName) {
        this.className = className;
        this.mapFieldNameAndColumnNumber = mapColumnNumberAndFieldName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Map<String, Integer> getMapFieldNameAndColumnNumber() {
        return mapFieldNameAndColumnNumber;
    }

    public void setMapFieldNameAndColumnNumber(Map<String, Integer> mapFieldNameAndColumnNumber) {
        this.mapFieldNameAndColumnNumber = mapFieldNameAndColumnNumber;
    }
}
