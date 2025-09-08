package vn.gov.moit.util;

import lombok.extern.slf4j.XSlf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.LicenseNumberYear;
import vn.gov.moit.repository.LicenseNumberYearRepository;
import vn.gov.moit.service.custom.ILicenseNumberYearCustomService;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Component
public class GenerateLicenseNumberUtil {

    private final DateTimeFormatter YYYY_FORMAT;
    private final DateTimeFormatter YY_FORMAT;
    private final DateTimeFormatter MMM_FORMAT;
    private final DateTimeFormatter MM_FORMAT;
    private final DateTimeFormatter DD_FORMAT;

    private final LicenseNumberYearRepository licenseNumberYearRepository;
    private final TransactionTemplateUtil transactionTemplateUtil;
    private final ILicenseNumberYearCustomService licenseNumberYearCustomService;

    public GenerateLicenseNumberUtil(LicenseNumberYearRepository licenseNumberYearRepository, TransactionTemplateUtil transactionTemplateUtil, ILicenseNumberYearCustomService licenseNumberYearCustomService) {
        this.licenseNumberYearRepository = licenseNumberYearRepository;
        this.transactionTemplateUtil = transactionTemplateUtil;
        this.licenseNumberYearCustomService = licenseNumberYearCustomService;
        this.YYYY_FORMAT = DateTimeUtil.getDateTimeFormatterFactory().createDateTimeFormatter(DateTimeUtil.YYYY_FORMAT, DateTimeUtil.VIETNAM_TIMEZONE);
        this.YY_FORMAT = DateTimeUtil.getDateTimeFormatterFactory().createDateTimeFormatter(DateTimeUtil.YY_FORMAT, DateTimeUtil.VIETNAM_TIMEZONE);
        this.MMM_FORMAT = DateTimeUtil.getDateTimeFormatterFactory().createDateTimeFormatter(DateTimeUtil.MMM_FORMAT, DateTimeUtil.VIETNAM_TIMEZONE);
        this.MM_FORMAT = DateTimeUtil.getDateTimeFormatterFactory().createDateTimeFormatter(DateTimeUtil.MM_FORMAT, DateTimeUtil.VIETNAM_TIMEZONE);
        this.DD_FORMAT = DateTimeUtil.getDateTimeFormatterFactory().createDateTimeFormatter(DateTimeUtil.DD_FORMAT, DateTimeUtil.VIETNAM_TIMEZONE);

        this.loadMapGenerateFunction();
    }

    enum GenerateLicenseNumberOption {
        YYYY("YYYY", "${YYYY}"),
        YY("YY", "${YY}"),
        MM("MM", "${MM}"),
        MMM("MMM", "${MMM}"),
        DD("DD", "${DD}"),
        DOCUMENT_TYPE_CODE("DOCUMENT_TYPE_CODE", "${DOCUMENT_TYPE_CODE}"),
        DOCUMENT_TYPE_NAME("DOCUMENT_TYPE_NAME", "${DOCUMENT_TYPE_NAME}"),
        STT("STT", "${STT}");

        private String name;
        private String variable;

        public String getName() {
            return name;
        }

        public String getVariable() {
            return variable;
        }

        GenerateLicenseNumberOption(String name, String variable) {
            this.name = name;
            this.variable = variable;
        }
    }

    private Map<String, Function<Document, String>> MAP_GENERATE_FUNCTION_DOCUMENT = new HashMap<>();
    private Map<String, Function<String, String>> MAP_GENERATE_FUNCTION = new HashMap<>();
    private void loadMapGenerateFunction(){
        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.YYYY.getName(), (Document -> {
            return this.YYYY_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.YY.getName(), (Document -> {
            return this.YY_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.MM.getName(), (Document -> {
            return this.MM_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.MMM.getName(), (Document -> {
            return this.MMM_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.DD.getName(), (Document -> {
            return this.DD_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.DOCUMENT_TYPE_CODE.getName(), Document::getDocumentTypeCode);

        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.DOCUMENT_TYPE_NAME.getName(), Document::getDocumentTypeName);

        MAP_GENERATE_FUNCTION_DOCUMENT.put(GenerateLicenseNumberOption.STT.getName(), (Document) -> {
            synchronized (this.licenseNumberYearRepository) {
                System.out.println("DuowngTora: " + Thread.currentThread().getName());
                int year = Integer.parseInt(this.YYYY_FORMAT.format(Instant.now()));
                long stt = 1L;
                Optional<LicenseNumberYear> licenseNumberYearOptional = this.licenseNumberYearRepository.findByYearAndDocumentTypeCode(year, Document.getDocumentTypeCode());
                LicenseNumberYear licenseNumberYear;
                if(licenseNumberYearOptional.isPresent()){
                    licenseNumberYear = licenseNumberYearOptional.orElse(new LicenseNumberYear());
                    System.out.println("DuowngTora: " + Thread.currentThread().getName() + ". current number:" + licenseNumberYear.getCurrentNumber());
                    stt = licenseNumberYear.getCurrentNumber() + 1;
                }else{
                    licenseNumberYear = new LicenseNumberYear();
                    licenseNumberYear.setYear(year);
                    licenseNumberYear.setDocumentTypeCode(Document.getDocumentTypeCode());
                    System.out.println("DuowngTora: " + Thread.currentThread().getName() + ". current number: null");
                }

                licenseNumberYear.setCurrentNumber(stt);
//                this.transactionTemplateUtil.executeCommitNow(() -> {
//                    this.licenseNumberYearRepository.save(licenseNumberYear);
//                    System.out.println("DuowngTora: " + Thread.currentThread().getName() + ". save licenseNumberYear!");
//                    return true;
//                });
                this.licenseNumberYearCustomService.updateCommitNow(licenseNumberYear);

                System.out.println("DuowngTora: " + Thread.currentThread().getName() + ".Done LicenseNumber: " + stt);

                return String.format("%05d", stt);
            }
        });


        //
        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.YYYY.getName(), (StringKey -> {
            return this.YYYY_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.YY.getName(), (StringKey -> {
            return this.YY_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.MM.getName(), (StringKey -> {
            return this.MM_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.MMM.getName(), (StringKey -> {
            return this.MMM_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.DD.getName(), (StringKey -> {
            return this.DD_FORMAT.format(Instant.now());
        }));

        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.DOCUMENT_TYPE_CODE.getName(), StringKey -> StringKey);

        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.DOCUMENT_TYPE_NAME.getName(), StringKey -> StringKey);

        MAP_GENERATE_FUNCTION.put(GenerateLicenseNumberOption.STT.getName(), (StringKey) -> {
            synchronized (this.licenseNumberYearRepository) {
                int year = Integer.parseInt(this.YYYY_FORMAT.format(Instant.now()));
                long stt = 1L;
                Optional<LicenseNumberYear> licenseNumberYearOptional = this.licenseNumberYearRepository.findByYearAndDocumentTypeCode(year, StringKey);
                LicenseNumberYear licenseNumberYear;
                if(licenseNumberYearOptional.isPresent()){
                    licenseNumberYear = licenseNumberYearOptional.orElse(new LicenseNumberYear());
                    stt = licenseNumberYear.getCurrentNumber() + 1;
                }else{
                    licenseNumberYear = new LicenseNumberYear();
                    licenseNumberYear.setYear(year);
                    licenseNumberYear.setDocumentTypeCode(StringKey);
                }

                licenseNumberYear.setCurrentNumber(stt);
//                this.transactionTemplateUtil.executeCommitNow(() -> {
//                    this.licenseNumberYearRepository.save(licenseNumberYear);
//                    return true;
//                });

                this.licenseNumberYearCustomService.updateCommitNow(licenseNumberYear);

                return String.format("%04d", stt);
            }
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public synchronized String generateLicenseNumber(Document document, String format){
        System.out.println("DuowngTora: " + Thread.currentThread().getName() + " start gen!");
        String result = format;
        for(GenerateLicenseNumberOption generateLicenseNumberOption : GenerateLicenseNumberOption.values()){
            if(result.contains(generateLicenseNumberOption.getVariable())){
                result = result.replace(generateLicenseNumberOption.getVariable(), this.MAP_GENERATE_FUNCTION_DOCUMENT.get(generateLicenseNumberOption.getName()).apply(document));
            }
        }
        System.out.println("DuowngTora: " + Thread.currentThread().getName() + " end gen!");
        return result;
    }

    /**
     * Hàm thực hiện generate số tự động theo mẫu truyền vào
     * @param key       : key sinh số tự động tăng trong bảng license_number_year
     * @param format    : format muốn generate
     * @return          : chuỗi mã theo format
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public synchronized String generateNumber(String key, String format){

        String result = format;
        for(GenerateLicenseNumberOption generateLicenseNumberOption : GenerateLicenseNumberOption.values()){
            if(result.contains(generateLicenseNumberOption.getVariable())){
                result = result.replace(generateLicenseNumberOption.getVariable(), this.MAP_GENERATE_FUNCTION.get(generateLicenseNumberOption.getName()).apply(key));
            }
        }
        return result;
    }
}
