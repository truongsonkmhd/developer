package vn.gov.moit.service.custom.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.DocumentAttachmentHistory;
import vn.gov.moit.domain.DocumentHistory;
import vn.gov.moit.domain.DocumentHistory_;
import vn.gov.moit.domain.Document_;
import vn.gov.moit.repository.DocumentAttachmentHistoryRepository;
import vn.gov.moit.repository.DocumentHistoryRepository;
import vn.gov.moit.service.custom.IDocumentHistoryCustomService;
import vn.gov.moit.service.dto.DocumentHistoryDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.DocumentAttachmentHistoryMapper;
import vn.gov.moit.service.mapper.DocumentHistoryMapper;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class DocumentHistoryCustomServiceImpl implements IDocumentHistoryCustomService {


    DocumentHistoryRepository documentHistoryRepository;
    DocumentHistoryMapper documentHistoryMapper;
    DocumentAttachmentHistoryRepository documentAttachmentHistoryRepository;
    DocumentAttachmentHistoryMapper documentAttachmentHistoryMapper;

    FileServerUtil fileServerUtil;
    EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage getAllByDocument(UUID documentId, Pageable pageable) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();

        CriteriaQuery<DocumentHistory> criteriaQuery = builder.createQuery(DocumentHistory.class);
        Root<DocumentHistory> root = criteriaQuery.from(DocumentHistory.class);

        Predicate documentPredicate = builder.equal(root.get(DocumentHistory_.DOCUMENT).get(Document_.ID), documentId);

        criteriaQuery.where(documentPredicate);

        criteriaQuery.orderBy(builder.desc(root.get(DocumentHistory_.PROCESSING_TIME)));

        List<DocumentHistory> histories = entityManager.createQuery(criteriaQuery)
            .setFirstResult((int) pageable.getOffset())
            .setMaxResults(pageable.getPageSize())
            .getResultList();

        //lấy số lượng
        CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        Root<DocumentHistory> countRoot = countQuery.from(DocumentHistory.class);
        Predicate countDocumentPredicate = builder.equal(countRoot.get(DocumentHistory_.DOCUMENT).get(Document_.ID), documentId);
        countQuery.select(builder.count(countRoot)).where(countDocumentPredicate);
        Long totalRecords = entityManager.createQuery(countQuery).getSingleResult();

        List<DocumentHistoryDTO> dtos = histories.stream()
            .map(history -> {
                DocumentHistoryDTO dto = documentHistoryMapper.toDto(history);

                DocumentAttachmentHistory attachmentHistory = documentAttachmentHistoryRepository.findByDocumentHistory_Id(history.getId());
                if (attachmentHistory != null) {
                    dto.setDocumentAttachmentHistoryDTO(documentAttachmentHistoryMapper.toDto(attachmentHistory));
                }

                return dto;
            })
            .collect(Collectors.toList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), totalRecords, dtos);
    }


    @Override
    public String base64DataByDocumentHistory(UUID documentHistoryId) {
        DocumentAttachmentHistory documentAttachmentHistory = documentAttachmentHistoryRepository.findById(documentHistoryId).orElse(null);
        if (documentAttachmentHistory != null){
            return fileServerUtil.base64File(documentAttachmentHistory.getIdInFileServer());
        }
        return null;
    }

}
