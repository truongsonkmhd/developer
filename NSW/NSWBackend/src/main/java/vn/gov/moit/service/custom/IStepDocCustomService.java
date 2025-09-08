package vn.gov.moit.service.custom;

import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.service.dto.StepDocDTO;

import java.util.List;
import java.util.UUID;

public interface IStepDocCustomService {

    List<StepDocDTO> getAllByDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum);
    StepDocDTO getCurrentStepDocOfDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum);
    StepDocDTO getNextStepDocOfDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum);
    List<StepDocDTO> getAllCanBeAssignByRequestEditDoc(UUID requestEditDocId);
    List<StepDocDTO> getAllCanBeAssignByRequestWithdrawDoc(UUID requestWithdrawDocId);
}
