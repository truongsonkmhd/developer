package vn.gov.moit.service.custom.impl;


import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.*;
import vn.gov.moit.service.custom.IAddressCustomService;
import vn.gov.moit.service.dto.custom.request.statistic.AddressSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.mapper.DistrictMapper;
import vn.gov.moit.service.mapper.EntityMapper;
import vn.gov.moit.service.mapper.ProvinceMapper;
import vn.gov.moit.service.mapper.WardMapper;
import vn.gov.moit.util.HibernateUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.BiFunction;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class AddressCustomServiceImpl implements IAddressCustomService {

    ProvinceMapper provinceMapper;
    DistrictMapper districtMapper;
    WardMapper wardMapper;

    EntityManager entityManager;
    HibernateUtil hibernateUtil;

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchProvince(AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("searchProvince(addressSearchDto: {}): ", addressSearchDto);
        return this.buildSearchAddress(Province.class, addressSearchDto, pageable, this.provinceMapper, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchDistrict(UUID provinceId, AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("searchDistrict(provinceId: {}, addressSearchDto: {}): ", provinceId, addressSearchDto);
        CriteriaBuilder criteriaBuilder = this.entityManager.getCriteriaBuilder();
        BiFunction<CriteriaQuery<Long>, Root<District>, List<Predicate>> countFunction = (criteriaQuery, root) -> {
            List<Predicate> predicateList = new ArrayList<>();
//            if(provinceId != null){
//                predicateList.add(
//                    criteriaBuilder.equal(root.get(District_.PROVINCE).get(Process_.ID), provinceId)
//                );
//            }
            return predicateList;
        };
        BiFunction<CriteriaQuery<District>, Root<District>, List<Predicate>> searchFunction = (criteriaQuery, root) -> {
            List<Predicate> predicateList = new ArrayList<>();
//            if(provinceId != null){
//                predicateList.add(
//                    criteriaBuilder.equal(root.get(District_.PROVINCE).get(Process_.ID), provinceId)
//                );
//            }
            return predicateList;
        };
        return this.buildSearchAddress(District.class, addressSearchDto, pageable, this.districtMapper, countFunction, searchFunction);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchWard(UUID provinceId, UUID districtId, AddressSearchDto addressSearchDto, Pageable pageable) throws ExecutionException, InterruptedException {
        log.debug("searchWard(provinceId: {}, districtId: {}, addressSearchDto: {}): ", provinceId, districtId, addressSearchDto);
        CriteriaBuilder criteriaBuilder = this.entityManager.getCriteriaBuilder();
        BiFunction<CriteriaQuery<Long>, Root<Ward>, List<Predicate>> countFunction = (criteriaQuery, root) -> {
            List<Predicate> predicateList = new ArrayList<>();
//            if(districtId != null){
//                predicateList.add(
//                    criteriaBuilder.equal(root.get(Ward_.DISTRICT).get(District_.ID), districtId)
//                );
//            }else{
//                if(provinceId != null){
//                    predicateList.add(
//                        criteriaBuilder.equal(root.get(Ward_.DISTRICT).get(District_.PROVINCE).get(Province_.ID), provinceId)
//                    );
//                }
//            }
            return predicateList;
        };
        BiFunction<CriteriaQuery<Ward>, Root<Ward>, List<Predicate>> searchFunction = (criteriaQuery, root) -> {
            List<Predicate> predicateList = new ArrayList<>();
//            if(districtId != null){
//                predicateList.add(
//                    criteriaBuilder.equal(root.get(Ward_.DISTRICT).get(District_.ID), districtId)
//                );
//            }else{
//                if(provinceId != null){
//                    predicateList.add(
//                        criteriaBuilder.equal(root.get(Ward_.DISTRICT).get(District_.PROVINCE).get(Province_.ID), provinceId)
//                    );
//                }
//            }
            return predicateList;
        };
        return this.buildSearchAddress(Ward.class, addressSearchDto, pageable, this.wardMapper, countFunction, searchFunction);
    }


    // utils \\

    /**
     * hàm thực hiện search các thông tin địa chỉ (Province, District, Ward)
     * @param classSearch   : class của entity muốn search
     * @param addressSearchDto  : object search
     * @param pageable      : thông tin phân trang
     * @param mapper        : mapper chuyển đổi về DTo
     * @param buildCountPredicateFunc   : function build danh sách Predicate mặc định cho Count (vd: tìm ward theo province thì cần truyền vào đây)
     * @param buildPredicateFunc        : function build danh schs Predicate mặc định cho SearchData (vd: tìm ward theo province thì cần truyền vào đây)
     * @return  : Kết quả trả về theo dang PageResponse
     * @param <T>   : class Entity muốn search
     * @param <E>   : class Dto muốn trả về
     * @throws ExecutionException
     * @throws InterruptedException
     */
    private <T, E> IResponseMessage buildSearchAddress(Class<T> classSearch, AddressSearchDto addressSearchDto, Pageable pageable,
                                                        EntityMapper<E, T> mapper,
                                                        BiFunction<CriteriaQuery<Long>, Root<T>, List<Predicate>> buildCountPredicateFunc,
                                                        BiFunction<CriteriaQuery<T>, Root<T>, List<Predicate>> buildPredicateFunc
                                                      ) throws ExecutionException, InterruptedException {
        CriteriaBuilder criteriaBuilder = this.entityManager.getCriteriaBuilder();

        //202408211513: không cần phân trang nữa mà chỉ sort thôi

//        // count
//        CompletableFuture<Long> countCompletable = CompletableFuture.supplyAsync(() -> {
//            CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
//            Root<T> root = criteriaQuery.from(classSearch);
//            List<Predicate> predicateList = new ArrayList<>();
//            List<Predicate> predicateSearchList = this.hibernateUtil.buildSearchQuery(root, null, classSearch, addressSearchDto);
//            if(predicateSearchList != null && !predicateSearchList.isEmpty()){
//                predicateList.addAll(predicateSearchList);
//            }
//            if(buildCountPredicateFunc != null){
//                List<Predicate> predicateDefaultList = buildCountPredicateFunc.apply(criteriaQuery, root);
//                if(predicateDefaultList != null && !predicateDefaultList.isEmpty()){
//                    predicateList.addAll(predicateDefaultList);
//                }
//            }
//            if(!predicateList.isEmpty()){
//                criteriaQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
//            }
//            criteriaQuery.select(criteriaBuilder.count(root.get(Province_.ID)));
//            return this.entityManager.createQuery(criteriaQuery).getSingleResult();
//        });

        // search data
        CriteriaQuery<T> criteriaQuery = criteriaBuilder.createQuery(classSearch);
        Root<T> root = criteriaQuery.from(classSearch);
        List<Predicate> predicateList = new ArrayList<>();
        List<Predicate> predicateSearchList = this.hibernateUtil.buildSearchQuery(root, null, classSearch, addressSearchDto);
        if(predicateSearchList != null && !predicateSearchList.isEmpty()){
            predicateList.addAll(predicateSearchList);
        }
        if(buildPredicateFunc != null){
            List<Predicate> predicateDefaultList = buildPredicateFunc.apply(criteriaQuery, root);
            if(predicateDefaultList != null && !predicateDefaultList.isEmpty()){
                predicateList.addAll(predicateDefaultList);
            }
        }
        if(!predicateList.isEmpty()){
            criteriaQuery.where(predicateList.toArray(new Predicate[predicateList.size()]));
        }
        criteriaQuery.select(root);
        if(!pageable.getSort().isEmpty()){
            criteriaQuery.orderBy(QueryUtils.toOrders(pageable.getSort(), root, criteriaBuilder));
        }
        Query finalQuery = this.entityManager.createQuery(criteriaQuery);
//        if(pageable.getPageSize() > 0){
//            finalQuery.setFirstResult((int)pageable.getOffset());
//            finalQuery.setMaxResults(pageable.getPageSize());
//        }
        List<E> dataSearch = mapper.toDto(finalQuery.getResultList());

//        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), countCompletable.get(), dataSearch);
        return SuccessResponseMessage.LoadedSuccess(dataSearch);
    }
}
