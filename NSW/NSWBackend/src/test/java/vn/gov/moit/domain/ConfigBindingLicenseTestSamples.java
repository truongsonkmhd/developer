package vn.gov.moit.domain;

import java.util.UUID;

public class ConfigBindingLicenseTestSamples {

    public static ConfigBindingLicense getConfigBindingLicenseSample1() {
        return new ConfigBindingLicense()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .symbol("symbol1")
            .dataLink("dataLink1");
    }

    public static ConfigBindingLicense getConfigBindingLicenseSample2() {
        return new ConfigBindingLicense()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .symbol("symbol2")
            .dataLink("dataLink2");
    }

    public static ConfigBindingLicense getConfigBindingLicenseRandomSampleGenerator() {
        return new ConfigBindingLicense().id(UUID.randomUUID()).symbol(UUID.randomUUID().toString()).dataLink(UUID.randomUUID().toString());
    }
}
