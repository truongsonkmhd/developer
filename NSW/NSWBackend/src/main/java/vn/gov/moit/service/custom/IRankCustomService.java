package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.RankDTO;
import vn.gov.moit.service.dto.custom.request.search.RankSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface IRankCustomService {

    RankDTO createRank(RankDTO rankDTO);
    RankDTO updateRank(RankDTO rankDTO);
    boolean deleteRank(UUID rankId);
    boolean restoreRank(UUID rankId);
    boolean checkRankIsUse(UUID rankId);
    List<RankDTO> getAll();
    IResponseMessage search(RankSearchDto rankSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAll(RankSearchDto rankSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;

}
