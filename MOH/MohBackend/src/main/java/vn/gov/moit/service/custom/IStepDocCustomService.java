package vn.gov.moit.service.custom;

import com.groupdocs.conversion.internal.c.a.w.internal.Bo;
import java.util.List;
import java.util.UUID;
import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.service.dto.StepDocDTO;

public interface IStepDocCustomService {
    List<StepDocDTO> getAllByDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum);
    StepDocDTO getCurrentStepDocOfDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum);
    StepDocDTO getNextStepDocOfDocumentAndLoaiQuyTrinh(UUID documentId, LoaiQuyTrinhEnum loaiQuyTrinhEnum, Boolean isDocPass);
    List<StepDocDTO> getAllCanBeAssignByRequestEditDoc(UUID requestEditDocId);
    List<StepDocDTO> getAllCanBeAssignByRequestWithdrawDoc(UUID requestWithdrawDocId);
}
