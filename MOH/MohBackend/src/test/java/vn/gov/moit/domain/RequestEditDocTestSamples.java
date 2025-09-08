package vn.gov.moit.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class RequestEditDocTestSamples {

    private static final Random random = new Random();
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static RequestEditDoc getRequestEditDocSample1() {
        return new RequestEditDoc()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .stepDocStt(1)
            .reason("reason1")
            .processReason("processReason1")
            .processorName("processorName1")
            .processorCode("processorCode1");
    }

    public static RequestEditDoc getRequestEditDocSample2() {
        return new RequestEditDoc()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .stepDocStt(2)
            .reason("reason2")
            .processReason("processReason2")
            .processorName("processorName2")
            .processorCode("processorCode2");
    }

    public static RequestEditDoc getRequestEditDocRandomSampleGenerator() {
        return new RequestEditDoc()
            .id(UUID.randomUUID())
            .stepDocStt(intCount.incrementAndGet())
            .reason(UUID.randomUUID().toString())
            .processReason(UUID.randomUUID().toString())
            .processorName(UUID.randomUUID().toString())
            .processorCode(UUID.randomUUID().toString());
    }
}
