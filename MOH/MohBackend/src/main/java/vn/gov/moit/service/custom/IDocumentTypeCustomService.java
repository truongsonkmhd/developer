package vn.gov.moit.service.custom;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.dto.DocumentTypeDTO;
import vn.gov.moit.service.dto.custom.request.search.DocumentTypeSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;

public interface IDocumentTypeCustomService {
    DocumentTypeDTO getByCode(String code);

    List<DocumentTypeDTO> getAll();

    DocumentTypeDTO update(DocumentTypeDTO documentTypeDTO);

    IResponseMessage search(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException;

    IResponseMessage searchAll(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException;

    DocumentTypeDTO save(DocumentTypeDTO documentTypeDTO);

    public boolean delete(UUID id);

    public boolean restore(UUID id);

    List<DocumentTypeDTO> getAll(Boolean isDeleted);
}
