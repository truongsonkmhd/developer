package vn.gov.moit.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class LicenseTestSamples {

    private static final Random random = new Random();
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static License getLicenseSample1() {
        return new License()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .name("name1")
            .code("code1")
            .version(1)
            .issuedByName("issuedByName1")
            .governingBodyName("governingBodyName1")
            .signName("signName1")
            .licenseNumber("licenseNumber1")
            .idInFileServer(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .licenseFileName("licenseFileName1")
            .purpose("purpose1")
            .transportationInfo("transportationInfo1")
            .imExportNumberOfTimes(1)
            .imExportDateAndNumberOfTimes("imExportDateAndNumberOfTimes1")
            .soHuuLoaiGiayToMuaBan("soHuuLoaiGiayToMuaBan1")
            .contractNumber("contractNumber1")
            .contractCompanyName("contractCompanyName1")
            .textDeligateSign("textDeligateSign1")
            .textRankSign("textRankSign1")
            .address("address1")
            .provinceCode("provinceCode1")
            .districtCode("districtCode1")
            .wardCode("wardCode1")
            .taxCode("taxCode1")
            .createdName("createdName1")
            .modifiedName("modifiedName1");
    }

    public static License getLicenseSample2() {
        return new License()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .name("name2")
            .code("code2")
            .version(2)
            .issuedByName("issuedByName2")
            .governingBodyName("governingBodyName2")
            .signName("signName2")
            .licenseNumber("licenseNumber2")
            .idInFileServer(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .licenseFileName("licenseFileName2")
            .purpose("purpose2")
            .transportationInfo("transportationInfo2")
            .imExportNumberOfTimes(2)
            .imExportDateAndNumberOfTimes("imExportDateAndNumberOfTimes2")
            .soHuuLoaiGiayToMuaBan("soHuuLoaiGiayToMuaBan2")
            .contractNumber("contractNumber2")
            .contractCompanyName("contractCompanyName2")
            .textDeligateSign("textDeligateSign2")
            .textRankSign("textRankSign2")
            .address("address2")
            .provinceCode("provinceCode2")
            .districtCode("districtCode2")
            .wardCode("wardCode2")
            .taxCode("taxCode2")
            .createdName("createdName2")
            .modifiedName("modifiedName2");
    }

    public static License getLicenseRandomSampleGenerator() {
        return new License()
            .id(UUID.randomUUID())
            .name(UUID.randomUUID().toString())
            .code(UUID.randomUUID().toString())
            .version(intCount.incrementAndGet())
            .issuedByName(UUID.randomUUID().toString())
            .governingBodyName(UUID.randomUUID().toString())
            .signName(UUID.randomUUID().toString())
            .licenseNumber(UUID.randomUUID().toString())
            .idInFileServer(UUID.randomUUID())
            .licenseFileName(UUID.randomUUID().toString())
            .purpose(UUID.randomUUID().toString())
            .transportationInfo(UUID.randomUUID().toString())
            .imExportNumberOfTimes(intCount.incrementAndGet())
            .imExportDateAndNumberOfTimes(UUID.randomUUID().toString())
            .soHuuLoaiGiayToMuaBan(UUID.randomUUID().toString())
            .contractNumber(UUID.randomUUID().toString())
            .contractCompanyName(UUID.randomUUID().toString())
            .textDeligateSign(UUID.randomUUID().toString())
            .textRankSign(UUID.randomUUID().toString())
            .address(UUID.randomUUID().toString())
            .provinceCode(UUID.randomUUID().toString())
            .districtCode(UUID.randomUUID().toString())
            .wardCode(UUID.randomUUID().toString())
            .taxCode(UUID.randomUUID().toString())
            .createdName(UUID.randomUUID().toString())
            .modifiedName(UUID.randomUUID().toString());
    }
}
