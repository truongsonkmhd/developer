package vn.gov.moit.service.custom.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.util.Strings;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.GenerateNumberEnum;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.ILicenseCustomService;
import vn.gov.moit.service.custom.word.IWordCustomService;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.service.dto.*;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateDocumentDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.response.LicenseCustomResponseDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.file.PdfFileInfoDto;
import vn.gov.moit.service.dto.custom.response.file.PdfPageInfoDto;
import vn.gov.moit.service.mapper.LicenseBorderGateMapper;
import vn.gov.moit.service.mapper.LicenseDrugPrecursorMapper;
import vn.gov.moit.service.mapper.LicenseMapper;
import vn.gov.moit.service.mapper.custom.LicenseCustomMapper;
import vn.gov.moit.service.mapper.custom.LicenseCustomResponseMapper;
import vn.gov.moit.util.*;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.AddDataRequest;

@RequiredArgsConstructor
@Slf4j
@Service
public class LicenseCustomServiceImpl implements ILicenseCustomService {

    private final LicenseRepository licenseRepository;
    private final LicenseHistoryRepository licenseHistoryRepository;
    private final DocumentRepository documentRepository;
    private final LicenseBorderGateRepository licenseBorderGateRepository;
    private final LicenseDrugPrecursorRepository licenseDrugPrecursorRepository;
    private final RequestEditLicenseRepository requestEditLicenseRepository;
    private final UserRepository userRepository;
    private final DocumentContentRepository documentContentRepository;

    private final LicenseMapper licenseMapper;
    private final LicenseCustomMapper licenseCustomMapper;
    private final LicenseBorderGateMapper licenseBorderGateMapper;
    private final LicenseDrugPrecursorMapper licenseDrugPrecursorMapper;
    private final LicenseCustomResponseMapper licenseCustomResponseMapper;

    private final JwtService jwtService;
    private final ObjectUtil objectUtil;
    private final IWordCustomService wordCustomService;
    private final PdfUtil pdfUtil;
    private final CallApiUtil callApiUtil;
    private final TransactionTemplateUtil transactionTemplateUtil;
    private final GenerateLicenseNumberUtil generateLicenseNumberUtil;
    private final GenerateNumberSendBCAUtil generateNumberSendBCAUtil;

    @NonFinal
    @Value("${temp-folder-path:.\\temp\\}")
    public String TEMP_FOLDER_PATH;

    private final String PATH_SEPARATOR = FileSystems.getDefault().getSeparator();

    @NonFinal
    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    @Value("${executor.thread-pool:5}")
    public int THREAD_POOL;

    private static ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.registerModule(new JSR310Module());
    }

    @Override
    @Transactional
    public LicenseDTO create(CreateOrUpdateLicenseDto createOrUpdateLicenseDto) {
        log.debug("create(createOrUpdateLicenseDto: {}): ", createOrUpdateLicenseDto);
        User currentUser = jwtService.getCurrentUser();
        Instant now = Instant.now();

        License license = this.licenseCustomMapper.toEntity(createOrUpdateLicenseDto);
        license.setIssuedByName(currentUser.getOrganizationName());
        license.setIssuedBy(currentUser);
        license.setIssuedDate(now);

        // thông tin người tạo \\
        license.setCreated(currentUser);
        license.setCreatedName(currentUser.getFullName());
        license.setCreatedDate(now);
        license.setModified(currentUser);
        license.setModifiedName(currentUser.getFullName());
        license.setModifiedDate(now);

        // các cờ đánh dấu \\
        license.setIsSendLicense(false);
        license.setIsEditLicense(false);
        license.setIsRetrieveLicense(false);

        // get text sở hữu loại giấy tờ mua bán
        if (license.getSoHuuLoaiGiayToMuaBan() == null) license.setSoHuuLoaiGiayToMuaBan(
            WebServiceImpl.getTextSoHuuLoaiGiayToMuaBan(license.getLoaiGiayToMuaBan())
        );

        this.licenseRepository.save(license);

        // gắn thông tin giấy phép cho hồ sơ
        Document document =
            this.documentRepository.findById(createOrUpdateLicenseDto.getDocument().getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST + ": " + Document.class.getName()
                        )
                );
        document.setLicense(license);
        this.documentRepository.save(document);

        // thông tin của khẩu \\
        if (createOrUpdateLicenseDto.getBorderGateLists() != null && !createOrUpdateLicenseDto.getBorderGateLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseBorderGate> licenseBorderGateList = createOrUpdateLicenseDto
                .getBorderGateLists()
                .stream()
                .map(licenseBorderGateDto -> {
                    LicenseBorderGate licenseBorderGate = this.licenseBorderGateMapper.toEntity(licenseBorderGateDto);
                    licenseBorderGate.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseBorderGate.setLicenses(license);
                    licenseBorderGate.setId(null);
                    return licenseBorderGate;
                })
                .collect(Collectors.toList());
            this.licenseBorderGateRepository.saveAll(licenseBorderGateList);
        }

        // thông tin tiền chất \\
        if (createOrUpdateLicenseDto.getDrugPrecursorLists() != null && !createOrUpdateLicenseDto.getDrugPrecursorLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseDrugPrecursor> drugPrecursorList = createOrUpdateLicenseDto
                .getDrugPrecursorLists()
                .stream()
                .map(ele -> {
                    LicenseDrugPrecursor licenseDrugPrecursor = this.licenseDrugPrecursorMapper.toEntity(ele);
                    licenseDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseDrugPrecursor.setLicense(license);
                    licenseDrugPrecursor.setId(null);
                    return licenseDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.licenseDrugPrecursorRepository.saveAll(drugPrecursorList);
        }

        return this.licenseMapper.toDto(license);
    }

    @Transactional
    @Override
    public LicenseDTO update(CreateOrUpdateLicenseDto createOrUpdateLicenseDto) {
        log.debug("update(createOrUpdateLicenseDto: {}): ", createOrUpdateLicenseDto);

        // lấy thông tin cũ trong DB để ghi lịch sử
        License oldLicense =
            this.licenseRepository.findById(createOrUpdateLicenseDto.getId()).orElseThrow(
                    () ->
                        new RuntimeException(
                            AppConstant.ResponseConstant.MessageConstant.ErrorMessage.DID_NOT_EXIST + " " + License.class.getName()
                        )
                );
        List<LicenseDrugPrecursorDTO> oldLicenseDrugPrecursor =
            this.licenseDrugPrecursorMapper.toDto(this.licenseDrugPrecursorRepository.findAllByLicense_Id(oldLicense.getId()));
        List<LicenseBorderGateDTO> oldLicenseBorderGate =
            this.licenseBorderGateMapper.toDto(this.licenseBorderGateRepository.findAllByLicenses_Id(oldLicense.getId()));
        CreateOrUpdateLicenseDto oldLicenseFullData = this.licenseCustomMapper.toDto(oldLicense);
        oldLicenseFullData.setBorderGateLists(
            oldLicenseBorderGate.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );
        oldLicenseFullData.setDrugPrecursorLists(
            oldLicenseDrugPrecursor.stream().sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList())
        );

        String oldInfo = "{}";
        try {
            oldInfo = this.objectMapper.writeValueAsString(oldLicenseFullData);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        String newInfo = "{}";
        try {
            newInfo = this.objectMapper.writeValueAsString(createOrUpdateLicenseDto);
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        LicenseHistory licenseHistory = new LicenseHistory();
        licenseHistory.setOldInfo(oldInfo);
        licenseHistory.setNewInfo(newInfo);
        licenseHistory.setLicense(oldLicense);
        licenseHistory.setAction("Điều Chỉnh Giấy Phép");
        licenseHistory.setTitle("Điều Chỉnh Giấy Phép");
        // todo code compare
        licenseHistory.setChangeInfo(this.diffLicense(createOrUpdateLicenseDto, oldLicenseFullData).toString());
        // end todo code compare
        licenseHistory.setActionTime(Instant.now());
        licenseHistory.setContent(createOrUpdateLicenseDto.getReasonEdit());

        this.licenseHistoryRepository.save(licenseHistory);

        // cập nhật dữ liệu mới \\
        License license = this.licenseCustomMapper.toEntity(createOrUpdateLicenseDto);
        User currentUser = jwtService.getCurrentUser();
        license.setIssuedByName(currentUser.getOrganizationName());
        license.setIssuedBy(currentUser);
        license.setIssuedDate(Instant.now());
        // get text sở hữu loại giấy tờ mua bán
        if (license.getSoHuuLoaiGiayToMuaBan() == null) license.setSoHuuLoaiGiayToMuaBan(
            WebServiceImpl.getTextSoHuuLoaiGiayToMuaBan(license.getLoaiGiayToMuaBan())
        );
        // lấy lại thông tin idInFileService
        license.setIdInFileServer(oldLicense.getIdInFileServer());
        // bỏ thông tin cửa khẩu và tiền chất trên giấy phép để lưu riêng
        license.setBorderGateLists(new HashSet<>());
        license.setDrugPrecursorLists(new HashSet<>());
        // lấy lại các cờ đánh dấu
        license.setIsSendLicense(oldLicense.getIsSendLicense());
        license.setIsEditLicense(oldLicense.getIsEditLicense());
        license.setIsRetrieveLicense(oldLicense.getIsRetrieveLicense());
        this.licenseRepository.save(license);

        // thông tin của khẩu \\
        // xóa thông tin của khẩu cũ \\
        if (!oldLicenseDrugPrecursor.isEmpty()) {
            this.licenseBorderGateRepository.deleteAllById(
                    oldLicenseBorderGate.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getBorderGateLists() != null && !createOrUpdateLicenseDto.getBorderGateLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseBorderGate> licenseBorderGateList = createOrUpdateLicenseDto
                .getBorderGateLists()
                .stream()
                .map(licenseBorderGateDto -> {
                    LicenseBorderGate licenseBorderGate = this.licenseBorderGateMapper.toEntity(licenseBorderGateDto);
                    licenseBorderGate.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseBorderGate.setLicenses(license);
                    licenseBorderGate.setId(null);
                    return licenseBorderGate;
                })
                .collect(Collectors.toList());
            this.licenseBorderGateRepository.saveAll(licenseBorderGateList);
        }

        // thông tin tiền chất \\
        // xóa thông tin tiền chất cũ \\
        if (!oldLicenseDrugPrecursor.isEmpty()) {
            this.licenseDrugPrecursorRepository.deleteAllById(
                    oldLicenseDrugPrecursor.stream().map(ele -> ele.getId()).collect(Collectors.toSet())
                );
        }
        if (createOrUpdateLicenseDto.getDrugPrecursorLists() != null && !createOrUpdateLicenseDto.getDrugPrecursorLists().isEmpty()) {
            AtomicInteger sttAtomic = new AtomicInteger(1);
            List<LicenseDrugPrecursor> drugPrecursorList = createOrUpdateLicenseDto
                .getDrugPrecursorLists()
                .stream()
                .map(ele -> {
                    LicenseDrugPrecursor licenseDrugPrecursor = this.licenseDrugPrecursorMapper.toEntity(ele);
                    licenseDrugPrecursor.setStt(sttAtomic.get());
                    sttAtomic.set(sttAtomic.get() + 1);
                    licenseDrugPrecursor.setLicense(license);
                    licenseDrugPrecursor.setId(null);
                    return licenseDrugPrecursor;
                })
                .collect(Collectors.toList());
            this.licenseDrugPrecursorRepository.saveAll(drugPrecursorList);
        }

        return this.licenseMapper.toDto(license);
    }

    @Override
    @Transactional(readOnly = true)
    public LicenseDTO getCurrentLicenseOfDocument(UUID documentId) {
        log.debug("getCurrentLicenseOfDocument(documentId: {}): ", documentId);
        LicenseDTO licenseDTO = null;
        List<License> listLicenseOfDocument =
            this.licenseRepository.findAllByDocument_Id(documentId)
                .stream()
                .sorted((e1, e2) -> e2.getIssuedDate().compareTo(e1.getIssuedDate()))
                .collect(Collectors.toList());
        if (listLicenseOfDocument != null && !listLicenseOfDocument.isEmpty()) {
            licenseDTO = this.licenseMapper.toDto(listLicenseOfDocument.get(0));
        }
        return licenseDTO;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateLicenseCommitNow(License license) {
        this.transactionTemplateUtil.executeCommitNow(() -> {
                this.licenseRepository.save(license);
                return true;
            });
    }

    @Override
    @Transactional(readOnly = true)
    public LicenseCustomResponseDto getCurrentLicenseOfDocumentFullField(UUID documentId) {
        log.debug("getCurrentLicenseOfDocumentFullField(documentId: {}): ", documentId);
        LicenseCustomResponseDto licenseCustomResponseDto = null;
        License license = this.licenseRepository.findByDocument_Id(documentId).orElse(null);
        if (license != null) {
            licenseCustomResponseDto = this.licenseCustomResponseMapper.toDto(license);

            // map dữ liệu cửa khẩu trên giấy phép
            licenseCustomResponseDto.setBorderGateLists(
                this.licenseBorderGateMapper.toDto(
                        license.getBorderGateLists().stream().sorted((e1, e2) -> e1.getStt() - e2.getStt()).collect(Collectors.toList())
                    )
            );
            // map dữ liệu tiền chất trên tiền chất
            licenseCustomResponseDto.setDrugPrecursorLists(
                this.licenseDrugPrecursorMapper.toDto(
                        license.getDrugPrecursorLists().stream().sorted((e1, e2) -> e1.getStt() - e2.getStt()).collect(Collectors.toList())
                    )
            );
        }
        return licenseCustomResponseDto;
    }

    private final String LICENSE_EXPORT_NUMBER_FORMAT = "${STT}/TCCN${YYYY} /GPXK-HC";
    private final String LICENSE_IMPORT_NUMBER_FORMAT = "${STT}/TCCN${YYYY} /GPNK-HC";

    /**
     * Generate thông tin giấy phép từ: document
     *
     * @param document : thông tin hồ sơ
     */
    @Transactional
    @Override
    public void generateLicense(Document document) {
        // chỉ generate giấy phép nếu đã tiếp nhận hồ sơ
        // chưa có chuyên viên xử lý -> chưa tieếp nhận -> ko generate giấy phép
        if (document.getExpert() == null) return;

        CreateOrUpdateLicenseDto createOrUpdateLicenseDto = new CreateOrUpdateLicenseDto();

        if (document.getLicense() != null) createOrUpdateLicenseDto.setId(document.getLicense().getId());

        DocumentDTO documentDTO = new DocumentDTO();
        documentDTO.setId(document.getId());
        createOrUpdateLicenseDto.setDocument(documentDTO);

        // thông tin địa chỉ doanh nghiệp
        createOrUpdateLicenseDto.setAddress(document.getAddress());
        createOrUpdateLicenseDto.setProvinceCode(document.getProvinceCode());
        createOrUpdateLicenseDto.setDistrictCode(document.getDistrictCode());
        createOrUpdateLicenseDto.setWardCode(document.getWardCode());
        // taxCode doanh nghiệp
        createOrUpdateLicenseDto.setTaxCode(document.getTaxCode());

        DateTimeFormatter dateTimeFormatter = DateTimeUtil.getDateTimeFormatterFactory()
            .createDateTimeFormatter(DateTimeUtil.NGAYTHANGNAM_FORMATTER, DateTimeUtil.VIETNAM_TIMEZONE);
        //        createOrUpdateLicenseDto.setTransportationInfo("đảm bảo an toàn đi");
        createOrUpdateLicenseDto.setTransportationInfo("");
        createOrUpdateLicenseDto.setImExportStartDate(document.getImExportStartDate());
        createOrUpdateLicenseDto.setImExportEndDate(document.getImExportEndDate());
        createOrUpdateLicenseDto.setImExportNumberOfTimes(document.getImExportNumberOfTimes());
        if (createOrUpdateLicenseDto.getImExportNumberOfTimes() != null) {
            createOrUpdateLicenseDto.setImExportDateAndNumberOfTimes(
                String.format(
                    "từ ngày %s đến ngày %s với số lần là %s lần",
                    dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportStartDate()),
                    dateTimeFormatter.format(createOrUpdateLicenseDto.getImExportEndDate()),
                    createOrUpdateLicenseDto.getImExportNumberOfTimes()
                )
            );
        } else {
            createOrUpdateLicenseDto.setImExportDateAndNumberOfTimes("Theo yêu cầu của công ty");
        }
        createOrUpdateLicenseDto.setHinhThuc(document.getHinhThuc());
        createOrUpdateLicenseDto.setLoaiHoSo(document.getLoaiHoSo());
        createOrUpdateLicenseDto.setLoaiHinh(document.getLoaiHinh());
        //        createOrUpdateLicenseDto.getExpiryDate();
        createOrUpdateLicenseDto.setIssuedByName("Cục trưởng cục hóa chất");
        createOrUpdateLicenseDto.setGoverningBodyName("Cục Hóa Chất");

        //nếu đã có số giấy phép -> ko cần generate lại nữa (Th sửa)
        if (document.getLicense() != null && document.getLicense().getId() != null) {
            License oldLicense = this.licenseRepository.findById(document.getLicense().getId()).orElse(null);
            if (oldLicense != null) {
                createOrUpdateLicenseDto.setLicenseNumber(oldLicense.getLicenseNumber());
            }
        } else {
            if (HinhThucHoSoEnum.XuatKhau.equals(document.getHinhThuc())) {
                createOrUpdateLicenseDto.setLicenseNumber(
                    this.generateLicenseNumberUtil.generateLicenseNumber(document, this.LICENSE_EXPORT_NUMBER_FORMAT)
                );
            } else {
                createOrUpdateLicenseDto.setLicenseNumber(
                    this.generateLicenseNumberUtil.generateLicenseNumber(document, this.LICENSE_IMPORT_NUMBER_FORMAT)
                );
            }
        }
        createOrUpdateLicenseDto.setPurpose(document.getPurpose());
        createOrUpdateLicenseDto.setLoaiGiayToMuaBan(document.getLoaiGiayToMuaBan());
        createOrUpdateLicenseDto.setContractNumber(document.getContractNumber());
        createOrUpdateLicenseDto.setContractSignedDate(document.getContractSignedDate());
        createOrUpdateLicenseDto.setContractCompanyName(document.getCompanyName());

        createOrUpdateLicenseDto.setDrugPrecursorLists(
            document
                .getDrugPrecursorLists()
                .stream()
                .map(ele -> {
                    LicenseDrugPrecursorDTO licenseDrugPrecursorDTO = new LicenseDrugPrecursorDTO();
                    BeanUtils.copyProperties(ele, licenseDrugPrecursorDTO);
                    return licenseDrugPrecursorDTO;
                })
                .sorted((e1, e2) -> e1.getStt() - e2.getStt())
                .toList()
        );

        createOrUpdateLicenseDto.setBorderGateLists(
            document
                .getBorderGateLists()
                .stream()
                .map(ele -> {
                    LicenseBorderGateDTO licenseBorderGateDTO = new LicenseBorderGateDTO();
                    BeanUtils.copyProperties(ele, licenseBorderGateDTO);
                    return licenseBorderGateDTO;
                })
                .sorted((e1, e2) -> e1.getStt() - e2.getStt())
                .toList()
        );

        if (document.getLicense() == null && createOrUpdateLicenseDto.getId() == null) {
            // nếu document.getLicense() == null -> chưa có giấy phép  và id createOrUpdateLicenseDto.getId() là null -> là tạo mới
            this.create(createOrUpdateLicenseDto);
        } else if (document.getLicense() != null && document.getLicense().getId().equals(createOrUpdateLicenseDto.getId())) {
            // nếu document.getLicense() != null -> đã có giấy phép  và id createOrUpdateLicenseDto.getId() == document.getLicense().getId() -> là sửa giấy phép
            this.update(createOrUpdateLicenseDto);
        } else {
            // tham số license trong request không đúng
            throw new RuntimeException("License is not correct!");
        }
    }

    // utils \\

    private JSONObject createJSonObject(List<ObjectUtil.ObjectDiffResult> diffResults, JSONObject jsonObject) {
        if (jsonObject == null) {
            jsonObject = new JSONObject();
        }

        for (ObjectUtil.ObjectDiffResult diffResult : diffResults) {
            try {
                JSONObject fieldDiff = new JSONObject();
                fieldDiff.put("fieldName", diffResult.getFieldName());
                fieldDiff.put("newValue", diffResult.getNewValue());
                fieldDiff.put("oldValue", diffResult.getOldValue());

                jsonObject.put(diffResult.getFieldName(), fieldDiff);
            } catch (JSONException e) {
                log.error("Error creating JSON from difference result: " + e.getMessage(), e);
            }
        }
        return jsonObject;
    }

    private void mergeJson(JSONObject target, JSONObject source) {
        if (source == null || source.isEmpty()) {
            return;
        }
        for (String key : source.keySet()) {
            try {
                target.put(key, source.get(key)); // Gộp key-value từ source vào target
            } catch (JSONException e) {
                log.error("Lỗi khi gộp JSON: " + e.getMessage(), e);
            }
        }
    }

    //danh sách chứa tên các trường trong đối tượng CreateOrUpdateDocumentDto
    private final List<String> DOCUMENT_FIELDS_COMPARE = Arrays.asList(
        CreateOrUpdateDocumentDto.Fields.purpose,
        CreateOrUpdateDocumentDto.Fields.imExportStartDate,
        CreateOrUpdateDocumentDto.Fields.imExportEndDate,
        CreateOrUpdateDocumentDto.Fields.imExportNumberOfTimes
    );

    // danh sách trường dữ liệu cần so sánh trong License
    private final List<String> LICENSE_FIELDS_COMPARE = List.of(
        CreateOrUpdateLicenseDto.Fields.issuedByName,
        CreateOrUpdateLicenseDto.Fields.governingBodyName,
        CreateOrUpdateLicenseDto.Fields.signDate,
        CreateOrUpdateLicenseDto.Fields.signName,
        CreateOrUpdateLicenseDto.Fields.effectiveDate,
        CreateOrUpdateLicenseDto.Fields.expiryDate,
        CreateOrUpdateLicenseDto.Fields.licenseNumber,
        CreateOrUpdateLicenseDto.Fields.loaiHinh,
        CreateOrUpdateLicenseDto.Fields.purpose,
        CreateOrUpdateLicenseDto.Fields.transportationInfo,
        CreateOrUpdateLicenseDto.Fields.imExportStartDate,
        CreateOrUpdateLicenseDto.Fields.imExportEndDate,
        CreateOrUpdateLicenseDto.Fields.imExportNumberOfTimes,
        CreateOrUpdateLicenseDto.Fields.imExportDateAndNumberOfTimes,
        CreateOrUpdateLicenseDto.Fields.hinhThuc,
        CreateOrUpdateLicenseDto.Fields.loaiHoSo
    );
    // danh sách trường dữ liệu cần so sánh trong BorderDGate
    private final List<String> BORDERGATE_FIELDS_COMPARE = List.of(LicenseBorderGateDTO.Fields.name/*, LicenseBorderGateDTO.Fields.code*/);
    // danh sách trường dữ liệu cần so sánh trong DrugPrecursor
    private final List<String> DRUGPRECURSOR_FIELDS_COMPARE = List.of(
        LicenseDrugPrecursorDTO.Fields.casCode,
        LicenseDrugPrecursorDTO.Fields.hsCode,
        LicenseDrugPrecursorDTO.Fields.hsCodeMix,
        LicenseDrugPrecursorDTO.Fields.vietNameseName,
        LicenseDrugPrecursorDTO.Fields.englishName,
        LicenseDrugPrecursorDTO.Fields.iupacName,
        LicenseDrugPrecursorDTO.Fields.traceName,
        LicenseDrugPrecursorDTO.Fields.formulaChemical,
        LicenseDrugPrecursorDTO.Fields.concentration,
        LicenseDrugPrecursorDTO.Fields.stastus,
        LicenseDrugPrecursorDTO.Fields.quantity,
        LicenseDrugPrecursorDTO.Fields.quantityUnitName,
        LicenseDrugPrecursorDTO.Fields.quantityUnitCode,
        LicenseDrugPrecursorDTO.Fields.describe,
        LicenseDrugPrecursorDTO.Fields.originCountryName,
        LicenseDrugPrecursorDTO.Fields.originCountryCode
    );

    /**
     * Hàm thực hiện liệt kê các trường dữ liệu thay đổi giá trị trên giấy phép (License)
     *
     * @param newLicense : dữ liệu giấy phép mới
     * @param oldLicense : dữ liệu giấy phép cũ
     * @return : JSONObject với key là các trường dữ liệu có giá trị bị thay đổi
     */
    public JSONObject diffLicense(CreateOrUpdateLicenseDto newLicense, CreateOrUpdateLicenseDto oldLicense) {
        JSONObject result = new JSONObject();
        if (newLicense != oldLicense) {
            List<ObjectUtil.ObjectDiffResult> listDifferenceField =
                this.objectUtil.comparingObject(newLicense, oldLicense, LICENSE_FIELDS_COMPARE);
            result = this.createJSonObjectFromList(listDifferenceField, result);

            // so sánh thông tin cửa khẩu (LicenseBorderGateDto)
            List<List<ObjectUtil.ObjectDiffResult>> borderGateDifferenceFields =
                this.objectUtil.comparingArrayIncludeSameElement(
                        newLicense != null ? newLicense.getBorderGateLists() : null,
                        oldLicense != null ? oldLicense.getBorderGateLists() : null,
                        BORDERGATE_FIELDS_COMPARE
                    );
            if (borderGateDifferenceFields != null && !borderGateDifferenceFields.isEmpty()) {
                try {
                    JSONArray jsonArray = new JSONArray();
                    for (List<ObjectUtil.ObjectDiffResult> borderGateDiff : borderGateDifferenceFields) {
                        JSONObject borderGateDiffJSONObject = this.createJSonObjectFromList(borderGateDiff, null);
                        jsonArray.put(borderGateDiffJSONObject);
                    }
                    result.put(CreateOrUpdateLicenseDto.Fields.borderGateLists, jsonArray);
                } catch (Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
            }

            // so sánh thông tin tiền chất (LicenseDrugPrecursorDto)
            List<List<ObjectUtil.ObjectDiffResult>> drugPrecursorDifferenceFields = null;
            try {
                drugPrecursorDifferenceFields = this.objectUtil.comparingArrayWithFieldSTTIncludeSameFieldData(
                        LicenseDrugPrecursorDTO.class,
                        newLicense != null ? newLicense.getDrugPrecursorLists() : null,
                        oldLicense != null ? oldLicense.getDrugPrecursorLists() : null,
                        DRUGPRECURSOR_FIELDS_COMPARE
                    );
            } catch (NoSuchFieldException e) {
                throw new RuntimeException(e);
            }

            if (drugPrecursorDifferenceFields != null && !drugPrecursorDifferenceFields.isEmpty()) {
                try {
                    JSONArray jsonArray = new JSONArray();
                    for (List<ObjectUtil.ObjectDiffResult> drugPrecursorDiff : drugPrecursorDifferenceFields) {
                        JSONObject drugPrecursorDiffJSONObject = this.createJSonObjectFromList(drugPrecursorDiff, null);
                        jsonArray.put(drugPrecursorDiffJSONObject);
                    }
                    result.put(CreateOrUpdateLicenseDto.Fields.drugPrecursorLists, jsonArray);
                } catch (Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
            }
        }
        return result;
    }

    public JSONObject diffDocument(CreateOrUpdateDocumentDto newDocument, CreateOrUpdateDocumentDto oldDocument) {
        JSONObject result = new JSONObject();

        if (newDocument != oldDocument) {
            // So sánh các trường trong CreateOrUpdateDocumentDto
            List<ObjectUtil.ObjectDiffResult> listDifferenceField =
                this.objectUtil.comparingObject(newDocument, oldDocument, DOCUMENT_FIELDS_COMPARE);
            result = this.createJSonObjectFromList(listDifferenceField, result);

            // So sánh thông tin xe (DocumentVehicleDTO)
            List<List<ObjectUtil.ObjectDiffResult>> vehicleDifferenceFields =
                this.objectUtil.comparingArrayIncludeSameElement(
                        newDocument != null ? newDocument.getDocumentVehicleDTOList() : null,
                        oldDocument != null ? oldDocument.getDocumentVehicleDTOList() : null,
                        VEHICLE_FIELDS_COMPARE
                    );

            if (vehicleDifferenceFields != null && !vehicleDifferenceFields.isEmpty()) {
                try {
                    JSONArray jsonArray = new JSONArray();
                    for (List<ObjectUtil.ObjectDiffResult> vehicleDiff : vehicleDifferenceFields) {
                        JSONObject vehicleDiffJSONObject = this.createJSonObjectFromList(vehicleDiff, null);
                        jsonArray.put(vehicleDiffJSONObject);
                    }
                    result.put(CreateOrUpdateDocumentDto.Fields.documentVehicleDTOList, jsonArray);
                } catch (Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
            }
        }

        return result;
    }

    private final List<String> VEHICLE_FIELDS_COMPARE = List.of(
        DocumentVehicleDTO.Fields.name/*,
        DocumentVehicleDTO.Fields.code*/
    );

    private final List<String> CUSTOM_FORMALITY_FIELDS_COMPARE = List.of(
        DocumentVehicleDTO.Fields.name/*,
        DocumentVehicleDTO.Fields.code*/
    );

    /**
     * hàm thực hiện thêm field vào JSONObject có sẵn (nếu ko có thì tạo JSONObjet mới)
     *
     * @param fields      : danh sách trường cần thêm vào JSONObject
     * @param jsonObject: JSONObject có sẵn
     * @return : JSONObject sau khi thêm các trường dữ liệu cần thiết (nếu ko JSONObject có sẵn thì trả về JSONObject mới)
     */
    private JSONObject createJSonObjectFromList(List<ObjectUtil.ObjectDiffResult> fields, JSONObject jsonObject) {
        if (jsonObject == null) jsonObject = new JSONObject();
        boolean isEdit = false;
        if (fields != null && !fields.isEmpty()) {
            isEdit = true;
            for (ObjectUtil.ObjectDiffResult fieldDifference : fields) {
                try {
                    JSONObject fieldDifferenceJSONOBject = new JSONObject(fieldDifference);
                    jsonObject.put(fieldDifference.getFieldName(), fieldDifferenceJSONOBject);
                } catch (Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
            }
        }
        jsonObject.put("isEdit", isEdit);
        return jsonObject;
    }

    @Transactional
    public LicenseDTO licenseNewDataFindByDocument(UUID documentId) {
        RequestEditLicense requestEditLicense = requestEditLicenseRepository.findByDocumentIdAndChoXuLy(documentId);
        if (requestEditLicense == null) {
            throw new RuntimeException(" không tồn tại document với trạng thái chờ xử lí !");
        }
        CreateOrUpdateLicenseDto createOrUpdateLicenseDto;

        try {
            createOrUpdateLicenseDto = objectMapper.readValue(requestEditLicense.getDocDataEdit(), CreateOrUpdateLicenseDto.class);
        } catch (JsonProcessingException e) {
            log.error("Không thể chuyển đổi oldData thành CreateOrUpdateLicenseDto: " + e.getMessage(), e);
            throw new RuntimeException(
                "Không thể chuyển đổi oldData thành CreateOrUpdateLicenseDto cho Request EditLicense ID: " + requestEditLicense.getId(),
                e
            );
        }
        License license = licenseCustomMapper.toEntity(createOrUpdateLicenseDto);
        return this.licenseMapper.toDto(license);
    }

    @Transactional(readOnly = true)
    public String changeInfo(UUID documentId) {
        JSONObject result = new JSONObject();

        // Xử lý License
        RequestEditLicense requestEditLicense = requestEditLicenseRepository.findByDocumentIdAndChoXuLy(documentId);
        if (requestEditLicense != null) {
            CreateOrUpdateLicenseDto newLicenseFullData;
            CreateOrUpdateLicenseDto oldLicenseFullData;

            try {
                newLicenseFullData = objectMapper.readValue(requestEditLicense.getDocDataEdit(), CreateOrUpdateLicenseDto.class);
                oldLicenseFullData = objectMapper.readValue(requestEditLicense.getDocData(), CreateOrUpdateLicenseDto.class);

                log.debug("Dữ liệu License cũ: {}", oldLicenseFullData);
                log.debug("Dữ liệu License mới: {}", newLicenseFullData);

                JSONObject licenseDiff = this.diffLicense(newLicenseFullData, oldLicenseFullData);
                result = mergeJsonObjects(result, licenseDiff);
            } catch (JsonProcessingException e) {
                log.error("Không thể chuyển đổi dữ liệu License: " + e.getMessage(), e);
                throw new RuntimeException(
                    "Không thể chuyển đổi dữ liệu License cho Request EditLicense ID: " + requestEditLicense.getId(),
                    e
                );
            }
        } else {
            log.warn("Không tồn tại license với trạng thái chờ xử lý cho documentId: " + documentId);
        }

        // Xử lý Document
        if (requestEditLicense != null) {
            CreateOrUpdateDocumentDto newDocumentFullData;
            CreateOrUpdateDocumentDto oldDocumentFullData;

            try {
                newDocumentFullData = objectMapper.readValue(requestEditLicense.getDocumentDataEdit(), CreateOrUpdateDocumentDto.class);
                oldDocumentFullData = objectMapper.readValue(requestEditLicense.getDocumentData(), CreateOrUpdateDocumentDto.class);

                log.debug("Dữ liệu Document cũ: {}", oldDocumentFullData);
                log.debug("Dữ liệu Document mới: {}", newDocumentFullData);

                JSONObject documentDiff = this.diffDocument(newDocumentFullData, oldDocumentFullData);
                result = mergeJsonObjects(result, documentDiff);
            } catch (JsonProcessingException e) {
                log.error("Không thể chuyển đổi dữ liệu Document: " + e.getMessage(), e);
                throw new RuntimeException(
                    "Không thể chuyển đổi dữ liệu Document cho Request EditDocument ID: " + requestEditLicense.getId(),
                    e
                );
            }
        } else {
            log.warn("Không tồn tại document với trạng thái chờ xử lý cho documentId: " + documentId);
        }

        if (result.length() > 0) {
            return result.toString();
        } else {
            return "{}";
        }
    }

    // Phương thức gộp các đối tượng JSON
    private JSONObject mergeJsonObjects(JSONObject target, JSONObject source) {
        for (String key : source.keySet()) {
            target.put(key, source.get(key));
        }
        return target;
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto getPdfFileOfLicense(UUID licenseId, boolean isView) throws FileNotFoundException, Docx4JException {
        log.debug("getPdfFileOfLicense(licenseId: {}): ", licenseId);

        License license = licenseRepository
            .findById(licenseId)
            .orElseThrow(
                () -> new RuntimeException("License " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
            );

        if (isView) {
            return getPdfForViewing(license, isView);
        } else {
            return getPdfForDownload(license, isView);
        }
    }

    @Override
    @Transactional
    public String getPdfFileOfDocuments(List<UUID> documentIds) {
        List<License> licenses = getLicenses(documentIds);

        licenses = licenses.stream().sorted(Comparator.comparing(License::getIssuedDate)).collect(Collectors.toList());

        List<UUID> idInFileServer = getIdInFileServerFromLicenses(licenses);

        String response = callApiUtil.createRestTemplateDownloadFile(
            BASE_URL_FILE_SERVICE + FileServerUtil.POST_COMBINED_FILE_API,
            idInFileServer,
            HttpMethod.POST,
            null,
            String.class
        );

        if (response != null && !response.isEmpty()) {
            List<Document> documents = documentRepository.findAllById(documentIds);
            documents.forEach(document -> {
                document.setIsSendGPC04(true);
            });

            documentRepository.saveAll(documents);
        }

        return response;
    }

    @Override
    public String getExportWordOfDocuments(List<UUID> documentIds) {
        List<License> licenses = getLicenses(documentIds);

        licenses = licenses.stream().sorted(Comparator.comparing(License::getIssuedDate)).collect(Collectors.toList());

        List<UUID> idInFileServer = getIdInFileServerFromLicenses(licenses);

        String response = callApiUtil.createRestTemplateDownloadFile(
            BASE_URL_FILE_SERVICE + FileServerUtil.POST_DOWLOAD_COMBINED_FILE_WORD_API,
            idInFileServer,
            HttpMethod.POST,
            null,
            String.class
        );

        if (response != null && !response.isEmpty()) {
            List<Document> documents = documentRepository.findAllById(documentIds);
            documents.forEach(document -> {
                document.setIsSendGPC04(true);
            });

            documentRepository.saveAll(documents);
        }

        return response;
    }

    @Override
    @Transactional
    public String getExportWordBCAOfDocuments(LocalDate startDate, LocalDate endDate, UUID userId, List<UUID> documentIds) {
        User user = userRepository
            .findById(userId)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        String textRank = null;
        String quyenHanKy = null;

        if (user.getRank() != null) {
            String textRankSignOfUser = user.getRank().getTextRankSign();
            String textDeligateSign = user.getRank().getTextDeligateSign();

            textRank = (textRankSignOfUser != null) ? textRankSignOfUser : Strings.EMPTY;
            quyenHanKy = (textDeligateSign != null) ? textDeligateSign : Strings.EMPTY;
        }

        String documentNumber = generateDocumentNumber(String.valueOf(GenerateNumberEnum.SendBCA));

        AddDataRequest request = new AddDataRequest();
        List<Document> documents = documentRepository
            .findAllById(documentIds)
            .stream()
            .sorted((e1, e2) -> {
                int compareDate = e1
                    .getIssuedDate()
                    .truncatedTo(ChronoUnit.DAYS)
                    .compareTo(e2.getIssuedDate().truncatedTo(ChronoUnit.DAYS));
                if (compareDate != 0) return compareDate;
                return e1.getLicensedNumber().compareToIgnoreCase(e2.getLicensedNumber());
            })
            .toList();

        String day1 = String.format("%02d", startDate.getDayOfMonth());
        String month1 = String.format("%02d", startDate.getMonthValue());
        String year1 = String.valueOf(startDate.getYear());

        String day2 = String.format("%02d", endDate.getDayOfMonth());
        String month2 = String.format("%02d", endDate.getMonthValue());
        String year2 = String.valueOf(endDate.getYear());

        String[][] data1 = new String[documents.size()][4];
        String[][] data2 = new String[documents.size()][4];

        int indexData1 = 0;
        int indexData2 = 0;

        int sttNhapKhau = 1;
        int sttXuatKhau = 1;

        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);

            if (HinhThucHoSoEnum.NhapKhau.equals(doc.getHinhThuc())) {
                data1[indexData1] = new String[4];
                data1[indexData1][0] = String.valueOf(sttNhapKhau++);
                data1[indexData1][1] = doc.getCompanyName();
                data1[indexData1][2] = doc.getLicensedNumber();
                Instant issuedDate = doc.getIssuedDate();
                String formattedDate = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault()).format(issuedDate);
                data1[indexData1][3] = formattedDate;
                indexData1++;
            } else if (HinhThucHoSoEnum.XuatKhau.equals(doc.getHinhThuc())) {
                data2[indexData2] = new String[4];
                data2[indexData2][0] = String.valueOf(sttXuatKhau++);
                data2[indexData2][1] = doc.getCompanyName();
                data2[indexData2][2] = doc.getLicensedNumber();
                Instant issuedDate = doc.getIssuedDate();
                String formattedDate = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault()).format(issuedDate);
                data2[indexData2][3] = formattedDate;
                indexData2++;
            }
        }

        data1 = Arrays.copyOf(data1, indexData1);
        data2 = Arrays.copyOf(data2, indexData2);

        request.setData1(data1);
        request.setData2(data2);
        request.setDay1(day1);
        request.setMonth1(month1);
        request.setYear1(year1);
        request.setDay2(day2);
        request.setMonth2(month2);
        request.setYear2(year2);
        request.setDocumentNumber(documentNumber);
        request.setQuyenHanKy(quyenHanKy);
        request.setTextRank(textRank);
        request.setUserKy(user.getFullName());

        String response = callApiUtil.createRestTemplateDownloadFile(
            BASE_URL_FILE_SERVICE + FileServerUtil.POST_DOWLOAD_COMBINED_FILE_WORD_BCA_API,
            request,
            HttpMethod.POST,
            null,
            String.class
        );

        if (response != null && !response.isEmpty()) {
            documents.forEach(document -> {
                document.setIsSendGPC04(true);
            });

            documentRepository.saveAll(documents);
        }

        return response;
    }

    // Tạo số tài liệu mới
    private String generateDocumentNumber(String documentTypeCode) {
        return generateNumberSendBCAUtil.getNextNumber(documentTypeCode);
    }

    @Override
    public String getExportPdfOfDocuments(List<UUID> documentIds) {
        List<License> licenses = getLicenses(documentIds);

        List<UUID> idInFileServer = getIdInFileServerFromLicenses(licenses);

        String response = callApiUtil.createRestTemplateDownloadFile(
            BASE_URL_FILE_SERVICE + FileServerUtil.POST_DOWLOAD_COMBINED_FILE_PDF_API,
            idInFileServer,
            HttpMethod.POST,
            null,
            String.class
        );

        if (response != null && !response.isEmpty()) {
            List<Document> documents = documentRepository.findAllById(documentIds);
            documents.forEach(document -> {
                document.setIsSendGPC04(true);
            });

            documentRepository.saveAll(documents);
        }

        return response;
    }

    public List<License> getLicenses(List<UUID> documentIds) {
        return licenseRepository.findByDocument_IdIn(documentIds);
    }

    public List<UUID> getIdInFileServerFromLicenses(List<License> licenses) {
        return licenses.stream().map(License::getIdInFileServer).collect(Collectors.toList());
    }

    @Transactional
    public FileCustomDto getPdfForViewing(License license, boolean isView) throws FileNotFoundException, Docx4JException {
        if (license.getIdInFileServer() == null) {
            return generatePdfFromTemplate(license.getId(), isView);
        } else {
            return downloadPdfFromFileServer(license);
        }
    }

    @Transactional
    public FileCustomDto getPdfForDownload(License license, boolean isView) throws FileNotFoundException, Docx4JException {
        Document document = documentRepository
            .findByLicense_Id(license.getId())
            .orElseThrow(
                () -> new RuntimeException("Document " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
            );

        DocumentContent documentContent = documentContentRepository.findByDocument_Id(document.getId());

        if (documentContent == null || documentContent.getBase64Content() == null) {
            if (license.getIdInFileServer() == null) {
                return generatePdfFromTemplate(license.getId(), isView);
            } else {
                return downloadPdfFromFileServer(license);
            }
        } else {
            return FileCustomDto.builder()
                .fileName(license.getLicenseFileName())
                .bytes(Base64.getDecoder().decode(documentContent.getBase64Content()))
                .build();
        }
    }

    @Transactional
    public FileCustomDto generatePdfFromTemplate(UUID licenseId, boolean isView) throws FileNotFoundException, Docx4JException {
        long currentMilliTime = System.currentTimeMillis();
        String tempFolderPath = (TEMP_FOLDER_PATH + currentMilliTime + PATH_SEPARATOR).replace("//", PATH_SEPARATOR);
        File folderTemp = new File(tempFolderPath);
        if (!folderTemp.exists()) folderTemp.mkdirs();

        File fileDocxLicense = null;
        try {
            String fileDocxLicenseName = folderTemp.getAbsolutePath() + PATH_SEPARATOR + currentMilliTime + WordUtil.DOCX_FILE_EXTENSION;
            fileDocxLicense = wordCustomService.fillDataLicenseToTemplate(fileDocxLicenseName, licenseId, isView);
            return FileCustomDto.builder()
                .fileName("Giay_Phep" + PdfUtil.PDF_FILE_EXTENSION)
                .bytes(pdfUtil.convertDocxToPdf(fileDocxLicenseName))
                .build();
        } finally {
            if (fileDocxLicense != null && fileDocxLicense.exists()) fileDocxLicense.delete();
            try {
                FileUtils.deleteDirectory(folderTemp);
            } catch (IOException e) {}
        }
    }

    @Transactional
    public FileCustomDto downloadPdfFromFileServer(License license) {
        Map<String, Object> requestParam = new HashMap<>();
        requestParam.put("id", license.getIdInFileServer().toString());
        ByteArrayResource response = callApiUtil.createRestTemplateDownloadFile(
            BASE_URL_FILE_SERVICE + FileServerUtil.GET_FILE_API,
            null,
            HttpMethod.GET,
            requestParam,
            ByteArrayResource.class
        );
        return FileCustomDto.builder().fileName(license.getLicenseFileName()).bytes(response.getByteArray()).build();
    }

    @Override
    @Transactional
    public FileCustomDto getPdfFileOfEditDocument(UUID documentId, boolean isView) throws FileNotFoundException, Docx4JException {
        log.debug("getPdfFileOfLicenseEdit(documentId: {}): ", documentId);

        User user = getCurrentUser();
        RequestEditLicense requestEditLicense = getRequestEditLicense(documentId);

        if (isView) {
            return handleViewRequest(requestEditLicense, user);
        } else {
            return handleDownloadRequest(documentId, requestEditLicense, user);
        }
    }

    // DuowngTora

    /**
     * hàm thực hiện tạo thông tin file ký từ dữ liệu trong sửa trong yêu cầu điều chỉnh giáy phép (dữ liệu document và dữ liệu trong license kết hợp với dữ liệu sửa trong requestEditLicense)
     * @param documentId    : id document cần lấy thông tin file ký
     * @param isView        : mode view hay là ký (view thì ko cần thông tin người ký và hạn)
     * @return              : dữ liệu và thông tin(số lượng trang, kích thước trang) pdf file trong FileCustomDto
     */
    @Override
    @Transactional(readOnly = true)
    public FileCustomDto getPdfFileOfEditDocumentWithNewData(UUID documentId, boolean isView)
        throws FileNotFoundException, Docx4JException {
        log.debug("getPdfFileOfEditDocumentWithNewData(documentId: {}, isView: {}): ", documentId, isView);

        User user = getCurrentUser();
        RequestEditLicense requestEditLicense = getRequestEditLicense(documentId);
        License licenseEdit = new License();
        Document documentCopy = new Document();
        try {
            // lấy dữ liệu giấy phép từ trong requestEditLicense
            CreateOrUpdateLicenseDto createOrUpdateLicenseDto = objectMapper.readValue(
                requestEditLicense.getDocDataEdit(),
                CreateOrUpdateLicenseDto.class
            );
            licenseEdit = licenseCustomMapper.toEntityFullData(createOrUpdateLicenseDto);
            // sắp xếp lại stt cho hàng hóa \\
            if (licenseEdit.getDrugPrecursorLists() != null && !licenseEdit.getDrugPrecursorLists().isEmpty()) {
                List<LicenseDrugPrecursor> licenseDrugPrecursors = licenseEdit
                    .getDrugPrecursorLists()
                    .stream()
                    .sorted((e1, e2) -> {
                        int stt1 = e1.getStt() != null ? e1.getStt() : 0;
                        int stt2 = e2.getStt() != null ? e2.getStt() : 0;
                        return stt1 - stt2;
                    })
                    .toList();
                AtomicInteger stt = new AtomicInteger(1);
                licenseDrugPrecursors.forEach(ele -> {
                    ele.setStt(stt.getAndIncrement());
                });
                licenseEdit.setDrugPrecursorLists(new HashSet<>(licenseDrugPrecursors));
            }

            // lấy dữ liệu hồ sơ từ hồ sơ trong DB và dữ liệu từ trong requestEditLicense
            Document document =
                this.documentRepository.findById(documentId).orElseThrow(
                        () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                    );
            BeanUtils.copyProperties(document, documentCopy);
            CreateOrUpdateDocumentDto createOrUpdateDocumentDto = objectMapper.readValue(
                requestEditLicense.getDocumentDataEdit(),
                CreateOrUpdateDocumentDto.class
            );
            BeanUtils.copyProperties(createOrUpdateDocumentDto, documentCopy);
            // sắp xếp lại stt cho hàng hóa \\
            if (documentCopy.getDrugPrecursorLists() != null && !documentCopy.getDrugPrecursorLists().isEmpty()) {
                List<DocumentDrugPrecursor> documentDrugPrecursors = documentCopy
                    .getDrugPrecursorLists()
                    .stream()
                    .sorted((e1, e2) -> {
                        int stt1 = e1.getStt() != null ? e1.getStt() : 0;
                        int stt2 = e2.getStt() != null ? e2.getStt() : 0;
                        return stt1 - stt2;
                    })
                    .toList();
                documentCopy.setDrugPrecursorLists(new HashSet<>(documentDrugPrecursors));
            }
        } catch (JsonProcessingException ex) {
            log.error(ex.getMessage(), ex);
        }
        if (isView) {
            return createPdfFile(licenseEdit, documentCopy, user, true);
        } else {
            return createPdfFile(licenseEdit, documentCopy, user, false);
        }
    }

    @Transactional
    public User getCurrentUser() {
        return userRepository
            .findById(jwtService.getCurrentUser().getId())
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
    }

    @Transactional
    public RequestEditLicense getRequestEditLicense(UUID documentId) {
        RequestEditLicense requestEditLicense = requestEditLicenseRepository.findByDocumentIdAndChoXuLy(documentId);
        if (requestEditLicense == null) {
            throw new RuntimeException("Request Edit License " + AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND);
        }
        return requestEditLicense;
    }

    @Transactional(readOnly = true)
    public FileCustomDto handleViewRequest(RequestEditLicense requestEditLicense, User user) {
        try {
            CreateOrUpdateLicenseDto createOrUpdateLicenseDto = objectMapper.readValue(
                requestEditLicense.getDocDataEdit(),
                CreateOrUpdateLicenseDto.class
            );
            License license = licenseCustomMapper.toEntityFullData(createOrUpdateLicenseDto);
            return createPdfFile(license, user, true);
        } catch (JsonProcessingException | FileNotFoundException | Docx4JException e) {
            log.error("Không thể chuyển đổi docDataEdit thành CreateOrUpdateLicenseDto: " + e.getMessage(), e);
            throw new RuntimeException(
                "Không thể chuyển đổi oldData thành CreateOrUpdateLicenseDto cho Request EditLicense ID: " + requestEditLicense.getId(),
                e
            );
        }
    }

    @Transactional(readOnly = true)
    public FileCustomDto handleDownloadRequest(UUID documentId, RequestEditLicense requestEditLicense, User user)
        throws FileNotFoundException, Docx4JException {
        License license = licenseRepository.findByDocument_Id(documentId).orElse(null);
        DocumentContent documentContent = documentContentRepository.findByDocument_Id(documentId);

        if (documentContent == null || documentContent.getBase64Content() == null) {
            try {
                CreateOrUpdateLicenseDto createOrUpdateLicenseDto = objectMapper.readValue(
                    requestEditLicense.getDocDataEdit(),
                    CreateOrUpdateLicenseDto.class
                );
                License licenseEdit = licenseCustomMapper.toEntityFullData(createOrUpdateLicenseDto);
                return createPdfFile(licenseEdit, user, false);
            } catch (JsonProcessingException e) {
                log.error("Không thể chuyển đổi docDataEdit thành CreateOrUpdateLicenseDto: " + e.getMessage(), e);
                throw new RuntimeException(
                    "Không thể chuyển đổi oldData thành CreateOrUpdateLicenseDto cho Request EditLicense ID: " + requestEditLicense.getId(),
                    e
                );
            }
        } else {
            return FileCustomDto.builder()
                .fileName(license.getLicenseFileName())
                .bytes(Base64.getDecoder().decode(documentContent.getBase64Content()))
                .build();
        }
    }

    @Override
    @Transactional
    public FileCustomDto createPdfFile(License license, User user, boolean isView) throws FileNotFoundException, Docx4JException {
        long currentMilliTime = System.currentTimeMillis();
        String tempFolderPath = (TEMP_FOLDER_PATH + currentMilliTime + PATH_SEPARATOR).replace("//", PATH_SEPARATOR);
        File folderTemp = new File(tempFolderPath);
        if (!folderTemp.exists()) folderTemp.mkdirs();
        File fileDocxLicense = null;
        try {
            String fileDocxLicenseName = folderTemp.getAbsolutePath() + PATH_SEPARATOR + currentMilliTime + WordUtil.DOCX_FILE_EXTENSION;
            fileDocxLicense = this.wordCustomService.fillDataLicenseToTemplate(fileDocxLicenseName, license, user, isView);
            return FileCustomDto.builder()
                .fileName("Giay_Phep" + PdfUtil.PDF_FILE_EXTENSION)
                .bytes(this.pdfUtil.convertDocxToPdf(fileDocxLicenseName))
                .build();
        } finally {
            try {
                if (fileDocxLicense != null && fileDocxLicense.exists()) fileDocxLicense.delete();
                FileUtils.deleteDirectory(folderTemp);
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
            }
        }
    }

    @Override
    @Transactional
    public FileCustomDto createPdfFile(License license, Document document, User user, boolean isView)
        throws FileNotFoundException, Docx4JException {
        long currentMilliTime = System.currentTimeMillis();
        String tempFolderPath = (TEMP_FOLDER_PATH + currentMilliTime + PATH_SEPARATOR).replace("//", PATH_SEPARATOR);
        File folderTemp = new File(tempFolderPath);
        if (!folderTemp.exists()) folderTemp.mkdirs();
        File fileDocxLicense = null;
        try {
            String fileDocxLicenseName = folderTemp.getAbsolutePath() + PATH_SEPARATOR + currentMilliTime + WordUtil.DOCX_FILE_EXTENSION;
            fileDocxLicense = this.wordCustomService.fillDataLicenseToTemplate(fileDocxLicenseName, license, document, user, isView);
            return FileCustomDto.builder()
                .fileName("Giay_Phep" + PdfUtil.PDF_FILE_EXTENSION)
                .bytes(this.pdfUtil.convertDocxToPdf(fileDocxLicenseName))
                .build();
        } finally {
            try {
                if (fileDocxLicense != null && fileDocxLicense.exists()) fileDocxLicense.delete();
                FileUtils.deleteDirectory(folderTemp);
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
            }
        }
    }

    @Override
    @Transactional
    public Map<UUID, PdfFileInfoDto> getPdfFileByDocuments(Set<UUID> documentIds) throws ExecutionException, InterruptedException {
        log.debug("getPdfFileByDocuments(documentIds: {}): ", documentIds);

        ExecutorService executorService = new DelegatingSecurityContextExecutorService(Executors.newFixedThreadPool(THREAD_POOL));

        try {
            List<CompletableFuture<Map.Entry<UUID, PdfFileInfoDto>>> listCompletableFuturePdfFile = documentIds
                .stream()
                .<CompletableFuture<Map.Entry<UUID, PdfFileInfoDto>>>map(documentId ->
                    CompletableFuture.supplyAsync(
                        () -> {
                            License license = this.licenseRepository.findByDocument_Id(documentId).orElse(null);
                            DocumentContent documentContent = this.documentContentRepository.findByDocument_Id(documentId);

                            if (license == null) {
                                return null;
                            } else {
                                if (documentContent == null || documentContent.getBase64Content() == null) {
                                    try {
                                        FileCustomDto fileCustomDto = this.getPdfFileOfLicense(license.getId(), false);
                                        byte[] filePdfContent = fileCustomDto.getBytes();
                                        String base64Content = Base64.getEncoder().encodeToString(filePdfContent);
                                        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);
                                        return Map.entry(
                                            documentId,
                                            PdfFileInfoDto.builder().base64Content(base64Content).pageInfoDtoList(pageInfoDtoList).build()
                                        );
                                    } catch (Docx4JException | IOException ex) {
                                        log.error(ex.getMessage(), ex);
                                        return Map.entry(documentId, null);
                                    }
                                } else {
                                    try {
                                        byte[] filePdfContent = Base64.getDecoder().decode(documentContent.getBase64Content());
                                        List<PdfPageInfoDto> pageInfoDtoList = this.pdfUtil.getPdfPageInformation(filePdfContent);
                                        return Map.entry(
                                            documentId,
                                            PdfFileInfoDto.builder()
                                                .base64Content(documentContent.getBase64Content())
                                                .pageInfoDtoList(pageInfoDtoList)
                                                .build()
                                        );
                                    } catch (IOException ex) {
                                        log.error(ex.getMessage(), ex);
                                        return Map.entry(documentId, null);
                                    }
                                }
                            }
                        },
                        executorService
                    ))
                .collect(Collectors.toList());

            CompletableFuture<Void> allCompletableFuture = CompletableFuture.allOf(
                listCompletableFuturePdfFile.toArray(new CompletableFuture[0])
            );

            return allCompletableFuture
                .thenApply(
                    v ->
                        listCompletableFuturePdfFile
                            .stream()
                            .map(CompletableFuture::join)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
                )
                .get();
        } finally {
            executorService.shutdown();
        }
    }
}
