package vn.gov.moit.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.GiveBackRequest;
import vn.gov.moit.service.dto.custom.request.search.DocumentSearchDto;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.*;

@RequiredArgsConstructor
@Slf4j

@Component
public class HibernateUtil {

    private String DATE_END = "_End";

    private final ObjectUtil objectUtil;
    private final EntityManager entityManager;

    @Value("${executor.thread-pool:5}")
    public int THREAD_POOL;

    /**
     *  build query động (tạo ra câu query từ các giá trị trong searchObjet) kết hợp qua biểu thức AND
     * @param Root           : Root để lấy field path tạo query
     * @param parentObjectPath   : field path cha
     * @param tclass         : class đang search
     * @param searchObject   : searchObject chứa các giá trị search
     * @param explainFields: danh sách các trường Explain (join lấy dữ liệu)
     * @return: Predicate chứa các điều kiện tìm kiếm
     * @param <T>
     */
    @Transactional(readOnly = true)
    public <T, E> List<Predicate> buildSearchQuery(Root<T> Root, Path<Object> parentObjectPath ,Class<E> tclass, Object searchObject, String ...explainFields){
        List<Predicate> listPredicate = new ArrayList<>();
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
//        CriteriaQuery<T> query = builder.createQuery(tclass);


        if (searchObject != null) {
            List<Field> listFieldSearch = Arrays.stream(searchObject.getClass().getDeclaredFields()).toList();
            List<String> listTclassFieldName = Arrays.stream(tclass.getDeclaredFields()).map(ele -> ele.getName()).toList();    // danh sách tên các field trong tclass
            List<String> listSearchTwoField = new ArrayList<>(); // danh sách những trường search bẳng 2 giá trị (Instant, Date)

            for (Field fieldSearch : listFieldSearch) {
                try {
                    fieldSearch.setAccessible(true);
                    Object valueSearch = fieldSearch.get(searchObject);

                    if (valueSearch != null) {
                        if (!listTclassFieldName.stream().anyMatch(fieldName -> fieldName.equals(fieldSearch.getName()))) {
                            continue;
                        }

                        if (listSearchTwoField.stream().anyMatch(ele -> ele.equals(fieldSearch.getName()))) {
                            continue;
                        }

                        Path<Object> objectPath = parentObjectPath == null ? Root.get(fieldSearch.getName()) : parentObjectPath.get(fieldSearch.getName());

                        if (valueSearch instanceof Double) {
                            Predicate newPredicate = builder.equal(objectPath, (Double) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Float) {
                            Predicate newPredicate = builder.equal(objectPath, (Float) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Long) {
                            Predicate newPredicate = builder.equal(objectPath, (Long) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Integer) {
                            Predicate newPredicate = builder.equal(objectPath, (Integer) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Instant) {
                            String fieldName = fieldSearch.getName();
                            listSearchTwoField.add(fieldName);
                            Predicate newPredicate;

                            if (fieldName.endsWith(DATE_END)) { // nếu đây là trường kết thúc
                                Instant valueSearchEnd = (Instant) valueSearch;
                                String fieldStartName = fieldName.replace(DATE_END, "");
                                newPredicate = builder.lessThanOrEqualTo(objectPath.as(Instant.class), valueSearchEnd);

                                // tìm trường bắt đầu
                                Field fieldSearchStart = searchObject.getClass().getDeclaredField(fieldStartName);
                                fieldSearchStart.setAccessible(true);
                                Object valueSearchStart = fieldSearchStart.get(searchObject);
                                if (valueSearchStart != null) {
                                    newPredicate = builder.and(newPredicate, builder.greaterThanOrEqualTo(
                                        (parentObjectPath == null ? Root.get(fieldStartName) : parentObjectPath.get(fieldStartName)).as(Instant.class), (Instant) valueSearchStart));
                                }
                                listSearchTwoField.add(fieldStartName);
                            } else { // nếu đây là trường bắt đầu
                                Instant valueSearchStart = (Instant) valueSearch;
                                String fieldEndName = fieldName + DATE_END;
                                newPredicate = builder.greaterThanOrEqualTo(objectPath.as(Instant.class), valueSearchStart);

                                Field fieldSearchEnd = searchObject.getClass().getDeclaredField(fieldEndName);
                                fieldSearchEnd.setAccessible(true);
                                Object valueSearchEnd = fieldSearchEnd.get(searchObject);
                                if (valueSearchEnd != null) {
                                    newPredicate = builder.and(newPredicate, builder.lessThanOrEqualTo(
                                        (parentObjectPath == null ? Root.get(fieldName) : parentObjectPath.get(fieldName)).as(Instant.class), (Instant) valueSearchEnd));
                                }
                                listSearchTwoField.add(fieldEndName);
                            }
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Date) {
                            String fieldName = fieldSearch.getName();
                            listSearchTwoField.add(fieldName);
                            Predicate newPredicate;

                            if (fieldName.endsWith(DATE_END)) { // nếu đây là trường kết thúc
                                Date valueSearchEnd = (Date) valueSearch;
                                String fieldStartName = fieldName.replace(DATE_END, "");
                                newPredicate = builder.lessThanOrEqualTo(objectPath.as(Date.class), valueSearchEnd);

                                // tìm trường bắt đầu
                                Field fieldSearchStart = searchObject.getClass().getDeclaredField(fieldStartName);
                                fieldSearchStart.setAccessible(true);
                                Object valueSearchStart = fieldSearchStart.get(searchObject);
                                if (valueSearchStart != null) {
                                    newPredicate = builder.and(newPredicate, builder.greaterThanOrEqualTo(
                                        (parentObjectPath == null ? Root.get(fieldStartName) : parentObjectPath.get(fieldStartName)).as(Date.class), (Date) valueSearchStart));
                                }
                                listSearchTwoField.add(fieldStartName);
                            } else { // nếu đây là trường bắt đầu
                                Date valueSearchStart = (Date) valueSearch;
                                String fieldEndName = fieldName + DATE_END;
                                newPredicate = builder.greaterThanOrEqualTo(objectPath.as(Date.class), valueSearchStart);

                                // tìm trường kết thúc
                                Field fieldSearchEnd = searchObject.getClass().getDeclaredField(fieldEndName);
                                fieldSearchEnd.setAccessible(true);
                                Object valueSearchEnd = fieldSearchEnd.get(searchObject);
                                if (valueSearchEnd != null) {
                                    newPredicate = builder.and(newPredicate, builder.lessThanOrEqualTo(
                                        (parentObjectPath == null ? Root.get(fieldName) : parentObjectPath.get(fieldName)).as(Date.class), (Date) valueSearchEnd));
                                }
                                listSearchTwoField.add(fieldEndName);
                            }
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Boolean) {
                            Predicate newPredicate = builder.equal(objectPath, (Boolean) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof String valueSearchString) {
                            if (StringUtils.isNotBlank(valueSearchString)) {
                                Predicate newPredicate = builder.like(builder.upper(objectPath.as(String.class)),
                                    "%" + valueSearchString.toUpperCase() + "%");
                                listPredicate.add(newPredicate);
                            }
                        } else if (valueSearch instanceof UUID valueSearchUUID){
                            Predicate newPredicate = builder.equal(objectPath, valueSearchUUID);
                            listPredicate.add(newPredicate);
                        } else if (fieldSearch.getType().isEnum()) { // nếu trường cần tìm kiếm là ENUM
                            Predicate newPredicate = builder.equal(objectPath, valueSearch);
                            listPredicate.add(newPredicate);
                        } else {
                            // nếu là object
                            try {
                                Field fieldEntity = tclass.getDeclaredField(fieldSearch.getName());

                                // chỉ tìm kiếm quan hệ @ManyToOne và @OneToOne
                                if (fieldEntity.getAnnotation(ManyToOne.class) != null || fieldEntity.getAnnotation(OneToOne.class) != null) {
                                    List<Predicate> newPredicate = this.buildSearchQuery(Root,
                                        parentObjectPath == null ? Root.get(fieldEntity.getName()) : parentObjectPath.get(fieldEntity.getName()),
                                        fieldEntity.getType(), valueSearch, explainFields);
                                    listPredicate.addAll(newPredicate);
                                }
                            } catch (NoSuchFieldException ex1) {
                                log.error(ex1.getMessage(), ex1);
                            }
                        }
                    }
                } catch (IllegalAccessException ex) {
                    log.error(ex.getMessage(), ex);
                } catch (NoSuchFieldException ex) {
                    log.error(ex.getMessage(), ex);
                    throw new RuntimeException(ex);
                }
            }
        }
        return listPredicate;
    }

    // sử dụng cho cả root và join
    public <T, E> List<Predicate> buildQuery(Path<T> path, Path<Object> parentObjectPath, Class<E> tclass, Object searchObject, String... explainFields) {
        List<Predicate> listPredicate = new ArrayList<>();
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();

        if (searchObject != null) {
            List<Field> listFieldSearch = Arrays.stream(searchObject.getClass().getDeclaredFields()).toList();
            List<String> listTclassFieldName = Arrays.stream(tclass.getDeclaredFields()).map(ele -> ele.getName()).toList();    // danh sách tên các field trong tclass
            List<String> listSearchTwoField = new ArrayList<>(); // danh sách những trường search bằng 2 giá trị (Instant, Date)

            for (Field fieldSearch : listFieldSearch) {
                try {
                    fieldSearch.setAccessible(true);
                    Object valueSearch = fieldSearch.get(searchObject);

                    if (valueSearch != null) {
                        if (listTclassFieldName.stream().anyMatch(fieldName -> fieldName.equals(fieldSearch.getName()))) {
                            continue;
                        }

                        if (listSearchTwoField.stream().anyMatch(ele -> ele.equals(fieldSearch.getName()))) {
                            continue;
                        }

                        Path<Object> objectPath = parentObjectPath == null ? path.get(fieldSearch.getName()) : parentObjectPath.get(fieldSearch.getName());

                        if (valueSearch instanceof Double) {
                            Predicate newPredicate = builder.equal(objectPath, (Double) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Float) {
                            Predicate newPredicate = builder.equal(objectPath, (Float) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Long) {
                            Predicate newPredicate = builder.equal(objectPath, (Long) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Integer) {
                            Predicate newPredicate = builder.equal(objectPath, (Integer) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Instant) {
                            String fieldName = fieldSearch.getName();
                            listSearchTwoField.add(fieldName);
                            Predicate newPredicate;

                            if (fieldName.endsWith(DATE_END)) { // nếu đây là trường kết thúc
                                Instant valueSearchEnd = (Instant) valueSearch;
                                String fieldStartName = fieldName.replace(DATE_END, "");
                                newPredicate = builder.lessThanOrEqualTo(objectPath.as(Instant.class), valueSearchEnd);

                                // tìm trường bắt đầu
                                Object valueSearchStart = fieldSearch.get(searchObject.getClass().getDeclaredField(fieldStartName));
                                if (valueSearchStart != null) {
                                    newPredicate = builder.and(newPredicate, builder.greaterThanOrEqualTo(
                                        (parentObjectPath == null ? path.get(fieldStartName) : parentObjectPath.get(fieldStartName)).as(Instant.class), (Instant) valueSearchStart));
                                }
                                listSearchTwoField.add(fieldStartName);
                            } else { // nếu đây là trường bắt đầu
                                Instant valueSearchStart = (Instant) valueSearch;
                                String fieldEndName = fieldName + DATE_END;
                                newPredicate = builder.greaterThanOrEqualTo(objectPath.as(Instant.class), valueSearchStart);

                                Object valueSearchEnd = fieldSearch.get(searchObject.getClass().getDeclaredField(fieldEndName));
                                if (valueSearchEnd != null) {
                                    newPredicate = builder.and(newPredicate, builder.lessThanOrEqualTo(
                                        (parentObjectPath == null ? path.get(fieldEndName) : parentObjectPath.get(fieldEndName)).as(Instant.class), (Instant) valueSearchEnd));
                                }
                                listSearchTwoField.add(fieldEndName);
                            }
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Date) {
                            String fieldName = fieldSearch.getName();
                            listSearchTwoField.add(fieldName);
                            Predicate newPredicate;

                            if (fieldName.endsWith(DATE_END)) { // nếu đây là trường kết thúc
                                Date valueSearchEnd = (Date) valueSearch;
                                String fieldStartName = fieldName.replace(DATE_END, "");
                                newPredicate = builder.lessThanOrEqualTo(objectPath.as(Date.class), valueSearchEnd);

                                // tìm trường bắt đầu
                                Object valueSearchStart = fieldSearch.get(searchObject.getClass().getDeclaredField(fieldStartName));
                                if (valueSearchStart != null) {
                                    newPredicate = builder.and(newPredicate, builder.greaterThanOrEqualTo(
                                        (parentObjectPath == null ? path.get(fieldStartName) : parentObjectPath.get(fieldStartName)).as(Date.class), (Date) valueSearchStart));
                                }
                                listSearchTwoField.add(fieldStartName);
                            } else { // nếu đây là trường bắt đầu
                                Date valueSearchStart = (Date) valueSearch;
                                String fieldEndName = fieldName + DATE_END;
                                newPredicate = builder.greaterThanOrEqualTo(objectPath.as(Date.class), valueSearchStart);

                                Object valueSearchEnd = fieldSearch.get(searchObject.getClass().getDeclaredField(fieldEndName));
                                if (valueSearchEnd != null) {
                                    newPredicate = builder.and(newPredicate, builder.lessThanOrEqualTo(
                                        (parentObjectPath == null ? path.get(fieldEndName) : parentObjectPath.get(fieldEndName)).as(Date.class), (Date) valueSearchEnd));
                                }
                                listSearchTwoField.add(fieldEndName);
                            }
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof Boolean) {
                            Predicate newPredicate = builder.equal(objectPath, (Boolean) valueSearch);
                            listPredicate.add(newPredicate);
                        } else if (valueSearch instanceof String valueSearchString) {
                            if (StringUtils.isNotBlank(valueSearchString)) {
                                Predicate newPredicate = builder.like(builder.upper(objectPath.as(String.class)),
                                    "%" + valueSearchString.toUpperCase() + "%");
                                listPredicate.add(newPredicate);
                            }
                        } else if (valueSearch instanceof UUID valueSearchUUID){
                            Predicate newPredicate = builder.equal(objectPath, valueSearchUUID);
                            listPredicate.add(newPredicate);
                        } else if (fieldSearch.getType().isEnum()) { // nếu trường cần tìm kiếm là ENUM
                            Predicate newPredicate = builder.equal(objectPath, valueSearch);
                            listPredicate.add(newPredicate);
                        } else {
                            // nếu là object
                            try {
                                Field fieldEntity = tclass.getDeclaredField(fieldSearch.getName());

                                // chỉ tìm kiếm quan hệ @ManyToOne và @OneToOne
                                if (fieldEntity.getAnnotation(ManyToOne.class) != null || fieldEntity.getAnnotation(OneToOne.class) != null) {
                                    List<Predicate> newPredicate = this.buildQuery(path,
                                        parentObjectPath == null ? path.get(fieldEntity.getName()) : parentObjectPath.get(fieldEntity.getName()),
                                        fieldEntity.getType(), valueSearch, explainFields);
                                    listPredicate.addAll(newPredicate);
                                }
                            } catch (NoSuchFieldException ex1) {
                                log.error(ex1.getMessage(), ex1);
                            }
                        }
                    }
                } catch (IllegalAccessException | NoSuchFieldException ex) {
                    log.error(ex.getMessage(), ex);
                }
            }
        }
        return listPredicate;
    }

}
