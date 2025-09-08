package vn.gov.moit.service.custom.dvc.impl;

import org.springframework.stereotype.Service;
import vn.gov.moit.domain.Document;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.service.custom.dvc.SyncDVCService;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.response.dvc.DocumentSyncDvcDto;
import vn.gov.moit.service.mapper.DocumentMapper;

import java.util.Optional;

@Service
public class SyncDVCServiceImpl implements SyncDVCService {

    private final DocumentRepository documentRepository;

    private final DocumentMapper documentMapper;

    public SyncDVCServiceImpl(DocumentRepository documentRepository, DocumentMapper documentMapper) {
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
    }

    @Override
    public DocumentSyncDvcDto getDocumentByNswCode(String nswCode) {
        return documentRepository.findByNswCode(nswCode).map(documentMapper::toDocumentSyncDvcDto).orElse(null);
    }

}
