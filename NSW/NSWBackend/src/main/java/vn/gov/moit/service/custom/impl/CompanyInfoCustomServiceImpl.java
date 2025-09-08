package vn.gov.moit.service.custom.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.service.custom.ICompanyInfoCustomService;
import vn.gov.moit.service.dto.custom.request.statistic.CompanyInfoStatisticSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.statistic.*;
import vn.gov.moit.util.CacheUtil;
import vn.gov.moit.util.HibernateUtil;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class CompanyInfoCustomServiceImpl implements ICompanyInfoCustomService {

    CompanyInfoRepository companyInfoRepository;
    ProvinceRepository provinceRepository;
    DistrictRepository districtRepository;
    WardRepository wardRepository;
    DrugPrecursorRepository drugPrecursorRepository;
    QuantityUnitRepository quantityUnitRepository;

    HibernateUtil hibernateUtil;
    EntityManager entityManager;
    CacheUtil cacheUtil;

    @Override
    @Transactional
    public void updateCompanyInfoAsync(Document document) {
        log.debug("updateCompanyInfo(document: {}): ", document);
        CompletableFuture.supplyAsync(() ->{
            try {
                // chạy ra luồng phụ -> cần chú ý sẽ không ăn Transaction -> cần cẩn thận lỗi object proxy -> khi truy cập object trong object
                CompanyInfo companyInfo = new CompanyInfo();
                BeanUtils.copyProperties(document, companyInfo, Document_.ID);

                // set province, district, ward
                companyInfo.setProvince(this.provinceRepository.findByCode(companyInfo.getProvinceCode()).orElse(null));
                companyInfo.setDistrict(this.districtRepository.findByCode(companyInfo.getDistrictCode()).orElse(null));
                companyInfo.setWard(this.wardRepository.findByCode(companyInfo.getWardCode()).orElse(null));

                if(companyInfo.getTaxCode() != null){
                    this.companyInfoRepository.findByTaxCode(companyInfo.getTaxCode())
                        .ifPresent(companyInfoOld -> companyInfo.setId(companyInfoOld.getId()));
                    this.companyInfoRepository.save(companyInfo);
                }
            }catch (Exception ex){
                log.error(ex.getMessage(), ex);
            }
            return true;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(CompanyInfoStatisticSearchDto companyInfoSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(companyInfoSearchDto: {}, pageable: {}, explainFields: {})", companyInfoSearchDto, pageable, explainFields);

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        // task đếm số lượng doanh nghiệp
        CompletableFuture<Long> countCompany = CompletableFuture.supplyAsync(() -> {
            CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
            Root<CompanyInfo> companyInfoRoot = countQuery.from(CompanyInfo.class);
            List<Predicate> predicates = this.hibernateUtil.buildSearchQuery(companyInfoRoot, null, CompanyInfo.class, companyInfoSearchDto);
            countQuery.where(predicates.toArray(new Predicate[predicates.size()]));
            countQuery.select(builder.count(companyInfoRoot.get(CompanyInfo_.ID)));
            return this.entityManager.createQuery(countQuery).getSingleResult();
        });

        // tìm kiếm thông tin doanh nghiệp
        CriteriaQuery<CompanyInfo> searchCompanyInfoQuery = builder.createQuery(CompanyInfo.class);
        Root<CompanyInfo> companyInfoRoot = searchCompanyInfoQuery.from(CompanyInfo.class);
        List<Predicate> predicateList = this.hibernateUtil.buildSearchQuery(companyInfoRoot, null, CompanyInfo.class, companyInfoSearchDto, explainFields);
        searchCompanyInfoQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        searchCompanyInfoQuery.select(companyInfoRoot);
        if(!pageable.getSort().isEmpty()){
            searchCompanyInfoQuery.orderBy(QueryUtils.toOrders(pageable.getSort(), companyInfoRoot, builder));
        }
        Query searchCompanyInfofinalQuery = this.entityManager.createQuery(searchCompanyInfoQuery);
        if(pageable.getPageSize() > 0){
            searchCompanyInfofinalQuery.setFirstResult((int) pageable.getOffset());
            searchCompanyInfofinalQuery.setMaxResults(pageable.getPageSize());
        }
        List<CompanyInfo> listCompanyInfo = searchCompanyInfofinalQuery.getResultList();

        List<CompanyStatisticResponseDto> result = new ArrayList<>();
        if(listCompanyInfo != null && !listCompanyInfo.isEmpty()){
            List<String> listTaxCode = listCompanyInfo.stream().map(CompanyInfo::getTaxCode).toList();

            // task tính số luợng hồ sơ mà doanh nghiệp đã được cấp phép
            CompletableFuture<Map<String, Long>> countDocLicensedOfCompany = CompletableFuture.supplyAsync(() -> {
                CriteriaQuery countDocumentOfCompanyQuery = builder.createQuery();
                Root<Document> documentRoot = countDocumentOfCompanyQuery.from(Document.class);
                List<Predicate> predicateListCountDocOfCompany = new ArrayList<>();
                Predicate predicate = builder.and(
                    documentRoot.get(Document_.taxCode).in(listTaxCode),
                    builder.equal(documentRoot.get(Document_.IS_LICENSED), true)
                );
                if(companyInfoSearchDto.getDocumentReceiveTime() != null)
                    predicateListCountDocOfCompany.add(builder.greaterThanOrEqualTo(documentRoot.get(Document_.RECEIVE_TIME), companyInfoSearchDto.getDocumentReceiveTime()));
                if(companyInfoSearchDto.getDocumentReceiveTime_End() != null)
                    predicateListCountDocOfCompany.add(builder.lessThanOrEqualTo(documentRoot.get(Document_.RECEIVE_TIME), companyInfoSearchDto.getDocumentReceiveTime_End()));
                if(companyInfoSearchDto.getHinhThuc() != null)
                    predicateListCountDocOfCompany.add(builder.equal(documentRoot.get(Document_.HINH_THUC), companyInfoSearchDto.getHinhThuc()));
                predicateListCountDocOfCompany.add(predicate);
                countDocumentOfCompanyQuery.where(predicateListCountDocOfCompany.toArray(new Predicate[predicateListCountDocOfCompany.size()]));
                countDocumentOfCompanyQuery.multiselect(documentRoot.get(
                        Document_.TAX_CODE),
                    builder.count(documentRoot.get(Document_.ID))
                );
                countDocumentOfCompanyQuery.groupBy(documentRoot.get(Document_.TAX_CODE));
                Query countDocumentOfCompanyFinalQuery = this.entityManager.createQuery(countDocumentOfCompanyQuery);
                List<Object[]> listResultCountDocumentOfCompany = countDocumentOfCompanyFinalQuery.getResultList();
                return listResultCountDocumentOfCompany.stream().collect(Collectors.toMap(
                    ele -> {
                        Object obj = ele[0];
                        return obj != null ? (String) obj : Strings.EMPTY;
                    },
                    ele -> {
                        Object obj = ele[1];
                        return obj != null ? (Long) obj : 0L;
                    }
                ));
            });

            // task tính số lượng hồ sơ mà doanh nghiệp đã nộp
            CompletableFuture<Map<String, Long>>  countDocSubmitOfCompany = CompletableFuture.supplyAsync(() -> {
                CriteriaQuery countDocumentOfCompanyQuery = builder.createQuery();
                Root<Document> documentRoot = countDocumentOfCompanyQuery.from(Document.class);
                List<Predicate> predicateListCountDocOfCompany = new ArrayList<>();
                Predicate predicate = documentRoot.get(Document_.taxCode).in(listTaxCode);
                predicateListCountDocOfCompany.add(predicate);
                if(companyInfoSearchDto.getDocumentReceiveTime() != null)
                    predicateListCountDocOfCompany.add(builder.greaterThanOrEqualTo(documentRoot.get(Document_.RECEIVE_TIME), companyInfoSearchDto.getDocumentReceiveTime()));
                if(companyInfoSearchDto.getDocumentReceiveTime_End() != null)
                    predicateListCountDocOfCompany.add(builder.lessThanOrEqualTo(documentRoot.get(Document_.RECEIVE_TIME), companyInfoSearchDto.getDocumentReceiveTime_End()));
                if(companyInfoSearchDto.getHinhThuc() != null)
                    predicateListCountDocOfCompany.add(builder.equal(documentRoot.get(Document_.HINH_THUC), companyInfoSearchDto.getHinhThuc()));
                countDocumentOfCompanyQuery.where(predicateListCountDocOfCompany.toArray(new Predicate[predicateListCountDocOfCompany.size()]));
                countDocumentOfCompanyQuery.multiselect(documentRoot.get(
                        Document_.TAX_CODE),
                    builder.count(documentRoot.get(Document_.ID))
                );

                countDocumentOfCompanyQuery.groupBy(documentRoot.get(Document_.TAX_CODE));
                Query countDocumentOfCompanyFinalQuery = this.entityManager.createQuery(countDocumentOfCompanyQuery);
                List<Object[]> listResultCountDocumentOfCompany = countDocumentOfCompanyFinalQuery.getResultList();
                return listResultCountDocumentOfCompany.stream().collect(Collectors.toMap(
                    ele -> {
                        Object obj = ele[0];
                        return obj != null ? (String) obj : Strings.EMPTY;
                    },
                    ele -> {
                        Object obj = ele[1];
                        return obj != null ? (Long) obj : 0L;
                    }
                ));
            });

            CompletableFuture<List<CompanyStatisticResponseDto>> completableFutureStatistic = countDocSubmitOfCompany.thenCombine(countDocLicensedOfCompany,
                (docSubmit, docLicensed) -> listCompanyInfo.stream().map(companyInfo -> {
                    CompanyStatisticResponseDto companyStatisticResponseDto = new CompanyStatisticResponseDto();
                    BeanUtils.copyProperties(companyInfo, companyStatisticResponseDto);
                    companyStatisticResponseDto.setQuantityDocSubmit(docSubmit.getOrDefault(companyStatisticResponseDto.getTaxCode(), 0L));
                    companyStatisticResponseDto.setQuantityDocLicensed(docLicensed.getOrDefault(companyStatisticResponseDto.getTaxCode(), 0L));
                    return companyStatisticResponseDto;
                }).toList()
            );
            result = completableFutureStatistic.get();
        }
        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompany.get(), result);
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyDetailStatisticResponseDto getDetailCompanyStatisticById(UUID id, DrugPrecursorStatisticSearchDto drugPrecursorSearchDto) {
        log.debug("getDetailCompanyStatisticById(id: {}, drugPrecursorSearchDto: {}): ", id, drugPrecursorSearchDto);
        CompanyInfo companyInfo = this.companyInfoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        CompanyDetailStatisticResponseDto result = new CompanyDetailStatisticResponseDto();
        BeanUtils.copyProperties(companyInfo, result);

        // thống kê thông tin tiền chất xuất nhập khẩu
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<License> licenseCriteriaQuery = builder.createQuery(License.class);
        Root<License> licenseRoot = licenseCriteriaQuery.from(License.class);

        List<Predicate> predicateList = new ArrayList<>();
        predicateList.add(
            builder.and(
                builder.equal(licenseRoot.get(License_.DOCUMENT).get(Document_.TAX_CODE), result.getTaxCode()),
                builder.equal(licenseRoot.get(License_.IS_SEND_LICENSE), true),
                builder.equal(licenseRoot.get(License_.IS_RETRIEVE_LICENSE), false)
            )
        );
        if(drugPrecursorSearchDto.getLicenseIssuedDate() != null)
            predicateList.add(builder.greaterThanOrEqualTo(licenseRoot.get(License_.ISSUED_DATE), drugPrecursorSearchDto.getLicenseIssuedDate()));
        if(drugPrecursorSearchDto.getLicenseIssuedDate_End() != null)
            predicateList.add(builder.lessThanOrEqualTo(licenseRoot.get(License_.ISSUED_DATE), drugPrecursorSearchDto.getLicenseIssuedDate_End()));
        licenseCriteriaQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        licenseCriteriaQuery.select(licenseRoot);
        // danh sách giấy phép đã được cấp phép của doanh nghiệp
        List<License> licenseListOfCompany = this.entityManager.createQuery(licenseCriteriaQuery).getResultList();

        if(licenseListOfCompany != null && !licenseListOfCompany.isEmpty()){
            // map: key: quantityUnitCode || value: quantityUnitName
            Map<String, String> map_quantityUnitCode__quantityUnitName = this.cacheUtil.getAllQuantityUnit().stream().collect(Collectors.toMap(QuantityUnit::getCode, QuantityUnit::getName));

            List<License> licenseListExport = new ArrayList<>();    // danh sách giấy phép xuất khẩu
            List<License> licenseListImport = new ArrayList<>();    // danh sách giấy phép nhập khẩu
            licenseListOfCompany.forEach(ele -> {
                if(HinhThucHoSoEnum.XuatKhau.equals(ele.getHinhThuc()))
                    licenseListExport.add(ele);
                else if(HinhThucHoSoEnum.NhapKhau.equals(ele.getHinhThuc()))
                    licenseListImport.add(ele);
            });
            Map<String, DrugPrecursorStatisticResponseDto> map__casCode_statisticTienChat = new HashMap<>();
            this.statistic(map__casCode_statisticTienChat, licenseListImport, HinhThucHoSoEnum.NhapKhau, drugPrecursorSearchDto, map_quantityUnitCode__quantityUnitName);
            this.statistic(map__casCode_statisticTienChat, licenseListExport, HinhThucHoSoEnum.XuatKhau, drugPrecursorSearchDto, map_quantityUnitCode__quantityUnitName);

            map__casCode_statisticTienChat.forEach((key, value) -> {
                DrugPrecursor drugPrecursor = this.drugPrecursorRepository.findByCasCode(key)
                    .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                BeanUtils.copyProperties(drugPrecursor, value);
                result.getDrugPrecursorList().add(value);
            });
            result.getDrugPrecursorList().sort((ele1, ele2) -> ele1.getEnglishName().compareToIgnoreCase(ele2.getEnglishName()));
        }
        return result;
    }

    public static final String MLT = "MLT";
    public static final String LTR = "LTR";
    public static final String GRM = "GRM";
    public static final String KGM = "KGM";
    public static final String TNE = "TNE";
    // map định nghĩa giá trị quy đổi đơn vị tính
    public static Map<String, Double> MAP_ConvertQuantityUnit = Map.ofEntries(
        Map.entry(MLT + "-" + LTR, 1D/1000),      // ml -> lit    : 1000 -> 1
        Map.entry(LTR + "-" + LTR, 1D),           // lit -> lit   : 1 -> 1
        Map.entry(GRM + "-" + KGM, 1D/1000),      // gam -> kg    : 1000 -> 1
        Map.entry(KGM + "-" + KGM, 1D),           // kg -> kg     : 1 -> 1
        Map.entry(TNE + "-" + KGM, 1000D)         // tấn -> kg    : 1 -> 1000
    );
    // map chứa đơn vị quy đổi: KEY đơn vị tính định trước, value là danh sách đơn vị có thể quy đổi
    public static final Map<String, Set<String>> MAP_DONVITINHSOLUONG_DONVIQUYDOI = Map.ofEntries(
        Map.entry(CompanyInfoCustomServiceImpl.LTR, new HashSet<>(Arrays.asList(CompanyInfoCustomServiceImpl.LTR, CompanyInfoCustomServiceImpl.MLT))),
        Map.entry(CompanyInfoCustomServiceImpl.KGM, new HashSet<>(Arrays.asList(CompanyInfoCustomServiceImpl.KGM, CompanyInfoCustomServiceImpl.GRM, CompanyInfoCustomServiceImpl.TNE)))
    );
    // utils \\

    /**
     *  Thống kê số lượng tiền chất mà doanh nghiệp xuất/nhập khẩu
     * @param map__casCode_statisticTienChat: map kết quả cần điền vào
     * @param licenseList               : danh sách giấy phép đã được cấp phép của doanh nghiệp
     * @param hinhThucHoSo              : hình thức hồ sơ (xuất khẩu/nhập khẩu)
     * @param drugPrecursorSearchDto
     */
    private void statistic(Map<String, DrugPrecursorStatisticResponseDto> map__casCode_statisticTienChat, List<License> licenseList, HinhThucHoSoEnum hinhThucHoSo, DrugPrecursorStatisticSearchDto drugPrecursorSearchDto, Map<String, String> map_quantityUnitCode__quantityUnitName){
        // lọc tiền chất theo thông tin tìm kiếm (drugPrecursorSearchDto)
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<LicenseDrugPrecursor> licenseDrugPrecursorCriteriaQuery = builder.createQuery(LicenseDrugPrecursor.class);
        Root<LicenseDrugPrecursor> licenseDrugPrecursorRoot = licenseDrugPrecursorCriteriaQuery.from(LicenseDrugPrecursor.class);
        List<Predicate> predicateListLicenseDrugPrecursor = new ArrayList<>();
        predicateListLicenseDrugPrecursor.add(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE).get(License_.ID)
            .in(licenseList.stream().map(License::getId).collect(Collectors.toSet())));
        // tìm kiếm theo ds DrugPrecursorIds trong điều kiện search
        if(drugPrecursorSearchDto.getDrugPrecursorIds() != null && !drugPrecursorSearchDto.getDrugPrecursorIds().isEmpty()){
            Set<String> setCasCodeSearch = this.drugPrecursorRepository.findAllById(drugPrecursorSearchDto.getDrugPrecursorIds())
                .stream().map(DrugPrecursor::getCasCode).collect(Collectors.toSet());
            predicateListLicenseDrugPrecursor.add(builder.in(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CAS_CODE)).value(setCasCodeSearch));
        }
        List<Predicate> predicateSearchLicenseDrugPrecursor = this.hibernateUtil.buildSearchQuery(licenseDrugPrecursorRoot, null, LicenseDrugPrecursor.class, drugPrecursorSearchDto);
        if(predicateSearchLicenseDrugPrecursor != null && !predicateSearchLicenseDrugPrecursor.isEmpty()){
            predicateListLicenseDrugPrecursor.addAll(predicateSearchLicenseDrugPrecursor);
        }
        licenseDrugPrecursorCriteriaQuery.where(predicateListLicenseDrugPrecursor.toArray(new Predicate[predicateListLicenseDrugPrecursor.size()]));
        licenseDrugPrecursorCriteriaQuery.select(licenseDrugPrecursorRoot);
        List<LicenseDrugPrecursor> licenseDrugPrecursorsOfCompany = this.entityManager.createQuery(licenseDrugPrecursorCriteriaQuery).getResultList();

        licenseDrugPrecursorsOfCompany.stream().collect(Collectors.groupingBy(LicenseDrugPrecursor::getCasCode)).forEach((key, values) -> {
            // key: casCode || values: danh sách LicenseDrugPrecursor tương ứng
            DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = map__casCode_statisticTienChat.getOrDefault(key, new DrugPrecursorStatisticResponseDto());
            QuantityDetailInfoDto quantityDetailInfoDto;
            if(HinhThucHoSoEnum.NhapKhau.equals(hinhThucHoSo)){
                quantityDetailInfoDto = drugPrecursorStatisticResponseDto.getImportInfo();
            }else if(HinhThucHoSoEnum.XuatKhau.equals(hinhThucHoSo)){
                quantityDetailInfoDto = drugPrecursorStatisticResponseDto.getExportInfo();
            } else {
                quantityDetailInfoDto = null;
            }


            if(quantityDetailInfoDto != null){
                values.forEach(ele -> {
                    if(MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(LTR).contains(ele.getQuantityUnitCode())){
                        quantityDetailInfoDto.setQuantity_LTR(
                            quantityDetailInfoDto.getQuantity_LTR() +
                                (ele.getQuantity() != null ?
                                    (ele.getQuantity() * ele.getConcentrationMax()/100 * MAP_ConvertQuantityUnit.getOrDefault( ele.getQuantityUnitCode() + "-" + LTR ,0D))
                                    : 0D)
                        );
                    }else if(MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(KGM).contains(ele.getQuantityUnitCode())){
                        quantityDetailInfoDto.setQuantity_KGM(
                            quantityDetailInfoDto.getQuantity_KGM() +
                                (ele.getQuantity() != null ?
                                    (ele.getQuantity() * ele.getConcentrationMax()/100 * MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + KGM, 0D))
                                    : 0D)
                        );
                    }
                });
            }
            drugPrecursorStatisticResponseDto = DrugPrecursorCustomServiceImpl.setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, map_quantityUnitCode__quantityUnitName);

            map__casCode_statisticTienChat.put(key,drugPrecursorStatisticResponseDto);
        });
    }
}
