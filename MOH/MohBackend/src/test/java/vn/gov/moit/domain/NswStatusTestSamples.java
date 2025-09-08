package vn.gov.moit.domain;

import java.util.UUID;

public class NswStatusTestSamples {

    public static NswStatus getNswStatusSample1() {
        return new NswStatus().id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa")).name("name1").code("code1");
    }

    public static NswStatus getNswStatusSample2() {
        return new NswStatus().id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367")).name("name2").code("code2");
    }

    public static NswStatus getNswStatusRandomSampleGenerator() {
        return new NswStatus().id(UUID.randomUUID()).name(UUID.randomUUID().toString()).code(UUID.randomUUID().toString());
    }
}
