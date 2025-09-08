package vn.gov.moit.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.*;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Component
public class ExcelUtil {

    private static final Map<CellType, Function<Cell, Object>> handlerGetValueCell_v1 = new HashMap<>();
    static {
        handlerGetValueCell_v1.put(CellType.NUMERIC, (cell) -> {
            if(DateUtil.isCellDateFormatted(cell)){
                return cell.getLocalDateTimeCellValue().toInstant(ZoneOffset.UTC);
            }
            return Double.valueOf(cell.getNumericCellValue());
        });
        handlerGetValueCell_v1.put(CellType.STRING, (cell) -> cell.getStringCellValue());
        handlerGetValueCell_v1.put(CellType.BOOLEAN, (cell) -> cell.getBooleanCellValue());
        handlerGetValueCell_v1.put(CellType.BLANK, (cell) -> null /*null*/);
        handlerGetValueCell_v1.put(CellType.FORMULA, (cell) -> {
            switch (cell.getCachedFormulaResultType()){
                case NUMERIC:
                    return Double.valueOf(cell.getNumericCellValue());
                case BOOLEAN:
                    return cell.getBooleanCellValue();
                default:
                    return cell.getStringCellValue();
            }
        });
        handlerGetValueCell_v1.put(CellType._NONE, (cell) -> cell.getStringCellValue());
        handlerGetValueCell_v1.put(CellType.ERROR, (cell) -> null);
    }

    public <T> List<T> readExcelFile(InputStream inputStream, Map<String, Integer> mapFieldNameAndColumnNumber, Class<T> tClass) throws IOException {
        List<T> result = new ArrayList<>();

        XSSFWorkbook excelWorkBook = new XSSFWorkbook(inputStream);
        Sheet sheet = excelWorkBook.getSheetAt(0);
        if(sheet.getSheetName() == null || StringUtils.isEmpty(sheet.getSheetName())){
            log.info("SheetName is null or empty!");
            return null;
        }

        int firstRow = sheet.getFirstRowNum();
        int lastRow = sheet.getLastRowNum();
        if(lastRow < firstRow){
            log.info("lastRow less than firstRow!");
        }

        for(int rowNum = firstRow; rowNum <= lastRow; rowNum++){
            if(rowNum == 0) continue;
            try
            {
                Row row = sheet.getRow(rowNum);
                T data =tClass.newInstance();
                for ( Map.Entry<String, Integer> entry : mapFieldNameAndColumnNumber.entrySet()){
                    int cellNum = entry.getValue();
                    String fieldName = entry.getKey();
                    Cell cell = row.getCell(cellNum);
                    if(cell == null) continue;
                    Object value = "";
                    if(handlerGetValueCell_v1.containsKey(cell.getCellType())){
                        value = handlerGetValueCell_v1.get(cell.getCellType()).apply(cell);
                    }else{
                        value = null;
                    }
                    Field field = tClass.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    Object newValue = null;
                    if(value != null){
                        if(field.getType().isAssignableFrom(Long.class)){
                            if(value instanceof String)
                                newValue = Long.valueOf(String.valueOf(value));
                            else
                                newValue = ((Double) value).longValue();
                        }else if(field.getType().isAssignableFrom(Integer.class)){
                            if(value instanceof String)
                                newValue = Integer.valueOf(String.valueOf(value));
                            else
                                newValue = ((Double) value).intValue();
                        }else if(field.getType().isAssignableFrom(Double.class)){
                            if(value instanceof String)
                                newValue = Double.valueOf(String.valueOf(value));
                            else
                                newValue = (Double) value;
                        }else if(field.getType().isAssignableFrom(Float.class)){
                            if(value instanceof String)
                                newValue = Long.valueOf(String.valueOf(value));
                            else
                                newValue = ((Double) value).floatValue();
                        }else if(field.getType().isAssignableFrom(Instant.class)){
                            newValue = (Instant) value;
                        }else if(field.getType().isAssignableFrom(Boolean.class)){
                            newValue = (Boolean) value;
                        }else {
                            newValue = String.valueOf(value);
                        }
                    }

                    field.set(data, newValue);
                }
                result.add(data);
            }catch (Exception ex){
                log.error("Exception when read row {}: {}", rowNum, ex.getMessage());
                log.error(ex.getMessage(), ex);
            }
        }
        return result;
    }
}
