package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.CompanyInfo;
import vn.gov.moit.repository.CompanyInfoRepository;
import vn.gov.moit.service.CompanyInfoService;
import vn.gov.moit.service.dto.CompanyInfoDTO;
import vn.gov.moit.service.mapper.CompanyInfoMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.CompanyInfo}.
 */
@Service
@Transactional
public class CompanyInfoServiceImpl implements CompanyInfoService {

    private final Logger log = LoggerFactory.getLogger(CompanyInfoServiceImpl.class);

    private final CompanyInfoRepository companyInfoRepository;

    private final CompanyInfoMapper companyInfoMapper;

    public CompanyInfoServiceImpl(CompanyInfoRepository companyInfoRepository, CompanyInfoMapper companyInfoMapper) {
        this.companyInfoRepository = companyInfoRepository;
        this.companyInfoMapper = companyInfoMapper;
    }

    @Override
    public CompanyInfoDTO save(CompanyInfoDTO companyInfoDTO) {
        log.debug("Request to save CompanyInfo : {}", companyInfoDTO);
        CompanyInfo companyInfo = companyInfoMapper.toEntity(companyInfoDTO);
        companyInfo = companyInfoRepository.save(companyInfo);
        return companyInfoMapper.toDto(companyInfo);
    }

    @Override
    public CompanyInfoDTO update(CompanyInfoDTO companyInfoDTO) {
        log.debug("Request to update CompanyInfo : {}", companyInfoDTO);
        CompanyInfo companyInfo = companyInfoMapper.toEntity(companyInfoDTO);
        companyInfo = companyInfoRepository.save(companyInfo);
        return companyInfoMapper.toDto(companyInfo);
    }

    @Override
    public Optional<CompanyInfoDTO> partialUpdate(CompanyInfoDTO companyInfoDTO) {
        log.debug("Request to partially update CompanyInfo : {}", companyInfoDTO);

        return companyInfoRepository
            .findById(companyInfoDTO.getId())
            .map(existingCompanyInfo -> {
                companyInfoMapper.partialUpdate(existingCompanyInfo, companyInfoDTO);

                return existingCompanyInfo;
            })
            .map(companyInfoRepository::save)
            .map(companyInfoMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CompanyInfoDTO> findAll(Pageable pageable) {
        log.debug("Request to get all CompanyInfos");
        return companyInfoRepository.findAll(pageable).map(companyInfoMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CompanyInfoDTO> findOne(UUID id) {
        log.debug("Request to get CompanyInfo : {}", id);
        return companyInfoRepository.findById(id).map(companyInfoMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete CompanyInfo : {}", id);
        companyInfoRepository.deleteById(id);
    }
}
