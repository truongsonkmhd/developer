package vn.gov.moit.service.custom.impl;

import com.google.common.base.Strings;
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
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.repository.DrugPrecursorRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IDrugPrecursorCustomService;
import vn.gov.moit.service.dto.DrugPrecursorDTO;
import vn.gov.moit.service.dto.custom.request.search.DrugPrecursorSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.CompanyInfoStatisticSearchDto;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.statistic.CompanyInfoStatisticResponseDto;
import vn.gov.moit.service.dto.custom.response.statistic.DrugPrecursorDetailStatisticResponseDto;
import vn.gov.moit.service.dto.custom.response.statistic.DrugPrecursorStatisticResponseDto;
import vn.gov.moit.service.mapper.DrugPrecursorMapper;
import vn.gov.moit.util.CacheUtil;
import vn.gov.moit.util.HibernateUtil;
import vn.gov.moit.util.ws.NswUtil;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendResponseDto;
import vn.gov.moit.util.ws.constant.MoitWebServiceConstant;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DrugPrecursorCustomServiceImpl implements IDrugPrecursorCustomService {

    DrugPrecursorRepository drugPrecursorRepository;
    DrugPrecursorMapper drugPrecursorMapper;
    EntityManager entityManager;
    HibernateUtil hibernateUtil;

    CacheUtil cacheUtil;
    NswUtil nswUtil;
    JwtService jwtService;



    @Override
    @Transactional
    public DrugPrecursorDTO create(DrugPrecursorDTO drugPrecursorDTO) {
        log.debug("create(drugPrecursorDTO: {}): ", drugPrecursorDTO);

        // kiểm tra casCode đã tồn tại hay chưa
        Optional<DrugPrecursor> optionalDrugPrecursor = this.drugPrecursorRepository.findByCasCode(drugPrecursorDTO.getCasCode());
        if(optionalDrugPrecursor.isPresent()){
            throw new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_ALREADY_EXISTS);
        }

        DrugPrecursor drugPrecursor = drugPrecursorMapper.toEntity(drugPrecursorDTO);

        // set các giá trị khởi tạo
        Instant now = Instant.now();
        User currentUser  = this.jwtService.getCurrentUser();
        drugPrecursor.setCreated(currentUser);
        drugPrecursor.setCreatedName(currentUser.getFullName());
        drugPrecursor.setCreatedDate(now);
        drugPrecursor.setModified(currentUser);
        drugPrecursor.setModifiedName(currentUser.getFullName());
        drugPrecursor.setModifiedDate(now);
        drugPrecursor.setDeleted(null);
        drugPrecursor.setDeletedName(null);
        drugPrecursor.setDeletedDate(null);
        drugPrecursor.setIsActivated(true);
        drugPrecursor.setIsDeleted(false);

        drugPrecursor = drugPrecursorRepository.save(drugPrecursor);
        return drugPrecursorMapper.toDto(drugPrecursor);
    }

    @Override
    @Transactional
    public DrugPrecursorDTO update(DrugPrecursorDTO drugPrecursorDTO) {
        log.debug("udpate(drugPrecursorDto: {}): ", drugPrecursorDTO);

        // láy dữ liệu hiện có trong DB
        DrugPrecursor oldDrugPrecursor = this.drugPrecursorRepository.findById(drugPrecursorDTO.getId())
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        DrugPrecursor drugPrecursor = drugPrecursorMapper.toEntity(drugPrecursorDTO);

        // set lại các giá trị khng được thay đổi
        drugPrecursor.setIsDeleted(oldDrugPrecursor.getIsDeleted());
        if(oldDrugPrecursor.getCreated() != null){
            drugPrecursor.setCreated(oldDrugPrecursor.getCreated());
            drugPrecursor.setCreatedName(oldDrugPrecursor.getCreated().getFullName());
            drugPrecursor.setCreatedDate(oldDrugPrecursor.getCreatedDate());
        }
        if(oldDrugPrecursor.getDeleted() != null){
            drugPrecursor.setDeleted(oldDrugPrecursor.getDeleted());
            drugPrecursor.setDeletedName(oldDrugPrecursor.getDeleted().getFullName());
            drugPrecursor.setDeletedDate(oldDrugPrecursor.getDeletedDate());
        }
        User currentUser = this.jwtService.getCurrentUser();
        drugPrecursor.setModified(currentUser);
        drugPrecursor.setModifiedName(currentUser.getFullName());
        drugPrecursor.setModifiedDate(Instant.now());

        drugPrecursor = drugPrecursorRepository.save(drugPrecursor);
        return drugPrecursorMapper.toDto(drugPrecursor);
    }

    @Override
    @Transactional
    public boolean delete(UUID id) {
        log.debug("delete(id: {}): ", id);
        DrugPrecursor deleteDrugPrecursor = this.drugPrecursorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        User currentUser = this.jwtService.getCurrentUser();
        deleteDrugPrecursor.setDeleted(currentUser);
        deleteDrugPrecursor.setDeletedName(currentUser.getFullName());
        deleteDrugPrecursor.setDeletedDate(Instant.now());
        deleteDrugPrecursor.setIsDeleted(true);

        this.drugPrecursorRepository.save(deleteDrugPrecursor);
        return true;
    }

    @Override
    @Transactional
    public boolean restore(UUID id) {
        log.debug("restore(id: {}): ", id);
        DrugPrecursor restoreDrugPrecursor = this.drugPrecursorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        restoreDrugPrecursor.setDeleted(null);
        restoreDrugPrecursor.setDeletedName(null);
        restoreDrugPrecursor.setDeletedDate(null);
        restoreDrugPrecursor.setIsDeleted(false);

        this.drugPrecursorRepository.save(restoreDrugPrecursor);
        return true;
}

    @Override
    @Transactional(readOnly = true)
    public List<DrugPrecursorDTO> getAll() {
        log.debug("getAll(): ");
        return this.drugPrecursorMapper.toDto(this.drugPrecursorRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("search(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return this.buildSearch(drugPrecursorSearchDto, pageable, false);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("searchAll(drugPrecursorSearchDto: {}, pageable: {}): ", drugPrecursorSearchDto, pageable);
        return this.buildSearch(drugPrecursorSearchDto, pageable, true);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean syncToNSW() throws InstantiationException, IllegalAccessException {
        log.debug("syncToNSW()");
        Document document = new Document();
        document.setDocumentTypeCode(MoitWebServiceConstant.MoitConstant.MOIT_07_DOCUMENTTYPE);
        MoitSendResponseDto moitSendResponseDto = this.nswUtil.sendSyncDrugPrecursorToNSW(document);
        return moitSendResponseDto.getIsSuccess();
    }


    @Override
    @Transactional(readOnly = true)
    public IResponseMessage statisticSearch(DrugPrecursorStatisticSearchDto drugPrecursorStatisticSearchDto, Pageable pageable, String... explainFields) {
        log.debug("statisticSearch(drugPrecursorSearchDto: {}, pageable: {}, explainFields: {}): ", drugPrecursorStatisticSearchDto, pageable, explainFields);
        List<DrugPrecursorStatisticResponseDto> finalResult = new ArrayList<>();

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        // lấy danh mục đơn vị tính khối lượng
        // Map chứa danh mục đơn vị tính khối lượng: (Key: code mã đơn vị tính | Value: name tên đơn vị tính)
        Map<String, String> MAP_QUANTITYUNITCODE_QUANTITYUNIT = this.cacheUtil.getAllQuantityUnit().stream().collect(Collectors.toMap(QuantityUnit::getCode, QuantityUnit::getName));

        // tìm kiếm thông tin tiền chất \\
        CriteriaQuery<DrugPrecursor> searchDrugPrecursorQuery = builder.createQuery(DrugPrecursor.class);
        Root<DrugPrecursor> drugPrecursorRoot = searchDrugPrecursorQuery.from(DrugPrecursor.class);

        // danh mục tiền chất ko tìm kiếm quốc gia xuất xứ (tạm thời bỏ thông tin ở 2 trường này đi và trả lại dữ liệu sau)
        String tenQuocGiaXuatXu = drugPrecursorStatisticSearchDto.getOriginCountryName();
        String maQuocGiaXuatXu = drugPrecursorStatisticSearchDto.getOriginCountryCode();
        if(!Strings.isNullOrEmpty(tenQuocGiaXuatXu)){
            drugPrecursorStatisticSearchDto.setOriginCountryName(null);
        }
        if(!Strings.isNullOrEmpty(maQuocGiaXuatXu)){
            drugPrecursorStatisticSearchDto.setOriginCountryCode(null);
        }

        List<Predicate> predicateList = this.hibernateUtil.buildSearchQuery(drugPrecursorRoot, null, DrugPrecursor.class, drugPrecursorStatisticSearchDto);
        if(drugPrecursorStatisticSearchDto.getDrugPrecursorIds() != null && !drugPrecursorStatisticSearchDto.getDrugPrecursorIds().isEmpty()){
            Set<UUID> setDrugPrecursorIds = new HashSet<>(drugPrecursorStatisticSearchDto.getDrugPrecursorIds());
            predicateList.add(builder.in(drugPrecursorRoot.get(DrugPrecursor_.ID)).value(setDrugPrecursorIds));
        }
        searchDrugPrecursorQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        searchDrugPrecursorQuery.select(drugPrecursorRoot);
        if(!pageable.getSort().isEmpty()){
            searchDrugPrecursorQuery.orderBy(QueryUtils.toOrders(pageable.getSort(), drugPrecursorRoot, builder));
        }

        Query finalQuery = this.entityManager.createQuery(searchDrugPrecursorQuery);

        List<DrugPrecursor> drugPrecursorList = finalQuery.getResultList();
        if(drugPrecursorList != null && !drugPrecursorList.isEmpty()){
            // Map chúa thông tin tiền chất theo MaCAS (key: mã CAS, value: thông tin tiền chất tương ứng)
            Map<String, DrugPrecursor> Map_DrugPrecursorInfo = drugPrecursorList.stream().collect(Collectors.toMap(ele -> ele.getCasCode(), ele -> ele));

            // lấy danh sách giấy phép theo điều kiện tìm kiếm
            CriteriaQuery<UUID> licenseCriteriaQuery = builder.createQuery(UUID.class);
            Root<License> licenseRoot = licenseCriteriaQuery.from(License.class);
            List<Predicate> licensePredicateList = new ArrayList<>();
            licensePredicateList.add(builder.and(
                builder.equal(licenseRoot.get(License_.IS_SEND_LICENSE), true),
                builder.equal(licenseRoot.get(License_.IS_RETRIEVE_LICENSE),false)
            ));

            String tenCongTyXNK = drugPrecursorStatisticSearchDto.getContractCompanyName();
            // tên công ty chỉ  tìm kiếm trong thông tin tiền chất trong giấy phép (giấy phép bỏ ko tìm kiếm trường thông tin này)
            if(!Strings.isNullOrEmpty(tenCongTyXNK)){
                drugPrecursorStatisticSearchDto.setContractCompanyName(null);
            }
            List<Predicate> licensePredicateQueryList = this.hibernateUtil.buildSearchQuery(licenseRoot, null, License.class, drugPrecursorStatisticSearchDto);
            // ngày cấp phép
            if(drugPrecursorStatisticSearchDto.getLicenseIssuedDate() != null){
                licensePredicateQueryList.add(builder.greaterThanOrEqualTo(licenseRoot.get(License_.ISSUED_DATE), drugPrecursorStatisticSearchDto.getLicenseIssuedDate()));
            }
            if(drugPrecursorStatisticSearchDto.getLicenseIssuedDate_End() != null){
                licensePredicateQueryList.add(builder.lessThanOrEqualTo(licenseRoot.get(License_.ISSUED_DATE), drugPrecursorStatisticSearchDto.getLicenseIssuedDate_End()));
            }

            if(!licensePredicateQueryList.isEmpty()){
                licensePredicateList.addAll(licensePredicateQueryList);
            }
            licenseCriteriaQuery.where(licensePredicateList.toArray(new Predicate[licensePredicateList.size()]));
            licenseCriteriaQuery.select(licenseRoot.get(License_.ID));
            List<UUID> licenseIds = this.entityManager.createQuery(licenseCriteriaQuery).getResultList();

            // lấy thông tin danh sách tiền chất được cấp phép
            CriteriaQuery<LicenseDrugPrecursor> licenseDrugPrecursorCriteriaQuery = builder.createQuery(LicenseDrugPrecursor.class);
            Root<LicenseDrugPrecursor> licenseDrugPrecursorRoot = licenseDrugPrecursorCriteriaQuery.from(LicenseDrugPrecursor.class);

            List<Predicate> predicatesLicenseDrugPrecursor = new ArrayList<>();
            // phải thuọc các giấy phép đã tìm thấy ở trên
            predicatesLicenseDrugPrecursor.add(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE).get(License_.ID).in(licenseIds));
            // thống kê theo hàm lượng
            if (drugPrecursorStatisticSearchDto.getConcentrationFrom() != null) {
                predicatesLicenseDrugPrecursor.add(builder.greaterThanOrEqualTo(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CONCENTRATION_MIN), drugPrecursorStatisticSearchDto.getConcentrationFrom()));
            }
            if(drugPrecursorStatisticSearchDto.getConcentrationTo() != null){
                predicatesLicenseDrugPrecursor.add(builder.lessThanOrEqualTo(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CONCENTRATION_MAX), drugPrecursorStatisticSearchDto.getConcentrationTo()));
            }
            // trả lại thông tin tenCongTyXNK để tìm kiêếm thông tin tiền chất trong giấy phép
            if(!Strings.isNullOrEmpty(tenCongTyXNK)){
                drugPrecursorStatisticSearchDto.setContractCompanyName(tenCongTyXNK);
            }
            // trả lại thông tin quốc gia xuất xứ để tìm kiếm thông tin hàng hóa trong giấy phép
            if(!Strings.isNullOrEmpty(tenQuocGiaXuatXu)){
                drugPrecursorStatisticSearchDto.setOriginCountryName(tenQuocGiaXuatXu);
            }
            if(!Strings.isNullOrEmpty(maQuocGiaXuatXu)){
                drugPrecursorStatisticSearchDto.setOriginCountryCode(maQuocGiaXuatXu);
            }

            List<Predicate> predicateSearchLicenseDrugPrecursor = this.hibernateUtil.buildSearchQuery(licenseDrugPrecursorRoot, null, LicenseDrugPrecursor.class, drugPrecursorStatisticSearchDto);

            // chỉ lấy các tiền chất theo thông tin tìm kiếm;
            if(drugPrecursorStatisticSearchDto.getDrugPrecursorIds() != null && !drugPrecursorStatisticSearchDto.getDrugPrecursorIds().isEmpty()){
                Set<String> setCasCode = Map_DrugPrecursorInfo.keySet();
                predicateSearchLicenseDrugPrecursor.add(builder.in(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CAS_CODE)).value(setCasCode));
            }

            if(predicateSearchLicenseDrugPrecursor != null && !predicateSearchLicenseDrugPrecursor.isEmpty()){
                predicatesLicenseDrugPrecursor.add(builder.and(predicateSearchLicenseDrugPrecursor.toArray(new Predicate[predicateSearchLicenseDrugPrecursor.size()])));
            }

            licenseDrugPrecursorCriteriaQuery.where(predicatesLicenseDrugPrecursor.toArray(new Predicate[predicatesLicenseDrugPrecursor.size()]));
            licenseDrugPrecursorCriteriaQuery.select(licenseDrugPrecursorRoot);
            List<LicenseDrugPrecursor> licenseDrugPrecursorList = this.entityManager.createQuery(licenseDrugPrecursorCriteriaQuery).getResultList();

            List<DrugPrecursorStatisticResponseDto> result = new ArrayList<>();

            licenseDrugPrecursorList.stream()
            .collect(Collectors.groupingBy(LicenseDrugPrecursor::getCasCode)).forEach((key, value) -> {
                DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = new DrugPrecursorStatisticResponseDto();
                drugPrecursorStatisticResponseDto.setCasCode(key);
                for(LicenseDrugPrecursor ele : value) {
                    if(HinhThucHoSoEnum.NhapKhau.equals(ele.getLicense().getHinhThuc())){
                        if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(ele.getQuantityUnitCode())){
                            drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_KGM(
                                drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM() +
                                    (ele.getQuantity() != null ?
                                        (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                        : 0D)
                            );
                        }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(ele.getQuantityUnitCode())){
                            drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_LTR(
                                drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR() +
                                    (ele.getQuantity() != null ?
                                        (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                        : 0D)
                            );
                        }
                    }else{
                        if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(ele.getQuantityUnitCode())){
                            drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_KGM(
                                drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM() +
                                    (ele.getQuantity() != null ?
                                        (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                        : 0D)
                            );
                        }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(ele.getQuantityUnitCode())){
                            drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_LTR(
                                drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR() +
                                    (ele.getQuantity() != null ?
                                        (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                        : 0D)
                            );
                        }
                    }
                }
                drugPrecursorStatisticResponseDto = this.setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT);
                result.add(drugPrecursorStatisticResponseDto);
            });
            result.sort((ele1, ele2) -> {
                double kgmCompare = ele2.getTotalInfo().getQuantity_KGM() - ele1.getTotalInfo().getQuantity_KGM();
                if(kgmCompare != 0.0D)
                    return (int)kgmCompare;
                return (int)(ele2.getTotalInfo().getQuantity_LTR() - ele1.getTotalInfo().getQuantity_LTR());
            });

            // lấy đủ các tiền chất trong danh mục vào trong danh sách thêm vào cuối danh sách theo tên tiếng anh
            drugPrecursorList.sort((e1, e2) -> e1.getEnglishName().compareToIgnoreCase(e2.getEnglishName()));
            Set<String> CAS_CODE_SET = result.stream().map(DrugPrecursorStatisticResponseDto::getCasCode).collect(Collectors.toSet());  // danh sách mã CAS đã có trong kết quả (dùng để lọc)
            drugPrecursorList.forEach(ele -> {
                if(!CAS_CODE_SET.contains(ele.getCasCode())){
                    DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = new DrugPrecursorStatisticResponseDto();
                    drugPrecursorStatisticResponseDto.setCasCode(ele.getCasCode());
                    drugPrecursorStatisticResponseDto = setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT);
                    result.add(drugPrecursorStatisticResponseDto);
                }
            });


            int minIndex = (int)pageable.getOffset();
            if(minIndex > result.size()) minIndex = result.size();
            int maxIndex = (int)(pageable.getOffset() + pageable.getPageSize());
            if(maxIndex > result.size()) maxIndex = result.size();
            finalResult = result.subList(minIndex, maxIndex);
            finalResult.forEach(ele -> {
                BeanUtils.copyProperties(Map_DrugPrecursorInfo.get(ele.getCasCode()), ele);
            });

        }
        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), (long)drugPrecursorList.size(), finalResult);
    }

    @Override
    @Transactional(readOnly = true)
    public DrugPrecursorDetailStatisticResponseDto getDetailDrugPrecursorById(UUID id, CompanyInfoStatisticSearchDto companyInfoSearchDto) {
        log.debug("getDetailDrugPrecursorById(id: {}, companyInfoSearchDto: {}): ", id, companyInfoSearchDto);
        DrugPrecursor drugPrecursor = this.drugPrecursorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        DrugPrecursorDetailStatisticResponseDto result = new DrugPrecursorDetailStatisticResponseDto();
        BeanUtils.copyProperties(drugPrecursor, result);

        // thống kê danh sách doanh nghiệp xuất nhập khẩu
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        // tìm kiếm thông tin doanh nghiệp
        CriteriaQuery<CompanyInfo> companyInfoCriteriaQuery = builder.createQuery(CompanyInfo.class);
        Root<CompanyInfo> companyInfoRoot = companyInfoCriteriaQuery.from(CompanyInfo.class);
        List<Predicate> companySearchPredicates = this.hibernateUtil.buildSearchQuery(companyInfoRoot, null, CompanyInfo.class, companyInfoSearchDto);
        companyInfoCriteriaQuery.where(companySearchPredicates.toArray(new Predicate[companySearchPredicates.size()]));
        companyInfoCriteriaQuery.select(companyInfoRoot);
        List<CompanyInfo> companyInfos = this.entityManager.createQuery(companyInfoCriteriaQuery).getResultList();

        // tính số lượng tiền chất xuất nhập khẩu của doanh nghiệp
        CriteriaQuery<LicenseDrugPrecursor> licenseDrugPrecursorCriteriaQuery = builder.createQuery(LicenseDrugPrecursor.class);
        Root<LicenseDrugPrecursor> licenseDrugPrecursorRoot = licenseDrugPrecursorCriteriaQuery.from(LicenseDrugPrecursor.class);
        List<Predicate> predicateList = new ArrayList<>();

        predicateList.add(builder.equal(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CAS_CODE), result.getCasCode()));
        // được cấp phép trong những giấy phép đã gửi sang NSW và chưa bị thu hồi
        List<String> companyTaxCodes = companyInfos.stream().map(CompanyInfo::getTaxCode).toList();
        predicateList.add(
            builder.and(
                builder.equal(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE).get(License_.IS_SEND_LICENSE), true),
                builder.equal(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE).get(License_.IS_RETRIEVE_LICENSE), false),
                licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE).get(License_.TAX_CODE).in(companyTaxCodes)
            )
        );

        // thời gian cấp phép
        if(companyInfoSearchDto.getLicenseIssuedDate() != null){
            predicateList.add(builder.greaterThanOrEqualTo(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE)
                .get(License_.ISSUED_DATE), companyInfoSearchDto.getLicenseIssuedDate()));
        }
        if(companyInfoSearchDto.getLicenseIssuedDate_End() != null){
            predicateList.add(builder.lessThanOrEqualTo(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE)
                .get(License_.ISSUED_DATE), companyInfoSearchDto.getLicenseIssuedDate_End()));
        }
        // hình thức xuất/nhập khẩu
        if(companyInfoSearchDto.getHinhThuc() != null){
            predicateList.add(builder.equal(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE)
                .get(License_.HINH_THUC), companyInfoSearchDto.getHinhThuc()));
        }

        licenseDrugPrecursorCriteriaQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        licenseDrugPrecursorCriteriaQuery.select(licenseDrugPrecursorRoot);
        List<LicenseDrugPrecursor> licenseDrugPrecursorsInfo = this.entityManager.createQuery(licenseDrugPrecursorCriteriaQuery).getResultList();

        // lấy danh mục đơn vị tính khối lượng
        // Map chứa danh mục đơn vị tính khối lượng: (Key: code mã đơn vị tính | Value: name tên đơn vị tính)
        Map<String, String> MAP_QUANTITYUNITCODE_QUANTITYUNIT = this.cacheUtil.getAllQuantityUnit().stream().collect(Collectors.toMap(QuantityUnit::getCode, QuantityUnit::getName));

        // Map chứa dữ liệu doanh nghiệp: (Key: taxCode, Value: thông tin doanh nghiệp)
        Map<String, CompanyInfo> MAP_TaxCode_CompanyInfo = companyInfos.stream().collect(Collectors.toMap(ele -> ele.getTaxCode(), ele -> ele));
        licenseDrugPrecursorsInfo.stream().collect(Collectors.groupingBy(ele -> ele.getLicense().getTaxCode())).forEach((taxCode, values) -> {
            CompanyInfo companyInfo = MAP_TaxCode_CompanyInfo.getOrDefault(taxCode, new CompanyInfo());
            CompanyInfoStatisticResponseDto companyInfoStatisticResponseDto = new CompanyInfoStatisticResponseDto();
            BeanUtils.copyProperties(companyInfo, companyInfoStatisticResponseDto);

            for(LicenseDrugPrecursor ele : values) {
                if(HinhThucHoSoEnum.NhapKhau.equals(ele.getLicense().getHinhThuc())){
                    if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(ele.getQuantityUnitCode())){
                        companyInfoStatisticResponseDto.getImportInfo().setQuantity_KGM(
                            companyInfoStatisticResponseDto.getImportInfo().getQuantity_KGM() +
                                (ele.getQuantity() != null ?
                                    (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                    : 0D)
                        );
                    }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(ele.getQuantityUnitCode())){
                        companyInfoStatisticResponseDto.getImportInfo().setQuantity_LTR(
                            companyInfoStatisticResponseDto.getImportInfo().getQuantity_LTR() +
                                (ele.getQuantity() != null ?
                                    (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                    : 0D)
                        );
                    }
                }else{
                    if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(ele.getQuantityUnitCode())){
                        companyInfoStatisticResponseDto.getExportInfo().setQuantity_KGM(
                            companyInfoStatisticResponseDto.getExportInfo().getQuantity_KGM() +
                                (ele.getQuantity() != null ?
                                    (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                    : 0D)
                        );
                    }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(ele.getQuantityUnitCode())){
                        companyInfoStatisticResponseDto.getExportInfo().setQuantity_LTR(
                            companyInfoStatisticResponseDto.getExportInfo().getQuantity_LTR() +
                                (ele.getQuantity() != null ?
                                    (ele.getQuantity() * ele.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(ele.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                    : 0D)
                        );
                    }
                }
            }

            companyInfoStatisticResponseDto = setValueDefaultToCompanyInfoStatisticResponseDto(companyInfoStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT);

            result.getCompanyInfoList().add(companyInfoStatisticResponseDto);
        });

        if(!result.getCompanyInfoList().isEmpty()){
            result.getCompanyInfoList().sort((e1, e2) -> e1.getCompanyName().compareToIgnoreCase(e2.getCompanyName()));
        }
        return result;
    }




    // utils \\
    @Transactional(readOnly = true)
    public PageResponseMessage buildSearch(DrugPrecursorSearchDto drugPrecursorSearchDto, Pageable pageable, boolean isSearchAll)  throws ExecutionException, InterruptedException {
        // query \\
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        Boolean isDeleted;
        if(drugPrecursorSearchDto.getIsDeleted() != null){
            isDeleted = drugPrecursorSearchDto.getIsDeleted();
            drugPrecursorSearchDto.setIsDeleted(null);
        }else{
            isDeleted = null;
        }
        Boolean isActivated;
        if(drugPrecursorSearchDto.getIsActivated() != null){
            isActivated = drugPrecursorSearchDto.getIsActivated();
            drugPrecursorSearchDto.setIsActivated(null);
        }else{
            isActivated = null;
        }

        // count \\
        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(() -> {
            CriteriaBuilder countBuilder = this.entityManager.getCriteriaBuilder();
            CriteriaQuery<Long>  countCriteriaQuery = countBuilder.createQuery(Long.class);
            Root<DrugPrecursor> countRoot = countCriteriaQuery.from(DrugPrecursor.class);
            List<Predicate> countPredicates = new ArrayList<>();
            if(isDeleted != null){
                countPredicates.add(builder.equal(countRoot.get(DrugPrecursor_.IS_DELETED), isDeleted));
            }
            if(isActivated != null){
                countPredicates.add(builder.equal(countRoot.get(DrugPrecursor_.IS_ACTIVATED), isActivated));
            }
            List<Predicate> countserchPredicates = this.hibernateUtil.buildSearchQuery(countRoot, null,
                DrugPrecursor.class, drugPrecursorSearchDto);
            if(countserchPredicates != null && !countserchPredicates.isEmpty()){
                if(isSearchAll){
                    countPredicates.add(builder.or(countserchPredicates.toArray(new Predicate[countserchPredicates.size()])));
                }else{
                    countPredicates.addAll(countserchPredicates);
                }
            }
            if(!countPredicates.isEmpty()){
                countCriteriaQuery.where(countPredicates.toArray(new Predicate[countPredicates.size()]));
            }
            countCriteriaQuery.select(builder.count(countRoot.get(DrugPrecursor_.ID)));
            return this.entityManager.createQuery(countCriteriaQuery).getSingleResult();
        });

        CriteriaQuery<DrugPrecursor> criteriaQuery = builder.createQuery(DrugPrecursor.class);
        Root<DrugPrecursor> root = criteriaQuery.from(DrugPrecursor.class);
        List<Predicate> predicateList = new ArrayList<>();
        if(isDeleted != null){
            predicateList.add(builder.equal(root.get(DrugPrecursor_.IS_DELETED), isDeleted));
        }
        if(isActivated != null){
            predicateList.add(builder.equal(root.get(DrugPrecursor_.IS_ACTIVATED), isActivated));
        }
        List<Predicate> searchPredicates = this.hibernateUtil.buildSearchQuery(root, null,
            DrugPrecursor.class, drugPrecursorSearchDto);
        if(searchPredicates != null && !searchPredicates.isEmpty()){
            if(isSearchAll){
                predicateList.add(builder.or(searchPredicates.toArray(new Predicate[searchPredicates.size()])));
            }else{
                predicateList.addAll(searchPredicates);
            }
        }
        if(!predicateList.isEmpty()){
            criteriaQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        }
        criteriaQuery.select(root);
        if(!pageable.getSort().isEmpty()){
            criteriaQuery.orderBy(QueryUtils.toOrders(pageable.getSort(), root, builder));
        }
        criteriaQuery.select(root);
        Query query = this.entityManager.createQuery(criteriaQuery);
        if(pageable.getPageSize() > 0){
            query.setFirstResult((int)pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());
        }
        List<DrugPrecursorDTO> dataSearch = this.drugPrecursorMapper.toDto(query.getResultList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }

    /**
     *  hàm thực hiện add các giá trị mặc định vào cho object DrugPrecursorStatisticResponseDto và tính số lượng toàn bộ (tổng xuất khẩu và nhập khẩu)
     * @param drugPrecursorStatisticResponseDto : thông tin drugPrecursorStatisticResponseDto hiện có
     * @param MAP_QUANTITYUNITCODE_QUANTITYUNIT : map chứa danh mục đơn vị tính khối lượng
     */
    public static DrugPrecursorStatisticResponseDto setValueDefaultToDrugPrecursorStatisticResponseDto(DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto, Map<String, String> MAP_QUANTITYUNITCODE_QUANTITYUNIT){
        if(drugPrecursorStatisticResponseDto == null){
            drugPrecursorStatisticResponseDto = new DrugPrecursorStatisticResponseDto();
        }
        drugPrecursorStatisticResponseDto.getImportInfo().setQuantityUnitCode_LTR(CompanyInfoCustomServiceImpl.LTR);
        drugPrecursorStatisticResponseDto.getImportInfo().setQuantityUnitName_LTR(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.LTR, StringUtils.EMPTY));
        drugPrecursorStatisticResponseDto.getImportInfo().setQuantityUnitCode_KGM(CompanyInfoCustomServiceImpl.KGM);
        drugPrecursorStatisticResponseDto.getImportInfo().setQuantityUnitName_KGM(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.KGM, StringUtils.EMPTY));
        // làm tròn đến số thập phân thứ 3
        drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_KGM((double)Math.round( drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM() * 1000 ) / 1000);
        drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_LTR((double)Math.round( drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR() * 1000 ) / 1000);

        drugPrecursorStatisticResponseDto.getExportInfo().setQuantityUnitCode_LTR(CompanyInfoCustomServiceImpl.LTR);
        drugPrecursorStatisticResponseDto.getExportInfo().setQuantityUnitName_LTR(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.LTR, StringUtils.EMPTY));
        drugPrecursorStatisticResponseDto.getExportInfo().setQuantityUnitCode_KGM(CompanyInfoCustomServiceImpl.KGM);
        drugPrecursorStatisticResponseDto.getExportInfo().setQuantityUnitName_KGM(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.KGM, StringUtils.EMPTY));
        // làm tròn đến số thập phân thứ 3
        drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_KGM((double)Math.round( drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM() * 1000 ) / 1000);
        drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_LTR((double)Math.round( drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR() * 1000 ) / 1000);


        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantityUnitCode_LTR(CompanyInfoCustomServiceImpl.LTR);
        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantityUnitName_LTR(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.LTR, StringUtils.EMPTY));
        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantityUnitCode_KGM(CompanyInfoCustomServiceImpl.KGM);
        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantityUnitName_KGM(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.KGM, StringUtils.EMPTY));
        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantity_KGM(
            drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM()
                + drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM()
        );
        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantity_LTR(
            drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR()
                + drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR()
        );
        // làm tròn đến số thập phân thứ 3
        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantity_KGM((double)Math.round( drugPrecursorStatisticResponseDto.getTotalInfo().getQuantity_KGM() * 1000 ) / 1000);
        drugPrecursorStatisticResponseDto.getTotalInfo().setQuantity_LTR((double)Math.round( drugPrecursorStatisticResponseDto.getTotalInfo().getQuantity_LTR() * 1000 ) / 1000);

        return drugPrecursorStatisticResponseDto;
    }

    /**
     *  hàm thực hiện add các giá trị mặc định vào cho object DrugPrecursorStatisticResponseDto và tính số lượng toàn bộ (tổng xuất khẩu và nhập khẩu)
     * @param companyInfoStatisticResponseDto : thông tin drugPrecursorStatisticResponseDto hiện có
     * @param MAP_QUANTITYUNITCODE_QUANTITYUNIT : map chứa danh mục đơn vị tính khối lượng
     */
    public static CompanyInfoStatisticResponseDto setValueDefaultToCompanyInfoStatisticResponseDto(CompanyInfoStatisticResponseDto companyInfoStatisticResponseDto, Map<String, String> MAP_QUANTITYUNITCODE_QUANTITYUNIT){
        if(companyInfoStatisticResponseDto == null){
            companyInfoStatisticResponseDto = new CompanyInfoStatisticResponseDto();
        }
        companyInfoStatisticResponseDto.getImportInfo().setQuantityUnitCode_LTR(CompanyInfoCustomServiceImpl.LTR);
        companyInfoStatisticResponseDto.getImportInfo().setQuantityUnitName_LTR(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.LTR, StringUtils.EMPTY));
        companyInfoStatisticResponseDto.getImportInfo().setQuantityUnitCode_KGM(CompanyInfoCustomServiceImpl.KGM);
        companyInfoStatisticResponseDto.getImportInfo().setQuantityUnitName_KGM(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.KGM, StringUtils.EMPTY));
        // làm  tròn đến số thập thân thứ 3
        companyInfoStatisticResponseDto.getImportInfo().setQuantity_KGM((double)Math.round( companyInfoStatisticResponseDto.getImportInfo().getQuantity_KGM() * 1000 ) / 1000);
        companyInfoStatisticResponseDto.getImportInfo().setQuantity_LTR((double)Math.round( companyInfoStatisticResponseDto.getImportInfo().getQuantity_LTR() * 1000 ) / 1000);

        companyInfoStatisticResponseDto.getExportInfo().setQuantityUnitCode_LTR(CompanyInfoCustomServiceImpl.LTR);
        companyInfoStatisticResponseDto.getExportInfo().setQuantityUnitName_LTR(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.LTR, StringUtils.EMPTY));
        companyInfoStatisticResponseDto.getExportInfo().setQuantityUnitCode_KGM(CompanyInfoCustomServiceImpl.KGM);
        companyInfoStatisticResponseDto.getExportInfo().setQuantityUnitName_KGM(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.KGM, StringUtils.EMPTY));
        // làm tròn đến số thập phân thứ 3
        companyInfoStatisticResponseDto.getExportInfo().setQuantity_KGM((double)Math.round( companyInfoStatisticResponseDto.getExportInfo().getQuantity_KGM() * 1000 ) / 1000);
        companyInfoStatisticResponseDto.getExportInfo().setQuantity_LTR((double)Math.round( companyInfoStatisticResponseDto.getExportInfo().getQuantity_LTR() * 1000 ) / 1000);

        companyInfoStatisticResponseDto.getTotalInfo().setQuantityUnitCode_LTR(CompanyInfoCustomServiceImpl.LTR);
        companyInfoStatisticResponseDto.getTotalInfo().setQuantityUnitName_LTR(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.LTR, StringUtils.EMPTY));
        companyInfoStatisticResponseDto.getTotalInfo().setQuantityUnitCode_KGM(CompanyInfoCustomServiceImpl.KGM);
        companyInfoStatisticResponseDto.getTotalInfo().setQuantityUnitName_KGM(MAP_QUANTITYUNITCODE_QUANTITYUNIT.getOrDefault(CompanyInfoCustomServiceImpl.KGM, StringUtils.EMPTY));
        companyInfoStatisticResponseDto.getTotalInfo().setQuantity_KGM(
            companyInfoStatisticResponseDto.getImportInfo().getQuantity_KGM()
                + companyInfoStatisticResponseDto.getExportInfo().getQuantity_KGM()
        );
        companyInfoStatisticResponseDto.getTotalInfo().setQuantity_LTR(
            companyInfoStatisticResponseDto.getImportInfo().getQuantity_LTR()
                + companyInfoStatisticResponseDto.getExportInfo().getQuantity_LTR()
        );
        // làm tròn đến số thập phân thứ 3
        companyInfoStatisticResponseDto.getTotalInfo().setQuantity_KGM((double)Math.round( companyInfoStatisticResponseDto.getTotalInfo().getQuantity_KGM() * 1000 ) / 1000);
        companyInfoStatisticResponseDto.getTotalInfo().setQuantity_LTR((double)Math.round( companyInfoStatisticResponseDto.getTotalInfo().getQuantity_LTR() * 1000 ) / 1000);

        return companyInfoStatisticResponseDto;
    }

    /**
     * Hàm thực hiện tìm kiếm dữ liệu licenseDrugPrecursor theo điều kiện tìm kiếm ờ màn dashBoard
     * @param drugPrecursorStatisticSearchDto
     * @return
     */
    private List<LicenseDrugPrecursor> searchLicenseDrugPrecursor(DrugPrecursorStatisticSearchDto drugPrecursorStatisticSearchDto){
        List<LicenseDrugPrecursor> licenseDrugPrecursorList = new ArrayList<>();

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        // lấy danh mục đơn vị tính khối lượng
        // Map chứa danh mục đơn vị tính khối lượng: (Key: code mã đơn vị tính | Value: name tên đơn vị tính)
        Map<String, String> MAP_QUANTITYUNITCODE_QUANTITYUNIT = this.cacheUtil.getAllQuantityUnit().stream().collect(Collectors.toMap(QuantityUnit::getCode, QuantityUnit::getName));

        // tìm kiếm thông tin tiền chất \\
        CriteriaQuery<DrugPrecursor> searchDrugPrecursorQuery = builder.createQuery(DrugPrecursor.class);
        Root<DrugPrecursor> drugPrecursorRoot = searchDrugPrecursorQuery.from(DrugPrecursor.class);

        // danh mục tiền chất ko tìm kiếm quốc gia xuất xứ (tạm thời bỏ thông tin ở 2 trường này đi và trả lại dữ liệu sau)
        String tenQuocGiaXuatXu = drugPrecursorStatisticSearchDto.getOriginCountryName();
        String maQuocGiaXuatXu = drugPrecursorStatisticSearchDto.getOriginCountryCode();
        if(!Strings.isNullOrEmpty(tenQuocGiaXuatXu)){
            drugPrecursorStatisticSearchDto.setOriginCountryName(null);
        }
        if(!Strings.isNullOrEmpty(maQuocGiaXuatXu)){
            drugPrecursorStatisticSearchDto.setOriginCountryCode(null);
        }

        List<Predicate> predicateList = this.hibernateUtil.buildSearchQuery(drugPrecursorRoot, null, DrugPrecursor.class, drugPrecursorStatisticSearchDto);
        if(drugPrecursorStatisticSearchDto.getDrugPrecursorIds() != null && !drugPrecursorStatisticSearchDto.getDrugPrecursorIds().isEmpty()){
            Set<UUID> setDrugPrecursorIds = new HashSet<>(drugPrecursorStatisticSearchDto.getDrugPrecursorIds());
            predicateList.add(builder.in(drugPrecursorRoot.get(DrugPrecursor_.ID)).value(setDrugPrecursorIds));
        }
        searchDrugPrecursorQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        searchDrugPrecursorQuery.select(drugPrecursorRoot);

        Query finalQuery = this.entityManager.createQuery(searchDrugPrecursorQuery);

        List<DrugPrecursor> drugPrecursorList = finalQuery.getResultList();
        if(drugPrecursorList != null && !drugPrecursorList.isEmpty()) {
            // Map chúa thông tin tiền chất theo MaCAS (key: mã CAS, value: thông tin tiền chất tương ứng)
            Map<String, DrugPrecursor> Map_DrugPrecursorInfo = drugPrecursorList.stream().collect(Collectors.toMap(ele -> ele.getCasCode(), ele -> ele));

            // lấy danh sách giấy phép theo điều kiện tìm kiếm
            CriteriaQuery<UUID> licenseCriteriaQuery = builder.createQuery(UUID.class);
            Root<License> licenseRoot = licenseCriteriaQuery.from(License.class);
            List<Predicate> licensePredicateList = new ArrayList<>();
            licensePredicateList.add(builder.and(
                builder.equal(licenseRoot.get(License_.IS_SEND_LICENSE), true),
                builder.equal(licenseRoot.get(License_.IS_RETRIEVE_LICENSE), false)
            ));

            String tenCongTyXNK = drugPrecursorStatisticSearchDto.getContractCompanyName();
            // tên công ty chỉ  tìm kiếm trong thông tin tiền chất trong giấy phép (giấy phép bỏ ko tìm kiếm trường thông tin này)
            if (!Strings.isNullOrEmpty(tenCongTyXNK)) {
                drugPrecursorStatisticSearchDto.setContractCompanyName(null);
            }
            List<Predicate> licensePredicateQueryList = this.hibernateUtil.buildSearchQuery(licenseRoot, null, License.class, drugPrecursorStatisticSearchDto);
            // ngày cấp phép
            if (drugPrecursorStatisticSearchDto.getLicenseIssuedDate() != null) {
                licensePredicateQueryList.add(builder.greaterThanOrEqualTo(licenseRoot.get(License_.ISSUED_DATE), drugPrecursorStatisticSearchDto.getLicenseIssuedDate()));
            }
            if (drugPrecursorStatisticSearchDto.getLicenseIssuedDate_End() != null) {
                licensePredicateQueryList.add(builder.lessThanOrEqualTo(licenseRoot.get(License_.ISSUED_DATE), drugPrecursorStatisticSearchDto.getLicenseIssuedDate_End()));
            }

            if (!licensePredicateQueryList.isEmpty()) {
                licensePredicateList.addAll(licensePredicateQueryList);
            }
            licenseCriteriaQuery.where(licensePredicateList.toArray(new Predicate[licensePredicateList.size()]));
            licenseCriteriaQuery.select(licenseRoot.get(License_.ID));
            List<UUID> licenseIds = this.entityManager.createQuery(licenseCriteriaQuery).getResultList();

            // lấy thông tin danh sách tiền chất được cấp phép
            CriteriaQuery<LicenseDrugPrecursor> licenseDrugPrecursorCriteriaQuery = builder.createQuery(LicenseDrugPrecursor.class);
            Root<LicenseDrugPrecursor> licenseDrugPrecursorRoot = licenseDrugPrecursorCriteriaQuery.from(LicenseDrugPrecursor.class);

            List<Predicate> predicatesLicenseDrugPrecursor = new ArrayList<>();
            // phải thuọc các giấy phép đã tìm thấy ở trên
            predicatesLicenseDrugPrecursor.add(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.LICENSE).get(License_.ID).in(licenseIds));
            // thống kê theo hàm lượng
            if (drugPrecursorStatisticSearchDto.getConcentrationFrom() != null) {
                predicatesLicenseDrugPrecursor.add(builder.greaterThanOrEqualTo(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CONCENTRATION_MIN), drugPrecursorStatisticSearchDto.getConcentrationFrom()));
            }
            if (drugPrecursorStatisticSearchDto.getConcentrationTo() != null) {
                predicatesLicenseDrugPrecursor.add(builder.lessThanOrEqualTo(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CONCENTRATION_MAX), drugPrecursorStatisticSearchDto.getConcentrationTo()));
            }
            // trả lại thông tin tenCongTyXNK để tìm kiêếm thông tin tiền chất trong giấy phép
            if (!Strings.isNullOrEmpty(tenCongTyXNK)) {
                drugPrecursorStatisticSearchDto.setContractCompanyName(tenCongTyXNK);
            }
            // trả lại thông tin quốc gia xuất xứ để tìm kiếm thông tin hàng hóa trong giấy phép
            if (!Strings.isNullOrEmpty(tenQuocGiaXuatXu)) {
                drugPrecursorStatisticSearchDto.setOriginCountryName(tenQuocGiaXuatXu);
            }
            if (!Strings.isNullOrEmpty(maQuocGiaXuatXu)) {
                drugPrecursorStatisticSearchDto.setOriginCountryCode(maQuocGiaXuatXu);
            }

            List<Predicate> predicateSearchLicenseDrugPrecursor = this.hibernateUtil.buildSearchQuery(licenseDrugPrecursorRoot, null, LicenseDrugPrecursor.class, drugPrecursorStatisticSearchDto);

            // chỉ lấy các tiền chất theo thông tin tìm kiếm;
            if (drugPrecursorStatisticSearchDto.getDrugPrecursorIds() != null && !drugPrecursorStatisticSearchDto.getDrugPrecursorIds().isEmpty()) {
                Set<String> setCasCode = Map_DrugPrecursorInfo.keySet();
                predicateSearchLicenseDrugPrecursor.add(builder.in(licenseDrugPrecursorRoot.get(LicenseDrugPrecursor_.CAS_CODE)).value(setCasCode));
            }

            if (predicateSearchLicenseDrugPrecursor != null && !predicateSearchLicenseDrugPrecursor.isEmpty()) {
                predicatesLicenseDrugPrecursor.add(builder.and(predicateSearchLicenseDrugPrecursor.toArray(new Predicate[predicateSearchLicenseDrugPrecursor.size()])));
            }

            licenseDrugPrecursorCriteriaQuery.where(predicatesLicenseDrugPrecursor.toArray(new Predicate[predicatesLicenseDrugPrecursor.size()]));
            licenseDrugPrecursorCriteriaQuery.select(licenseDrugPrecursorRoot);
            licenseDrugPrecursorList = this.entityManager.createQuery(licenseDrugPrecursorCriteriaQuery).getResultList();
        }
        return licenseDrugPrecursorList;
    }

}
