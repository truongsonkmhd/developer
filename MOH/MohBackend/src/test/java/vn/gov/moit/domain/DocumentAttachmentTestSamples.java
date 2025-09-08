package vn.gov.moit.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class DocumentAttachmentTestSamples {

    private static final Random random = new Random();
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static DocumentAttachment getDocumentAttachmentSample1() {
        return new DocumentAttachment()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .fileName("fileName1")
            .extension("extension1")
            .stt(1)
            .idInFileServer(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .link("link1")
            .docAttachmentTypeName("docAttachmentTypeName1")
            .docAttachmentTypeCode("docAttachmentTypeCode1");
    }

    public static DocumentAttachment getDocumentAttachmentSample2() {
        return new DocumentAttachment()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .fileName("fileName2")
            .extension("extension2")
            .stt(2)
            .idInFileServer(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .link("link2")
            .docAttachmentTypeName("docAttachmentTypeName2")
            .docAttachmentTypeCode("docAttachmentTypeCode2");
    }

    public static DocumentAttachment getDocumentAttachmentRandomSampleGenerator() {
        return new DocumentAttachment()
            .id(UUID.randomUUID())
            .fileName(UUID.randomUUID().toString())
            .extension(UUID.randomUUID().toString())
            .stt(intCount.incrementAndGet())
            .idInFileServer(UUID.randomUUID())
            .link(UUID.randomUUID().toString())
            .docAttachmentTypeName(UUID.randomUUID().toString())
            .docAttachmentTypeCode(UUID.randomUUID().toString());
    }
}
