package vn.gov.moit.service.impl;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.BankInfomation;
import vn.gov.moit.repository.BankInfomationRepository;
import vn.gov.moit.service.BankInfomationService;
import vn.gov.moit.service.dto.BankInfomationDTO;
import vn.gov.moit.service.mapper.BankInfomationMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.BankInfomation}.
 */
@Service
@Transactional
public class BankInfomationServiceImpl implements BankInfomationService {

    private final Logger log = LoggerFactory.getLogger(BankInfomationServiceImpl.class);

    private final BankInfomationRepository bankInfomationRepository;

    private final BankInfomationMapper bankInfomationMapper;

    public BankInfomationServiceImpl(BankInfomationRepository bankInfomationRepository, BankInfomationMapper bankInfomationMapper) {
        this.bankInfomationRepository = bankInfomationRepository;
        this.bankInfomationMapper = bankInfomationMapper;
    }

    @Override
    public BankInfomationDTO save(BankInfomationDTO bankInfomationDTO) {
        log.debug("Request to save BankInfomation : {}", bankInfomationDTO);
        BankInfomation bankInfomation = bankInfomationMapper.toEntity(bankInfomationDTO);
        bankInfomation = bankInfomationRepository.save(bankInfomation);
        return bankInfomationMapper.toDto(bankInfomation);
    }

    @Override
    public BankInfomationDTO update(BankInfomationDTO bankInfomationDTO) {
        log.debug("Request to update BankInfomation : {}", bankInfomationDTO);
        BankInfomation bankInfomation = bankInfomationMapper.toEntity(bankInfomationDTO);
        bankInfomation = bankInfomationRepository.save(bankInfomation);
        return bankInfomationMapper.toDto(bankInfomation);
    }

    @Override
    public Optional<BankInfomationDTO> partialUpdate(BankInfomationDTO bankInfomationDTO) {
        log.debug("Request to partially update BankInfomation : {}", bankInfomationDTO);

        return bankInfomationRepository
            .findById(bankInfomationDTO.getId())
            .map(existingBankInfomation -> {
                bankInfomationMapper.partialUpdate(existingBankInfomation, bankInfomationDTO);

                return existingBankInfomation;
            })
            .map(bankInfomationRepository::save)
            .map(bankInfomationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BankInfomationDTO> findAll(Pageable pageable) {
        log.debug("Request to get all BankInfomations");
        return bankInfomationRepository.findAll(pageable).map(bankInfomationMapper::toDto);
    }

    /**
     *  Get all the bankInfomations where DocumentType is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<BankInfomationDTO> findAllWhereDocumentTypeIsNull() {
        log.debug("Request to get all bankInfomations where DocumentType is null");
        return StreamSupport.stream(bankInfomationRepository.findAll().spliterator(), false)
            .filter(bankInfomation -> bankInfomation.getDocumentType() == null)
            .map(bankInfomationMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BankInfomationDTO> findOne(UUID id) {
        log.debug("Request to get BankInfomation : {}", id);
        return bankInfomationRepository.findById(id).map(bankInfomationMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete BankInfomation : {}", id);
        bankInfomationRepository.deleteById(id);
    }
}
