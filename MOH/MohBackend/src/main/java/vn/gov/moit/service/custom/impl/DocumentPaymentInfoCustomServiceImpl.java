package vn.gov.moit.service.custom.impl;

import java.util.Optional;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.DocumentPaymentInfoRepository;
import vn.gov.moit.service.custom.IDocumentPaymentInfoCustomService;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.mapper.DocumentPaymentInfoMapper;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class DocumentPaymentInfoCustomServiceImpl implements IDocumentPaymentInfoCustomService {

    DocumentPaymentInfoRepository documentPaymentInfoRepository;
    DocumentPaymentInfoMapper documentPaymentInfoMapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentPaymentInfoDTO> getOneByDocumentId(UUID documentId) {
        log.debug("getOneByDocumentId(documentId: {}): ", documentId);
        return this.documentPaymentInfoRepository.findOneByDocument_Id(documentId).map(this.documentPaymentInfoMapper::toDto);
    }
}
