package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.DocumentAttachmentTypeRepository;
import vn.gov.moit.service.custom.IDocumentAttachmentTypeCustomService;
import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;
import vn.gov.moit.service.mapper.DocumentAttachmentTypeMapper;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentAttachmentTypeCustomServiceImpl implements IDocumentAttachmentTypeCustomService {

    DocumentAttachmentTypeRepository documentAttachmentTypeRepository;
    DocumentAttachmentTypeMapper documentAttachmentTypeMapper;

    @Override
    @Transactional(readOnly = true)
    public DocumentAttachmentTypeDTO getByCode(String code) {
        log.debug("getByCode(code: {}): ", code);
        return this.documentAttachmentTypeMapper.toDto(this.documentAttachmentTypeRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentAttachmentTypeDTO> getAll() {
        log.debug("getAll()");
        return this.documentAttachmentTypeRepository.findAll().stream().map(this.documentAttachmentTypeMapper::toDto).collect(Collectors.toList());
    }
}
