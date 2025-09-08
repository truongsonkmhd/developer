package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.OriginCountry;
import vn.gov.moit.repository.OriginCountryRepository;
import vn.gov.moit.service.custom.IOriginCountryCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.custom.request.search.OriginCountrySearchDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.OriginCountryMapper;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class OriginCountryCustomServiceImpl implements IOriginCountryCustomService {

    OriginCountryRepository originCountryRepository;
    OriginCountryMapper originCountryMapper;

    ISearchCustomService searchCustomService;

    @Override
    @Transactional(readOnly = true)
    public OriginCountryDTO getByCode(String code) {
        log.debug("getByCode(code: {}): ", code);
        return this.originCountryMapper.toDto(this.originCountryRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OriginCountryDTO> getAll() {
        log.debug("getAll(): ");
        List<OriginCountry> originCountryList = this.originCountryRepository.findAll();
        originCountryList.sort((e1, e2) -> e1.getName().compareToIgnoreCase(e2.getName()));
        return this.originCountryMapper.toDto(originCountryList);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage search(OriginCountrySearchDTO originCountrySearchDTO, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(originCountrySearchDTO: {}, pageable: {}, explainFields: {}): ", originCountrySearchDTO, pageable, explainFields);
        return this.searchCustomService.simpleSearch(OriginCountry.class, originCountrySearchDTO, false, null, OriginCountryDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseMessage searchAll(OriginCountrySearchDTO originCountrySearchDTO, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(originCountrySearchDTO: {}, pageable: {}, explainFields: {}): ", originCountrySearchDTO, pageable, explainFields);
        return  this.searchCustomService.simpleSearch(OriginCountry.class, originCountrySearchDTO, true, null, OriginCountryDTO.class, pageable, explainFields);
    }
}
