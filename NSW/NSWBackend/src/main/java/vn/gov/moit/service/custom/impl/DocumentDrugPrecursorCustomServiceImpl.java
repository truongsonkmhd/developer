package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.DocumentDrugPrecursorRepository;
import vn.gov.moit.service.custom.IDocumentDrugPrecursorCustomService;
import vn.gov.moit.service.dto.DocumentDrugPrecursorDTO;
import vn.gov.moit.service.mapper.DocumentDrugPrecursorMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentDrugPrecursorCustomServiceImpl implements IDocumentDrugPrecursorCustomService {

    DocumentDrugPrecursorRepository drugPrecursorRepository;
    DocumentDrugPrecursorMapper documentDrugPrecursorMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDrugPrecursorDTO> getAllByDocument(UUID documentId) {
        log.debug("getALlByDocument(documentId: {}): ", documentId);
        return this.drugPrecursorRepository.findAllByDocument_Id(documentId).stream().map(this.documentDrugPrecursorMapper::toDto)
            .sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList());
    }
}
