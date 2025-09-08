package vn.gov.moit.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Component
public class ChangeInfoParser {

    public static class ChangeValue {
        private String oldValue;
        private String newValue;

        public String getOldValue() {
            return oldValue;
        }

        public void setOldValue(String oldValue) {
            this.oldValue = oldValue;
        }

        public String getNewValue() {
            return newValue;
        }

        public void setNewValue(String newValue) {
            this.newValue = newValue;
        }

        @Override
        public String toString() {
            return "{old=" + oldValue + ", new=" + newValue + "}";
        }
    }

    // DTO cho file đính kèm
    public static class AttachmentChange {
        private String fieldName;
        private String oldValue;
        private String newValue;

        public String getFieldName() {
            return fieldName;
        }

        public void setFieldName(String fieldName) {
            this.fieldName = fieldName;
        }

        public String getOldValue() {
            return oldValue;
        }

        public void setOldValue(String oldValue) {
            this.oldValue = oldValue;
        }

        public String getNewValue() {
            return newValue;
        }

        public void setNewValue(String newValue) {
            this.newValue = newValue;
        }

        @Override
        public String toString() {
            return "Attachment[" + fieldName + ": old=" + oldValue + ", new=" + newValue + "]";
        }
    }

    // Hàm parse tổng quát
    public static Map<String, Object> parseChangeInfo(String json) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);

        Map<String, Object> result = new HashMap<>();

        Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String key = entry.getKey();
            JsonNode value = entry.getValue();

            if (value.isObject()) {
                ChangeValue cv = mapper.treeToValue(value, ChangeValue.class);
                result.put(key, cv);
            } else if (value.isArray()) {
                List<AttachmentChange> list = mapper.readValue(
                    value.toString(),
                    new TypeReference<List<AttachmentChange>>() {}
                );
                result.put(key, list);
            }
        }

        return result;
    }

    // Demo
    public static void main(String[] args) throws IOException {
        String json = "{\n" +
            "  \"productionProvinceName\": { \"oldValue\": \"1\", \"newValue\": \"2\" },\n" +
            "  \"address\": { \"oldValue\": \"1\", \"newValue\": \"2\" },\n" +
            "  \"documentAttachmentLists\": [\n" +
            "    { \"fieldName\": \"file1\", \"oldValue\": \"old1.pdf\", \"newValue\": \"new1.pdf\" },\n" +
            "    { \"fieldName\": \"file2\", \"oldValue\": \"old2.pdf\", \"newValue\": \"new2.pdf\" }\n" +
            "  ]\n" +
            "}";

        Map<String, Object> parsed = parseChangeInfo(json);

        // Duyệt kết quả
        for (Map.Entry<String, Object> entry : parsed.entrySet()) {
            System.out.println(entry.getKey() + " => " + entry.getValue());
        }

        // Lấy chi tiết
        ChangeValue province = (ChangeValue) parsed.get("productionProvinceName");
        System.out.println("Province old=" + province.getOldValue() + ", new=" + province.getNewValue());

        List<AttachmentChange> attachments = (List<AttachmentChange>) parsed.get("documentAttachmentLists");
        attachments.forEach(System.out::println);
    }
}
