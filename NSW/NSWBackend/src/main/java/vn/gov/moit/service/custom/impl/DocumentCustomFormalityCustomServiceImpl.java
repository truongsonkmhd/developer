package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.DocumentCustomFormalityRepository;
import vn.gov.moit.service.custom.IDocumentCustomFormalityCustomService;
import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;
import vn.gov.moit.service.mapper.DocumentCustomFormalityMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentCustomFormalityCustomServiceImpl implements IDocumentCustomFormalityCustomService {

    DocumentCustomFormalityRepository documentCustomFormalityRepository;
    DocumentCustomFormalityMapper documentCustomFormalityMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentCustomFormalityDTO> getAllByDocument(UUID documentId) {
        log.debug("getAllByDocument(documentId: {}): ", documentId);
        return this.documentCustomFormalityRepository.findAllByDocument_Id(documentId).stream().map(this.documentCustomFormalityMapper::toDto)
            .sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList());
    }
}
