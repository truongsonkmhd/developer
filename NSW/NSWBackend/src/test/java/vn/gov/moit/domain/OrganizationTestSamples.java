package vn.gov.moit.domain;

import java.util.UUID;

public class OrganizationTestSamples {

    public static Organization getOrganizationSample1() {
        return new Organization()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .name("name1")
            .code("code1")
            .parentId(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .createdName("createdName1")
            .modifiedName("modifiedName1")
            .deletedName("deletedName1");
    }

    public static Organization getOrganizationSample2() {
        return new Organization()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .name("name2")
            .code("code2")
            .parentId(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .createdName("createdName2")
            .modifiedName("modifiedName2")
            .deletedName("deletedName2");
    }

    public static Organization getOrganizationRandomSampleGenerator() {
        return new Organization()
            .id(UUID.randomUUID())
            .name(UUID.randomUUID().toString())
            .code(UUID.randomUUID().toString())
            .parentId(UUID.randomUUID())
            .createdName(UUID.randomUUID().toString())
            .modifiedName(UUID.randomUUID().toString())
            .deletedName(UUID.randomUUID().toString());
    }
}
