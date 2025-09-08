package vn.gov.moit.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.TimeZone;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Component
public class InitApplicationUtils {
    Environment environment;

    @EventListener(ApplicationReadyEvent.class)
    public void initApplicationData() {
        setDefaultTimeZone("Asia/Ho_Chi_Minh");
    }


    public void setDefaultTimeZone(String timeZone){
        try {
            TimeZone.setDefault(TimeZone.getTimeZone(timeZone));
        }catch (Exception ex){
            log.error(ex.getMessage(), ex);
        }
    }
}
