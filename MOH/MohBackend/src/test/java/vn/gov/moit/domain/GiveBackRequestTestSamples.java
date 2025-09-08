package vn.gov.moit.domain;

import java.util.UUID;

public class GiveBackRequestTestSamples {

    public static GiveBackRequest getGiveBackRequestSample1() {
        return new GiveBackRequest()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .reason("reason1")
            .senderName("senderName1")
            .senderCode("senderCode1")
            .processerName("processerName1")
            .processerCode("processerCode1")
//            .originalFileName("originalFileName1")
            .extension("extension1")
            .idInFileServer(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .link("link1");
    }

    public static GiveBackRequest getGiveBackRequestSample2() {
        return new GiveBackRequest()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .reason("reason2")
            .senderName("senderName2")
            .senderCode("senderCode2")
            .processerName("processerName2")
            .processerCode("processerCode2")
//            .originalFileName("originalFileName2")
            .extension("extension2")
            .idInFileServer(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .link("link2");
    }

    public static GiveBackRequest getGiveBackRequestRandomSampleGenerator() {
        return new GiveBackRequest()
            .id(UUID.randomUUID())
            .reason(UUID.randomUUID().toString())
            .senderName(UUID.randomUUID().toString())
            .senderCode(UUID.randomUUID().toString())
            .processerName(UUID.randomUUID().toString())
            .processerCode(UUID.randomUUID().toString())
//            .originalFileName(UUID.randomUUID().toString())
            .extension(UUID.randomUUID().toString())
            .idInFileServer(UUID.randomUUID())
            .link(UUID.randomUUID().toString());
    }
}
