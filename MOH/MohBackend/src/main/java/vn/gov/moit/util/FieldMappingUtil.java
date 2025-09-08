package vn.gov.moit.util;

import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Map;

@Component
public class FieldMappingUtil {

    public void mappingField(Object source, Object target, Map<String, String> mapField){
        if(mapField == null || target == null || source == null) return;

        for(Map.Entry<String, String>entry: mapField.entrySet()){
            String sourceFieldName = entry.getKey();
            String targetFieldName = entry.getValue();

            try {
                Field sourceField = getField(source.getClass(), sourceFieldName);
                sourceField.setAccessible(true);
                Object value = sourceField.get(source);

                if(value != null) {
                    Field targetField = getField(target.getClass(), targetFieldName);
                    targetField.setAccessible(true);

                    if(targetField.getType().isAssignableFrom(value.getClass())) {
                        targetField.set(target, value);
                    } else if(targetField.getType() == String.class){
                        targetField.set(target, String.valueOf(value));
                    } else {
                        System.err.println("different type for fields: " + sourceFieldName + "," + targetFieldName);
                    }
                }
            } catch (Exception e){
                System.err.println(e.getMessage());
            }
        }
    }

    private Field getField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        while(clazz != null){
            try {
                return clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No field: " + fieldName + "found");
    }

}
