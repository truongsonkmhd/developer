package vn.gov.moit.util;

import java.io.*;
import java.nio.file.FileSystems;
import java.util.*;
import java.util.stream.Collectors;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.aspectj.util.FileUtil;
import org.docx4j.Docx4J;
import org.docx4j.XmlUtils;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.wml.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ResourceUtils;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.util.wordhelper.Docx4JSRUtil;

@RequiredArgsConstructor
@Slf4j
@Component
public class WordUtil {

    @Value("${temp-folder-path:.\\temp\\}")
    public String tempFolder;

    private final Environment environment;
    private static final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    public static final String DOCX_FILE_EXTENSION = ".docx";
    public static final String DOCX_EXTENSION = "docx";

    // fill vào file docx với mode developer và xml file (chưa fill được table)
    public void bindDataToFileXml(InputStream inputStreamXml, HinhThucHoSoEnum hinhThucHoSo) throws Docx4JException, FileNotFoundException {
        File templateFile = null;
        if (HinhThucHoSoEnum.NhapKhau.equals(hinhThucHoSo)) {
            templateFile = ResourceUtils.getFile(
                environment.getProperty("license-template.nhap-khau", "wdata/templates/giayPhepNhapKhau/Template_GiayPhepNhapKhau.docx")
            );
        } else if (HinhThucHoSoEnum.XuatKhau.equals(hinhThucHoSo)) {
            templateFile = ResourceUtils.getFile(
                environment.getProperty("license-template.xuat-khau", "wdata/templates/giayPhepXuatKhau/Template_GiayPhepXuatKhau.docx")
            );
        } else {
            throw new RuntimeException("HinhThucHoSoEnum: " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND);
        }
        WordprocessingMLPackage workPackage = Docx4J.load(templateFile);
        Docx4J.bind(workPackage, inputStreamXml, Docx4J.FLAG_BIND_INSERT_XML | Docx4J.FLAG_BIND_BIND_XML | Docx4J.FLAG_BIND_REMOVE_SDT);
        Docx4J.save(workPackage, new File("./result.docx"), Docx4J.FLAG_NONE);
    }

    /**
     * fill vào file docx dùng docx4j (fill được table(table trong table))
     * @param props                 : dữ liệu cần fillin
     * @param inputStreamTemplate   : inputstream file template
     * @return                      : file kết quả
     */
    public File bindDataToFile(String FileResultName, Map<String, Object> props, InputStream inputStreamTemplate) {
        Map<String, String> propsString = new HashMap<>();
        Map<String, List<Map<String, String>>> propsTable = new HashMap<>();
        if (props != null) {
            props.forEach((key, value) -> {
                if (value instanceof Collection<?>) {
                    propsTable.put(key, (List<Map<String, String>>) value);
                } else {
                    propsString.put(key, String.valueOf(value));
                }
            });
        }
        String timeMillisTemp = String.valueOf(System.currentTimeMillis());
        String tempFolderPath = (tempFolder + String.valueOf(timeMillisTemp) + PATH_SEPARATOR).replace("//", PATH_SEPARATOR);
        File folderTemp = new File(tempFolderPath);
        if (!folderTemp.exists()) folderTemp.mkdirs();

        File sourceFileTemp = new File(
            folderTemp.getAbsolutePath() + PATH_SEPARATOR + "DuowngTora_" + timeMillisTemp + DOCX_FILE_EXTENSION
        );
        File fileResult = new File(FileResultName);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(sourceFileTemp);
            byte[] bytes = IOUtils.toByteArray(inputStreamTemplate);
            fileOutputStream.write(bytes);
            fileOutputStream.flush();
            fileOutputStream.close();

            // fill text vào file word
            this.writeTextToDocx(sourceFileTemp, propsString, fileResult);
            // fill table vào trong word
            this.writeDataTableToDocx(WordprocessingMLPackage.load(fileResult), propsTable, fileResult);

            return fileResult;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new RuntimeException(ex.getMessage());
        } finally {
            sourceFileTemp.delete();
            try {
                FileUtils.deleteDirectory(folderTemp);
            } catch (IOException e) {}
        }
    }

    /**
     * fill vào file docx dùng docx4j (fill được table(table trong table))
     * @param props                 : dữ liệu cần fillin
     * @param inputStreamTemplate   : inputstream file template
     * @return                      : Output stream file kết quả
     */
    public OutputStream bindDataToFile(Map<String, Object> props, InputStream inputStreamTemplate) {
        OutputStream result = new ByteArrayOutputStream();

        Map<String, String> propsString = new HashMap<>();
        Map<String, List<Map<String, String>>> propsTable = new HashMap<>();
        if (props != null) {
            props.forEach((key, value) -> {
                if (value instanceof Collection<?>) {
                    propsTable.put(key, (List<Map<String, String>>) value);
                } else {
                    propsString.put(key, String.valueOf(value));
                }
            });
        }
        String timeMillisTemp = String.valueOf(System.currentTimeMillis());
        String tempFolderPath = (tempFolder + String.valueOf(timeMillisTemp) + PATH_SEPARATOR).replace("//", PATH_SEPARATOR);
        File folderTemp = new File(tempFolderPath);
        if (!folderTemp.exists()) folderTemp.mkdirs();

        File sourceFileTemp = new File(
            folderTemp.getAbsolutePath() + PATH_SEPARATOR + "DuowngTora_" + timeMillisTemp + DOCX_FILE_EXTENSION
        );
        File resultFileTemp = new File(
            folderTemp.getAbsolutePath() + PATH_SEPARATOR + "DuowngToraResult_" + timeMillisTemp + DOCX_FILE_EXTENSION
        );
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(sourceFileTemp);
            byte[] bytes = IOUtils.toByteArray(inputStreamTemplate);
            fileOutputStream.write(bytes);
            fileOutputStream.flush();
            fileOutputStream.close();

            // fill text vào file word
            this.writeTextToDocx(sourceFileTemp, propsString, resultFileTemp);
            // fill table vào trong word
            this.writeDataTableToDocx(WordprocessingMLPackage.load(resultFileTemp), propsTable, resultFileTemp);

            byte[] byteResult = FileUtil.readAsByteArray(resultFileTemp);
            result.write(byteResult);
            result.flush();
            result.close();
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        } finally {
            sourceFileTemp.delete();
            resultFileTemp.delete();
            try {
                FileUtils.deleteDirectory(folderTemp);
            } catch (IOException e) {}
        }
        return result;
    }

    private void writeTextToDocx(File fileSource, Map<String, String> placeholderMap, File fileResult) throws Docx4JException, IOException {
        if (!fileResult.exists()) fileResult.createNewFile();
        WordprocessingMLPackage sourceDocxDoc = WordprocessingMLPackage.load(fileSource);
        try {
            Docx4JSRUtil.searchAndReplace_v2(sourceDocxDoc, placeholderMap);
            sourceDocxDoc.save(fileResult);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    private void writeDataTableToDocx(
        WordprocessingMLPackage template,
        Map<String, List<Map<String, String>>> tableMapDatas,
        File fileResult
    ) throws IOException, Docx4JException {
        if (tableMapDatas != null && !CollectionUtils.isEmpty(tableMapDatas)) {
            List<Object> tables = this.getAllElementFromObject(template.getMainDocumentPart(), Tbl.class);
            // lấy tất cả table (table lồng trong table)
            Queue<Object> tableQueue = new LinkedList<>(tables);
            while (!tableQueue.isEmpty()) {
                Tbl tableFind = (Tbl) tableQueue.poll();
                List<Object> tableChildren = new ArrayList<>();
                walkTable(tableFind, tableChildren);
                tables.addAll(tableChildren);
                tableChildren.forEach(tableQueue::offer);
            }

            tableMapDatas
                .entrySet()
                .forEach(tableMapData -> {
                    try {
                        TemplateTableResult templateTableResult = this.getTemplateTable(tables, tableMapData.getKey());
                        if (templateTableResult != null) {
                            this.fillDataToTable(
                                    tableMapData.getValue(),
                                    templateTableResult.getTableTemplate(),
                                    templateTableResult.getTemplateRowIndex(),
                                    templateTableResult.getSymbolRowIndex()
                                );
                        }
                    } catch (Docx4JException | JAXBException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                });
            this.saveDocxToFile(template, fileResult);
        }
    }

    /**
     * hàm thực hiện viết dữ liệu vào 1 table
     * @param listDataOfTable   : dữ liệu cần thêm vào table (List<Map>: danh sách dữ liệu của từng row, 1 element của list là 1 Map<String, String>: key là symbol trong fle, value cần điền vào)
     * @param table         : table cần fill dữ liệu
     * @param rowTemplateIndex  : index của row template (row định nghĩa template dữ liệu)
     * @param rowSymbolIndex  : index của row chứa symbol(ký hiệu để dánh dấu table): cần xóa row này đi
     */
    private void fillDataToTable(List<Map<String, String>> listDataOfTable, Tbl table, int rowTemplateIndex, int rowSymbolIndex) {
        List<Object> rows = getAllElementFromObject(table, Tr.class);
        if (rows.size() > Math.max(rowSymbolIndex, rowTemplateIndex)) {
            // xóa row symbol
            Tr rowSymbol = (Tr) rows.get(rowSymbolIndex);
            table.getContent().remove(rowSymbol);

            Tr rowTemplate = (Tr) rows.get(rowTemplateIndex);
            for (Map<String, String> dataOfTable : listDataOfTable) {
                Tr workingRow = XmlUtils.deepCopy(rowTemplate);
                List<?> tColumnElements = getAllElementFromObject(workingRow, Tc.class);
                int indexInsertRow = rowTemplateIndex;
                tColumnElements.forEach(tcObject -> {
                    Tc tColumn = (Tc) tcObject;

                    // bị sai phông chữ (do đang tạo R và P mới -> mất property của các thẻ trong đó có phông chữ và cỡ chữ ...)
                    //                    List<?> textElements = getAllElementFromObject(tColumn, Text.class);
                    //                    String stringInTc = textElements.stream().map(ele -> ((Text)ele).getValue()).filter(Objects::nonNull).collect(Collectors.joining());
                    //                    for(Map.Entry<String, String> entrySet : dataOfTable.entrySet()){
                    //                        stringInTc = stringInTc.replace(entrySet.getKey(), entrySet.getValue());
                    //                    }
                    //                    if(!textElements.isEmpty()){
                    //                        Text textReplace = (Text) XmlUtils.deepCopy(textElements.get(0));
                    //                        textReplace.setValue(stringInTc);
                    //                        P p = new P();
                    //                        R r = new R();
                    //                        r.getContent().add(textReplace);
                    //                        p.getContent().add(r);
                    //                        tColumn.getContent().clear();
                    //                        tColumn.getContent().add(p);
                    //                    }

                    List<Text> texts = Docx4JSRUtil.getAllElementsOfType(tColumn, Text.class);
                    String completeString = Docx4JSRUtil.getCompleteString(texts);
                    if (!completeString.isEmpty()) {
                        List<Docx4JSRUtil.TextMetaItem> metaItemList = Docx4JSRUtil.buildMetaItemList(texts);
                        Docx4JSRUtil.TextMetaItem[] stringIndicesLookupArray = Docx4JSRUtil.buildIndexToTextMetaItemArray(metaItemList);
                        List<Docx4JSRUtil.ReplaceCommand> replaceCommandList = Docx4JSRUtil.buildAllReplaceCommands(
                            completeString,
                            dataOfTable
                        );
                        replaceCommandList.forEach(rc -> Docx4JSRUtil.executeReplaceCommand(texts, rc, stringIndicesLookupArray));
                    }
                });
                table.getContent().add(indexInsertRow, workingRow);
                indexInsertRow++;
            }
            // xóa row template;
            table.getContent().remove(rowTemplate);
        }
    }

    /**
     * hàm thực hiện tìm kiếm table template để bind dữ liệu (table có 1 tr chỉ có 1 tc và chứa templateKey)
     * @param tables    : danh sách tables để tìm kiếm
     * @param templateKey   : key tìm kiếm
     * @return  : table template chứa kia tìm kiếm, index row symbol, index row template
     * @throws Docx4JException
     * @throws JAXBException
     */
    private TemplateTableResult getTemplateTable(List<Object> tables, String templateKey) throws Docx4JException, JAXBException {
        for (Iterator<Object> iterator = tables.iterator(); iterator.hasNext();) {
            Object tbl = iterator.next();
            List<?> trElements = getAllElementFromObject(tbl, Tr.class);
            int n = trElements.size();
            for (int i = 0; i < n; i++) {
                Object tr = trElements.get(i);
                List<?> tcElements = getAllElementFromObject(tr, Tc.class);
                if (tcElements.size() == 1) {
                    List<?> textElements = getAllElementFromObject(tcElements.get(0), Text.class);
                    String concatTextInTr = textElements
                        .stream()
                        .map(ele -> ((Text) ele).getValue())
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining());
                    if (concatTextInTr.equals(templateKey)) return new TemplateTableResult((Tbl) tbl, i, i + 1);
                }
            }
        }
        return null;
    }

    private List<Object> getAllElementFromObject(Object obj, Class<?> toSearch) {
        List<Object> result = new ArrayList<Object>();
        if (obj == null) return result;
        if (obj instanceof JAXBElement) obj = ((JAXBElement<?>) obj).getValue();

        if (obj.getClass().equals(toSearch)) result.add(obj);
        else if (obj instanceof ContentAccessor) {
            List<?> children = ((ContentAccessor) obj).getContent();
            for (Object child : children) {
                result.addAll(getAllElementFromObject(child, toSearch));
            }
        }
        return result;
    }

    private void walkTable(Tbl table, List<Object> nestedtables) {
        //onTable(table);
        //System.out.println("walkTable ");
        for (Object contentElement : table.getContent()) {
            if (XmlUtils.unwrap(contentElement) instanceof Tr) {
                Tr row = (Tr) contentElement;
                walkTableRow(row, nestedtables);
            }
        }
    }

    private void walkTableRow(Tr row, List<Object> nestedtables) {
        //onTableRow(row);
        //System.out.println("walkTableRow ");
        for (Object rowContentElement : row.getContent()) {
            if (XmlUtils.unwrap(rowContentElement) instanceof Tc) {
                Tc cell = rowContentElement instanceof Tc ? (Tc) rowContentElement : (Tc) ((JAXBElement) rowContentElement).getValue();
                walkTableCell(cell, nestedtables);
            }
        }
    }

    private void walkTableCell(Tc cell, List<Object> nestedtables) {
        //onTableCell(cell);
        //System.out.println("walkTableCell ");
        for (Object cellContentElement : cell.getContent()) {
            if (XmlUtils.unwrap(cellContentElement) instanceof P) {
                P p = (P) cellContentElement;
                walkParagraph(p);
            } else if (XmlUtils.unwrap(cellContentElement) instanceof Tbl) {
                Tbl nestedTable = (Tbl) ((JAXBElement) cellContentElement).getValue();
                nestedtables.add(nestedTable);
                //walkTable(nestedTable);
            }
        }
    }

    private void walkParagraph(P p) {
        //onParagraph(p);
        for (Object element : p.getContent()) {
            if (XmlUtils.unwrap(element) instanceof CommentRangeStart) {
                CommentRangeStart commentRangeStart = (CommentRangeStart) element;
            } else if (XmlUtils.unwrap(element) instanceof CommentRangeEnd) {
                CommentRangeEnd commentRangeEnd = (CommentRangeEnd) element;
            }
        }
    }

    private void saveDocxToFile(WordprocessingMLPackage template, File fileTarget) throws IOException, Docx4JException {
        template.save(fileTarget);
    }

    private void saveDocxToOutputStream(WordprocessingMLPackage template, OutputStream outputStream) throws IOException, Docx4JException {
        template.save(outputStream);
    }

    /**
     * class định nghĩ kết quả tìm kiếm table Teplate
     */
    class TemplateTableResult {

        private final Tbl tableTemplate;
        private final int symbolRowIndex;
        private final int templateRowIndex;

        TemplateTableResult(Tbl tableTemplate, int symbolRowIndex, int templateRowIndex) {
            this.tableTemplate = tableTemplate;
            this.symbolRowIndex = symbolRowIndex;
            this.templateRowIndex = templateRowIndex;
        }

        public Tbl getTableTemplate() {
            return tableTemplate;
        }

        public int getSymbolRowIndex() {
            return symbolRowIndex;
        }

        public int getTemplateRowIndex() {
            return templateRowIndex;
        }
    }

    public File writeRichTextToDocx(String fileResultName, Map<String, String> props, InputStream inputStreamTemplate) {
        File fileResult = new File(fileResultName);
        try {
            if (!fileResult.exists()) fileResult.createNewFile();
            if (props != null && !props.isEmpty()) {
                WordprocessingMLPackage sourceDocxDoc = WordprocessingMLPackage.load(inputStreamTemplate);
                Map<String, String> placeholderMap = new HashMap<>();
                Docx4JSRUtil.searchAndReplaceRichText_v2(sourceDocxDoc, props, placeholderMap);
                this.saveDocxToFile(sourceDocxDoc, fileResult);
            }
            return fileResult;
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        } finally {
            try { inputStreamTemplate.close(); } catch (Exception ignore) {}
        }
        return fileResult;
    }
}
///**
// * class định nghĩ kết quả tìm kiếm table Teplate
// */
//class TemplateTableResult {
//    private final Tbl tableTemplate;
//    private final int symbolRowIndex;
//    private final int templateRowIndex;
//
//    public static TemplateTableResultBuilder builder(){
//        return new TemplateTableResultBuilder();
//    }
//
//    TemplateTableResult(Tbl tableTemplate, int symbolRowIndex, int templateRowIndex) {
//        this.tableTemplate = tableTemplate;
//        this.symbolRowIndex = symbolRowIndex;
//        this.templateRowIndex = templateRowIndex;
//    }
//
//    public Tbl getTableTemplate() {
//        return tableTemplate;
//    }
//
//    public int getSymbolRowIndex() {
//        return symbolRowIndex;
//    }
//
//    public int getTemplateRowIndex() {
//        return templateRowIndex;
//    }
//}
//
///**
// * class builder
// */
//class TemplateTableResultBuilder{
//    private Tbl tableTemplate;
//    private int symbolRowIndex;
//    private int templateRowIndex;
//
//    public TemplateTableResultBuilder() {
//    }
//
//    public TemplateTableResultBuilder tableTemplate(Tbl tableTemplate){
//        this.tableTemplate = tableTemplate;
//        return this;
//    }
//
//    public TemplateTableResultBuilder symbolRowIndex(int symbolRowIndex){
//        this.symbolRowIndex = symbolRowIndex;
//        return this;
//    }
//    public TemplateTableResultBuilder templateRowIndex(int templateRowIndex){
//        this.templateRowIndex = templateRowIndex;
//        return this;
//    }
//
//    public WordUtil.TemplateTableResult build(){
//        return new WordUtil.TemplateTableResult(this.tableTemplate, this.symbolRowIndex, this.templateRowIndex);
//    }
//}
