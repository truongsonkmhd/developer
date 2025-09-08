package vn.gov.moit.domain;

import java.util.UUID;

public class DocumentAttachmentHistoryTestSamples {

    public static DocumentAttachmentHistory getDocumentAttachmentHistorySample1() {
        return new DocumentAttachmentHistory()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .fileName("fileName1")
            .extension("extension1")
            .idInFileServer(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .link("link1");
    }

    public static DocumentAttachmentHistory getDocumentAttachmentHistorySample2() {
        return new DocumentAttachmentHistory()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .fileName("fileName2")
            .extension("extension2")
            .idInFileServer(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .link("link2");
    }

    public static DocumentAttachmentHistory getDocumentAttachmentHistoryRandomSampleGenerator() {
        return new DocumentAttachmentHistory()
            .id(UUID.randomUUID())
            .fileName(UUID.randomUUID().toString())
            .extension(UUID.randomUUID().toString())
            .idInFileServer(UUID.randomUUID())
            .link(UUID.randomUUID().toString());
    }
}
