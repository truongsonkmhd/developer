package vn.gov.moit.domain;

import java.util.UUID;

public class UserInDocumentTestSamples {

    public static UserInDocument getUserInDocumentSample1() {
        return new UserInDocument()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .documentNswCode("documentNswCode1")
            .documentCode("documentCode1")
            .userFullName("userFullName1")
            .userCode("userCode1");
    }

    public static UserInDocument getUserInDocumentSample2() {
        return new UserInDocument()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .documentNswCode("documentNswCode2")
            .documentCode("documentCode2")
            .userFullName("userFullName2")
            .userCode("userCode2");
    }

    public static UserInDocument getUserInDocumentRandomSampleGenerator() {
        return new UserInDocument()
            .id(UUID.randomUUID())
            .documentNswCode(UUID.randomUUID().toString())
            .documentCode(UUID.randomUUID().toString())
            .userFullName(UUID.randomUUID().toString())
            .userCode(UUID.randomUUID().toString());
    }
}
