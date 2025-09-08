package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.Rank;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.RankRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IRankCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.dto.custom.request.search.RankSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.mapper.RankMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class RankCustomServiceImpl implements IRankCustomService {

    RankRepository rankRepository;
    RankMapper rankMapper;
    UserRepository userRepository;

    JwtService jwtService;
    ISearchCustomService searchCustomService;

    @Override
    @Transactional
    public RankDTO createRank(RankDTO rankDTO) {
        log.debug("createRank(rankDto: {}): ", rankDTO);
        Rank rank = this.rankMapper.toEntity(rankDTO);
        rank.setId(null);

        Instant now = Instant.now();
        User currentUser = this.jwtService.getCurrentUser();

        rank.setCreatedName(currentUser.getFullName());
        rank.setCreated(currentUser);
        rank.setCreatedDate(now);
        rank.setModifiedName(currentUser.getFullName());
        rank.setModified(currentUser);
        rank.setModifiedDate(now);
        rank.setIsDeleted(false);
        rank.setDeleted(null);
        rank.setDeletedDate(null);
        rank.setDeletedName(null);

        rank = this.rankRepository.save(rank);
        return this.rankMapper.toDto(rank);
    }

    @Override
    @Transactional
    public RankDTO updateRank(RankDTO rankDTO) {
        log.debug("updateRank(rankDto: {}): ", rankDTO);
        Rank rank = this.rankMapper.toEntity(rankDTO);

        Instant now = Instant.now();
        User currentUser = this.jwtService.getCurrentUser();

        rank.setModifiedName(currentUser.getFullName());
        rank.setModified(currentUser);
        rank.setModifiedDate(now);

        rank = this.rankRepository.save(rank);
        return this.rankMapper.toDto(rank);
    }

    @Override
    @Transactional
    public boolean deleteRank(UUID rankId) {
        log.debug("deleteRank(rankId: {}): ", rankId);

        // ko cho phép xóa những chức danh đang sử dụng
        if(this.checkRankIsUse(rankId)){
            return false;
        }

        Rank rank = this.rankRepository.findById(rankId)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        Instant now = Instant.now();
        User currentUser = this.jwtService.getCurrentUser();

        rank.setIsDeleted(true);
        rank.setDeletedName(currentUser.getFullName());
        rank.setDeleted(currentUser);
        rank.setDeletedDate(now);

        this.rankRepository.save(rank);
        return true;
    }

    @Override
    @Transactional
    public boolean restoreRank(UUID rankId) {
        log.debug("restoreRank(rankId: {}): ", rankId);
        Rank rank = this.rankRepository.findById(rankId)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));

        rank.setIsDeleted(false);
        rank.setDeletedName(null);
        rank.setDeleted(null);
        rank.setDeletedDate(null);

        this.rankRepository.save(rank);
        return true;
    }


    /**
     * Kiểm tra xem rank có đang sử dụng hay không
     * @param rankId    : id của rank cần kiểm tra
     * @return  : true: đang sử dụng | false: ko sử dụng
     */
    @Override
    @Transactional(readOnly = true)
    public boolean checkRankIsUse(UUID rankId) {
        log.debug("checkRankIsUse(rankId: {}): ", rankId);
        return !CollectionUtils.isEmpty(this.userRepository.findAllByRank_Id(rankId));
    }

    @Override
    public List<RankDTO> getAll() {
        log.debug("getAll()");
        return this.rankMapper.toDto(this.rankRepository.findAll());
    }

    @Override
    public IResponseMessage search(RankSearchDto rankSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(rankSearchDto: {}, pageable: {}, explainFields: {})", rankSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Rank.class, rankSearchDto, false, null, RankDTO.class, pageable, explainFields);
    }

    @Override
    public IResponseMessage searchAll(RankSearchDto rankSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAll(rankSearchDto: {}, pageable: {}, explainFields: {})", rankSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Rank.class, rankSearchDto, true, null, RankDTO.class, pageable, explainFields);
    }
}
