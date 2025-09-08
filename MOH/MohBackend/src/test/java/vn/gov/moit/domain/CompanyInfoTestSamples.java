package vn.gov.moit.domain;

import java.util.UUID;

public class CompanyInfoTestSamples {

    public static CompanyInfo getCompanyInfoSample1() {
        return new CompanyInfo()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .taxCode("taxCode1")
            .companyName("companyName1")
            .address("address1")
            .companyPhoneNumber("companyPhoneNumber1")
            .companyFax("companyFax1")
            .companyEmail("companyEmail1")
            .provinceCode("provinceCode1")
            .provinceName("provinceName1")
            .districtCode("districtCode1")
            .districtName("districtName1")
            .wardCode("wardCode1")
            .wardName("wardName1")
            .representativeName("representativeName1")
            .contactName("contactName1")
            .contactEmail("contactEmail1")
            .contactPhoneNumber("contactPhoneNumber1")
            .certBussinessRegistryNumber("certBussinessRegistryNumber1")
            .certBussinessRegistryIssuedBy("certBussinessRegistryIssuedBy1");
    }

    public static CompanyInfo getCompanyInfoSample2() {
        return new CompanyInfo()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .taxCode("taxCode2")
            .companyName("companyName2")
            .address("address2")
            .companyPhoneNumber("companyPhoneNumber2")
            .companyFax("companyFax2")
            .companyEmail("companyEmail2")
            .provinceCode("provinceCode2")
            .provinceName("provinceName2")
            .districtCode("districtCode2")
            .districtName("districtName2")
            .wardCode("wardCode2")
            .wardName("wardName2")
            .representativeName("representativeName2")
            .contactName("contactName2")
            .contactEmail("contactEmail2")
            .contactPhoneNumber("contactPhoneNumber2")
            .certBussinessRegistryNumber("certBussinessRegistryNumber2")
            .certBussinessRegistryIssuedBy("certBussinessRegistryIssuedBy2");
    }

    public static CompanyInfo getCompanyInfoRandomSampleGenerator() {
        return new CompanyInfo()
            .id(UUID.randomUUID())
            .taxCode(UUID.randomUUID().toString())
            .companyName(UUID.randomUUID().toString())
            .address(UUID.randomUUID().toString())
            .companyPhoneNumber(UUID.randomUUID().toString())
            .companyFax(UUID.randomUUID().toString())
            .companyEmail(UUID.randomUUID().toString())
            .provinceCode(UUID.randomUUID().toString())
            .provinceName(UUID.randomUUID().toString())
            .districtCode(UUID.randomUUID().toString())
            .districtName(UUID.randomUUID().toString())
            .wardCode(UUID.randomUUID().toString())
            .wardName(UUID.randomUUID().toString())
            .representativeName(UUID.randomUUID().toString())
            .contactName(UUID.randomUUID().toString())
            .contactEmail(UUID.randomUUID().toString())
            .contactPhoneNumber(UUID.randomUUID().toString())
            .certBussinessRegistryNumber(UUID.randomUUID().toString())
            .certBussinessRegistryIssuedBy(UUID.randomUUID().toString());
    }
}
