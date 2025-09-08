package vn.gov.moit.service.custom.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.GiveBackRequestRepository;
import vn.gov.moit.repository.StepDocRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IDocumentTypeCustomService;
import vn.gov.moit.service.custom.IGiveBackrequestService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.gov.moit.service.custom.handlerFunction.INswFunction;
import vn.gov.moit.service.dto.GiveBackRequestDTO;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.GiveBackRequestMapper;
import vn.gov.moit.util.CallApiUtil;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class GiveBackrequestServiceImpl implements IGiveBackrequestService {

    GiveBackRequestRepository giveBackRequestRepository;
    DocumentRepository documentRepository;
    StepDocRepository stepDocRepository;

    JwtService jwtService;
    GiveBackRequestMapper giveBackRequestMapper;
    EntityManager entityManager;
    CallApiUtil callApiUtil;
    FileServerUtil fileServerUtil;
    INswFunction nswFunction;

    @NonFinal
    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    @Transactional
    public IResponseMessage getGiveBackRequestsByDocumentAndProcesser(UUID documentId, Pageable pageable) {

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<GiveBackRequest> query = builder.createQuery(GiveBackRequest.class);
        Root<GiveBackRequest> root = query.from(GiveBackRequest.class);

        Join<GiveBackRequest, Document> documentJoin = root.join(GiveBackRequest_.DOCUMENT);

        Predicate documentPredicate = builder.equal(documentJoin.get(Document_.ID), documentId);

        query.where(builder.and(documentPredicate));

        if (pageable.getSort().isSorted()) {
            List<Order> orders = pageable.getSort().stream()
                .map(order -> {
                    if (order.isAscending()) {
                        return builder.asc(root.get(order.getProperty()));
                    } else {
                        return builder.desc(root.get(order.getProperty()));
                    }
                }).collect(Collectors.toList());
            query.orderBy(orders);
        }

        TypedQuery<GiveBackRequest> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<GiveBackRequest> resultList = typedQuery.getResultList();
        List<GiveBackRequestDTO> dtoList = resultList.stream()
            .map(giveBackRequest -> giveBackRequestMapper.toDto(giveBackRequest))
            .collect(Collectors.toList());

        return new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), getTotalCount(documentId), dtoList);
    }


    @Override
    public String getFileOfGiveBack(UUID giveBackId) {

        GiveBackRequest giveBackRequest = giveBackRequestRepository.findById(giveBackId).orElse(null);

        UUID idInFileServer = giveBackRequest.getIdInFileServer();

        String response = fileServerUtil.base64File(idInFileServer);

        return response;
    }

    private long getTotalCount(UUID documentId) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        Root<GiveBackRequest> root = countQuery.from(GiveBackRequest.class);

        Predicate documentPredicate = builder.equal(root.get(GiveBackRequest_.DOCUMENT).get(Document_.ID), documentId);

        countQuery.select(builder.count(root)).where(builder.and(documentPredicate));

        return entityManager.createQuery(countQuery).getSingleResult();
    }

    public long countByDocumentIdAndStatus(UUID documentId) {
        return giveBackRequestRepository.countByDocumentIdAndStatus(documentId, GiveBackRequestStatusEnum.DaGui);
    }

    @Override
    @Transactional
    public boolean checkGiveBackRequests(UUID documentId) {

        User currentUser = this.jwtService.getCurrentUser();

        Document document = this.documentRepository.findById(documentId).orElseThrow(() -> new RuntimeException("Document is not found!"));

        if (document.getIsLicensed()) {
            return false;
        }

        List<StepDoc> stepDocList = this.stepDocRepository.findAllByProcessDoc_Id(document.getProcess().getId())
            .stream().sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess()).toList();

        // lấy bước hiện tại
        StepDoc processingStepDoc = stepDocList.stream().filter(ele -> ele.getIsProcessing()).findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.PROCESSING_STEPDOC_NOT_FOUND));

        if (!this.nswFunction.checkPermitProcessStepDoc(currentUser, processingStepDoc.getUserInStepDocs())) {
            return false;
        }

        return true;
    }
}
