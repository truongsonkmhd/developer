//package vn.gov.moit.utils;
//
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
//import vn.gov.moit.domain.enumeration.LoaiGiayToMuaBanEnum;
//import vn.gov.moit.domain.enumeration.LoaiHinhEnum;
//import vn.gov.moit.domain.enumeration.LoaiHoSoEnum;
//import vn.gov.moit.service.dto.custom.request.ws.WsDocumentDto;
//import vn.gov.moit.util.ObjectUtil;
//
//import java.time.Instant;
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//
//@WebMvcTest(ObjectUtil.class)
//public class ObjectUtilTest {
//
//    @Autowired
//    ObjectUtil objectUtil;
//
//    private final Instant now = Instant.now();
//    private final Instant after_now_1_hour = now.plus(1, ChronoUnit.HOURS);
//
//    // danh sách các trường dữ liệu cần so sánh trong Document
//    private final List<String> DOCUMENT_FIELDS_COMPARE = List.of(
//        WsDocumentDto.Fields.nswCode, WsDocumentDto.Fields.documentTypeName,
//        WsDocumentDto.Fields.documentTypeCode, WsDocumentDto.Fields.taxCode,
//        WsDocumentDto.Fields.companyName, WsDocumentDto.Fields.address, WsDocumentDto.Fields.companyPhoneNumber,
//        WsDocumentDto.Fields.companyFax, WsDocumentDto.Fields.companyEmail, WsDocumentDto.Fields.provinceCode,
//        WsDocumentDto.Fields.provinceName, WsDocumentDto.Fields.districtCode, WsDocumentDto.Fields.districtName,
//        WsDocumentDto.Fields.wardCode, WsDocumentDto.Fields.wardName, WsDocumentDto.Fields.certBussinessRegistryNumber,
//        WsDocumentDto.Fields.certBussinessRegistryIssuedBy, WsDocumentDto.Fields.certBussinessRegistryIssuedDate,
//        WsDocumentDto.Fields.loaiHinh, WsDocumentDto.Fields.purpose, WsDocumentDto.Fields.imExportStartDate, WsDocumentDto.Fields.imExportEndDate,
//        WsDocumentDto.Fields.imExportNumberOfTimes, WsDocumentDto.Fields.hinhThuc, WsDocumentDto.Fields.loaiHoSo, WsDocumentDto.Fields.licensedNumber,
//        WsDocumentDto.Fields.loaiGiayToMuaBan, WsDocumentDto.Fields.contractNumber, WsDocumentDto.Fields.contractSignedDate,
//        WsDocumentDto.Fields.contractCompanyName
//    );
//
//    private WsDocumentDto mockWDocumentDto1(){
//        WsDocumentDto result = new WsDocumentDto();
//
//        result.setNswCode("NswCode_01");
//        result.setDocumentTypeName("Xuất Nhập Khẩu Tiền Chất Công Nghiệp");
//        result.setDocumentTypeCode("BCT06000006");
//        result.setTaxCode("TaxCode_01");
//        result.setCompanyName("Companyname_01");
//        result.setAddress("Address_01");
//        result.setCompanyPhoneNumber("CompanyPhoneNumber_01");
//        result.setCompanyFax("CompanyFax_01");
//        result.setCompanyEmail("CompanyEmail_01");
//        result.setProvinceCode("ProvinceCode_01");
//        result.setProvinceName("ProvinceName_01");
//        result.setDistrictCode("DistrictCode_01");
//        result.setDistrictName("DistrictName_01");
//        result.setWardCode("WardCode_01");
//        result.setWardName("WardName_01");
//        result.setCertBussinessRegistryNumber("CertBussinessRegistryNumber_01");
//        result.setCertBussinessRegistryIssuedDate(now);
//        result.setCertBussinessRegistryIssuedBy("CertBussinessRegistryIssuedBy_01");
//        result.setLoaiHinh(LoaiHinhEnum.KinhDoanh);
//        result.setPurpose("Purpose_01");
//        result.setImExportStartDate(now);
//        result.setImExportEndDate(after_now_1_hour);
//        result.setImExportNumberOfTimes(1);
//        result.setHinhThuc(HinhThucHoSoEnum.NhapKhau);
//        result.setLoaiHoSo(LoaiHoSoEnum.HoSoCapMoi);
//        result.setLicensedNumber("LicensedNumber_01");
//        result.setLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum.ThoaThuanMuaBan);
//        result.setContractNumber("ContractNumber_01");
//        result.setContractSignedDate(now);
//        result.setContractCompanyName("ContractCompanyName_01");
//
//        return result;
//    }
//
//    private WsDocumentDto mockWDocumentDto2(){
//        WsDocumentDto result = new WsDocumentDto();
//
//        result.setNswCode("NswCode_02");
//        result.setDocumentTypeName("Xuất Nhập Khẩu Tiền Chất Công Nghiệp");
//        result.setDocumentTypeCode("BCT06000007");
//        result.setTaxCode("TaxCode_02");
//        result.setCompanyName("Companyname_02");
//        result.setAddress("Address_02");
//        result.setCompanyPhoneNumber("CompanyPhoneNumber_02");
//        result.setCompanyFax("CompanyFax_02");
//        result.setCompanyEmail("CompanyEmail_02");
//        result.setProvinceCode("ProvinceCode_02");
//        result.setProvinceName("ProvinceName_02");
//        result.setDistrictCode("DistrictCode_02");
//        result.setDistrictName("DistrictName_02");
//        result.setWardCode("WardCode_02");
//        result.setWardName("WardName_02");
//        result.setCertBussinessRegistryNumber("CertBussinessRegistryNumber_02");
//        result.setCertBussinessRegistryIssuedDate(now.plus(1, ChronoUnit.HOURS));
//        result.setCertBussinessRegistryIssuedBy("CertBussinessRegistryIssuedBy_02");
//        result.setLoaiHinh(LoaiHinhEnum.SanXuat);
//        result.setPurpose("Purpose_02");
//        result.setImExportStartDate(now.plus(1, ChronoUnit.HOURS));
//        result.setImExportEndDate(after_now_1_hour.plus(1, ChronoUnit.HOURS));
//        result.setImExportNumberOfTimes(2);
//        result.setHinhThuc(HinhThucHoSoEnum.XuatKhau);
//        result.setLoaiHoSo(LoaiHoSoEnum.HoSoGiaHan);
//        result.setLicensedNumber("LicensedNumber_02");
//        result.setLoaiGiayToMuaBan(LoaiGiayToMuaBanEnum.HopDong);
//        result.setContractNumber("ContractNumber_02");
//        result.setContractSignedDate(now.plus(1, ChronoUnit.HOURS));
//        result.setContractCompanyName("ContractCompanyName_02");
//
//        return result;
//    }
//
//
//    // th 2 object giống nhau
//    @Test
//    public void Test_ComparingObject_WhenDataIsSame(){
//        WsDocumentDto obj1 = mockWDocumentDto1();
//        WsDocumentDto obj2 = mockWDocumentDto1();
//
//        List<ObjectUtil.ObjectDiffResult> resultCompare = this.objectUtil.comparingObject(obj1, obj2, DOCUMENT_FIELDS_COMPARE);
//
//
//        Assertions.assertFalse(resultCompare.isEmpty());
////        Assertions.assertTrue(resultCompare.isEmpty());
//    }
//
//    // th 2 object khác nhau toàn bộ các filed
//    @Test
//    public void Test_ComparingObject_WhenDataIsAllFieldDifference(){
//        WsDocumentDto obj1 = mockWDocumentDto1();
//        WsDocumentDto obj2 = mockWDocumentDto2();
//
//        List<ObjectUtil.ObjectDiffResult> resultCompare = this.objectUtil.comparingObject(obj1, obj2, DOCUMENT_FIELDS_COMPARE);
//
//        Assertions.assertFalse(resultCompare.isEmpty());
////        Assertions.assertEquals(resultCompare.size(), DOCUMENT_FIELDS_COMPARE.size());
//    }
//}
