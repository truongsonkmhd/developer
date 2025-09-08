package vn.gov.moit.domain;

import java.util.UUID;

public class DocumentHistoryTestSamples {

    public static DocumentHistory getDocumentHistorySample1() {
        return new DocumentHistory()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .title("title1")
            .content("content1")
            .reason("reason1")
            .action("action1")
            .messageContent("messageContent1")
            .processorName("processorName1")
            .processorCode("processorCode1")
            .exceptionMessage("exceptionMessage1");
    }

    public static DocumentHistory getDocumentHistorySample2() {
        return new DocumentHistory()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .title("title2")
            .content("content2")
            .reason("reason2")
            .action("action2")
            .messageContent("messageContent2")
            .processorName("processorName2")
            .processorCode("processorCode2")
            .exceptionMessage("exceptionMessage2");
    }

    public static DocumentHistory getDocumentHistoryRandomSampleGenerator() {
        return new DocumentHistory()
            .id(UUID.randomUUID())
            .title(UUID.randomUUID().toString())
            .content(UUID.randomUUID().toString())
            .reason(UUID.randomUUID().toString())
            .action(UUID.randomUUID().toString())
            .messageContent(UUID.randomUUID().toString())
            .processorName(UUID.randomUUID().toString())
            .processorCode(UUID.randomUUID().toString())
            .exceptionMessage(UUID.randomUUID().toString());
    }
}
