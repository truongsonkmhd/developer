package vn.gov.moit.domain;

import java.util.UUID;

public class ProcessDocTestSamples {

    public static ProcessDoc getProcessDocSample1() {
        return new ProcessDoc().id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa")).code("code1").name("name1");
    }

    public static ProcessDoc getProcessDocSample2() {
        return new ProcessDoc().id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367")).code("code2").name("name2");
    }

    public static ProcessDoc getProcessDocRandomSampleGenerator() {
        return new ProcessDoc().id(UUID.randomUUID()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
