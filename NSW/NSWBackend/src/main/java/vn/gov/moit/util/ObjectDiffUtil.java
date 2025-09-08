package vn.gov.moit.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentAttachment;

import java.lang.reflect.Field;
import java.util.*;

@RequiredArgsConstructor
@Slf4j
@Component
public class ObjectDiffUtil {

    public Map<String, Object> diffObjects(Object oldObj, Object newObj) {
        Map<String, Object> result = new HashMap<>();

        try {
            Class<?> clazz = oldObj.getClass();
            Field[] fields = clazz.getDeclaredFields();

            for (Field field : fields) {
                field.setAccessible(true);
                Object oldValue = normalize(field.get(oldObj));
                Object newValue = normalize(field.get(newObj));

                // Nếu là List (ví dụ documentAttachmentLists)
                if (List.class.isAssignableFrom(field.getType())) {
                    List<?> oldList = oldValue != null ? (List<?>) oldValue : Collections.emptyList();
                    List<?> newList = newValue != null ? (List<?>) newValue : Collections.emptyList();

                    // chỉ khi khác nhau mới đưa vào result
                    if (!oldList.equals(newList)) {
                        List<Map<String, String>> diffs = new ArrayList<>();
                        for (int i = 0; i < Math.max(oldList.size(), newList.size()); i++) {
                            String oldVal = i < oldList.size() ? extractNameIfPresent(oldList.get(i)) : null;
                            String newVal = i < newList.size() ? extractNameIfPresent(newList.get(i)) : null;

                            if (!Objects.equals(oldVal, newVal)) {
                                Map<String, String> item = new HashMap<>();
                                item.put("fieldName", field.getName() + "[" + i + "]");
                                item.put("oldValue", oldVal);
                                item.put("newValue", newVal);
                                diffs.add(item);
                            }
                        }
                        result.put(field.getName(), diffs);
                    }
                }
//                if (Set.class.isAssignableFrom(field.getType())) {
//                    Set<?> oldSet = oldValue != null ? (Set<?>) oldValue : Collections.emptySet();
//                    Set<?> newSet = newValue != null ? (Set<?>) newValue : Collections.emptySet();
//
//                    List<?> oldList = new ArrayList<>(oldSet);
//                    List<?> newList = new ArrayList<>(newSet);
//
//                    if (!oldList.equals(newList)) {
//                        List<Map<String, String>> diffs = new ArrayList<>();
//                        for (int i = 0; i < Math.max(oldList.size(), newList.size()); i++) {
//                            String oldVal = i < oldList.size() ? extractNameIfPresent(oldList.get(i)) : null;
//                            String newVal = i < newList.size() ? extractNameIfPresent(newList.get(i)) : null;
//
//                            if (!Objects.equals(oldVal, newVal)) {
//                                Map<String, String> item = new HashMap<>();
//                                item.put("fieldName", field.getName() + "[" + i + "]");
//                                item.put("oldValue", oldVal);
//                                item.put("newValue", newVal);
//                                diffs.add(item);
//                            }
//                        }
//                        result.put(field.getName(), diffs);
//                    }
//                }
                if (oldValue instanceof HashSet<?> || newValue instanceof HashSet<?>) {
                    Set<?> oldSet = oldValue != null ? new HashSet<>((Collection<?>) oldValue) : Collections.emptySet();
                    Set<?> newSet = newValue != null ? new HashSet<>((Collection<?>) newValue) : Collections.emptySet();

                    // so sánh set
                    if (!oldSet.equals(newSet)) {
                        Set<?> removed = new HashSet<>(oldSet);
                        removed.removeAll(newSet);

                        Set<?> added = new HashSet<>(newSet);
                        added.removeAll(oldSet);

                        List<Map<String, String>> diffs = new ArrayList<>();
                        for (Object r : removed) {
                            Map<String, String> item = new HashMap<>();
                            item.put("fieldName", field.getName());
                            item.put("oldValue", extractNameIfPresent(r));
                            item.put("newValue", null);
                            diffs.add(item);
                        }
                        for (Object a : added) {
                            Map<String, String> item = new HashMap<>();
                            item.put("fieldName", field.getName());
                            item.put("oldValue", null);
                            item.put("newValue", extractNameIfPresent(a));
                            diffs.add(item);
                        }
                        result.put(field.getName(), diffs);
                    }
                }
                // Nếu là field bình thường
                else {
                    if (!Objects.equals(oldValue, newValue)) {
                        Map<String, String> change = new HashMap<>();
                        change.put("oldValue", extractNameIfPresent(oldValue));
                        change.put("newValue", extractNameIfPresent(newValue));
                        result.put(field.getName(), change);
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error diffing objects", e);
        }

        return result;
    }

    public static Object normalize(Object value) {
        if (value == null) return "";
        if (value instanceof String) {
            return ((String) value).trim();
        }
        if (value instanceof Collection) {
            return ((Collection<?>) value).isEmpty() ? "" : value;
        }
        if (value instanceof Map) {
            return ((Map<?, ?>) value).isEmpty() ? "" : value;
        }
        return value;
    }

    /**
     * Nếu object có field "name" thì trả về name, nếu không thì toString()
     */
//    private String extractNameIfPresent(Object obj) {
//        if (obj == null) return null;
//        try {
//            Field nameField = obj.getClass().getDeclaredField("name");
//            nameField.setAccessible(true);
//            Object nameValue = nameField.get(obj);
//            return nameValue != null ? nameValue.toString() : null;
//        } catch (Exception e) {
//            return obj.toString(); // fallback
//        }
//    }
    public static String extractNameIfPresent(Object obj) {
        if (obj == null) return null;
        try {
            // Nếu có field "name"
            Field nameField = obj.getClass().getDeclaredField("name");
            nameField.setAccessible(true);
            Object nameValue = nameField.get(obj);
            if (nameValue != null) return nameValue.toString();
        } catch (Exception ignored) { }

        try {
            // Nếu có field "fileName"
            Field fileNameField = obj.getClass().getDeclaredField("fileName");
            fileNameField.setAccessible(true);
            Object fileNameValue = fileNameField.get(obj);
            if (fileNameValue != null) return fileNameValue.toString();
        } catch (Exception ignored) { }

        try {
            // Nếu có field "id"
            Field idField = obj.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            Object idValue = idField.get(obj);
            if (idValue != null) return idValue.toString();
        } catch (Exception ignored) { }

        return obj.toString(); // fallback
    }

    // Test
//    public static void main(String[] args) throws Exception {
//
//        DocumentAttachment attachment1 = new DocumentAttachment();
//
//        // Gán giá trị cho các field
//        attachment1.setId(UUID.randomUUID()); // random id
//        attachment1.setFileName("baocao.pdf");
//        attachment1.setExtension("pdf");
//        attachment1.setStt(1);
//        attachment1.setIdInFileServer(UUID.randomUUID()); // id trên file server
//        attachment1.setLink("https://fileserver.gov.vn/upload/baocao.pdf");
//        attachment1.setDocAttachmentTypeName("Báo cáo tài chính");
//        attachment1.setDocAttachmentTypeCode("BC01");
//
//        DocumentAttachment attachment2 = new DocumentAttachment();
//
//        // Gán giá trị cho các field
//        attachment2.setId(UUID.randomUUID()); // random id
//        attachment2.setFileName("baocao.pdf");
//        attachment2.setExtension("pdf");
//        attachment2.setStt(1);
//        attachment2.setIdInFileServer(UUID.randomUUID()); // id trên file server
//        attachment2.setLink("https://fileserver.gov.vn/upload/baocao.pdf");
//        attachment2.setDocAttachmentTypeName("Báo cáo tài chính");
//        attachment2.setDocAttachmentTypeCode("BC01");
//
//        DocumentAttachment attachment3 = new DocumentAttachment();
//
//        // Gán giá trị cho các field
//        attachment3.setId(UUID.randomUUID()); // random id
//        attachment3.setFileName("baocao.pdf");
//        attachment3.setExtension("pdf");
//        attachment3.setStt(1);
//        attachment3.setIdInFileServer(UUID.randomUUID()); // id trên file server
//        attachment3.setLink("https://fileserver.gov.vn/upload/baocao.pdf");
//        attachment3.setDocAttachmentTypeName("Báo cáo tài chính");
//        attachment3.setDocAttachmentTypeCode("BC01");
//
//        DocumentAttachment attachment4 = new DocumentAttachment();
//
//        // Gán giá trị cho các field
//        attachment4.setId(UUID.randomUUID()); // random id
//        attachment4.setFileName("baocao.pdf");
//        attachment4.setExtension("pdf");
//        attachment4.setStt(1);
//        attachment4.setIdInFileServer(UUID.randomUUID()); // id trên file server
//        attachment4.setLink("https://fileserver.gov.vn/upload/baocao.pdf");
//        attachment4.setDocAttachmentTypeName("Báo cáo tài chính");
//        attachment4.setDocAttachmentTypeCode("BC01");
//
//        Set<DocumentAttachment> attachmentList1 = new HashSet<>();
//        attachmentList1.add(attachment1);
//        attachmentList1.add(attachment2);
//
//        Set<DocumentAttachment> attachmentList2 = new HashSet<>();
//        attachmentList2.add(attachment3);
//        attachmentList2.add(attachment4);
//
//
//        Document oldDoc = new Document();
//        oldDoc.setCompanyName("ABC Corp");
//        oldDoc.setAddress("Hà Nội, Việt Nam");
//        oldDoc.setDocAttachmentLists(attachmentList1);
//
//        Document newDoc = new Document();
//        newDoc.setCompanyName("ABC Corporation");
//        newDoc.setAddress("Hà Nội, Việt Nam");
//        newDoc.setDocAttachmentLists(attachmentList2);
//
//        Map<String, Object> changes = diffObjects(oldDoc, newDoc);
//
//        ObjectMapper mapper = new ObjectMapper();
//        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(changes));
//    }

}
