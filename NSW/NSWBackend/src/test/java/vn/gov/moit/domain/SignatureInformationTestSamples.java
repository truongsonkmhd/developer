package vn.gov.moit.domain;

import java.util.UUID;

public class SignatureInformationTestSamples {

    public static SignatureInformation getSignatureInformationSample1() {
        return new SignatureInformation().id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa")).name("name1").code("code1");
    }

    public static SignatureInformation getSignatureInformationSample2() {
        return new SignatureInformation().id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367")).name("name2").code("code2");
    }

    public static SignatureInformation getSignatureInformationRandomSampleGenerator() {
        return new SignatureInformation().id(UUID.randomUUID()).name(UUID.randomUUID().toString()).code(UUID.randomUUID().toString());
    }
}
