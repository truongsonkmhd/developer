package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentType;
import vn.gov.moit.domain.Process;
import vn.gov.moit.repository.DocumentTypeRepository;
import vn.gov.moit.repository.ProcessRepository;
import vn.gov.moit.service.custom.IDocumentTypeCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.DocumentTypeDTO;
import vn.gov.moit.service.dto.custom.request.search.DocumentTypeSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.mapper.DocumentTypeMapper;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentTypeCustomServiceImpl implements IDocumentTypeCustomService {

    DocumentTypeMapper documentTypeMapper;
    DocumentTypeRepository documentTypeRepository;
    ProcessRepository processRepository;

    ISearchCustomService searchCustomService;

    @Transactional(readOnly = true)
    @Override
    public DocumentTypeDTO getByCode(String code) {
        log.debug("getByCode(code: {})", code);
        return this.documentTypeMapper.toDto(this.documentTypeRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTypeDTO> getAll() {
        log.debug("getAll(): ");
        return this.documentTypeRepository.findAll().stream().map(this.documentTypeMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DocumentTypeDTO update(DocumentTypeDTO documentTypeDTO) {
        log.debug("update(documentTypeDTO: {}): ", documentTypeDTO);

        DocumentType documentType = documentTypeMapper.toEntity(documentTypeDTO);
        // không cho thay đổi code
        DocumentType oldDocumentType = this.documentTypeRepository.findById(documentType.getId()).orElseThrow();
        documentType.setCode(oldDocumentType.getCode());

        if(documentType.getProcess() != null){
            Process process = this.processRepository.findById(documentType.getProcess().getId()).orElse(null);
            documentType.setProcessCode(process.getCode());
            documentType.setProcessName(process.getName());
        }else{
            documentType.setProcessName("");
            documentType.setProcessCode("");
        }
        documentType = documentTypeRepository.save(documentType);
        return documentTypeMapper.toDto(documentType);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(documentTypeSearchDto: {}, pageable: {}, explainFields: {}): ", documentTypeSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(DocumentType.class, documentTypeSearchDto,
            false, null, DocumentTypeDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(DocumentTypeSearchDto documentTypeSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAll(documentTypeSearchDto: {}, pageable: {}, explainFields: {}): ", documentTypeSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(DocumentType.class, documentTypeSearchDto,
            true, null, DocumentTypeDTO.class, pageable, explainFields);

    }
}
