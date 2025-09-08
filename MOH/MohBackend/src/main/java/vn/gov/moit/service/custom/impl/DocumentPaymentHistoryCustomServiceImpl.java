package vn.gov.moit.service.custom.impl;

import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.DocumentPaymentInfo;
import vn.gov.moit.repository.DocumentPaymentHistoryRepository;
import vn.gov.moit.repository.DocumentPaymentInfoRepository;
import vn.gov.moit.service.custom.IDocumentPaymentHistoryCustomService;
import vn.gov.moit.service.dto.DocumentPaymentHistoryDTO;
import vn.gov.moit.service.mapper.DocumentPaymentHistoryMapper;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Service
public class DocumentPaymentHistoryCustomServiceImpl implements IDocumentPaymentHistoryCustomService {

    DocumentPaymentInfoRepository documentPaymentInfoRepository;
    DocumentPaymentHistoryRepository documentPaymentHistoryRepository;
    DocumentPaymentHistoryMapper documentPaymentHistoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentPaymentHistoryDTO> getAllByDocument(UUID documentId) {
        DocumentPaymentInfo documentPaymentInfo =
            this.documentPaymentInfoRepository.findOneByDocument_Id(documentId).orElseThrow(
                    () -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND)
                );
        return this.documentPaymentHistoryRepository.findAllByDocumentPaymentInfo_Id(documentPaymentInfo.getId())
            .stream()
            .sorted((e1, e2) -> e2.getActionTime().compareTo(e1.getActionTime()))
            .map(this.documentPaymentHistoryMapper::toDto)
            .toList();
    }
}
