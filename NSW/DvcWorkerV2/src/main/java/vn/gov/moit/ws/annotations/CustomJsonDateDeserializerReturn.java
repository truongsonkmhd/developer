package vn.gov.moit.ws.annotations;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Date;

@Slf4j
public class CustomJsonDateDeserializerReturn extends JsonDeserializer<Date> {
    @Override
    public Date deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JsonProcessingException {
        //SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        Long date = jsonParser.getLongValue();
        try {
            Date dt = new Date(date);
            return dt;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }
}
