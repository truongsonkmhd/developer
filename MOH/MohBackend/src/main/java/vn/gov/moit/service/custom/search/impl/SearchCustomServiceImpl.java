package vn.gov.moit.service.custom.search.impl;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.util.HibernateUtil;
import vn.gov.moit.util.ObjectUtil;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RequiredArgsConstructor
@Slf4j

@Service
public class SearchCustomServiceImpl  implements ISearchCustomService {

    private final HibernateUtil hibernateUtil;
    private final JwtService jwtService;
    private final EntityManager entityManager;
    private final ObjectUtil objectUtil;

    @Value("${executor.thread-pool:5}")
    public int THREAD_POOL;

    public static ExecutorService EXECUTOR;

    private final String IS_DELETED = "isDeleted";
    private final String IS_ACTIVATED = "isActivated";

    @PostConstruct
    public void configSearchCustomServiceBean(){
        SearchCustomServiceImpl.EXECUTOR = Executors.newFixedThreadPool(this.THREAD_POOL);
    }

    /**
     *
     * @param tclass                : Entity class search
     * @param objectSearch          : object chứa dữ liệu tìm kimế
     * @param isSearchAll           : đánh dấu là searchAll hay không (nếu true thì search theo điêều kiện OR còn ko thì theo điều kieện AND)
     * @param fieldsSearchAnd       : danh sách các trường cần search theo điều kiện AND nếu là searchAll
     * @param eclass                : class dữ liệu cần trả ra
     * @param pageable              : thông tin phân trang và sort
     * @param explainFields         : danh sách các trường cần trả thêm dữ liệu (object trong object)
     * @return                      : dữ liệu theo tiêu chí tìm kiếm
     * @param <T>
     * @param <E>
     * @throws ExecutionException
     * @throws InterruptedException
     */
    @Override
    @Transactional(readOnly = true)
    public <T, E> PageResponseMessage simpleSearch(Class<T> tclass, Object objectSearch, boolean isSearchAll, List<String> fieldsSearchAnd, Class<E> eclass ,Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("simpleSearch(tclass: {}, objectSearch: {}, isSearchAll: {}, pageable: {}, explainFields: {})",
            tclass, objectSearch, isSearchAll, pageable, explainFields);
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        // kiểm tra xem có IsDeleted và IsActivated hay không
        Object  valueOfIsDeletedField = null;
        Object  valueOfIsActivatedField = null;
        Object objectSearchAnd = null;      // object dùng lưu giá trị những trưởng tìm kiếm caàn tìm kiếm theo điều kiên AND nếu searchAll

        if(isSearchAll){
            if(this.objectUtil.objectHasProperty(objectSearch, this.IS_DELETED)){
                try {
                    Field isDeletedField = objectSearch.getClass().getDeclaredField(this.IS_DELETED);
                    isDeletedField.setAccessible(true);
                    valueOfIsDeletedField = isDeletedField.get(objectSearch);
                    if(valueOfIsDeletedField != null){
                        isDeletedField.set(objectSearch, null);
                    }
                } catch (Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
            }
            if(this.objectUtil.objectHasProperty(objectSearch, this.IS_ACTIVATED)){
                try {
                    Field isActivatedField = objectSearch.getClass().getDeclaredField(this.IS_ACTIVATED);
                    isActivatedField.setAccessible(true);
                    valueOfIsActivatedField = isActivatedField.get(objectSearch);
                    if(valueOfIsActivatedField != null){
                        isActivatedField.set(objectSearch, null);
                    }
                } catch (Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
            }

            if(fieldsSearchAnd != null && !fieldsSearchAnd.isEmpty()){
                try {
                    objectSearchAnd = objectSearch.getClass().newInstance();
                    Field[] fieldList = objectSearch.getClass().getDeclaredFields();
                    for(Field field : fieldList){
                        try {
                            field.setAccessible(true);
                            if(fieldsSearchAnd.contains(field.getName())){
                                field.set(objectSearchAnd, field.get(objectSearch));
                                field.set(objectSearch, null);
                            }else{
                                field.set(objectSearchAnd, null);
                            }
                        }catch (Exception ex1){
                            try {field.set(objectSearchAnd, null);} catch (Exception ex2){};
                            log.error(ex1.getMessage(), ex1);
                        }
                    }
                }catch (Exception ex){
                    log.error(ex.getMessage(), ex);
                }
            }
        }

        Object finalValueOfIsDeletedField = valueOfIsDeletedField;
        Object finalValueOfIsActivatedField = valueOfIsActivatedField;
        Object finalObjectSearchAnd = objectSearchAnd;

        CompletableFuture<Long> countCompletableFuture = CompletableFuture.supplyAsync(() -> {
            CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
            Root<T> countRoot = countQuery.from(tclass);
            if(isSearchAll){    // nếu là searchAll thì các điều kiện mặc định cần phải chuyển thành And (vd: isDeleted, isActivated)
                List<Predicate> defaultPredicateList = new ArrayList<>();
                // nếu có giá trị trong isDeleted
                if(finalValueOfIsDeletedField != null){
                    defaultPredicateList.add(builder.equal(countRoot.get(this.IS_DELETED), finalValueOfIsDeletedField));
                }
                // nêu có giá trị trong isActivated
                if(finalValueOfIsActivatedField != null){
                    defaultPredicateList.add(builder.equal(countRoot.get(this.IS_ACTIVATED), finalValueOfIsActivatedField));
                }

                // nếu có những field khác cần search theo điều kiện And
                if(finalObjectSearchAnd != null){
                    List<Predicate> listPredicateSearchAnd = this.hibernateUtil.buildSearchQuery(countRoot, null, tclass, finalObjectSearchAnd, explainFields);
                    if(listPredicateSearchAnd != null && !listPredicateSearchAnd.isEmpty()){
                        defaultPredicateList.addAll(listPredicateSearchAnd);
                    }
                }

                List<Predicate> countSearchPredicates = this.hibernateUtil.buildSearchQuery(countRoot, null, tclass, objectSearch, explainFields);
                if(countSearchPredicates != null && !countSearchPredicates.isEmpty()){
                    defaultPredicateList.add(builder.or(countSearchPredicates.toArray(new Predicate[countSearchPredicates.size()])));
                }
                countQuery.where(defaultPredicateList.toArray(new Predicate[defaultPredicateList.size()]));
            }else{
                List<Predicate> countSearchPredicates = this.hibernateUtil.buildSearchQuery(countRoot, null, tclass, objectSearch, explainFields);
                if(countSearchPredicates != null && !countSearchPredicates.isEmpty()){
                    countQuery.where(countSearchPredicates.toArray(new Predicate[countSearchPredicates.size()]));
                }
            }
            countQuery.select(builder.count(countRoot.get("id")));
            return this.entityManager.createQuery(countQuery).getSingleResult();
        }, SearchCustomServiceImpl.EXECUTOR);

        // query \\
        CriteriaQuery<T> query = builder.createQuery(tclass);
        Root<T> root = query.from(tclass);
        if(isSearchAll){    // nếu là searchAll thì các điều kiện mặc định cần phải chuyển thành And (vd: isDeleted, isActivated)
            List<Predicate> defaultPredicateList = new ArrayList<>();

            // nếu có giá trị trong isDeleted
            if(finalValueOfIsDeletedField != null){
                defaultPredicateList.add(builder.equal(root.get(this.IS_DELETED), finalValueOfIsDeletedField));
            }
            // nếu có giá trị trong isActivated
            if(finalValueOfIsActivatedField != null){
                defaultPredicateList.add(builder.equal(root.get(this.IS_ACTIVATED), finalValueOfIsActivatedField));
            }

            // nếu có những field khác cần search theo điều kiện And
            if(objectSearchAnd != null){
                List<Predicate> listPredicateSearchAnd = this.hibernateUtil.buildSearchQuery(root, null, tclass, objectSearchAnd, explainFields);
                if(listPredicateSearchAnd != null && !listPredicateSearchAnd.isEmpty()){
                    defaultPredicateList.addAll(listPredicateSearchAnd);
                }
            }

            List<Predicate> searchPredicates = this.hibernateUtil.buildSearchQuery(root, null, tclass, objectSearch, explainFields);
            if(searchPredicates != null && !searchPredicates.isEmpty()){
                defaultPredicateList.add(builder.or(searchPredicates.toArray(new Predicate[searchPredicates.size()])));
            }
            query.where(defaultPredicateList.toArray(new Predicate[defaultPredicateList.size()]));
        }else{
            List<Predicate> searchPredicates = this.hibernateUtil.buildSearchQuery(root, null, tclass, objectSearch, explainFields);
            if(searchPredicates != null && !searchPredicates.isEmpty()){
                query.where(searchPredicates.toArray(new Predicate[searchPredicates.size()]));
            }
        }

        query.select(root);
        if(pageable != null && pageable.getSort() != null && !pageable.getSort().isEmpty()){
            query.orderBy(QueryUtils.toOrders(pageable.getSort(), root, builder));
        }
        Query searchQuery = this.entityManager.createQuery(query);
        if(pageable != null && pageable.getPageSize() > 0){
            searchQuery.setFirstResult((int)pageable.getOffset());
            searchQuery.setMaxResults(pageable.getPageSize());
        }

        List<E> dataSearch;
        if(eclass.isAssignableFrom(tclass)){
            dataSearch = searchQuery.getResultList().stream().map(ele -> {
                try {
                    E e = eclass.newInstance();
                    return this.objectUtil.copyProperties(ele, e, tclass, explainFields);
                } catch (InstantiationException | IllegalAccessException ex) {
                    log.error(ex.getMessage(), ex);
                    return null;
                }
            }).toList();
        }else{
            dataSearch = searchQuery.getResultList();
        }

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletableFuture.get(), dataSearch);
    }
}
