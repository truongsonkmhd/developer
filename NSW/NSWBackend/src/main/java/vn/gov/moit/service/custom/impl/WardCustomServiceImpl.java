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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Ward;
import vn.gov.moit.domain.Ward_;
import vn.gov.moit.repository.WardRepository;
import vn.gov.moit.service.custom.IWardCustomService;
import vn.gov.moit.service.dto.WardDTO;
import vn.gov.moit.service.dto.custom.request.search.WardSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.WardMapper;
import vn.gov.moit.util.HibernateUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class WardCustomServiceImpl implements IWardCustomService {

    WardRepository wardRepository;
    WardMapper wardMapper;
    HibernateUtil hibernateUtil;
    EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public WardDTO getByCode(String code) {
        log.debug("getByCode(code: {}):", code);
        return this.wardMapper.toDto(this.wardRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(WardSearchDTO wardSearchDTO, Pageable pageable) {
        log.debug("search(wardSearchDto: {}): ", wardSearchDTO);

        // lấy data
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Ward> criteriaQuery = builder.createQuery(Ward.class);
        Root<Ward> root = criteriaQuery.from(Ward.class);

        List<Predicate> predicateList = new ArrayList<>();

        if (wardSearchDTO != null) {
            predicateList.addAll(this.hibernateUtil.buildSearchQuery(root, null, Ward.class, wardSearchDTO));
        }

        if (wardSearchDTO.getKeyword() != null && !wardSearchDTO.getKeyword().isEmpty()) {
            String keywordPattern = "%" + wardSearchDTO.getKeyword().toLowerCase() + "%";
            Predicate codePredicate = builder.like(builder.lower(root.get(Ward_.CODE)), keywordPattern);
            Predicate namePredicate = builder.like(builder.lower(root.get(Ward_.NAME)), keywordPattern);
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

        List<Ward> wardList = query.getResultList();
        List<WardDTO> dataSearch = wardList.stream().map(this.wardMapper::toDto).collect(Collectors.toList());

        // lấy count
        CriteriaBuilder countBuilder = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = countBuilder.createQuery(Long.class);
        Root<Ward> countRoot = countQuery.from(Ward.class);

        List<Predicate> countPredicateList = new ArrayList<>();

        if (wardSearchDTO != null) {
            countPredicateList.addAll(this.hibernateUtil.buildSearchQuery(countRoot, null, Ward.class, wardSearchDTO));
        }

        if (wardSearchDTO.getKeyword() != null && !wardSearchDTO.getKeyword().isEmpty()) {
            String keywordPattern = "%" + wardSearchDTO.getKeyword().toLowerCase() + "%";
            Predicate codePredicate = countBuilder.like(countBuilder.lower(countRoot.get(Ward_.CODE)), keywordPattern);
            Predicate namePredicate = countBuilder.like(countBuilder.lower(countRoot.get(Ward_.NAME)), keywordPattern);
            countPredicateList.add(countBuilder.or(codePredicate, namePredicate));
        }

        countQuery.select(countBuilder.count(countRoot));
        countQuery.where(countPredicateList.toArray(new Predicate[0]));

        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), total, dataSearch);
    }

    @Override
    public List<WardDTO> category(UUID idProvince) {
        List<Ward> list = this.wardRepository.getCatWard(idProvince);
        return list.stream().map(this.wardMapper::toDto).toList();
    }

}
