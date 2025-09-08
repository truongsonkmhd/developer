package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentTypeDTO;
import vn.gov.moit.service.dto.custom.request.search.DocumentTypeSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface IDocumentTypeCustomService {

    DocumentTypeDTO getByCode(String code);

    List<DocumentTypeDTO> getAll();

    DocumentTypeDTO update(DocumentTypeDTO documentTypeDTO);

    IResponseMessage search(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;

    IResponseMessage searchAll(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String ... explainFields) throws ExecutionException, InterruptedException;
}
