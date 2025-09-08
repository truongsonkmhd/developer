package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.TermsDTO;
import vn.gov.moit.service.dto.custom.request.search.TermsSearchDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface ITermsCustomService {

    TermsDTO create(TermsDTO termsDTO);
    TermsDTO update(TermsDTO termsDTO);
    boolean syncToNSW(UUID termsId);
    boolean delete(UUID id);
    TermsDTO getApplyNSW();

    List<TermsDTO> getAll();
    PageResponseMessage search(TermsSearchDTO termsSearchDTO, Pageable pageable, String ...explainFields) throws ExecutionException, InterruptedException;
    PageResponseMessage searchAll(TermsSearchDTO termsSearchDTO, Pageable pageable, String ...explainFields) throws ExecutionException, InterruptedException;
}
