package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.DocumentBorderGateRepository;
import vn.gov.moit.service.custom.IDocumentBorderGateCustomService;
import vn.gov.moit.service.dto.DocumentBorderGateDTO;
import vn.gov.moit.service.mapper.DocumentBorderGateMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentBorderGateCustomServiceImpl implements IDocumentBorderGateCustomService {

    DocumentBorderGateRepository documentBorderGateRepository;
    DocumentBorderGateMapper documentBorderGateMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentBorderGateDTO> getAllByDocument(UUID documentId) {
        log.debug("getAllByDocument(documentId: {}): ", documentId);
        return this.documentBorderGateRepository.findAllByDocument_Id(documentId).stream().map(this.documentBorderGateMapper::toDto)
            .sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList());
    }
}
