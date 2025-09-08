package vn.gov.moit.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;


@RequiredArgsConstructor
@Slf4j

@Component
public class DateTimeUtil {

    public static final String DD_FORMAT = "dd";
    public static final String MM_FORMAT = "MM";
    public static final String MMM_FORMAT = "MMM";
    public static final String YYYY_FORMAT = "yyyy";
    public static final String YY_FORMAT = "yy";
    public static final String VIETNAM_TIMEZONE = "Asia/Ho_Chi_Minh";
    public static final String NGAY_THANG_NAM_FORMATTER = "dd-MM-yyyy";
    public static final String NGAYTHANGNAM_FORMATTER = "dd/MM/yyyy";
    public static final String YYYYMMDD_FORMATTER = "yyyyMMdd";

    public static DateTimeFormatterFactory getDateTimeFormatterFactory(){
        return DateTimeFormatterFactory.DateTimeFormatterFactoryHelper.INSTANCE;
    }

    public static class DateTimeFormatterFactory{

        public DateTimeFormatter createDateTimeFormatter(String format, String timeZone){
            return DateTimeFormatter.ofPattern(format)
                .withZone(ZoneId.of(timeZone));
        }

        private static class DateTimeFormatterFactoryHelper{
            private final static DateTimeFormatterFactory INSTANCE = new DateTimeFormatterFactory();
        }
    }

    public static Date convertEpochSecondStringToDate(String epochSecondString) {
        long epochSecond = Long.parseLong(epochSecondString);
        return new Date(epochSecond * 1000);
    }

}
