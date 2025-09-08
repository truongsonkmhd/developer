package vn.gov.moit.service.impl;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.documentDetail.Document01;
import vn.gov.moit.repository.documentDetail.Document01Repository;
import vn.gov.moit.service.Document01Service;
import vn.gov.moit.service.dto.Document01Dto;
import vn.gov.moit.service.mapper.Document01Mapper;

/**
 * Service Implementation for managing {@link Document01}.
 */
@Service
@Transactional
public class Document01ServiceImpl implements Document01Service {

    private final Logger log = LoggerFactory.getLogger(Document01ServiceImpl.class);

    private final Document01Repository document01Repository;

    private final Document01Mapper document01Mapper;

    public Document01ServiceImpl(Document01Repository document01Repository, Document01Mapper document01Mapper) {
        this.document01Repository = document01Repository;
        this.document01Mapper = document01Mapper;
    }

    @Override
    public Document01Dto save(Document01Dto document01DTO) {
        log.debug("Request to save Document01 : {}", document01DTO);
        Document01 document01 = document01Mapper.toEntity(document01DTO);
        document01 = document01Repository.save(document01);
        return document01Mapper.toDto(document01);
    }

    @Override
    public Document01Dto update(Document01Dto document01DTO) {
        log.debug("Request to update Document01 : {}", document01DTO);
        Document01 document01 = document01Mapper.toEntity(document01DTO);
        document01 = document01Repository.save(document01);
        return document01Mapper.toDto(document01);
    }

    @Override
    public Optional<Document01Dto> partialUpdate(Document01Dto document01DTO) {
        log.debug("Request to partially update Document01 : {}", document01DTO);

        return document01Repository
            .findById(document01DTO.getId())
            .map(existingDocument01 -> {
                document01Mapper.partialUpdate(existingDocument01, document01DTO);

                return existingDocument01;
            })
            .map(document01Repository::save)
            .map(document01Mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Document01Dto> findAll(Pageable pageable) {
        log.debug("Request to get all Document01s");
        return document01Repository.findAll(pageable).map(document01Mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Document01Dto> findOne(Long id) {
        log.debug("Request to get Document01 : {}", id);
        return document01Repository.findById(id).map(document01Mapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete Document01 : {}", id);
        document01Repository.deleteById(id);
    }
}
