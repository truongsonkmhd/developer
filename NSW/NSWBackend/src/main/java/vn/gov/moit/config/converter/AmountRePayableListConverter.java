package vn.gov.moit.config.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import vn.gov.moit.service.dto.custom.PaymentInforDto;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Converter(autoApply = true)
public class AmountRePayableListConverter implements AttributeConverter<List<PaymentInforDto.AmountRePayable>, String> {

    private ObjectMapper objectMapper;

    @PostConstruct
    void init() {
        objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.registerModule(new JSR310Module());
    }

    @Override
    public String convertToDatabaseColumn(List<PaymentInforDto.AmountRePayable> attribute) {
        try {
            return objectMapper.writeValueAsString(attribute);
        }catch (Exception ex){
            log.error(ex.getMessage(), ex);
            // return empty Array
            return "[]";
        }
    }

    @Override
    public List<PaymentInforDto.AmountRePayable> convertToEntityAttribute(String dbData) {
        try {
            return objectMapper.readValue(dbData, new TypeReference<List<PaymentInforDto.AmountRePayable>>() {});
        } catch (Exception ex){
            return new ArrayList<>();
        }
    }
}
