package vn.gov.moit.service.custom.excel.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.moit.domain.District;
import vn.gov.moit.domain.DrugPrecursor;
import vn.gov.moit.domain.Province;
import vn.gov.moit.domain.Ward;
import vn.gov.moit.repository.DistrictRepository;
import vn.gov.moit.repository.DrugPrecursorRepository;
import vn.gov.moit.repository.ProvinceRepository;
import vn.gov.moit.repository.WardRepository;
import vn.gov.moit.service.custom.excel.IExcelCustomService;
import vn.gov.moit.service.dto.custom.request.excel.ImportExcelOption;
import vn.gov.moit.util.ExcelUtil;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@RequiredArgsConstructor
@Slf4j

@Service
public class ExcelCustomServiceImpl implements IExcelCustomService {

    private final ExcelUtil excelUtil;

    private final ProvinceRepository provinceRepository;
    private final DistrictRepository districtRepository;
    private final WardRepository wardRepository;
    private final DrugPrecursorRepository drugPrecursorRepository;


    @Override
    @Transactional
    public Boolean importProvinceFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException {
        InputStream inputStream =  new BufferedInputStream(file.getInputStream());
        List<Province> listProvince = this.excelUtil.readExcelFile(inputStream, importExcelOption.getMapFieldNameAndColumnNumber(), Province.class);
        listProvince.forEach(province -> {
            Optional<Province> provinceInDB = this.provinceRepository.findByCode(province.getCode());
            if(provinceInDB.isPresent()){
                province.setId(provinceInDB.orElseThrow().getId());
            }
            this.provinceRepository.save(province);
        });
        return true;
    }

    @Override
    @Transactional
    public Boolean importDistrictFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException {
        InputStream inputStream =  new BufferedInputStream(file.getInputStream());
        List<District> listDistrict = this.excelUtil.readExcelFile(inputStream, importExcelOption.getMapFieldNameAndColumnNumber(), District.class);
        Map<String, Province> MAP_Code_Province = new HashMap<>();
        listDistrict.forEach(district -> {
            Optional<District> districtInDB = this.districtRepository.findByCode(district.getCode());
            if(districtInDB.isPresent()){
                district.setId(districtInDB.orElseThrow().getId());
            }
            Province province = null;
            if(MAP_Code_Province.containsKey(district.getProvinceCode())){
                province = MAP_Code_Province.get(district.getProvinceCode());
            }else{
                province = this.provinceRepository.findByCode(district.getProvinceCode()).orElseThrow();
                MAP_Code_Province.put(province.getCode(), province);
            }
            district.setProvince(province);
            this.districtRepository.save(district);
        });
        return true;
    }

    @Override
    @Transactional
    public Boolean importWardFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException {
        InputStream inputStream =  new BufferedInputStream(file.getInputStream());
        List<Ward> listWard = this.excelUtil.readExcelFile(inputStream, importExcelOption.getMapFieldNameAndColumnNumber(), Ward.class);
        Map<String, District> MAP_Code_District = new HashMap<>();
        listWard.parallelStream().forEach(ward -> {
            Optional<Ward> wardInDB = this.wardRepository.findByCode(ward.getCode());
            if(wardInDB.isPresent()){
                ward.setId(wardInDB.orElseThrow().getId());
            }
            District district = null;
//            if(MAP_Code_District.containsKey(ward.getDistrictCode())){
//                district = MAP_Code_District.get(ward.getDistrictCode());
//            }else{
//                district = this.districtRepository.findByCode(ward.getDistrictCode()).orElseThrow();
//                MAP_Code_District.put(district.getCode(), district);
//            }
//            ward.setDistrict(district);
            this.wardRepository.save(ward);
        });
        return true;
    }

    @Override
    @Transactional
    public Boolean importDrugPrecursorFromFile(MultipartFile file, ImportExcelOption importExcelOption) throws IOException {
        InputStream inputStream =  new BufferedInputStream(file.getInputStream());
        List<DrugPrecursor> listDrugPrecursors = this.excelUtil.readExcelFile(inputStream, importExcelOption.getMapFieldNameAndColumnNumber(), DrugPrecursor.class);
        listDrugPrecursors.forEach(drugPrecursor -> {
            Optional<DrugPrecursor> drugPrecursorInDB = this.drugPrecursorRepository.findByCasCode(drugPrecursor.getCasCode());
            if(drugPrecursorInDB.isPresent()){
                drugPrecursor.setId(drugPrecursorInDB.orElseThrow().getId());
            }
            this.drugPrecursorRepository.save(drugPrecursor);
        });
        return true;
    }
}
