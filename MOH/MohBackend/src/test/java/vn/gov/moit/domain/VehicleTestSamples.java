package vn.gov.moit.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class VehicleTestSamples {

    private static final Random random = new Random();
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Vehicle getVehicleSample1() {
        return new Vehicle().id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa")).stt(1).name("name1").code("code1");
    }

    public static Vehicle getVehicleSample2() {
        return new Vehicle().id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367")).stt(2).name("name2").code("code2");
    }

    public static Vehicle getVehicleRandomSampleGenerator() {
        return new Vehicle()
            .id(UUID.randomUUID())
            .stt(intCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .code(UUID.randomUUID().toString());
    }
}
