package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.Rank;
import vn.gov.moit.repository.RankRepository;
import vn.gov.moit.service.RankService;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.mapper.RankMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.Rank}.
 */
@Service
@Transactional
public class RankServiceImpl implements RankService {

    private final Logger log = LoggerFactory.getLogger(RankServiceImpl.class);

    private final RankRepository rankRepository;

    private final RankMapper rankMapper;

    public RankServiceImpl(RankRepository rankRepository, RankMapper rankMapper) {
        this.rankRepository = rankRepository;
        this.rankMapper = rankMapper;
    }

    @Override
    public RankDTO save(RankDTO rankDTO) {
        log.debug("Request to save Rank : {}", rankDTO);
        Rank rank = rankMapper.toEntity(rankDTO);
        rank = rankRepository.save(rank);
        return rankMapper.toDto(rank);
    }

    @Override
    public RankDTO update(RankDTO rankDTO) {
        log.debug("Request to update Rank : {}", rankDTO);
        Rank rank = rankMapper.toEntity(rankDTO);
        rank = rankRepository.save(rank);
        return rankMapper.toDto(rank);
    }

    @Override
    public Optional<RankDTO> partialUpdate(RankDTO rankDTO) {
        log.debug("Request to partially update Rank : {}", rankDTO);

        return rankRepository
            .findById(rankDTO.getId())
            .map(existingRank -> {
                rankMapper.partialUpdate(existingRank, rankDTO);

                return existingRank;
            })
            .map(rankRepository::save)
            .map(rankMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RankDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Ranks");
        return rankRepository.findAll(pageable).map(rankMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RankDTO> findOne(UUID id) {
        log.debug("Request to get Rank : {}", id);
        return rankRepository.findById(id).map(rankMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete Rank : {}", id);
        rankRepository.deleteById(id);
    }
}
