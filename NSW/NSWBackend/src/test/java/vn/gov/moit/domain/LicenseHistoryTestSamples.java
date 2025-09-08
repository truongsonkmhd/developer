package vn.gov.moit.domain;

import java.util.UUID;

public class LicenseHistoryTestSamples {

    public static LicenseHistory getLicenseHistorySample1() {
        return new LicenseHistory()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .action("action1")
            .title("title1")
            .content("content1")
            .processorName("processorName1")
            .processorCode("processorCode1");
    }

    public static LicenseHistory getLicenseHistorySample2() {
        return new LicenseHistory()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .action("action2")
            .title("title2")
            .content("content2")
            .processorName("processorName2")
            .processorCode("processorCode2");
    }

    public static LicenseHistory getLicenseHistoryRandomSampleGenerator() {
        return new LicenseHistory()
            .id(UUID.randomUUID())
            .action(UUID.randomUUID().toString())
            .title(UUID.randomUUID().toString())
            .content(UUID.randomUUID().toString())
            .processorName(UUID.randomUUID().toString())
            .processorCode(UUID.randomUUID().toString());
    }
}
