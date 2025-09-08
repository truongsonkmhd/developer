package vn.gov.moit.config.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import vn.gov.moit.service.dto.custom.AdvertisingProductsDto;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Converter(autoApply = true)
public class AdvertisingProductsConverter implements AttributeConverter<List<AdvertisingProductsDto>,String> {
    private ObjectMapper objectMapper;

    @PostConstruct
    void init(){
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        this.objectMapper.registerModule(new JSR310Module());
    }

    @Override
    public String convertToDatabaseColumn(List<AdvertisingProductsDto> advertisingProductsDtos) {
        try{
            return objectMapper.writeValueAsString(advertisingProductsDtos);
        }catch (Exception ex){
            log.error(ex.getMessage(), ex);
            return "[]";
        }
    }

    @Override
    public List<AdvertisingProductsDto> convertToEntityAttribute(String s) {
        try{
            return objectMapper.readValue(s, new TypeReference<List<AdvertisingProductsDto>>() {});
        }catch (Exception ex){
            return new ArrayList<>();
        }
    }
}
