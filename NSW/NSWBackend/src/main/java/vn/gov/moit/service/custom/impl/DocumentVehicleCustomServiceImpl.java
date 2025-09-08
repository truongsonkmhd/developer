package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.DocumentVehicleRepository;
import vn.gov.moit.service.custom.IDocumentVehicleCustomService;
import vn.gov.moit.service.dto.DocumentVehicleDTO;
import vn.gov.moit.service.mapper.DocumentVehicleMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentVehicleCustomServiceImpl implements IDocumentVehicleCustomService {

    DocumentVehicleRepository documentVehicleRepository;
    DocumentVehicleMapper documentVehicleMapper;


    @Override
    @Transactional(readOnly = true)
    public List<DocumentVehicleDTO> getAllByDocument(UUID documentId) {
        log.debug("getAllByDocument(documentId: {}): ", documentId);
        return this.documentVehicleRepository.findAllByDocument_Id(documentId).stream().map(this.documentVehicleMapper::toDto)
            .sorted((e1, e2) -> e1.getStt().compareTo(e2.getStt())).collect(Collectors.toList());
    }
}
