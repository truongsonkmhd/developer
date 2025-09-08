package vn.gov.moit.service.custom.word.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ResourceUtils;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.ConfigBindingLicenseTypeEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.documentDetail.IDocumentDetailCustomService;
import vn.gov.moit.service.custom.word.IWordCustomService;
import vn.gov.moit.service.custom.word.bo.CustomListBindingLicenseConfigBO;
import vn.gov.moit.service.custom.word.bo.CustomListElementBindingLicenseConfigBO;
import vn.gov.moit.service.custom.word.bo.TableBindingLicenseConfigBO;
import vn.gov.moit.service.custom.word.bo.TableFieldBindingLicenseConfigBO;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.util.DateTimeUtil;
import vn.gov.moit.util.WordUtil;
import vn.gov.moit.util.XmlUtil;

@RequiredArgsConstructor
@Slf4j
@Service
public class WordCustomServiceImpl implements IWordCustomService {

    private final LicenseRepository licenseRepository;
    private final DocumentRepository documentRepository;
    private final ConfigBindingLicenseRepository configBindingLicenseRepository;
    private final ConfigBindingTemplateRepository configBindingTemplateRepository;
    private final UserRepository userRepository;
    private final TemplateSupportDocumentRepository templateSupportDocumentRepository;

    private final WordUtil wordUtil;
    private final DateTimeUtil dateTimeUtils;
    private final XmlUtil xmlUtil;
    private final JwtService jwtService;
    private final IDocumentDetailCustomService documentDetailCustomService;

    @Value("${license-template.nhap-khau}")
    private String TEMPLATE_GIAYPHEP_NHAPKHAU;

    @Value("${license-template.xuat-khau}")
    private String TEMPLATE_GIAYPHEP_XUATKHAU;

    @Override
    @Transactional(readOnly = true)
    public OutputStream fillDataLicenseToTemplate(UUID licenseId) throws FileNotFoundException, Docx4JException {
        log.debug("fillDataLicenseToTemplate(licenseId: {})", licenseId);

        User user =
            this.userRepository.findById(this.jwtService.getCurrentUser().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        License license =
            this.licenseRepository.findById(licenseId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        Document document =
            this.documentRepository.findById(license.getDocument().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        // thêm thông tin chức danh ký và người ký, ngày ký \\
        this.addRankAndSignNameToLicense(license, user.getId());

        // thêmm thông tin thời hạn giấy phép \\
        this.addExpiryDateToLicense(license);

        File templateFile = null;
        switch (document.getHinhThuc()) {
            case NhapKhau:
                //                templateFile = ResourceUtils.getFile("classpath:" + this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                break;
            case XuatKhau:
                //                templateFile = ResourceUtils.getFile("classpath:" + this.TEMPLATE_GIAYPHEP_XUATKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_XUATKHAU);
                break;
            default:
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IS_NOT_DEFINE);
        }

        List<ConfigBindingLicense> configBindingLicenseList =
            this.configBindingLicenseRepository.findAllByHinhThucHoSo(document.getHinhThuc());
        Map<String, Object> props =
            this.getDataProps(configBindingLicenseList, Map.ofEntries(Map.entry("document", document), Map.entry("license", license)));
        ByteArrayOutputStream outputStream = (ByteArrayOutputStream) this.wordUtil.bindDataToFile(props, new FileInputStream(templateFile));

        return outputStream;
    }

    /**
     *  thực hiện fill dữ liệu giấy phép và hồ sơ vào trong file docx
     * @param fileName      : tên file kết quả (bao gồm cả đường dẫn đến file)
     * @param licenseId     : id của giấy phép
     * @return              : file kết quả đã fill dữ liệu
     * @throws FileNotFoundException
     * @throws Docx4JException
     */
    @Override
    @Transactional(readOnly = true)
    public File fillDataLicenseToTemplate(String fileName, UUID licenseId, boolean isView) throws FileNotFoundException, Docx4JException {
        log.debug("fillDataLicenseToTemplate(fileName: {}, licenseId: {})", fileName, licenseId);
        License license =
            this.licenseRepository.findById(licenseId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        Document document =
            this.documentRepository.findById(license.getDocument().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        User user =
            this.userRepository.findById(this.jwtService.getCurrentUser().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        if (!isView) {
            // thêm thông tin chức danh ký và người ký, ngày ký \\
            this.addRankAndSignNameToLicense(license, user.getId());

            // thêmm thông tin thời hạn giấy phép \\
            this.addExpiryDateToLicense(license);
        }

        File templateFile = null;
        switch (document.getHinhThuc()) {
            case NhapKhau:
                //                templateFile = ResourceUtils.getFile(this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                break;
            case XuatKhau:
                //                templateFile = ResourceUtils.getFile(this.TEMPLATE_GIAYPHEP_XUATKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_XUATKHAU);
                break;
            default:
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IS_NOT_DEFINE);
        }

        List<ConfigBindingLicense> configBindingLicenseList =
            this.configBindingLicenseRepository.findAllByHinhThucHoSo(document.getHinhThuc());
        Map<String, Object> props =
            this.getDataProps(configBindingLicenseList, Map.ofEntries(Map.entry("document", document), Map.entry("license", license)));
        return this.wordUtil.bindDataToFile(fileName, props, new FileInputStream(templateFile));
    }

    @Override
    @Transactional(readOnly = true)
    public File fillDataLicenseToTemplate(String fileName, License license, User user, boolean isView)
        throws FileNotFoundException, Docx4JException {
        log.debug("fillDataLicenseToTemplate(fileName: {}, license: {})", fileName, license);
        Document document =
            this.documentRepository.findById(license.getDocument().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        if (!isView) { // kiểm tra xem là xem hồ sơ hay không
            // thêm thông tin chức danh ký và người ký, ngày ký \\
            this.addRankAndSignNameToLicense(license, user.getId());

            // thêm thông tin thời hạn giấy phép \\
            this.addExpiryDateToLicense(license);
        }

        File templateFile = null;
        switch (document.getHinhThuc()) {
            case NhapKhau:
                //                templateFile = ResourceUtils.getFile(this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                break;
            case XuatKhau:
                //                templateFile = ResourceUtils.getFile(this.TEMPLATE_GIAYPHEP_XUATKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_XUATKHAU);
                break;
            default:
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IS_NOT_DEFINE);
        }

        List<ConfigBindingLicense> configBindingLicenseList =
            this.configBindingLicenseRepository.findAllByHinhThucHoSo(document.getHinhThuc());
        Map<String, Object> props =
            this.getDataProps(configBindingLicenseList, Map.ofEntries(Map.entry("document", document), Map.entry("license", license)));
        return this.wordUtil.bindDataToFile(fileName, props, new FileInputStream(templateFile));
    }

    /**
     *  hực hiện fill dữ liệu giấy phép và hồ sơ vào trong file docx, lấy thông tin license và document từ bên ngoài truyền vào
     *  để có thể sử dụng dữ liệu khác trong DB (dùng trong trường hợp dữ liệu chưa commit lưu vào trong DB mà muốn tạo file)
     * @param fileName  : tên file
     * @param license   : thông tin giâý phép
     * @param document  : thông tin hồ sơ
     * @param isView    : cờ đánh dấu là xem hay ký file (nếu = false cần thêm thông tin của ngưiò ký)
     * @return          : dữ liệu file sau khi đã fill data vào template
     * @throws FileNotFoundException
     * @throws Docx4JException
     */
    @Override
    @Transactional(readOnly = true)
    public File fillDataLicenseToTemplate(String fileName, License license, Document document, User user, boolean isView)
        throws FileNotFoundException, Docx4JException {
        log.debug("fillDataLicenseToTemplate(fileName: {}, license: {})", fileName, license);
        if (document == null) {
            document = this.documentRepository.findById(license.getDocument().getId()).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        }

        if (!isView) { // kiểm tra xem là xem hồ sơ hay không
            // thêm thông tin chức danh ký và người ký, ngày ký \\
            this.addRankAndSignNameToLicense(license, user.getId());

            // thêm thông tin thời hạn giấy phép \\
            this.addExpiryDateToLicense(license);
        }

        File templateFile = null;
        switch (document.getHinhThuc()) {
            case NhapKhau:
                //                templateFile = ResourceUtils.getFile(this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_NHAPKHAU);
                break;
            case XuatKhau:
                //                templateFile = ResourceUtils.getFile(this.TEMPLATE_GIAYPHEP_XUATKHAU);
                templateFile = new File(this.TEMPLATE_GIAYPHEP_XUATKHAU);
                break;
            default:
                throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IS_NOT_DEFINE);
        }

        List<ConfigBindingLicense> configBindingLicenseList =
            this.configBindingLicenseRepository.findAllByHinhThucHoSo(document.getHinhThuc());
        Map<String, Object> props =
            this.getDataProps(configBindingLicenseList, Map.ofEntries(Map.entry("document", document), Map.entry("license", license)));
        return this.wordUtil.bindDataToFile(fileName, props, new FileInputStream(templateFile));
    }

    /**
     * hàm thực hiện fillIn dữ liệu theo file Template
     * @param fileName          : tên file kết quả
     * @param documentId        : documentId
     * @param templateCode      : mã của template (query trong TemplateSupportDocument)
     * @return                  : File sau khi đã fillIn dữ liệu
     * @throws FileNotFoundException
     * @throws Docx4JException
     */
    @Override
    @Transactional(readOnly = true)
    public File fillDataToSupportDocumentTemplate(String fileName, UUID documentId, String templateCode)
        throws FileNotFoundException, Docx4JException {
        log.debug("fillDataToSupportDocumentTemplate(fileName: {}, documentId: {})", fileName, documentId);

        Document document =
            this.documentRepository.findById(documentId).orElseThrow(
                    () -> new RuntimeException("Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        User user =
            this.userRepository.findById(this.jwtService.getCurrentUser().getId()).orElseThrow(
                    () -> new RuntimeException("User " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );

        Object documentDetail = documentDetailCustomService.getDocumentDetail(document.getDocumentTypeCode(), documentId);

        File templateFile = new File(
            this.templateSupportDocumentRepository.findOneByCode(templateCode)
                .orElseThrow(
                    () ->
                        new RuntimeException(
                            "TemplateSupportDocument" + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND
                        )
                )
                .getLink()
        );

        List<ConfigBindingTemplate> configBindingTemplateList = this.configBindingTemplateRepository.findAllByTemplateCode(templateCode);
        // richtext sẽ fillIn riêng
        List<ConfigBindingTemplate> configBindingTemplateListIgnoreRichText = configBindingTemplateList
            .stream()
            .filter(ele -> !ConfigBindingLicenseTypeEnum.RicText.equals(ele.getConfigBindingLicenseType()))
            .toList();
        List<ConfigBindingTemplate> configBindingTemplateListRichText = configBindingTemplateList
            .stream()
            .filter(ele -> ConfigBindingLicenseTypeEnum.RicText.equals(ele.getConfigBindingLicenseType()))
            .toList();

        // fillIn các TH khác
        Map<String, Object> props =
            this.getDataPropsTemplate(
                    configBindingTemplateListIgnoreRichText,
                    Map.ofEntries(Map.entry("document", document), Map.entry("user", user), Map.entry("documentDetail", documentDetail))
                );
        this.wordUtil.bindDataToFile(fileName, props, new FileInputStream(templateFile));

        // fillIn RichText
        Map<String, Object> propsRichText =
            this.getDataPropsTemplate(
                    configBindingTemplateListRichText,
                    Map.ofEntries(Map.entry("document", document), Map.entry("user", user), Map.entry("documentDetail", documentDetail))
                );
        return this.wordUtil.writeRichTextToDocx(
                fileName,
                propsRichText.keySet().stream().collect(Collectors.toMap(ele -> ele, ele -> propsRichText.get(ele).toString())),
                new FileInputStream(fileName)
            );
    }

    // utils \\
    private Map<String, Object> getDataProps(List<ConfigBindingLicense> configBindingLicenseList, Map<String, Object> entityDataMap) {
        Map<String, Object> result = new HashMap<>();
        if (configBindingLicenseList != null && !configBindingLicenseList.isEmpty()) {
            configBindingLicenseList.forEach(configBindingLicense -> {
                if (ConfigBindingLicenseTypeEnum.Table.equals(configBindingLicense.getConfigBindingLicenseType())) {
                    try {
                        TableBindingLicenseConfigBO tableBindingLicenseConfigBO = WebServiceImpl.objectMapper.readValue(
                            configBindingLicense.getDataLink(),
                            TableBindingLicenseConfigBO.class
                        );

                        String key = configBindingLicense.getSymbol();
                        String[] dataLinkArray = tableBindingLicenseConfigBO.getTableDataLink().split("\\.");
                        String entityName = dataLinkArray[0];
                        result.put(
                            key,
                            this.getDataTableFromObject(
                                    dataLinkArray,
                                    1,
                                    entityDataMap.containsKey(entityName) ? entityDataMap.get(entityName) : null,
                                    tableBindingLicenseConfigBO
                                )
                        );
                    } catch (JsonProcessingException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                } else if (ConfigBindingLicenseTypeEnum.CustomList.equals(configBindingLicense.getConfigBindingLicenseType())) {
                    try {
                        CustomListBindingLicenseConfigBO customListBindingLicenseConfigBO = WebServiceImpl.objectMapper.readValue(
                            configBindingLicense.getDataLink(),
                            CustomListBindingLicenseConfigBO.class
                        );

                        String key = configBindingLicense.getSymbol();
                        String[] dataLinkArray = customListBindingLicenseConfigBO.getCustomListDataLink().split("\\.");
                        String entityName = dataLinkArray[0];
                        result.put(
                            key,
                            this.getDataCustomListFromObject(
                                    dataLinkArray,
                                    1,
                                    entityDataMap.containsKey(entityName) ? entityDataMap.get(entityName) : null,
                                    customListBindingLicenseConfigBO
                                )
                        );
                    } catch (JsonProcessingException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                } else {
                    String key = configBindingLicense.getSymbol();
                    String[] dataLinkArray = configBindingLicense.getDataLink().split("\\.");
                    String entityName = dataLinkArray[0];
                    result.put(
                        key,
                        this.getDataFromObject(
                                dataLinkArray,
                                1,
                                entityDataMap.containsKey(entityName) ? entityDataMap.get(entityName) : null,
                                configBindingLicense.getConfigBindingLicenseType()
                            )
                    );
                }
            });
        }
        return result;
    }

    private Map<String, Object> getDataPropsTemplate(
        List<ConfigBindingTemplate> configBindingLicenseList,
        Map<String, Object> entityDataMap
    ) {
        Map<String, Object> result = new HashMap<>();
        if (configBindingLicenseList != null && !configBindingLicenseList.isEmpty()) {
            configBindingLicenseList.forEach(configBindingLicense -> {
                if (ConfigBindingLicenseTypeEnum.Table.equals(configBindingLicense.getConfigBindingLicenseType())) {
                    try {
                        TableBindingLicenseConfigBO tableBindingLicenseConfigBO = WebServiceImpl.objectMapper.readValue(
                            configBindingLicense.getDataLink(),
                            TableBindingLicenseConfigBO.class
                        );

                        String key = configBindingLicense.getSymbol();
                        String[] dataLinkArray = tableBindingLicenseConfigBO.getTableDataLink().split("\\.");
                        String entityName = dataLinkArray[0];
                        result.put(
                            key,
                            this.getDataTableFromObject(
                                    dataLinkArray,
                                    1,
                                    entityDataMap.containsKey(entityName) ? entityDataMap.get(entityName) : null,
                                    tableBindingLicenseConfigBO
                                )
                        );
                    } catch (JsonProcessingException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                } else if (ConfigBindingLicenseTypeEnum.CustomList.equals(configBindingLicense.getConfigBindingLicenseType())) {
                    try {
                        CustomListBindingLicenseConfigBO customListBindingLicenseConfigBO = WebServiceImpl.objectMapper.readValue(
                            configBindingLicense.getDataLink(),
                            CustomListBindingLicenseConfigBO.class
                        );

                        String key = configBindingLicense.getSymbol();
                        String[] dataLinkArray = customListBindingLicenseConfigBO.getCustomListDataLink().split("\\.");
                        String entityName = dataLinkArray[0];
                        result.put(
                            key,
                            this.getDataCustomListFromObject(
                                    dataLinkArray,
                                    1,
                                    entityDataMap.containsKey(entityName) ? entityDataMap.get(entityName) : null,
                                    customListBindingLicenseConfigBO
                                )
                        );
                    } catch (JsonProcessingException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                } else {
                    String key = configBindingLicense.getSymbol();
                    String[] dataLinkArray = configBindingLicense.getDataLink().split("\\.");
                    String entityName = dataLinkArray[0];
                    result.put(
                        key,
                        this.getDataFromObject(
                                dataLinkArray,
                                1,
                                entityDataMap.containsKey(entityName) ? entityDataMap.get(entityName) : null,
                                configBindingLicense.getConfigBindingLicenseType()
                            )
                    );
                }
            });
        }
        return result;
    }

    /**
     * Hàm thực hiện lấy dữ liệu của field trong object
     * @param dataLinkArray: thông tin mảng9 đường dẫn đến field: theo format (entityName.fieldName[_format(VD: document.receiveTime_DD)])
     * @param index: index của tên field cần lấy trong dataLinkArray (bắt đầu từ 1, 0 bỏ qua vì 0 là tên entity)
     * @param object: object cần lấy dữ liệu
     * @return : dữ liệu dạng String
     */
    private String getDataFromObject(
        String[] dataLinkArray,
        int index,
        Object object,
        ConfigBindingLicenseTypeEnum configBindingLicenseType
    ) {
        if (object == null) return Strings.EMPTY;
        try {
            String dataLink = dataLinkArray[index];
            int indexEndOfFieldName = dataLink.indexOf("_");
            String fieldName = null;
            String format = null;
            if (indexEndOfFieldName > -1) {
                fieldName = dataLink.substring(0, indexEndOfFieldName);
                format = dataLink.substring(indexEndOfFieldName + 1);
            } else {
                fieldName = dataLink;
            }
            Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            if (index >= dataLinkArray.length - 1) {
                Object dataOfField = field.get(object);
                if (ConfigBindingLicenseTypeEnum.List.equals(configBindingLicenseType)) { // nếu kiểu binding là từ dữ liệu dạng Iterator(List, Map, Set)
                    Collection<?> dataOfFieldCollection = null;
                    if (dataOfField == null) return Strings.EMPTY;
                    else if (dataOfField instanceof Collection<?>) {
                        dataOfFieldCollection = (Collection<?>) dataOfField;
                    } else if (dataOfField instanceof Map<?, ?> dataOfFieldMap) {
                        if (dataOfFieldMap.isEmpty()) return Strings.EMPTY;
                        dataOfFieldCollection = dataOfFieldMap.values();
                    } else {
                        return Strings.EMPTY;
                    }
                    // map dữ liệu của list (joining theo trường "name")
                    if (dataOfFieldCollection.isEmpty()) return Strings.EMPTY;
                    else {
                        return dataOfFieldCollection
                            .stream()
                            .map(ele -> {
                                try {
                                    Field fieldInCollection = ele.getClass().getDeclaredField("name");
                                    fieldInCollection.setAccessible(true);
                                    return String.valueOf(fieldInCollection.get(ele));
                                } catch (Exception ex1) {
                                    log.error(ex1.getMessage(), ex1);
                                    return Strings.EMPTY;
                                }
                            })
                            .collect(Collectors.joining(", "));
                    }
                } else if (ConfigBindingLicenseTypeEnum.CustomList.equals(configBindingLicenseType)) { // nếu là binding dạng CustomList
                    // xử lý riêng rồi
                    return Strings.EMPTY;
                } else if (ConfigBindingLicenseTypeEnum.Table.equals(configBindingLicenseType)) { // nếu binding vào table
                    // xử lý riêng rồi
                    return Strings.EMPTY;
                } else {
                    if (dataOfField == null) return Strings.EMPTY;
                    else if (dataOfField instanceof Double) return String.valueOf(dataOfField);
                    else if (dataOfField instanceof Float) return String.valueOf(dataOfField);
                    else if (dataOfField instanceof Integer) return String.valueOf(dataOfField);
                    else if (dataOfField instanceof Long) return String.valueOf(dataOfField);
                    else if (dataOfField instanceof String) return String.valueOf(dataOfField);
                    else if (dataOfField instanceof Instant) {
                        return DateTimeUtil.getDateTimeFormatterFactory()
                            .createDateTimeFormatter(format, DateTimeUtil.VIETNAM_TIMEZONE)
                            .format((Instant) dataOfField);
                    } else if (dataOfField instanceof Boolean) {
                        if ((Boolean) dataOfField) return "true";
                        else return "false";
                    } else if (field.getType().isEnum()) {
                        Method getValueMethod = field.getType().getDeclaredMethod("getValue");
                        return (String) getValueMethod.invoke(dataOfField);
                    } else {
                        return dataOfField.toString();
                    }
                }
            } else {
                return this.getDataFromObject(dataLinkArray, index + 1, field.get(object), configBindingLicenseType);
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return Strings.EMPTY;
        }
    }

    /**
     *  Hàm thực hiện lấy dữ liệu của trường dữ liệu của object về dạng ArrayList
     * @param dataLinkArray     :  thông tin mảng đường dẫn đến field: theo format (entityName.fieldName[_format(VD: document.receiveTime_DD)])
     * @param index             :   index của tên field cần lấy trong dataLinkArray (bắt đầu từ 1, 0 bỏ qua vì 0 là tên entity)
     * @param object            :   object cần lấy dữ liệu
     * @param tableBindingLicenseConfigBO: thông tin cấu hình lấy dữ liệu vào list
     * @return                  : dữ liệu dạng List<Map<String, String>>
     */
    private List<Map<String, String>> getDataTableFromObject(
        String[] dataLinkArray,
        int index,
        Object object,
        TableBindingLicenseConfigBO tableBindingLicenseConfigBO
    ) {
        List<Map<String, String>> resultTableDatas = new ArrayList<>();
        List<TableFieldBindingLicenseConfigBO> tableFieldBindingLicenseConfigBOList = tableBindingLicenseConfigBO.getListTableFieldConfig();
        if (
            object != null && tableFieldBindingLicenseConfigBOList != null && !CollectionUtils.isEmpty(tableFieldBindingLicenseConfigBOList)
        ) {
            Object objectData = object; // object để lấy dữ liệu
            int n = dataLinkArray.length;
            for (int i = index; i < n; i++) {
                try {
                    Field field = objectData.getClass().getDeclaredField(dataLinkArray[i]);
                    field.setAccessible(true);
                    objectData = field.get(objectData);
                } catch (NoSuchFieldException | IllegalAccessException ex) {
                    log.error(ex.getMessage(), ex);
                    return resultTableDatas;
                }
            }

            Collection<?> objectDataCollection = null;
            if (objectData instanceof Collection<?>) {
                objectDataCollection = (Collection<?>) objectData;
            } else if (objectData instanceof Map<?, ?> objectDataMap) {
                objectDataCollection = objectDataMap.values();
            } else {
                // todo code: Th ko phải dạng list -> thông báo lỗi dữ liệu sai
                return resultTableDatas;
            }

            // lấy phần tử đầu tiên không bị null
            Iterator<?> iterator = objectDataCollection.iterator();
            Object elementData = null;
            elementData = iterator.next();
            while (elementData == null && iterator.hasNext()) {
                elementData = iterator.next();
            }
            if (elementData == null) return resultTableDatas; // nếu objectDataCollection -> toàn bị dữ liệu trong objectDataCollection đều là null -> ko cần loop qua mà trả về rỗng luôn;
            // nếu có phần tử != null

            // sort nếu có trường stt
            try {
                Field sttField = elementData.getClass().getDeclaredField("stt");
                sttField.setAccessible(true);
                objectDataCollection = objectDataCollection
                    .stream()
                    .sorted((e1, e2) -> {
                        int sttE1 = 0;
                        int sttE2 = 0;
                        try {
                            sttE1 = (int) sttField.get(e1);
                        } catch (Exception e) {}
                        try {
                            sttE2 = (int) sttField.get(e2);
                        } catch (Exception e) {}
                        return sttE2 - sttE1;
                    })
                    .collect(Collectors.toList());
            } catch (NoSuchFieldException ex) {
                log.error(ex.getMessage(), ex);
            }
            for (Object ele : objectDataCollection) {
                Map<String, String> mapDataOfElement = new HashMap<>();
                tableFieldBindingLicenseConfigBOList
                    .stream()
                    .forEach(tableFieldBindingLicenseConfigBO -> {
                        String[] dataLinkArrayOfFieldElement = tableFieldBindingLicenseConfigBO.getDataLink().split("\\.");
                        String key = tableFieldBindingLicenseConfigBO.getSymbol();
                        String dataOfFieldElement =
                            this.getDataFromObject(dataLinkArrayOfFieldElement, 0, ele, tableFieldBindingLicenseConfigBO.getBindingType());
                        mapDataOfElement.put(key, dataOfFieldElement);
                    });
                if (!mapDataOfElement.isEmpty()) resultTableDatas.add(mapDataOfElement);
            }
        }
        return resultTableDatas;
    }

    private String getDataCustomListFromObject(
        String[] dataLinkArray,
        int index,
        Object object,
        CustomListBindingLicenseConfigBO customListBindingLicenseConfigBO
    ) {
        List<CustomListElementBindingLicenseConfigBO> customListElementBindingLicenseConfigBOList =
            customListBindingLicenseConfigBO.getListElementBindingLicenseConfig();
        if (
            object != null &&
            customListElementBindingLicenseConfigBOList != null &&
            !CollectionUtils.isEmpty(customListElementBindingLicenseConfigBOList)
        ) {
            Object objectData = object; // object để lấy dữ liệu
            int n = dataLinkArray.length;
            for (int i = index; i < n; i++) {
                try {
                    Field field = objectData.getClass().getDeclaredField(dataLinkArray[i]);
                    field.setAccessible(true);
                    objectData = field.get(objectData);
                } catch (NoSuchFieldException | IllegalAccessException ex) {
                    log.error(ex.getMessage(), ex);
                    return Strings.EMPTY;
                }
            }

            Collection<?> objectDataCollection = null;
            if (objectData instanceof Collection<?>) {
                objectDataCollection = (Collection<?>) objectData;
            } else if (objectData instanceof Map<?, ?> objectDataMap) {
                objectDataCollection = objectDataMap.values();
            } else {
                // todo code: Th ko phải dạng list -> thông báo lỗi dữ liệu sai
                return Strings.EMPTY;
            }

            // lấy phần tử đầu tiên không bị null
            Iterator<?> iterator = objectDataCollection.iterator();
            Object elementData = null;
            elementData = iterator.next();
            while (elementData == null && iterator.hasNext()) {
                elementData = iterator.next();
            }
            if (elementData == null) return Strings.EMPTY; // nếu objectDataCollection -> toàn bị dữ liệu trong objectDataCollection đều là null -> ko cần loop qua mà trả về rỗng luôn;

            // nếu có phần tử != null
            // sort nếu có trường stt trong dữ liệu
            try {
                Field sttField = elementData.getClass().getDeclaredField("stt");
                sttField.setAccessible(true);
                objectDataCollection = objectDataCollection
                    .stream()
                    .sorted((e1, e2) -> {
                        int sttE1 = 0;
                        int sttE2 = 0;
                        try {
                            sttE1 = (int) sttField.get(e1);
                        } catch (Exception e) {}
                        try {
                            sttE2 = (int) sttField.get(e2);
                        } catch (Exception e) {}
                        return sttE2 - sttE1;
                    })
                    .collect(Collectors.toList());
            } catch (NoSuchFieldException ex) {
                log.error(ex.getMessage(), ex);
            }

            List<String> resultList = new ArrayList<>();
            for (Object ele : objectDataCollection) {
                String customListElementTemplate = customListBindingLicenseConfigBO.getBindingTemplate();
                for (CustomListElementBindingLicenseConfigBO customListElementBindingLicenseConfigBO : customListElementBindingLicenseConfigBOList) {
                    String[] dataLinkArrayOfElement = customListElementBindingLicenseConfigBO.getDataLink().split("\\.");
                    customListElementTemplate = customListElementTemplate.replace(
                        customListElementBindingLicenseConfigBO.getSymbol(),
                        this.getDataFromObject(dataLinkArrayOfElement, 0, ele, customListElementBindingLicenseConfigBO.getBindingType())
                    );
                }
                resultList.add(customListElementTemplate);
            }
            return String.join(", ", resultList);
        }
        return Strings.EMPTY;
    }

    private void addRankAndSignNameToLicense(License license, UUID userId) {
        if (license != null) {
            User user =
                this.userRepository.findById(userId).orElseThrow(
                        () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                    );
            if (user.getRank() != null) {
                String textRankSignOfUser = user.getRank().getTextRankSign();
                String textDeligateSign = user.getRank().getTextDeligateSign();
                String textRank = (textRankSignOfUser != null && !Strings.isBlank(textRankSignOfUser))
                    ? textRankSignOfUser
                    : (textDeligateSign != null ? textDeligateSign : Strings.EMPTY);
                license.setTextDeligateSign(textRank);
                license.setTextRankSign(textRank);
            }
            license.setSignName(user.getFullName());
            license.setSignDate(Instant.now());
        }
    }

    /**
     * Thêm thời hạn của giấy phép khi thực hiện cấp phép (6 tháng), ngày hiệu lực và ngày cấp phép
     * @param license   : thông tin giấy phép cần thêm
     */
    private void addExpiryDateToLicense(License license) {
        if (license != null) {
            Instant now = Instant.now();
            // 6 tháng từ ngày cấp phép \\
            ZoneId zoneIdVietNam = ZoneId.of(DateTimeUtil.VIETNAM_TIMEZONE);
            LocalDateTime date = LocalDateTime.ofInstant(now, zoneIdVietNam).plusMonths(6);
            license.setExpiryDate(date.toInstant(zoneIdVietNam.getRules().getOffset(now)));

            // ngày hiện tại lmà nga cấp phép \\
            license.setIssuedDate(now);

            // ngày hieện tại là ngày hiệu lực \\
            license.setEffectiveDate(now);
        }
    }
}
