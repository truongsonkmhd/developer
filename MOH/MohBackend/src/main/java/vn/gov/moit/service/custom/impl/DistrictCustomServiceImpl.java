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
import vn.gov.moit.domain.District;
import vn.gov.moit.domain.District_;
import vn.gov.moit.repository.DistrictRepository;
import vn.gov.moit.service.custom.IDistrictCustomService;
import vn.gov.moit.service.dto.DistrictDTO;
import vn.gov.moit.service.dto.custom.request.search.DistrictSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.DistrictMapper;
import vn.gov.moit.util.HibernateUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DistrictCustomServiceImpl implements IDistrictCustomService {

    DistrictRepository districtRepository;
    DistrictMapper districtMapper;
    HibernateUtil hibernateUtil;
    EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public DistrictDTO getByCode(String code) {
        log.debug("getByCode(code: {}):", code);
        return this.districtMapper.toDto(this.districtRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(DistrictSearchDTO districtSearchDTO, Pageable pageable) {
        log.debug("search(districtSearchDto: {}): ", districtSearchDTO);

        // lấy data
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<District> criteriaQuery = builder.createQuery(District.class);
        Root<District> root = criteriaQuery.from(District.class);

        List<Predicate> predicateList = new ArrayList<>();

        if (districtSearchDTO != null) {
            predicateList.addAll(this.hibernateUtil.buildSearchQuery(root, null, District.class, districtSearchDTO));
        }

        if (districtSearchDTO.getKeyword() != null && !districtSearchDTO.getKeyword().isEmpty()) {
            String keywordPattern = "%" + districtSearchDTO.getKeyword().toLowerCase() + "%";
            Predicate codePredicate = builder.like(builder.lower(root.get(District_.CODE)), keywordPattern);
            Predicate namePredicate = builder.like(builder.lower(root.get(District_.NAME)), keywordPattern);
            predicateList.add(builder.or(codePredicate, namePredicate));
        }

        criteriaQuery.select(root);
        criteriaQuery.where(predicateList.toArray(new Predicate[0]));

        if (pageable.getSort() != null && !pageable.getSort().isEmpty()) {
            criteriaQuery.orderBy(QueryUtils.toOrders(pageable.getSort(), root, builder));
        }

        Query query = entityManager.createQuery(criteriaQuery);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<District> districtList = query.getResultList();
        List<DistrictDTO> dataSearch = districtList.stream()
            .map(this.districtMapper::toDto)
            .collect(Collectors.toUnmodifiableList());

        // lấy count
        CriteriaBuilder countBuilder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = countBuilder.createQuery(Long.class);
        Root<District> countRoot = countQuery.from(District.class);

        List<Predicate> countPredicateList = new ArrayList<>();

        if (districtSearchDTO != null) {
            countPredicateList.addAll(this.hibernateUtil.buildSearchQuery(countRoot, null, District.class, districtSearchDTO));
        }

        if (districtSearchDTO.getKeyword() != null && !districtSearchDTO.getKeyword().isEmpty()) {
            String keywordPattern = "%" + districtSearchDTO.getKeyword().toLowerCase() + "%";
            Predicate codePredicate = countBuilder.like(builder.lower(countRoot.get(District_.CODE)), keywordPattern);
            Predicate namePredicate = countBuilder.like(builder.lower(countRoot.get(District_.NAME)), keywordPattern);
            countPredicateList.add(countBuilder.or(codePredicate, namePredicate));
        }

        countQuery.select(countBuilder.count(countRoot.get(District_.ID)));
        countQuery.where(countPredicateList.toArray(new Predicate[0]));

        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), total, dataSearch);
    }


}
