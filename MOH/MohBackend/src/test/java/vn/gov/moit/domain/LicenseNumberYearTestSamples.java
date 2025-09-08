package vn.gov.moit.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class LicenseNumberYearTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static LicenseNumberYear getLicenseNumberYearSample1() {
        return new LicenseNumberYear()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .year(1)
            .documentTypeCode("documentTypeCode1")
            .currentNumber(1L);
    }

    public static LicenseNumberYear getLicenseNumberYearSample2() {
        return new LicenseNumberYear()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .year(2)
            .documentTypeCode("documentTypeCode2")
            .currentNumber(2L);
    }

    public static LicenseNumberYear getLicenseNumberYearRandomSampleGenerator() {
        return new LicenseNumberYear()
            .id(UUID.randomUUID())
            .year(intCount.incrementAndGet())
            .documentTypeCode(UUID.randomUUID().toString())
            .currentNumber(longCount.incrementAndGet());
    }
}
