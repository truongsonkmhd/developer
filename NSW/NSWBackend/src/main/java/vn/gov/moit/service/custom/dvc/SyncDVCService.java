package vn.gov.moit.service.custom.dvc;

import org.springframework.stereotype.Service;
import vn.gov.moit.domain.Document;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.response.dvc.DocumentSyncDvcDto;

import java.util.Optional;


public interface SyncDVCService {
    DocumentSyncDvcDto getDocumentByNswCode(String nswCode);
}
