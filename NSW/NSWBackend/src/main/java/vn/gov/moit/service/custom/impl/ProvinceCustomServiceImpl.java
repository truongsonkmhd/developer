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
import vn.gov.moit.domain.Province;
import vn.gov.moit.domain.Province_;
import vn.gov.moit.repository.ProvinceRepository;
import vn.gov.moit.service.custom.IProvinceCustomService;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.custom.request.search.ProvinceSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.ProvinceMapper;
import vn.gov.moit.util.HibernateUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class ProvinceCustomServiceImpl implements IProvinceCustomService {

    ProvinceRepository provinceRepository;
    ProvinceMapper provinceMapper;
    HibernateUtil hibernateUtil;
    EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public ProvinceDTO getByCode(String code) {
        log.debug("getByCode(code: {}): ", code);
        return this.provinceMapper.toDto(this.provinceRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(ProvinceSearchDto provinceSearchDto, Pageable pageable) {
        log.debug("search(provinceSearchDto: {}): ", provinceSearchDto);

        // Lấy data
        CriteriaBuilder builder = this.entityManager.getCriteriaBuilder();

        CriteriaQuery<Province> criteriaQuery = builder.createQuery(Province.class);
        Root<Province> root = criteriaQuery.from(Province.class);

        List<Predicate> predicateList = new ArrayList<>();

        if (provinceSearchDto != null) {
            predicateList.addAll(this.hibernateUtil.buildSearchQuery(root, null, Province.class, provinceSearchDto));
        }

        if (provinceSearchDto.getKeyword() != null && !provinceSearchDto.getKeyword().isEmpty()) {
            String keywordPattern = "%" + provinceSearchDto.getKeyword().toLowerCase() + "%";
            Predicate codePredicate = builder.like(builder.lower(root.get(Province_.CODE)), keywordPattern);
            Predicate namePredicate = builder.like(builder.lower(root.get(Province_.NAME)), keywordPattern);
            predicateList.add(builder.or(codePredicate, namePredicate));
        }

        criteriaQuery.select(root);
        criteriaQuery.where(predicateList.toArray(new Predicate[0]));

        if (pageable.getSort() != null && pageable.getSort().isSorted()) {
            criteriaQuery.orderBy(QueryUtils.toOrders(pageable.getSort(), root, builder));
        }

        Query query = entityManager.createQuery(criteriaQuery);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<Province> provinceList = query.getResultList();
        List<ProvinceDTO> dataSearch = provinceList.stream()
            .map(this.provinceMapper::toDto)
            .collect(Collectors.toUnmodifiableList());

        // Lấy count
        CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        Root<Province> rootCount = countQuery.from(Province.class);

        List<Predicate> predicateCountList = new ArrayList<>();

        if (provinceSearchDto != null) {
            predicateCountList.addAll(this.hibernateUtil.buildSearchQuery(rootCount, null, Province.class, provinceSearchDto));
        }

        if (provinceSearchDto.getKeyword() != null && !provinceSearchDto.getKeyword().isEmpty()) {
            String keywordPattern = "%" + provinceSearchDto.getKeyword().toLowerCase() + "%";
            Predicate codePredicate = builder.like(builder.lower(rootCount.get(Province_.CODE)), keywordPattern);
            Predicate namePredicate = builder.like(builder.lower(rootCount.get(Province_.NAME)), keywordPattern);
            predicateCountList.add(builder.or(codePredicate, namePredicate));
        }

        countQuery.where(predicateCountList.toArray(new Predicate[0]));
        countQuery.select(builder.count(rootCount));

        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), total, dataSearch);
    }

    @Override
    public List<ProvinceDTO> category() {
        List<Province> list = this.provinceRepository.findAll();
        return list.stream().map(this.provinceMapper::toDto).toList();
    }

}
