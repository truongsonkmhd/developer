package vn.gov.moit.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class DrugPrecursorTestSamples {

    private static final Random random = new Random();
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static DrugPrecursor getDrugPrecursorSample1() {
        return new DrugPrecursor()
            .id(UUID.fromString("23d8dc04-a48b-45d9-a01d-4b728f0ad4aa"))
            .stt(1)
            .casCode("casCode1")
            .hsCode("hsCode1")
            .hsCodeMix("hsCodeMix1")
            .vietNameseName("vietNameseName1")
            .englishName("englishName1")
            .iupacName("iupacName1")
            .traceName("traceName1")
            .formulaChemical("formulaChemical1")
            .concentration("concentration1")
            .describe("describe1")
            .originCountryName("originCountryName1")
            .originCountryCode("originCountryCode1");
    }

    public static DrugPrecursor getDrugPrecursorSample2() {
        return new DrugPrecursor()
            .id(UUID.fromString("ad79f240-3727-46c3-b89f-2cf6ebd74367"))
            .stt(2)
            .casCode("casCode2")
            .hsCode("hsCode2")
            .hsCodeMix("hsCodeMix2")
            .vietNameseName("vietNameseName2")
            .englishName("englishName2")
            .iupacName("iupacName2")
            .traceName("traceName2")
            .formulaChemical("formulaChemical2")
            .concentration("concentration2")
            .describe("describe2")
            .originCountryName("originCountryName2")
            .originCountryCode("originCountryCode2");
    }

    public static DrugPrecursor getDrugPrecursorRandomSampleGenerator() {
        return new DrugPrecursor()
            .id(UUID.randomUUID())
            .stt(intCount.incrementAndGet())
            .casCode(UUID.randomUUID().toString())
            .hsCode(UUID.randomUUID().toString())
            .hsCodeMix(UUID.randomUUID().toString())
            .vietNameseName(UUID.randomUUID().toString())
            .englishName(UUID.randomUUID().toString())
            .iupacName(UUID.randomUUID().toString())
            .traceName(UUID.randomUUID().toString())
            .formulaChemical(UUID.randomUUID().toString())
            .concentration(UUID.randomUUID().toString())
            .describe(UUID.randomUUID().toString())
            .originCountryName(UUID.randomUUID().toString())
            .originCountryCode(UUID.randomUUID().toString());
    }
}
