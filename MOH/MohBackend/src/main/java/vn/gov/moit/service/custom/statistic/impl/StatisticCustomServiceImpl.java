package vn.gov.moit.service.custom.statistic.impl;

import com.google.common.base.Strings;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.repository.CompanyInfoRepository;
import vn.gov.moit.repository.DrugPrecursorRepository;
import vn.gov.moit.repository.LicenseRepository;
import vn.gov.moit.repository.ProvinceRepository;
import vn.gov.moit.service.custom.impl.CompanyInfoCustomServiceImpl;
import vn.gov.moit.service.custom.impl.DrugPrecursorCustomServiceImpl;
import vn.gov.moit.service.custom.search.impl.SearchCustomServiceImpl;
import vn.gov.moit.service.custom.statistic.IStatisticCustomService;
import vn.gov.moit.service.dto.custom.request.search.DocumentStatisticDTO;
import vn.gov.moit.service.dto.custom.request.statistic.DrugPrecursorStatisticSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.response.statistic.DrugPrecursorStatisticResponseDto;
import vn.gov.moit.util.CacheUtil;
import vn.gov.moit.util.DateTimeUtil;
import vn.gov.moit.util.HibernateUtil;

import java.io.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class StatisticCustomServiceImpl implements IStatisticCustomService {

    @Value("${excel-report.template-report-import-export}")
    @NonFinal
    String Template_BaoCaoXuatNhapKhauTienChatCongNghiep;

    @Value("${temp-folder-path:.\\temp\\}")
    @NonFinal
    String tempFolder;

    DrugPrecursorRepository drugPrecursorRepository;
    CompanyInfoRepository companyInfoRepository;
    LicenseRepository licenseRepository;
    ProvinceRepository provinceRepository;

    EntityManager entityManager;
    HibernateUtil hibernateUtil;
    CacheUtil cacheUtil;

    @Override
    public IResponseMessage statistic(DocumentStatisticDTO documentStatisticDTO, Pageable pageable) {
        log.debug("statistic(documentStatisticDTO: {}): ", documentStatisticDTO);
        List<Object[]> details = getDetailsByHinhThuc(documentStatisticDTO, pageable);

        List<Map<String, Object>> provinceData = new ArrayList<>();

        for (Object[] result : details) {
            String provinceName = (String) result[0];
            Long importCount = (Long) result[1];
            Long exportCount = (Long) result[2];

            Map<String, Object> provinceInfo = new HashMap<>();
            provinceInfo.put(Document_.PROVINCE_NAME, provinceName);
            provinceInfo.put(String.valueOf(HinhThucHoSoEnum.NhapKhau), importCount);
            provinceInfo.put(String.valueOf(HinhThucHoSoEnum.XuatKhau), exportCount);

            provinceData.add(provinceInfo);
        }

        PageResponseMessage response = new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), (long) provinceData.size(), provinceData);

        return response;
    }


    // utils \\
    @Override
    @Transactional(readOnly = true)
    public FileCustomDto exportFileStatisticTienChatCongNghiep(DrugPrecursorStatisticSearchDto drugPrecursorStatisticSearchDto) throws IOException, ExecutionException, InterruptedException {
        log.debug("exportFileStatistic(drugPrecursorStatisticSearchDto: {}): ", drugPrecursorStatisticSearchDto);

        // lấy dữ liệu template
        FileInputStream fileInputStreamTemplate = new FileInputStream(this.Template_BaoCaoXuatNhapKhauTienChatCongNghiep);
        // clone file template ra InputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        fileInputStreamTemplate.transferTo(baos);
        try {
            // đọc dữ liệu từ file template
            XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(baos.toByteArray()));

            // tạo file excel \\
            XSSFSheet sheet0 = workbook.getSheetAt(0);      // sheet đầu thống kê tiền chất nhập khẩu
            XSSFSheet sheet1 = workbook.getSheetAt(1);      // sheet 2 thống kê tiền chất xuất khẩu
            XSSFSheet sheet2 = workbook.getSheetAt(2);      // sheet 3 thống kê hỗn hợp nhập khẩu
            XSSFSheet sheet3 = workbook.getSheetAt(3);      // sheet 4 thống kê hõn hợp xuất khẩu

            // lấy dữ liệu ra để thống kê
            Map<String, DrugPrecursor> MAP_CAS_DRUGPRECURSOR = this.drugPrecursorRepository.findAll().stream()
                .collect(Collectors.toMap(DrugPrecursor::getCasCode, ele -> ele));

            Map<String, String> MAP_QUANTITYUNITCODE_QUANTITYUNIT = this.cacheUtil.getAllQuantityUnit().stream().collect(Collectors.toMap(QuantityUnit::getCode, QuantityUnit::getName));

            // tìm kiếm thông tin theo tiêu chí tìm kiếm
            List<LicenseDrugPrecursor> licenseDrugPrecursors = this.searchLicenseDrugPrecursor(drugPrecursorStatisticSearchDto);

//            CompletableFuture<Boolean> thongKeTienChat = CompletableFuture.supplyAsync(() -> {

                List<DrugPrecursorStatisticResponseDto> listDrugPrecursorStatisticResponseDtos = new ArrayList<>();

                licenseDrugPrecursors.stream().collect(Collectors.groupingBy(LicenseDrugPrecursor::getCasCode)).forEach((key, values) -> {
                    DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = new DrugPrecursorStatisticResponseDto();
                    drugPrecursorStatisticResponseDto.setCasCode(key);
                    for(LicenseDrugPrecursor ele : values) {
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
                    drugPrecursorStatisticResponseDto = DrugPrecursorCustomServiceImpl.setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT);
                    listDrugPrecursorStatisticResponseDtos.add(drugPrecursorStatisticResponseDto);
                });

                List<DrugPrecursorStatisticResponseDto> finalListDrugPrecursorStatisticResponseDtos = listDrugPrecursorStatisticResponseDtos.stream().peek(ele -> {
                    BeanUtils.copyProperties(MAP_CAS_DRUGPRECURSOR.getOrDefault(ele.getCasCode(), new DrugPrecursor()), ele);
                }).sorted((e1, e2) -> e1.getEnglishName().compareToIgnoreCase(e2.getEnglishName())).toList();


                // ghi dữ liệu tiền chất vào trong file
                Map<String, Integer> MAP_NhapKhau_ProvinceCode_SttRow = new HashMap<>();             // Map lưu thông tin mã tỉnh thành và stt dòng trong file báo cáo sheet 1 nhập khẩu | key: mã tỉnh thành | value: stt của dòng
                Map<String, Integer> MAP_NhapKhau_CasCode_SttColumn = new HashMap<>();               // Map lưu thông tin mã CAS và stt cột trong file báo cáo sheet 1 nhập khẩu | key: mã CAS | value: stt của cột
                Map<String, Integer> MAP_XuatKhau_ProvinceCode_SttRow = new HashMap<>();             // Map lưu thông tin mã tỉnh thành và stt dòng trong file báo cáo sheet 2 xuất khẩu | key: mã tỉnh thành | value: stt của dòng
                Map<String, Integer> MAP_XuatKhau_CasCode_SttColumn = new HashMap<>();               // Map lưu thông tin mã CAS và stt cột trong file báo cáo sheet 2 xuất khẩu | key: mã CAS | value: stt của cột


                Row headerRowSheet0 = sheet0.getRow(0);
                Row headerRowSheet1 = sheet1.getRow(0);
                Row headerRow_DonViTinh_Sheet0 = sheet0.getRow(1);
                Row headerRow_DonViTinh_Sheet1 = sheet1.getRow(1);
                Cell standardCellTienChatSheet0 = headerRowSheet0.getCell(14);      // cell mẫu để lấy style;
                Cell standardCellTienChatSheet1 = headerRowSheet1.getCell(14);       // cell mẫu đê lấy style;
                Cell standardCell_DonViTinhKGM_TienChatSheet0 = headerRow_DonViTinh_Sheet0.getCell(14);      // cell mẫu để lấy style;
                Cell standardCell_DonViTinhLRT_TienChatSheet0 = headerRow_DonViTinh_Sheet0.getCell(15);      // cell mẫu để lấy style;
                Cell standardCell_DonViTinhKGM_TienChatSheet1 = headerRow_DonViTinh_Sheet1.getCell(14);       // cell mẫu đê lấy style;
                Cell standardCell_DonViTinhLRT_TienChatSheet1 = headerRow_DonViTinh_Sheet1.getCell(15);       // cell mẫu đê lấy style;
                Row standardRowSheet0 = sheet0.getRow(2);   // row mẫu để lấy style
                Row standardRowSheet1 = sheet1.getRow(2);   // row mẫu để lấy style
                Row standardRowSheet2 = sheet0.getRow(2);   // row mẫu để lấy style
                Row standardRowSheet3 = sheet1.getRow(2);   // row mẫu để lấy style
                int rowNumberTienChatNhapKhau = 1;
                int rowNumberTienChatXuatKhau = 1;
                int cellNumberTienChatNhapkhau = 13;
                int cellNumberTienChatXuatkhau = 13;
                Double totalTienChat_KGMNhapKhau = 0.0D;
                Double totalTienChat_LRTNhapKhau = 0.0D;
                Double totalTienChat_KGMXuatKhau = 0.0D;
                Double totalTienChat_LRTXuatKhau = 0.0D;
                for(DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto : finalListDrugPrecursorStatisticResponseDtos){
                    if(drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR() > 0 || drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM() > 0){
                        rowNumberTienChatNhapKhau++;
                        Row row = sheet0.getRow(rowNumberTienChatNhapKhau);
                        if(row == null) row = sheet0.createRow(rowNumberTienChatNhapKhau);
                        createCell(sheet0, row, standardRowSheet0, 1, drugPrecursorStatisticResponseDto.getEnglishName(), null);
                        createCell(sheet0, row, standardRowSheet0, 2, drugPrecursorStatisticResponseDto.getCasCode(), null);
                        createCell(sheet0, row, standardRowSheet0, 3, drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM(), null);
                        createCell(sheet0, row, standardRowSheet0, 4, drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR(), null);

                        totalTienChat_KGMNhapKhau += drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM();
                        totalTienChat_LRTNhapKhau += drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR();

                        cellNumberTienChatNhapkhau++;

                        MAP_NhapKhau_CasCode_SttColumn.put(drugPrecursorStatisticResponseDto.getCasCode(), cellNumberTienChatNhapkhau);

                        this.createMergeCell(sheet0, headerRowSheet0.getRowNum(), headerRowSheet0.getRowNum(), cellNumberTienChatNhapkhau, cellNumberTienChatNhapkhau+1,
                            drugPrecursorStatisticResponseDto.getEnglishName(), standardCellTienChatSheet0.getCellStyle());
                        Cell cellKGM = headerRow_DonViTinh_Sheet0.getCell(cellNumberTienChatNhapkhau);
                        if(cellKGM == null) cellKGM = headerRow_DonViTinh_Sheet0.createCell(cellNumberTienChatNhapkhau);
                        this.writeValueToCell(cellKGM, "Kg", standardCell_DonViTinhKGM_TienChatSheet0.getCellStyle());
                        cellNumberTienChatNhapkhau++;
                        Cell cellLRT = headerRow_DonViTinh_Sheet0.getCell(cellNumberTienChatNhapkhau);
                        if(cellLRT == null) cellLRT = headerRow_DonViTinh_Sheet0.createCell(cellNumberTienChatNhapkhau);
                        this.writeValueToCell(cellLRT, "lít", standardCell_DonViTinhLRT_TienChatSheet0.getCellStyle());

                    }
                    if(drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR() > 0 || drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM() > 0){
                        rowNumberTienChatXuatKhau++;
                        Row row = sheet1.getRow(rowNumberTienChatXuatKhau);
                        if(row == null) row = sheet1.createRow(rowNumberTienChatNhapKhau);
                        createCell(sheet1, row, standardRowSheet1, 1, drugPrecursorStatisticResponseDto.getEnglishName(), null);
                        createCell(sheet1, row, standardRowSheet1, 2, drugPrecursorStatisticResponseDto.getCasCode(), null);
                        createCell(sheet1, row, standardRowSheet1, 3, drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM(), null);
                        createCell(sheet1, row, standardRowSheet1, 4, drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR(), null);

                        totalTienChat_KGMXuatKhau += drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM();
                        totalTienChat_LRTXuatKhau += drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR();

                        cellNumberTienChatXuatkhau++;

                        MAP_XuatKhau_CasCode_SttColumn.put(drugPrecursorStatisticResponseDto.getCasCode(), cellNumberTienChatXuatkhau);

                        this.createMergeCell(sheet1, headerRowSheet1.getRowNum(), headerRowSheet1.getRowNum(), cellNumberTienChatXuatkhau, cellNumberTienChatXuatkhau+1,
                            drugPrecursorStatisticResponseDto.getEnglishName(), standardCellTienChatSheet1.getCellStyle());
                        Cell cellKGM = headerRow_DonViTinh_Sheet1.getCell(cellNumberTienChatXuatkhau);
                        if(cellKGM == null) cellKGM = headerRow_DonViTinh_Sheet1.createCell(cellNumberTienChatXuatkhau);
                        this.writeValueToCell(cellKGM, "Kg", standardCell_DonViTinhKGM_TienChatSheet1.getCellStyle());
                        cellNumberTienChatXuatkhau++;
                        Cell cellLRT = headerRow_DonViTinh_Sheet1.getCell(cellNumberTienChatXuatkhau);
                        if(cellLRT == null) cellLRT = headerRow_DonViTinh_Sheet1.createCell(cellNumberTienChatXuatkhau);
                        this.writeValueToCell(cellLRT, "lít", standardCell_DonViTinhLRT_TienChatSheet1.getCellStyle());
                    }
                }
                // tính tổng của tiền chất
                Row rowTotalTienChatNhapKhau = sheet0.getRow(++rowNumberTienChatNhapKhau);
                if(rowTotalTienChatNhapKhau == null) rowTotalTienChatNhapKhau = sheet0.createRow(rowNumberTienChatNhapKhau);
                createCell(sheet0, rowTotalTienChatNhapKhau, standardRowSheet0, 2, "Tổng", null);
                createCell(sheet0, rowTotalTienChatNhapKhau, standardRowSheet0, 3, (double)Math.round( totalTienChat_KGMNhapKhau * 1000 ) / 1000, null);
                createCell(sheet0, rowTotalTienChatNhapKhau, standardRowSheet0, 4, (double)Math.round( totalTienChat_LRTNhapKhau * 1000 ) / 1000, null);
                Row rowTotalTienChatXuatKhau = sheet1.getRow(++rowNumberTienChatXuatKhau);
                if(rowTotalTienChatXuatKhau == null) rowTotalTienChatXuatKhau = sheet1.createRow(rowNumberTienChatXuatKhau);
                createCell(sheet1, rowTotalTienChatXuatKhau, standardRowSheet1, 2, "Tổng", null);
                createCell(sheet1, rowTotalTienChatXuatKhau, standardRowSheet1, 3, (double)Math.round( totalTienChat_KGMXuatKhau * 1000 ) / 1000, null);
                createCell(sheet1, rowTotalTienChatXuatKhau, standardRowSheet1, 4, (double)Math.round( totalTienChat_LRTXuatKhau * 1000 ) / 1000, null);



                // thông tin tỉnh thành và số doanh nghiệp
                Set<UUID> setLicenseIds = licenseDrugPrecursors.stream().map(ele -> ele.getLicense().getId()).collect(Collectors.toSet());
                List<License> licenseList = this.licenseRepository.findAllById(setLicenseIds);
                List<License> licensesListNhapKhau = new ArrayList<>();
                List<License> licensesListXuatKhau = new ArrayList<>();
                licenseList.stream().forEach(ele -> {
                    if(HinhThucHoSoEnum.NhapKhau.equals(ele.getHinhThuc())){
                        licensesListNhapKhau.add(ele);
                    }else if(HinhThucHoSoEnum.XuatKhau.equals(ele.getHinhThuc())){
                        licensesListXuatKhau.add(ele);
                    }
                });

                Map<String, Set<String>> Map_NhapKhau_ProvinceCode_SoDoanhNghiep = licensesListNhapKhau.stream()
                    .collect(Collectors.groupingBy(License::getProvinceCode, Collectors.mapping(License::getTaxCode, Collectors.toSet())));
                Map<String, Set<String>> Map_XuatKhau_ProvinceCode_SoDoanhNghiep = licensesListXuatKhau.stream()
                    .collect(Collectors.groupingBy(License::getProvinceCode, Collectors.mapping(License::getTaxCode, Collectors.toSet())));
                List<Province> provinceList = this.provinceRepository.findAll().stream().sorted((e1, e2) -> e1.getName().compareToIgnoreCase(e2.getName())).toList();

                int rowNumberTinhThanhDoanhNghiepNhapKhau = 1;
                int rowNumberTinhThanhDoanhNghiepXuatKhau = 1;
                int totalDoanhNghiepNhapKhau = 0;
                int totalDoanhNghiepXuatKhau = 0;
                for(Province province : provinceList){
                    if(Map_NhapKhau_ProvinceCode_SoDoanhNghiep.containsKey(province.getCode())){
                        rowNumberTinhThanhDoanhNghiepNhapKhau++;
                        Row row = sheet0.getRow(rowNumberTinhThanhDoanhNghiepNhapKhau);
                        if(row == null) row = sheet0.createRow(rowNumberTinhThanhDoanhNghiepNhapKhau);
                        createCell(sheet0, row, standardRowSheet0, 8, province.getName(), null);
                        createCell(sheet0, row, standardRowSheet0, 9, Map_NhapKhau_ProvinceCode_SoDoanhNghiep.get(province.getCode()).size(), null);

                        Row row2 = sheet2.getRow(rowNumberTinhThanhDoanhNghiepNhapKhau);
                        if(row2 == null) row2 = sheet2.createRow(rowNumberTinhThanhDoanhNghiepNhapKhau);
                        createCell(sheet2, row2, standardRowSheet2, 8, province.getName(), null);
                        createCell(sheet2, row2, standardRowSheet2, 9, Map_NhapKhau_ProvinceCode_SoDoanhNghiep.get(province.getCode()).size(), null);


                        createCell(sheet0, row, standardRowSheet0, 13, province.getName(), null);

                        MAP_NhapKhau_ProvinceCode_SttRow.put(province.getCode(), rowNumberTinhThanhDoanhNghiepNhapKhau);

                        totalDoanhNghiepNhapKhau += Map_NhapKhau_ProvinceCode_SoDoanhNghiep.get(province.getCode()).size();
                    }
                    if(Map_XuatKhau_ProvinceCode_SoDoanhNghiep.containsKey(province.getCode())){
                        rowNumberTinhThanhDoanhNghiepXuatKhau++;
                        Row row = sheet1.getRow(rowNumberTinhThanhDoanhNghiepXuatKhau);
                        if(row == null) row = sheet1.createRow(rowNumberTinhThanhDoanhNghiepXuatKhau);
                        createCell(sheet1, row, standardRowSheet1, 8, province.getName(), null);
                        createCell(sheet1, row, standardRowSheet1, 9, Map_XuatKhau_ProvinceCode_SoDoanhNghiep.get(province.getCode()).size(), null);

                        Row row3 = sheet3.getRow(rowNumberTinhThanhDoanhNghiepXuatKhau);
                        if(row3 == null) row3 = sheet3.createRow(rowNumberTinhThanhDoanhNghiepXuatKhau);
                        createCell(sheet3, row3, standardRowSheet1, 8, province.getName(), null);
                        createCell(sheet3, row3, standardRowSheet1, 9, Map_XuatKhau_ProvinceCode_SoDoanhNghiep.get(province.getCode()).size(), null);


                        createCell(sheet1, row, standardRowSheet1, 13, province.getName(), null);

                        MAP_XuatKhau_ProvinceCode_SttRow.put(province.getCode(), rowNumberTinhThanhDoanhNghiepXuatKhau);

                        totalDoanhNghiepXuatKhau += Map_XuatKhau_ProvinceCode_SoDoanhNghiep.get(province.getCode()).size();
                    }
                }
                // tính tổng của doanh nghiệp
                Row rowTotalDoanhNghiepNhapKhauTienChat = sheet0.getRow(++rowNumberTinhThanhDoanhNghiepNhapKhau);
                if(rowTotalDoanhNghiepNhapKhauTienChat == null) rowTotalDoanhNghiepNhapKhauTienChat = sheet0.createRow(rowNumberTinhThanhDoanhNghiepNhapKhau);
                this.createCell(sheet0, rowTotalDoanhNghiepNhapKhauTienChat, standardRowSheet0, 8, "Tổng", null);
                this.createCell(sheet0, rowTotalDoanhNghiepNhapKhauTienChat, standardRowSheet0, 9, totalDoanhNghiepNhapKhau, null);
                Row rowTotalDoanhNghiepNhapKhauHonHop = sheet2.getRow(rowNumberTinhThanhDoanhNghiepNhapKhau);
                if(rowTotalDoanhNghiepNhapKhauHonHop == null) rowTotalDoanhNghiepNhapKhauHonHop = sheet2.createRow(rowNumberTinhThanhDoanhNghiepNhapKhau);
                this.createCell(sheet2, rowTotalDoanhNghiepNhapKhauHonHop, standardRowSheet2, 8, "Tổng", null);
                this.createCell(sheet2, rowTotalDoanhNghiepNhapKhauHonHop, standardRowSheet2, 9, totalDoanhNghiepNhapKhau, null);
                Row rowTotalDoanhNghiepXuatKhauTienChat = sheet1.getRow(++rowNumberTinhThanhDoanhNghiepXuatKhau);
                if(rowTotalDoanhNghiepXuatKhauTienChat == null) rowTotalDoanhNghiepXuatKhauTienChat = sheet1.createRow(rowNumberTinhThanhDoanhNghiepXuatKhau);
                this.createCell(sheet1, rowTotalDoanhNghiepXuatKhauTienChat, standardRowSheet1, 8, "Tổng", null);
                this.createCell(sheet1, rowTotalDoanhNghiepXuatKhauTienChat, standardRowSheet1, 9, totalDoanhNghiepXuatKhau, null);
                Row rowTotalDoanhNghiepXuatKhauHonHop = sheet3.getRow(rowNumberTinhThanhDoanhNghiepXuatKhau);
                if(rowTotalDoanhNghiepXuatKhauHonHop == null) rowTotalDoanhNghiepXuatKhauHonHop = sheet3.createRow(rowNumberTinhThanhDoanhNghiepXuatKhau);
                this.createCell(sheet3, rowTotalDoanhNghiepXuatKhauHonHop, standardRowSheet3, 8, "Tổng", null);
                this.createCell(sheet3, rowTotalDoanhNghiepXuatKhauHonHop, standardRowSheet3, 9, totalDoanhNghiepXuatKhau, null);


                // thông tin chi tiết tiền chất và tỉnh thành
                Map<String, Map<String, DrugPrecursorStatisticResponseDto>> MAP_NhapKhau_ProvcinceCode_ChiTietTienChat = new HashMap<>();       // Map tỉnh  thành và dữ liệu xuất khẩu từng tiền chất: key: mã tỉnh thành | value: thông tin xuất khẩu của tiền chất
                licensesListNhapKhau.stream().collect(Collectors.groupingBy(License::getProvinceCode)).forEach((key, value) -> {        // key: mã tỉnh thành | value: danh sách giấy phép nhập khẩu tương ứng
                    Map<String, DrugPrecursorStatisticResponseDto> Map_TienChat_ThongTinNhapKhau = new HashMap<>();         // Map thông tin nhập khẩu tiền chất của tỉnh thành: key: mã cas | value: thông tin nhập khẩu tương ứng
                    Set<UUID> SetLicenseNhapKhauId = value.stream().map(License::getId).collect(Collectors.toSet());
                    licenseDrugPrecursors.stream().filter(ele -> SetLicenseNhapKhauId.contains(ele.getLicense().getId()))
                        .collect(Collectors.groupingBy(LicenseDrugPrecursor::getCasCode)).forEach((keyMaTienChat, valueTienChat) -> {       // keyMaTienChat: mã cas | valueTienChat: danh sách LicenseDrugPrecursor tương ứng
                            DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = new DrugPrecursorStatisticResponseDto();
                            valueTienChat.forEach(licenseDrugPrecursor -> {
                                if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(licenseDrugPrecursor.getQuantityUnitCode())){
                                    drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_KGM(
                                        drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM() +
                                            (licenseDrugPrecursor.getQuantity() != null ?
                                                (licenseDrugPrecursor.getQuantity() * licenseDrugPrecursor.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(licenseDrugPrecursor.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                                : 0D)
                                    );
                                }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(licenseDrugPrecursor.getQuantityUnitCode())){
                                    drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_LTR(
                                        drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR() +
                                            (licenseDrugPrecursor.getQuantity() != null ?
                                                (licenseDrugPrecursor.getQuantity() * licenseDrugPrecursor.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(licenseDrugPrecursor.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                                : 0D)
                                    );
                                }
                            });
                            Map_TienChat_ThongTinNhapKhau.put(keyMaTienChat, DrugPrecursorCustomServiceImpl.setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT));
                        });
                    MAP_NhapKhau_ProvcinceCode_ChiTietTienChat.put(key, Map_TienChat_ThongTinNhapKhau);
                });

                Map<String, Map<String, DrugPrecursorStatisticResponseDto>> MAP_XuatKhau_ProvcinceCode_ChiTietTienChat = new HashMap<>();       // Map tỉnh  thành và dữ liệu nhập khẩu từng tiền chất: key: mã tỉnh thành | value: thông tin nhậơ khẩu của tiền chất
                licensesListXuatKhau.stream().collect(Collectors.groupingBy(ele -> ele.getProvinceCode())).forEach((key, value) -> {             // key: mã tỉnh thành | value: danh sách giấy phép xuất khẩu tương ứng
                    Map<String, DrugPrecursorStatisticResponseDto> Map_TienChat_ThongTinXuatKhau = new HashMap<>();         // Map thông tin xuất khẩu tiền chất của tỉnh thành: key: mã cas | value: thông tin xuất khẩu tương ứng
                    Set<UUID> SetLicenseXuatKhauId = value.stream().map(License::getId).collect(Collectors.toSet());
                    licenseDrugPrecursors.stream().filter(ele -> SetLicenseXuatKhauId.contains(ele.getLicense().getId()))
                        .collect(Collectors.groupingBy(ele -> ele.getCasCode())).forEach((keyMaTienChat, valueTienChat) -> {                // keyMaTienChat: mã cas | valueTienChat: danh sách LicenseDrugPrecursor tương ứng
                            DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = new DrugPrecursorStatisticResponseDto();
                            valueTienChat.forEach(licenseDrugPrecursor -> {
                                if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(licenseDrugPrecursor.getQuantityUnitCode())){
                                    drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_KGM(
                                        drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM() +
                                            (licenseDrugPrecursor.getQuantity() != null ?
                                                (licenseDrugPrecursor.getQuantity() * licenseDrugPrecursor.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(licenseDrugPrecursor.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                                : 0D)
                                    );
                                }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(licenseDrugPrecursor.getQuantityUnitCode())){
                                    drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_LTR(
                                        drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR() +
                                            (licenseDrugPrecursor.getQuantity() != null ?
                                                (licenseDrugPrecursor.getQuantity() * licenseDrugPrecursor.getConcentrationMax()/100 * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(licenseDrugPrecursor.getQuantityUnitCode() + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                                : 0D)
                                    );
                                }
                            });
                            Map_TienChat_ThongTinXuatKhau.put(keyMaTienChat, DrugPrecursorCustomServiceImpl.setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT));
                        });
                    MAP_XuatKhau_ProvcinceCode_ChiTietTienChat.put(key, Map_TienChat_ThongTinXuatKhau);
                });

                Cell standardCellChiTietNhapKhau_KGM_Sheet0 = sheet0.getRow(2).getCell(14);
                Cell standardCellChiTietNhapKhau_LRT_Sheet0 = sheet0.getRow(2).getCell(15);
                MAP_NhapKhau_ProvcinceCode_ChiTietTienChat.forEach((provinceCode, map_TienChat_NhapKhau) -> {
                    int rowNumber = MAP_NhapKhau_ProvinceCode_SttRow.get(provinceCode);
                    map_TienChat_NhapKhau.forEach((maTienChat, thongTinNhapKhau) -> {
                        int columnNumber = MAP_NhapKhau_CasCode_SttColumn.get(maTienChat);
                        Row row = sheet0.getRow(rowNumber);
                        if(row == null) row = sheet0.createRow(rowNumber);
                        Cell cellKGM = row.getCell(columnNumber);
                        if(cellKGM == null) cellKGM = row.createCell(columnNumber);
                        this.writeValueToCell(cellKGM, thongTinNhapKhau.getImportInfo().getQuantity_KGM(), standardCellChiTietNhapKhau_KGM_Sheet0.getCellStyle());
                        Cell cellLRT = row.getCell(columnNumber+1);
                        if(cellLRT == null) cellLRT = row.createCell(columnNumber+1);
                        this.writeValueToCell(cellLRT, thongTinNhapKhau.getImportInfo().getQuantity_LTR(), standardCellChiTietNhapKhau_LRT_Sheet0.getCellStyle());
                    });
                });
                Cell standardCellChiTietXuatKhau_KGM_Sheet1 = sheet1.getRow(2).getCell(14);
                Cell standardCellChiTietXuatKhau_LRT_Sheet1 = sheet1.getRow(2).getCell(15);
                MAP_XuatKhau_ProvcinceCode_ChiTietTienChat.forEach((provinceCode, map_TienChat_XuatKhau) -> {
                    int rowNumber = MAP_XuatKhau_ProvinceCode_SttRow.get(provinceCode);
                    map_TienChat_XuatKhau.forEach((maTienChat, thongTinXuatKhau) -> {
                        int columnNumber = MAP_XuatKhau_CasCode_SttColumn.get(maTienChat);
                        Row row = sheet1.getRow(rowNumber);
                        if(row == null) row = sheet1.createRow(rowNumber);
                        Cell cellKGM = row.getCell(columnNumber);
                        if(cellKGM == null) cellKGM = row.createCell(columnNumber);
                        this.writeValueToCell(cellKGM, thongTinXuatKhau.getExportInfo().getQuantity_KGM(), standardCellChiTietXuatKhau_KGM_Sheet1.getCellStyle());
                        Cell cellLRT = row.getCell(columnNumber+1);
                        if(cellLRT == null) cellLRT = row.createCell(columnNumber+1);
                        this.writeValueToCell(cellLRT, thongTinXuatKhau.getExportInfo().getQuantity_LTR(), standardCellChiTietXuatKhau_LRT_Sheet1.getCellStyle());
                    });
                });


                // thêm border cho báng thống kê chi tiết
                this.addBorderToAllCellInCellRange(sheet0, 2, rowNumberTinhThanhDoanhNghiepNhapKhau-1,14, cellNumberTienChatNhapkhau,
                    sheet0.getRow(2).getCell(14));

                this.addBorderToAllCellInCellRange(sheet1, 2, rowNumberTinhThanhDoanhNghiepXuatKhau-1,14, cellNumberTienChatXuatkhau,
                    sheet1.getRow(2).getCell(14));

//                return true;
//            }, SearchCustomServiceImpl.EXECUTOR);

            // thống kê hỗn hợp
//            CompletableFuture<Boolean> thongKeHonHop = CompletableFuture.supplyAsync(() -> {

                Map<Set<String>, DrugPrecursorStatisticResponseDto> Map_NhapKhau_HonHop_KhoiLuong = new HashMap<>();
                Map<Set<String>, DrugPrecursorStatisticResponseDto> Map_XuatKhau_HonHop_KhoiLuong = new HashMap<>();

                licenseDrugPrecursors.stream().collect(Collectors.groupingBy(ele ->
                        Arrays.asList(ele.getLicense().getHinhThuc(), ele.getLicense().getId(),
                            ele.getQuantityUnitCode(), ele.getHsCodeMix(), ele.getTraceName(),
                            ele.getOriginCountryCode(), ele.getContractCompanyName(),
                            ele.getConsignee(), ele.getQuantity())))
                    .forEach((keyArray, values) -> {
                        Set<String> setCasCodeHonHop = values.stream().map(LicenseDrugPrecursor::getCasCode).collect(Collectors.toSet());
                        if(HinhThucHoSoEnum.NhapKhau.equals(keyArray.get(0))){
                            DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = Map_NhapKhau_HonHop_KhoiLuong.getOrDefault(setCasCodeHonHop, new DrugPrecursorStatisticResponseDto());

                            String quantityUnitCode = keyArray.get(2).toString();
                            LicenseDrugPrecursor licenseDrugPrecursor = values.get(0);      // do tính khối lượng của hỗn hợp -> có thể lấy bất cứ phần tử nào vì khối lượng bằng nhau
                            if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(quantityUnitCode)){
                                drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_KGM(
                                    drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_KGM() +
                                        (licenseDrugPrecursor.getQuantity() != null ?
                                            (licenseDrugPrecursor.getQuantity() * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(quantityUnitCode + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                            : 0D)
                                );
                            }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(quantityUnitCode)){
                                drugPrecursorStatisticResponseDto.getImportInfo().setQuantity_LTR(
                                    drugPrecursorStatisticResponseDto.getImportInfo().getQuantity_LTR() +
                                        (licenseDrugPrecursor.getQuantity() != null ?
                                            (licenseDrugPrecursor.getQuantity() * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(quantityUnitCode + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                            : 0D)
                                );
                            }

                            Map_NhapKhau_HonHop_KhoiLuong.put(setCasCodeHonHop, DrugPrecursorCustomServiceImpl.setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT));
                        }else if(HinhThucHoSoEnum.XuatKhau.equals(keyArray.get(0))){
                            DrugPrecursorStatisticResponseDto drugPrecursorStatisticResponseDto = Map_XuatKhau_HonHop_KhoiLuong.getOrDefault(setCasCodeHonHop, new DrugPrecursorStatisticResponseDto());

                            String quantityUnitCode = keyArray.get(2).toString();
                            LicenseDrugPrecursor licenseDrugPrecursor = values.get(0);      // do tính khối lượng của hỗn hợp -> có thể lấy bất cứ phần tử nào vì khối lượng bằng nhau
                            if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.KGM).contains(quantityUnitCode)){
                                drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_KGM(
                                    drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_KGM() +
                                        (licenseDrugPrecursor.getQuantity() != null ?
                                            (licenseDrugPrecursor.getQuantity() * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(quantityUnitCode + "-" + CompanyInfoCustomServiceImpl.KGM, 0D))
                                            : 0D)
                                );
                            }else if(CompanyInfoCustomServiceImpl.MAP_DONVITINHSOLUONG_DONVIQUYDOI.get(CompanyInfoCustomServiceImpl.LTR).contains(quantityUnitCode)){
                                drugPrecursorStatisticResponseDto.getExportInfo().setQuantity_LTR(
                                    drugPrecursorStatisticResponseDto.getExportInfo().getQuantity_LTR() +
                                        (licenseDrugPrecursor.getQuantity() != null ?
                                            (licenseDrugPrecursor.getQuantity() * CompanyInfoCustomServiceImpl.MAP_ConvertQuantityUnit.getOrDefault(quantityUnitCode + "-" + CompanyInfoCustomServiceImpl.LTR, 0D))
                                            : 0D)
                                );
                            }

                            Map_XuatKhau_HonHop_KhoiLuong.put(setCasCodeHonHop, DrugPrecursorCustomServiceImpl.setValueDefaultToDrugPrecursorStatisticResponseDto(drugPrecursorStatisticResponseDto, MAP_QUANTITYUNITCODE_QUANTITYUNIT));
                        }
                    });

                Map<String, Set<String>> Set_NhapKhau_MaCASHonHop_Set = Map_NhapKhau_HonHop_KhoiLuong.keySet().stream().collect(Collectors.toMap(
                    ele -> ele.stream().sorted(String::compareToIgnoreCase).collect(Collectors.joining(";")),
                    ele -> ele
                ));
                Map<String, Set<String>> Set_XuatKhau_MaCASHonHop_Set = Map_XuatKhau_HonHop_KhoiLuong.keySet().stream().collect(Collectors.toMap(
                    ele -> ele.stream().sorted(String::compareToIgnoreCase).collect(Collectors.joining(";")),
                    ele -> ele
                ));
                int rowNumberNhapKhauHonHop = 1;
                int rowNumberXuatKhauHonHop = 1;
                double totalKGM_NhapKhauHonHop = 0D;
                double totalLRT_NhapKhauHonHop = 0D;
                double totalKGM_XuatKhauHonHop = 0D;
                double totalLRT_XuatKhauHonHop = 0D;
                for(String maCasHonHop : Set_NhapKhau_MaCASHonHop_Set.keySet().stream().sorted(String::compareToIgnoreCase).toList()){
                    Set<String> setCasCode = Set_NhapKhau_MaCASHonHop_Set.get(maCasHonHop);
                    String casHonHopName = MAP_CAS_DRUGPRECURSOR.values().stream().filter(ele -> setCasCode.contains(ele.getCasCode()))
                        .sorted((e1, e2) -> e1.getCasCode().compareToIgnoreCase(e2.getCasCode()))
                        .map(DrugPrecursor::getEnglishName).collect(Collectors.joining(";"));
                    rowNumberNhapKhauHonHop++;
                    Row row = sheet2.getRow(rowNumberNhapKhauHonHop);
                    if(row == null) row = sheet2.createRow(rowNumberNhapKhauHonHop);
                    double soLuongKGM = (double)Math.round( Map_NhapKhau_HonHop_KhoiLuong.get(setCasCode).getImportInfo().getQuantity_KGM() * 1000 ) / 1000;
                    double soLuongLRT = (double)Math.round( Map_NhapKhau_HonHop_KhoiLuong.get(setCasCode).getImportInfo().getQuantity_LTR() * 1000 ) / 1000;
                    this.createCell(sheet2, row, standardRowSheet2, 1, casHonHopName, null);
                    this.createCell(sheet2, row, standardRowSheet2, 2, maCasHonHop, null);
                    this.createCell(sheet2, row, standardRowSheet2, 3, soLuongKGM, null);
                    this.createCell(sheet2, row, standardRowSheet2, 4, soLuongLRT, null);

                    totalKGM_NhapKhauHonHop += soLuongKGM;
                    totalLRT_NhapKhauHonHop += soLuongLRT;
                }
                rowNumberNhapKhauHonHop++;
                Row rowTotalHonHopNhapKhau = sheet2.getRow(rowNumberNhapKhauHonHop);
                if(rowTotalHonHopNhapKhau == null) rowTotalHonHopNhapKhau = sheet2.createRow(rowNumberNhapKhauHonHop);
                this.createCell(sheet2, rowTotalHonHopNhapKhau, standardRowSheet2, 2, "Tổng", null);
                this.createCell(sheet2, rowTotalHonHopNhapKhau, standardRowSheet2, 3, (double) Math.round(totalKGM_NhapKhauHonHop * 1000) / 1000, null);
                this.createCell(sheet2, rowTotalHonHopNhapKhau, standardRowSheet2, 4, (double) Math.round(totalLRT_NhapKhauHonHop * 1000) / 1000, null);


                for(String maCasHonHop : Set_XuatKhau_MaCASHonHop_Set.keySet().stream().sorted(String::compareToIgnoreCase).toList()){
                    Set<String> setCasCode = Set_XuatKhau_MaCASHonHop_Set.get(maCasHonHop);
                    String casHonHopName = MAP_CAS_DRUGPRECURSOR.values().stream().filter(ele -> setCasCode.contains(ele.getCasCode()))
                        .sorted((e1, e2) -> e1.getCasCode().compareToIgnoreCase(e2.getCasCode()))
                        .map(DrugPrecursor::getEnglishName).collect(Collectors.joining(";"));
                    rowNumberXuatKhauHonHop++;
                    Row row = sheet3.getRow(rowNumberXuatKhauHonHop);
                    if(row == null) row = sheet3.createRow(rowNumberXuatKhauHonHop);
                    double soLuongKGM = (double)Math.round( Map_XuatKhau_HonHop_KhoiLuong.get(setCasCode).getExportInfo().getQuantity_KGM() * 1000 ) / 1000;
                    double soLuongLRT = (double)Math.round( Map_XuatKhau_HonHop_KhoiLuong.get(setCasCode).getExportInfo().getQuantity_LTR() * 1000 ) / 1000;
                    this.createCell(sheet3, row, standardRowSheet3, 1, casHonHopName, null);
                    this.createCell(sheet3, row, standardRowSheet3, 2, maCasHonHop, null);
                    this.createCell(sheet3, row, standardRowSheet3, 3, soLuongKGM, null);
                    this.createCell(sheet3, row, standardRowSheet3, 4, soLuongLRT, null);

                    totalKGM_XuatKhauHonHop += soLuongKGM;
                    totalLRT_XuatKhauHonHop += soLuongLRT;
                }
                rowNumberXuatKhauHonHop++;
                Row rowTotalHonHopXuatKhau = sheet3.getRow(rowNumberXuatKhauHonHop);
                if(rowTotalHonHopXuatKhau == null) rowTotalHonHopXuatKhau = sheet3.createRow(rowNumberXuatKhauHonHop);
                this.createCell(sheet3, rowTotalHonHopXuatKhau, standardRowSheet3, 2, "Tổng", null);
                this.createCell(sheet3, rowTotalHonHopXuatKhau, standardRowSheet3, 3, (double) Math.round(totalKGM_XuatKhauHonHop * 1000) / 1000, null);
                this.createCell(sheet3, rowTotalHonHopXuatKhau, standardRowSheet3, 4, (double) Math.round(totalLRT_XuatKhauHonHop * 1000) / 1000, null);


//                return true;
//            }, SearchCustomServiceImpl.EXECUTOR);


//            thongKeTienChat.get();
//            thongKeHonHop.get();

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            try
            {
                workbook.write(byteArrayOutputStream);
                return FileCustomDto.builder()
                    .fileName("Bao_Cao_Xuat_Nhap_Khau_Tien_Chat_Cong_Nghiep.xlsx")
                    .bytes(byteArrayOutputStream.toByteArray())
                    .build();
            }catch (Exception ex){
                log.error(ex.getMessage(), ex);
                throw ex;
            }finally {
                byteArrayOutputStream.close();
                workbook.close();
            }
        } catch (Exception ex){
            log.error(ex.getMessage(), ex);
            throw ex;
        } finally {
            baos.close();
            fileInputStreamTemplate.close();
        }
    }


    // utils excel \\

    /**
     * Hàm thực hiện tại cell merge và viết dữ liệu vào trong excel
     * @param sheet         : sheet viêt dữ liệu
     * @param firstRow      : dòng đầu tiên merge
     * @param lastRow       : dòng kết thúc merge
     * @param firstColumn   : cột đầu tiên merge
     * @param lastColumn    : cột kết thúc merge
     * @param valueOfCell   : giá trị cần viết vào
     * @param cellStyle     : style của ô cần viết dữ liệu
     */
    private void createMergeCell(XSSFSheet sheet, int firstRow, int lastRow, int firstColumn, int lastColumn, Object valueOfCell, CellStyle cellStyle){
        try {
            sheet.addMergedRegion(new CellRangeAddress(firstRow, lastRow, firstColumn, lastColumn));
        }catch (IllegalStateException ex){
            // lỗi nếu đã merge sẵn rồi -> thì bỏ quả
            log.error(ex.getMessage(), ex);
        }
        Row row = sheet.getRow(firstRow);
        if(row == null) row = sheet.createRow(firstColumn);
        Cell cell = row.getCell(firstColumn);
        if(cell == null) cell = row.createCell(firstColumn);
        this.writeValueToCell(cell, valueOfCell, cellStyle);
    }

    /**
     * hàm thực hiện viết dữ liệu vào cell trong excel
     * @param sheet         : sheet viết dữ liệu
     * @param row           : dòng viết dữ liệu
     * @param standardRow   : dòng dữ liệu mẫu (chứa style mẫu)
     * @param columnCount   : số thứ tự cột cần viết dữ liệu
     * @param valueOfCell   : dữ liệu cần viết
     * @param style         : style của ô cần viết dữ liệu (nếu có hoặc nếu ko có dữ liệu mẫu standardRow)
     */
    private void createCell(XSSFSheet sheet, Row row, Row standardRow,int columnCount, Object valueOfCell, CellStyle style){
        if(standardRow != null){
            style = standardRow.getCell(columnCount).getCellStyle();
        }
        sheet.autoSizeColumn(columnCount);
        Cell cell = row.createCell(columnCount);
        if(cell == null) cell = row.createCell(columnCount);
        this.writeValueToCell(cell, valueOfCell, style);
    }

    /**
     * Hàm viết giá trị vào ô(cell) trong excel
     * @param cell          : ô (cell) cần viết dữ liệu
     * @param valueOfCell   : gía trị dữ liệu cần viết
     * @param style         : style của ô cần viết dữ lệu
     */
    private void writeValueToCell(Cell cell, Object valueOfCell, CellStyle style){
        if(valueOfCell instanceof  Integer){
            cell.setCellValue((Integer) valueOfCell);
        }else if(valueOfCell instanceof Long){
            cell.setCellValue((Long) valueOfCell);
        }else if(valueOfCell instanceof String){
            cell.setCellValue((String) valueOfCell);
        }else if(valueOfCell instanceof Double){
            cell.setCellValue((Double) valueOfCell);
        }else if(valueOfCell instanceof Float){
            cell.setCellValue((Float) valueOfCell);
        }else if(valueOfCell instanceof Date){
            cell.setCellValue((Date) valueOfCell);
        }else if(valueOfCell instanceof Instant){
            cell.setCellValue(Date.from((Instant) valueOfCell));
        }else{
            cell.setCellValue((String) valueOfCell);
        }
        cell.setCellStyle(style);
    }

    /**
     *  hàm thực hiện thêm border cho tất cả các ô trong khoảng range
     * @param sheet         : sheet cần chỉnh border
     * @param firstRow      : dòng đầu của khoảng range range cần thêm border
     * @param lastRow       : dòng cuối cuủa khoảng range range cần thêm border
     * @param firstColumn   : cột đầu của khoảng range range cần thêm border
     * @param lastColumn    : cột cuối của khoảng range cần thêm border
     * @param standardCell  : cell định dạng chuẩn để clone border
     */
    private void addBorderToAllCellInCellRange(XSSFSheet sheet, int firstRow, int lastRow, int firstColumn, int lastColumn,
                                               Cell standardCell){
        System.out.println("DuowngTora: border to sheet: " + sheet.getSheetName());
        for(int i=firstRow; i<=lastRow; i++){
            Row row = sheet.getRow(i);
            if(row == null) {
                row = sheet.createRow(i);
                System.out.println("DuowngTora: create row: " + row.getRowNum());
            }
            for(int j=firstColumn; j<=lastColumn; j++){
                Cell cell = row.getCell(j);
                if(cell == null){
                    cell = row.createCell(j);
                    System.out.println("Create cell: " + cell.getAddress());
                }
                System.out.println("Add border to cell: " + cell.getAddress());
                cell.setCellStyle(standardCell.getCellStyle());
//                cell.getCellStyle().setBorderTop(standardCell.getCellStyle().getBorderTop());
//                cell.getCellStyle().setBorderBottom(standardCell.getCellStyle().getBorderBottom());
//                cell.getCellStyle().setBorderLeft(standardCell.getCellStyle().getBorderLeft());
//                cell.getCellStyle().setBorderRight(standardCell.getCellStyle().getBorderRight());
            }
        }
    }

    // utils \\


    private List<Object[]> getDetailsByHinhThuc(DocumentStatisticDTO documentStatisticDTO, Pageable pageable) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> criteriaQuery = builder.createQuery(Object[].class);

        Root<Document> document = criteriaQuery.from(Document.class);

        Expression<String> provinceName = document.get(Document_.PROVINCE_NAME);
        Expression<Long> importCount = builder.sum(builder.<Long>selectCase()
            .when(builder.equal(document.get(Document_.HINH_THUC), HinhThucHoSoEnum.NhapKhau), 1L)
            .otherwise(0L));
        Expression<Long> exportCount = builder.sum(builder.<Long>selectCase()
            .when(builder.equal(document.get(Document_.HINH_THUC), HinhThucHoSoEnum.XuatKhau), 1L)
            .otherwise(0L));

        criteriaQuery.multiselect(provinceName, importCount, exportCount);

        List<Predicate> predicates = new ArrayList<>();
        if (documentStatisticDTO.getImExportStartDate() != null) {
            predicates.add(builder.greaterThanOrEqualTo(document.get(Document_.IM_EXPORT_START_DATE), documentStatisticDTO.getImExportStartDate()));
        }
        if (documentStatisticDTO.getImExportEndDate() != null) {
            predicates.add(builder.lessThanOrEqualTo(document.get(Document_.IM_EXPORT_END_DATE), documentStatisticDTO.getImExportEndDate()));
        }
        predicates.add(builder.or(
            builder.equal(document.get(Document_.HINH_THUC), HinhThucHoSoEnum.NhapKhau),
            builder.equal(document.get(Document_.HINH_THUC), HinhThucHoSoEnum.XuatKhau)
        ));

        criteriaQuery.where(predicates.toArray(new Predicate[predicates.size()]));
        criteriaQuery.groupBy(provinceName);

        Query query = entityManager.createQuery(criteriaQuery);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        return query.getResultList();
    }

    /**
     * Hàm thực hiện tìm kiếm dữ liệu licenseDrugPrecursor theo điều kiện tìm kiếm ờ màn dashBoard
     * @param drugPrecursorStatisticSearchDto
     * @return
     */
    private List<LicenseDrugPrecursor> searchLicenseDrugPrecursor(DrugPrecursorStatisticSearchDto drugPrecursorStatisticSearchDto){
        List<LicenseDrugPrecursor> licenseDrugPrecursorList = new ArrayList<>();

        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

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
