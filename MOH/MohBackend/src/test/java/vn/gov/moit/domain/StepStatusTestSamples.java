package vn.gov.moit.domain;

import java.util.UUID;

public class StepStatusTestSamples {

    public static StepStatus getStepStatusSample1() {
        return new StepStatus()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .name("name1")
            .code("code1")
            .description("description1")
            .createdName("createdName1")
            .modifiedName("modifiedName1")
            .deletedName("deletedName1");
    }

    public static StepStatus getStepStatusSample2() {
        return new StepStatus()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .name("name2")
            .code("code2")
            .description("description2")
            .createdName("createdName2")
            .modifiedName("modifiedName2")
            .deletedName("deletedName2");
    }

    public static StepStatus getStepStatusRandomSampleGenerator() {
        return new StepStatus()
            .id(UUID.randomUUID())
            .name(UUID.randomUUID().toString())
            .code(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString())
            .createdName(UUID.randomUUID().toString())
            .modifiedName(UUID.randomUUID().toString())
            .deletedName(UUID.randomUUID().toString());
    }
}
