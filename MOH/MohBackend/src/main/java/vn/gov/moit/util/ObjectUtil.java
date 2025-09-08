package vn.gov.moit.util;

import de.danielbechler.diff.ObjectDifferBuilder;
import de.danielbechler.diff.node.DiffNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import vn.gov.moit.domain.enumeration.*;

import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Component
public class ObjectUtil {

    /**
     *  hàm thực hiện liệt kê các giá trị khác nhau giữa 2 object
     * @param obj1  : object 1
     * @param obj2  : object 2
     * @param listFieldCompare  : danh sách các trường dữ liệu cần so sánh của 2 object
     * @return      : list tên các trường dữ liệu có sự khác nhau về giá trị
     * @param <T>
     */
    public <T> List<ObjectDiffResult> comparingObject(T obj1, T obj2, List<String> listFieldCompare) {
        List<ObjectDiffResult> result = new ArrayList<>();

        if (obj1 != null || obj2 != null) {
            for (String fieldNameCompare : listFieldCompare) {
                try {
                    Field field = (obj1 != null ? obj1 : obj2).getClass().getDeclaredField(fieldNameCompare);
                    field.setAccessible(true);
                    Object value1 = obj1 != null ? field.get(obj1) : null;
                    Object value2 = obj2 != null ? field.get(obj2) : null;

                    // Trong phương thức comparingObject
                    if (value1 instanceof List<?> && value2 instanceof List<?>) {
                        List<?> list1 = (List<?>) value1;
                        List<?> list2 = (List<?>) value2;

                        // So sánh hai danh sách
                        List<ObjectDiffResult> listDiff = compareLists((List<Object>) list1, (List<Object>) list2, fieldNameCompare);
                        result.addAll(listDiff);
                    } else {
                        // So sánh các trường đơn giản
                        DiffNode resultCompareField = ObjectDifferBuilder.buildDefault().compare(value1, value2);
                        if (resultCompareField != null && (DiffNode.State.CHANGED.equals(resultCompareField.getState())
                            || DiffNode.State.ADDED.equals(resultCompareField.getState())
                            || DiffNode.State.REMOVED.equals(resultCompareField.getState()))) {
                            ObjectDiffResult diffResult = new ObjectDiffResult(fieldNameCompare,
                                this.getTextFromEnum(value1), this.getTextFromEnum(value2));
                            result.add(diffResult);
                        }
                    }
                } catch (NoSuchFieldException | IllegalAccessException ex) {
                    log.error(ex.getMessage(), ex);
                }
            }
        }
        return result;
    }

    // Phương thức so sánh danh sách
    private <T> List<ObjectDiffResult> compareLists(List<T> list1, List<T> list2, String fieldName) {
        List<ObjectDiffResult> listDiff = new ArrayList<>();

        // Nếu một trong hai danh sách là null
        if (list1 == null && list2 != null) {
            listDiff.add(new ObjectDiffResult(fieldName, null, list2.toString()));
            return listDiff;
        }
        if (list1 != null && list2 == null) {
            listDiff.add(new ObjectDiffResult(fieldName, list1.toString(), null));
            return listDiff;
        }

        // So sánh từng phần tử trong danh sách
        int maxSize = Math.max(list1.size(), list2.size());
        for (int i = 0; i < maxSize; i++) {
            T item1 = i < list1.size() ? list1.get(i) : null;
            T item2 = i < list2.size() ? list2.get(i) : null;

            // So sánh từng phần tử
            if (item1 == null && item2 != null) {
                listDiff.add(new ObjectDiffResult(fieldName, null, item2.toString()));
            } else if (item1 != null && item2 == null) {
                listDiff.add(new ObjectDiffResult(fieldName, item1.toString(), null));
            } else if (item1 != null && item2 != null) {
                // Nếu phần tử là đối tượng, bạn có thể gọi lại hàm so sánh cho các đối tượng bên trong
                List<ObjectDiffResult> itemDiff = comparingObject(item1, item2, getFieldNames(item1.getClass()));
                listDiff.addAll(itemDiff);
            }
        }

        return listDiff;
    }

    // Phương thức để lấy tên trường của một lớp
    private List<String> getFieldNames(Class<?> clazz) {
        List<String> fieldNames = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }
        return fieldNames;
    }


    /**
     *  hàm thực hiện liệt kê các giá trị khác nhau giữa 2 object tương ứng(theo thứ tự của mảng) trong 2 list
     * @param list1 : list object 1
     * @param list2 : list object 2
     * @param listFieldCompare  : danh sách các trường so sánh
     * @return  : list danh sách các trường khác giá trị nhau
     * @param <T>
     */
    public <T> List<List<ObjectDiffResult>> comparingArray(List<T> list1, List<T> list2, List<String> listFieldCompare){
        List<List<ObjectDiffResult>> result = new ArrayList<>();
        if(list1 == null)
            list1 = new ArrayList<>();
        if(list2 == null)
            list2 = new ArrayList<>();
        int sizeOfList1 = list1.size();
        int sizeOfList2 = list2.size();
        int sizeOfArray = Math.max(sizeOfList1, sizeOfList2);
        for(int i = 0; i < sizeOfArray; i++){
            T obj1 = null;
            T obj2 = null;
            if(i<sizeOfList1)
                obj1 = list1.get(i);
            if(i<sizeOfList2)
                obj2 = list2.get(i);
            result.add(this.comparingObject(obj1, obj2, listFieldCompare));
        }
        return result;
    }

    /**
     * PS: chỉ dùng với những List có chứa dữ liệu có trường "stt"
     *  hàm thực hiện liệt kê các giá trị khác nhau giữa 2 object tương ứng(theo trường stt trong dữ liệu) trong 2 list
     * @param list1 : list object 1
     * @param list2 : list object 2
     * @param listFieldCompare  : danh sách các trường so sánh
     * @return  : list danh sách các trường khác giá trị nhau
     * @param <T>
     */
    public <T> List<List<ObjectDiffResult>> comparingArrayWithFieldSTT(Class<T> tclass, List<T> list1, List<T> list2, List<String> listFieldCompare) throws NoSuchFieldException {
        List<List<ObjectDiffResult>> result = new ArrayList<>();
        if(list1 == null)
            list1 = new ArrayList<>();
        if(list2 == null)
            list2 = new ArrayList<>();
        if(Math.max(list1.size(), list2.size()) > 0){
            Field sttField = tclass.getDeclaredField("stt");
            sttField.setAccessible(true);
            Set<Integer> setSttValue = new HashSet<>();
            list1.forEach(ele -> {
                if(ele != null){
                    Integer sttValue = null;
                    try {
                        Object valueOfField = sttField.get(ele);
                        if(valueOfField != null)
                            sttValue = (int) valueOfField;
                    } catch (IllegalAccessException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                    setSttValue.add(sttValue);
                }
            });
            list2.forEach(ele -> {
                if(ele != null){
                    Integer sttValue = null;
                    try {
                        Object valueOfField = sttField.get(ele);
                        if(valueOfField != null)
                            sttValue = (int) valueOfField;
                    } catch (IllegalAccessException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                    setSttValue.add(sttValue);
                }
            });

            List<Integer> listSttValue = setSttValue.stream().sorted((e1, e2) -> {
                int stt1 = e1 != null ? e1 : 0;
                int stt2 = e2 != null ? e2 : 0;
                return stt1 - stt2;
            }).toList();
            for(Integer stt : listSttValue){
                T obj1 = list1.stream().filter(ele -> {
                    try {return sttField.get(ele) == stt;} catch (IllegalAccessException ex) {log.error(ex.getMessage(), ex); return false;}
                }).findFirst().orElse(null);

                T obj2 = list2.stream().filter(ele -> {
                    try {return sttField.get(ele) == stt;} catch (IllegalAccessException ex) {log.error(ex.getMessage(), ex); return false;}
                }).findFirst().orElse(null);
                result.add(this.comparingObject(obj1, obj2, listFieldCompare));
            }
        }
        return result;
    }

    /**
     * Hàm thực hiên array (so sánh các phần tử trong mảng theo trường stt): trả ra các trường khác lần giống giống
     * @param tclass                : kiểu dữ liệu cần so sánh
     * @param list1                 : list object 1
     * @param list2                 : list object 1
     * @param listFieldCompare      : danh sách các trường so sánh
     * @return      : list danh sách các trường khác giá trị nhau
     * @param <T>   : kiểu dữ liệu của list cần so sánh
     * @throws NoSuchFieldException
     */
    public <T> List<List<ObjectDiffResult>> comparingArrayWithFieldSTTIncludeSameFieldData(Class<T> tclass, List<T> list1, List<T> list2, List<String> listFieldCompare) throws NoSuchFieldException {
        List<List<ObjectDiffResult>> result = new ArrayList<>();

        if(list1 == null)
            list1 = new ArrayList<>();
        if(list2 == null)
            list2 = new ArrayList<>();
        if(Math.max(list1.size(), list2.size()) > 0){

            Map<String, Field> MAP_FieldName_Field = new HashMap<>();       // Map danh sách field|  key: tên field | Value: Field tương ứng
            // mở quyền truy cập biến cho các trường dữ liệu cần so sánh
            for(String fieldName: listFieldCompare){
                Field field = tclass.getDeclaredField(fieldName);
                field.setAccessible(true);
                MAP_FieldName_Field.put(fieldName, field);
            }

            Field sttField = tclass.getDeclaredField("stt");
            sttField.setAccessible(true);
            Set<Integer> setSttValue = new HashSet<>();
            list1.forEach(ele -> {
                if(ele != null){
                    Integer sttValue = null;
                    try {
                        Object valueOfField = sttField.get(ele);
                        if(valueOfField != null)
                            sttValue = (int) valueOfField;
                    } catch (IllegalAccessException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                    setSttValue.add(sttValue);
                }
            });
            list2.forEach(ele -> {
                if(ele != null){
                    Integer sttValue = null;
                    try {
                        Object valueOfField = sttField.get(ele);
                        if(valueOfField != null)
                            sttValue = (int) valueOfField;
                    } catch (IllegalAccessException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                    setSttValue.add(sttValue);
                }
            });

            List<Integer> listSttValue = setSttValue.stream().sorted((e1, e2) -> {
                int stt1 = e1 != null ? e1 : 0;
                int stt2 = e2 != null ? e2 : 0;
                return stt1 - stt2;
            }).toList();
            for(Integer stt : listSttValue){
                T obj1 = list1.stream().filter(ele -> {
                    try {return sttField.get(ele) == stt;} catch (IllegalAccessException ex) {log.error(ex.getMessage(), ex); return false;}
                }).findFirst().orElse(null);

                T obj2 = list2.stream().filter(ele -> {
                    try {return sttField.get(ele) == stt;} catch (IllegalAccessException ex) {log.error(ex.getMessage(), ex); return false;}
                }).findFirst().orElse(null);

                List<ObjectDiffResult> resultDiffOfelement = new ArrayList<>();

                listFieldCompare.forEach(fieldName -> {
                    Field field = MAP_FieldName_Field.getOrDefault(fieldName, null);
                    if (field != null){
                        Object value1 = null;
                        try {
                            value1 = obj1 != null ? field.get(obj1) : null;
                            Object value2 = obj2 != null ? field.get(obj2) : null;

                            // Trong phương thức comparingObject
                            if (value1 instanceof List<?> && value2 instanceof List<?>) {
                                List<?> listChild1 = (List<?>) value1;
                                List<?> listChild2 = (List<?>) value2;

                                // So sánh hai danh sách
                                List<ObjectDiffResult> listDiff = compareLists((List<Object>) listChild1, (List<Object>) listChild2, fieldName);
                                resultDiffOfelement.addAll(listDiff);
                            } else {
                                // So sánh các trường đơn giản (auto thêm vào danh saách ko cần biết khác nhau hay không)
                                ObjectDiffResult diffResult = new ObjectDiffResult(fieldName, this.getTextFromEnum(value1), this.getTextFromEnum(value2));
                                resultDiffOfelement.add(diffResult);
                            }
                        } catch (IllegalAccessException e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
                result.add(resultDiffOfelement);
            }
        }
        return result;
    }


    /**
     *  so sánh 2 list kiểu T : TH 2 list giống nhau hoàn toàn -> trả về list rỗng
     *                          TH 2 list có 1 phần từ khác nhau -> trả về list kết quả chứa cả phần từ giống và phần tử khác nhau
     * @param list1 : list object 1
     * @param list2 : list object 2
     * @param listFieldCompare  : danh sách các trường so sánh
     * @return  : list danh sách các kêt quả các element và trường dữ liệu tương ứng
     * @param <T>
     */
    public <T> List<List<ObjectDiffResult>> comparingArrayIncludeSameElement(List<T> list1, List<T> list2, List<String> listFieldCompare){
        boolean isSameAllElement = true;        // cờ đánh dấu 2 array giống nhau toàn bộ phần tử
        Map<String, Field> MAP_FieldName_Field = new HashMap<>();
        List<List<ObjectDiffResult>> result = new ArrayList<>();
        if(list1 == null)
            list1 = new ArrayList<>();
        if(list2 == null)
            list2 = new ArrayList<>();
        int sizeOfList1 = list1.size();
        int sizeOfList2 = list2.size();
        int sizeOfArray = Math.max(sizeOfList1, sizeOfList2);
        for(int i = 0; i < sizeOfArray; i++){
            T obj1 = null;
            T obj2 = null;
            if(i<sizeOfList1)
                obj1 = list1.get(i);
            if(i<sizeOfList2)
                obj2 = list2.get(i);
            if(obj1 != null || obj2 != null){
                // build object diff result;
                List<ObjectDiffResult> resultOfElement = new ArrayList<>();
                for(String fieldNameCompare : listFieldCompare){
                    try {
                        Field field;
                        if(MAP_FieldName_Field.containsKey(fieldNameCompare)){
                            field = MAP_FieldName_Field.getOrDefault(fieldNameCompare, null);
                        }else{
                            field = (obj1 != null ? obj1 : obj2).getClass().getDeclaredField(fieldNameCompare);
                            field.setAccessible(true);
                            MAP_FieldName_Field.put(fieldNameCompare, field);
                        }
                        if(field != null){
                            Object value1 = obj1 != null ? field.get(obj1) : null;
                            Object value2 = obj2 != null ? field.get(obj2) : null;

                            ObjectDiffResult objectDiffResult = new ObjectDiffResult();
                            objectDiffResult.setFieldName(fieldNameCompare);
                            objectDiffResult.setNewValue(this.getTextFromEnum(value1));
                            objectDiffResult.setOldValue(this.getTextFromEnum(value2));

                            if((objectDiffResult.getNewValue() != null && !objectDiffResult.getNewValue().equals(objectDiffResult.getOldValue()))
                                || (objectDiffResult.getOldValue() != null && !objectDiffResult.getOldValue().equals(objectDiffResult.getNewValue()))){
                                isSameAllElement = false;
                            }

                            resultOfElement.add(objectDiffResult);
                        }
                    }catch (IllegalAccessException | NoSuchFieldException ex){
                        log.error(ex.getMessage(), ex);
                    }
                }
                result.add(resultOfElement);
            }
        }
        if(isSameAllElement) return new ArrayList<>();
        return result;
    }



    /**
     * Hàm kiểm tra xem object có trường dữ liệu propertyName hay không
     * @param obj           : object cần kiểm tra
     * @param propertyName  : tên trường dữ liệu cần kiểm tra
     * @return              : TRUE: có | FALSE: không
     */
    public boolean objectHasProperty(Object obj, String propertyName){
        List<String> listPropertyOfObj = Arrays.stream(obj.getClass().getDeclaredFields()).map(ele -> ele.getName()).toList();
        return listPropertyOfObj.stream().anyMatch(ele -> ele.equals(propertyName));
    }

    public <T> T copyProperties(Object source, Object target, Class<T> tclass, String ...explainFields) throws IllegalAccessException {
        if(source == null) return null;

        //
        List<String> listFieldExplain;
        if(explainFields != null && explainFields.length > 0){
            listFieldExplain = Arrays.stream(explainFields).toList();
        } else {
            listFieldExplain = new ArrayList<>();
        }

        Field[] fields = source.getClass().getDeclaredFields();
        List<Field> listFieldObject = new ArrayList<>();
        int n = fields.length;
        for(int i=0; i<n; i++){
            Field field = fields[i];
            field.setAccessible(true);
            if(field.get(source) != null){
//                Object fieldData = field.get(source);
                if(!checkSimpleType(field.getType())){ // TH mà không phải là kiểu cơ bản
                    listFieldObject.add(field);
                }
            }
        }
        BeanUtils.copyProperties(source, target, String.valueOf(listFieldObject.stream().map(ele -> ele.getName())));
        listFieldObject.forEach(ele -> {
            //        for(Field ele : listFieldObject) {
            if(!listFieldExplain.isEmpty() && listFieldExplain.stream().anyMatch(ele1 -> ele.getName().equals(ele1))){
                Field field = null;
                Object sourceFieldValue = null;
                try {
                    sourceFieldValue = ele.get(source);
                } catch (IllegalAccessException e) {
                    sourceFieldValue = null;
                };
                if (sourceFieldValue != null) {
                    try {
                        field = target.getClass().getDeclaredField(ele.getName());
                    } catch (NoSuchFieldException e) {
                    }
                    if (field != null) {
                        try {
                            field.setAccessible(true);
                            Object fieldObject = field.getType().newInstance();
                            BeanUtils.copyProperties(sourceFieldValue, fieldObject);
                            field.set(target, fieldObject);
                        } catch (InstantiationException | IllegalAccessException ex) {
                            log.error(ex.getMessage(), ex);
                        };
                    }
                }
            }
//        }
        });
        return (T) target;
    }


    // list đánh dấu những kiểu là kiểu cơ bản
    private List<Class> simpleType = Arrays.asList(UUID.class, Integer.class, Long.class, String.class, Instant.class, Date.class, Timestamp.class, Double.class, Float.class, Boolean.class, long.class, int.class, double.class, boolean.class);

    /**
     * Hàm hiềm tra xem class có phải là các class cơ bản không vd (string, long, integer, instant, ...)
     * @param tclass: kiểu dữ liệu cần kiểm tra
     * @return      : trả về flase nếu tclass truyền vào không phải là kiểu cơ bản
     */
    private boolean checkSimpleType(Class<?> tclass){
        if(tclass == null) return true;
        return this.simpleType.stream().anyMatch(ele ->
            ele.equals(tclass)
        );
    }

    /**
     * Hàm thực hiện lấy giá trị trường value trong Enum
     * @param enumValue
     */
    private Object getTextFromEnum(Object enumValue){
        if(enumValue == null || !enumValue.getClass().isEnum()){
            return enumValue != null ? enumValue : Strings.EMPTY;
        }
        if(enumValue instanceof HinhThucHoSoEnum hinhThucHoSoEnum){
            return hinhThucHoSoEnum.getValue();
        }else if(enumValue instanceof LoaiGiayToMuaBanEnum loaiGiayToMuaBanEnum){
            return loaiGiayToMuaBanEnum.getValue();
        }else if(enumValue instanceof LoaiHinhEnum loaiHinhEnum){
            return loaiHinhEnum.getValue();
        }else if(enumValue instanceof LoaiHoSoEnum loaiHoSoEnum){
            return loaiHoSoEnum.getValue();
        }else if(enumValue instanceof LoaiQuyTrinhEnum loaiQuyTrinhEnum){
            return loaiQuyTrinhEnum.getValue();
        }else if(enumValue instanceof RequestEditStatusEnum requestEditStatusEnum){
            return requestEditStatusEnum.getValue();
        }else if(enumValue instanceof RequestWithdrawStatusEnum requestWithdrawStatusEnum){
            return requestWithdrawStatusEnum.getValue();
        }else if(enumValue instanceof TrangThaiTienChatEnum trangThaiTienChatEnum){
            return trangThaiTienChatEnum.getValue();
        }
        return enumValue;
    }

    // class định nghĩ kết quả so sánh object
    public class ObjectDiffResult {
        private String fieldName;
        private Object newValue;
        private Object oldValue;

        public ObjectDiffResult() {
        }

        public ObjectDiffResult(String fieldName, Object newValue, Object oldValue) {
            this.fieldName = fieldName;
            this.newValue = newValue;
            this.oldValue = oldValue;
        }

        public String getFieldName() {
            return fieldName;
        }

        public void setFieldName(String fieldName) {
            this.fieldName = fieldName;
        }

        public Object getOldValue() {
            return oldValue;
        }

        public void setOldValue(Object oldValue) {
            this.oldValue = oldValue;
        }

        public Object getNewValue() {
            return newValue;
        }

        public void setNewValue(Object newValue) {
            this.newValue = newValue;
        }
    }

}
