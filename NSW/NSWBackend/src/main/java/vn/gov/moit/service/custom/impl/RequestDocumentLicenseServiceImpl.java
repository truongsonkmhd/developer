package vn.gov.moit.service.custom.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.hibernate.query.Query;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.RequestLiscenseEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;
import vn.gov.moit.repository.*;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IRequestDocumentLicenseService;
import vn.gov.moit.service.dto.*;
import vn.gov.moit.service.dto.custom.request.RequestFilterDTO;
import vn.gov.moit.service.dto.custom.request.RequestFinderDTO;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.mapper.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class RequestDocumentLicenseServiceImpl implements IRequestDocumentLicenseService {

    private static final Logger logger = LoggerFactory.getLogger(RequestDocumentLicenseServiceImpl.class);

    RequestEditLicenseRepository requestEditLicenseRepository;
    RequestRetrieveLicenseRepository requestRetrieveLicenseRepository;
    EditPendingLicenseRepository editPendingLicenseRepository;
    EditLicenseProcessHistoryRepository editLicenseProcessHistoryRepository;
    RetrieveLicenseProcessHistoryRepository retrieveLicenseProcessHistoryRepository;
    UserRepository userRepository;

    EditPendingLicenseMapper editPendingLicenseMapper;
    RequestEditLicenseMapper requestEditLicenseMapper;
    RequestRetrieveLicenseMapper requestRetrieveLicenseMapper;
    EditLicenseProcessHistoryMapper editLicenseProcessHistoryMapper;
    RetrieveLicenseProcessHistoryMapper retrieveLicenseProcessHistoryMapper;

    EntityManager entityManager;
    JwtService jwtService;

    @Transactional
    public RequestFinderDTO finderDTO(UUID documentId, RequestLiscenseEnum requestType) {
        logger.debug("Starting finderDTO with requestId: {}, requestType: {}", documentId, requestType);

        RequestFinderDTO finderDTO = null;

        if (!requestType.equals(RequestLiscenseEnum.EDIT) && !requestType.equals(RequestLiscenseEnum.RETRIEVE)) {
            return null;
        }

        if (requestType.equals(RequestLiscenseEnum.EDIT)) {

            RequestEditLicense requestEditLicense = requestEditLicenseRepository.findHighestApprovedByDocument_Id(documentId);
            if (requestEditLicense == null) {
                return null;
            }

            List<EditPendingLicense> editPendingLicenses = editPendingLicenseRepository.findByRequestEditLicense_Id(requestEditLicense.getId());

            finderDTO = RequestFinderDTO.builder()
                .requestUsername(userRepository.findById(requestEditLicense.getRequestUser().getId()).map(User::getUserName).orElse("Unknown"))
                .requestAction("Gửi Yêu Cầu Chỉnh Sửa Hồ Sơ")
                .approveUsername(userRepository.findById(requestEditLicense.getRequestUser().getId()).map(User::getUserName).orElse("Unknown"))
                .approveAction("Phê Duyệt")
                .build();

            if (editPendingLicenses != null && !editPendingLicenses.isEmpty()) {
                List<EditPendingLicenseDTO> editPendingLicenseDTOS = editPendingLicenses.stream()
                    .map(editPendingLicenseMapper::toDto)
                    .sorted(Comparator.comparingInt(EditPendingLicenseDTO::getSttStep))
                    .collect(Collectors.toList());
                finderDTO.setEditPendingLicenseDTOS(editPendingLicenseDTOS);
            }
        } else if (requestType.equals(RequestLiscenseEnum.RETRIEVE)) {

            RequestRetrieveLicense requestRetrieveLicense = requestRetrieveLicenseRepository.findByDocumentIdAndPheDuyet(documentId);
            if (requestRetrieveLicense == null) {
                return null;
            }

            finderDTO = RequestFinderDTO.builder()
                .requestUsername(userRepository.findById(requestRetrieveLicense.getRequestUser().getId()).map(User::getUserName).orElse("Unknown"))
                .requestAction("Gửi Yêu Cầu Thu Hồi Hồ Sơ")
                .approveUsername(userRepository.findById(requestRetrieveLicense.getRequestUser().getId()).map(User::getUserName).orElse("Unknown"))
                .approveAction("Phê Duyệt")
                .build();
        }

        return finderDTO;
    }

    @Override
    @Transactional
    public PageResponseMessage findAllRequestsByUser(RequestFilterDTO requestFilterDTO, Pageable pageable) {
        logger.debug("Finding all requests by user with filter: {}, pageable: {}", requestFilterDTO, pageable);

        User currentUser = this.jwtService.getCurrentUser();

        UUID userId = currentUser.getId();
        String documentName = requestFilterDTO.getDocumentName();
        String documentCode = requestFilterDTO.getDocumentCode();
        RequestEditStatusEnum status = requestFilterDTO.getStatus();
        String requestType = requestFilterDTO.getRequestType();
        Instant minDate = requestFilterDTO.getMinDate();
        Instant maxDate = requestFilterDTO.getMaxDate();

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

        CriteriaQuery<RequestEditLicense> requestEditLicenseCriteriaQuery = criteriaBuilder.createQuery(RequestEditLicense.class);
        Root<RequestEditLicense> editLicenseRoot = requestEditLicenseCriteriaQuery.from(RequestEditLicense.class);

        CriteriaQuery<RequestRetrieveLicense> retrieveLicenseCriteriaQuery = criteriaBuilder.createQuery(RequestRetrieveLicense.class);
        Root<RequestRetrieveLicense> requestRetrieveLicenseRoot = retrieveLicenseCriteriaQuery.from(RequestRetrieveLicense.class);

        List<Predicate> predicates = new ArrayList<>();

        // Lọc theo documentName (nếu có) cho RequestEditLicense
        if (documentName != null && !documentName.isEmpty()) {
            Join<RequestEditLicense, Document> documentJoin = editLicenseRoot.join(RequestEditLicense_.DOCUMENT, JoinType.INNER);
            predicates.add(criteriaBuilder.equal(documentJoin.get(Document_.NAME), documentName));
        }

        // Lọc theo documentCode (nếu có) cho RequestEditLicense
        if (documentCode != null && !documentCode.isEmpty()) {
            Join<RequestEditLicense, Document> documentJoin = editLicenseRoot.join("document", JoinType.INNER);
            predicates.add(criteriaBuilder.equal(documentJoin.get(Document_.CODE), documentCode));
        }

        // Lọc theo status (nếu có) cho RequestEditLicense
        if (status != null) {
            predicates.add(criteriaBuilder.equal(editLicenseRoot.get(RequestEditLicense_.STATUS), status));
        }

        // Lọc theo action (nếu có) cho RequestEditLicense
        if (requestType != null && !requestType.isEmpty()) {
            predicates.add(criteriaBuilder.like(editLicenseRoot.get(RequestEditLicense_.ACTION), "%" + requestType + "%"));
        }

        // Lọc theo minDate và maxDate cho processingTimeRequest (nếu có) cho RequestEditLicense
        if (minDate != null) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(editLicenseRoot.get(RequestEditLicense_.PROCESSING_TIME_REQUEST), minDate));
        }
        if (maxDate != null) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(editLicenseRoot.get(RequestEditLicense_.PROCESSING_TIME_REQUEST), maxDate));
        }

        // Lọc theo userId cho RequestEditLicense
        predicates.add(criteriaBuilder.equal(editLicenseRoot.get(RequestEditLicense_.REQUEST_USER).get(User_.ID), userId));

        requestEditLicenseCriteriaQuery.where(predicates.toArray(new Predicate[0]));

        Query<RequestEditLicense> queryEdit = (Query<RequestEditLicense>) entityManager.createQuery(requestEditLicenseCriteriaQuery);

        List<RequestEditLicense> editLicenses = queryEdit.getResultList();

        predicates.clear(); // xóa điều kiện cũ

        // Lọc theo documentName (nếu có) cho RequestRetrieveLicense
        if (documentName != null && !documentName.isEmpty()) {
            Join<RequestRetrieveLicense, Document> documentJoin = requestRetrieveLicenseRoot.join(RequestRetrieveLicense_.DOCUMENT, JoinType.INNER);
            predicates.add(criteriaBuilder.equal(documentJoin.get(Document_.NAME), documentName));
        }

        // Lọc theo documentCode (nếu có) cho RequestRetrieveLicense
        if (documentCode != null && !documentCode.isEmpty()) {
            Join<RequestRetrieveLicense, Document> documentJoin = requestRetrieveLicenseRoot.join("document", JoinType.INNER);
            predicates.add(criteriaBuilder.equal(documentJoin.get(Document_.CODE), documentCode));
        }

        // Lọc theo status (nếu có) cho RequestRetrieveLicense
        if (status != null) {
            predicates.add(criteriaBuilder.equal(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.STATUS), status));
        }

        // Lọc theo action (nếu có) cho RequestRetrieveLicense
        if (requestType != null && !requestType.isEmpty()) {
            predicates.add(criteriaBuilder.like(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.ACTION), "%" + requestType + "%"));
        }

        // Lọc theo minDate và maxDate cho processingTimeRequest (nếu có) cho RequestRetrieveLicense
        if (minDate != null) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.PROCESSING_TIME_REQUEST), minDate));
        }
        if (maxDate != null) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.PROCESSING_TIME_REQUEST), maxDate));
        }

        // Lọc theo userId cho RequestRetrieveLicense
        predicates.add(criteriaBuilder.equal(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.REQUEST_USER).get(User_.ID), userId));

        retrieveLicenseCriteriaQuery.where(predicates.toArray(new Predicate[0]));

        Query<RequestRetrieveLicense> queryRetrieve = (Query<RequestRetrieveLicense>) entityManager.createQuery(retrieveLicenseCriteriaQuery);

        List<RequestRetrieveLicense> retrieveLicenses = queryRetrieve.getResultList();

        List<CombinedRequestDTO> combinedRequests = new ArrayList<>();

        // Filter và map data vào RequestEditLicense
        combinedRequests.addAll(editLicenses.stream().map(editLicense -> CombinedRequestDTO.builder().id(editLicense.getId()).action(editLicense.getAction())
            .type(RequestLiscenseEnum.EDIT).sttExecution(editLicense.getSttExecution())
            .requestUsername(editLicense.getRequestUser().getUserName())
            .processingTimeRequest(editLicense.getProcessingTimeRequest())
            .status(editLicense.getStatus().name())
            .documentName(editLicense.getDocument().getName())
            .documentCode(editLicense.getDocument().getCode()).build()).collect(Collectors.toList()));

        // Filter và map data vào RequestRetrieveLicense
        combinedRequests.addAll(retrieveLicenses.stream().map(retrieveLicense -> CombinedRequestDTO.builder().id(retrieveLicense.getId()).action(retrieveLicense.getAction())
            .type(RequestLiscenseEnum.RETRIEVE).sttExecution(retrieveLicense.getSttExecution())
            .requestUsername(retrieveLicense.getRequestUser().getUserName())
            .processingTimeRequest(retrieveLicense.getProcessingTimeRequest())
            .status(retrieveLicense.getStatus().name())
            .documentName(retrieveLicense.getDocument().getName())
            .documentCode(retrieveLicense.getDocument().getCode()).build()).collect(Collectors.toList()));

        // Sort by processingTimeRequest
        combinedRequests.sort(Comparator.comparing(CombinedRequestDTO::getProcessingTimeRequest).reversed());

        // Pagination
        int start = (int) Math.min(pageable.getPageNumber() * pageable.getPageSize(), combinedRequests.size());
        int end = (int) Math.min((pageable.getPageNumber() + 1) * pageable.getPageSize(), combinedRequests.size());
        List<CombinedRequestDTO> pageContent = combinedRequests.subList(start, end);

        PageResponseMessage response = new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), (long) combinedRequests.size(), pageContent);

        return response;
    }

    @Override
    @Transactional
    public PageResponseMessage findAllRequestsByDocumentId(UUID documentId, RequestFilterDTO requestFilterDTO, Pageable pageable) {
        logger.debug("Finding all requests by documentId: {}, with filter: {}, pageable: {}", documentId, requestFilterDTO, pageable);

        String documentName = requestFilterDTO.getDocumentName();
        String documentCode = requestFilterDTO.getDocumentCode();
        RequestEditStatusEnum status = requestFilterDTO.getStatus();
        String requestType = requestFilterDTO.getRequestType();
        Instant minDate = requestFilterDTO.getMinDate();
        Instant maxDate = requestFilterDTO.getMaxDate();

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

        // Query cho RequestEditLicense
        CriteriaQuery<RequestEditLicense> requestEditLicenseCriteriaQuery = criteriaBuilder.createQuery(RequestEditLicense.class);
        Root<RequestEditLicense> editLicenseRoot = requestEditLicenseCriteriaQuery.from(RequestEditLicense.class);
        List<Predicate> predicates = new ArrayList<>();

        // Lọc theo documentId
        predicates.add(criteriaBuilder.equal(editLicenseRoot.get(RequestEditLicense_.DOCUMENT).get(Document_.ID), documentId));

        // Lọc theo các tiêu chí khác
        if (documentName != null && !documentName.isEmpty()) {
            predicates.add(criteriaBuilder.equal(editLicenseRoot.get(RequestEditLicense_.DOCUMENT).get(Document_.NAME), documentName));
        }

        if (documentCode != null && !documentCode.isEmpty()) {
            predicates.add(criteriaBuilder.equal(editLicenseRoot.get(RequestEditLicense_.DOCUMENT).get(Document_.CODE), documentCode));
        }

        if (status != null) {
            predicates.add(criteriaBuilder.equal(editLicenseRoot.get(RequestEditLicense_.STATUS), status));
        }

        if (requestType != null && !requestType.isEmpty()) {
            predicates.add(criteriaBuilder.like(editLicenseRoot.get(RequestEditLicense_.ACTION), "%" + requestType + "%"));
        }

        if (minDate != null) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(editLicenseRoot.get(RequestEditLicense_.PROCESSING_TIME_REQUEST), minDate));
        }

        if (maxDate != null) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(editLicenseRoot.get(RequestEditLicense_.PROCESSING_TIME_REQUEST), maxDate));
        }

        requestEditLicenseCriteriaQuery.where(predicates.toArray(new Predicate[0]));

        Query<RequestEditLicense> queryEdit = (Query<RequestEditLicense>) entityManager.createQuery(requestEditLicenseCriteriaQuery);
        List<RequestEditLicense> editLicenses = queryEdit.getResultList();

        // Reset predicates để sử dụng cho truy vấn khác
        predicates.clear();

        // Query cho RequestRetrieveLicense
        CriteriaQuery<RequestRetrieveLicense> retrieveLicenseCriteriaQuery = criteriaBuilder.createQuery(RequestRetrieveLicense.class);
        Root<RequestRetrieveLicense> requestRetrieveLicenseRoot = retrieveLicenseCriteriaQuery.from(RequestRetrieveLicense.class);

        // Lọc theo documentId
        predicates.add(criteriaBuilder.equal(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.DOCUMENT).get(Document_.ID), documentId));

        // Lọc theo các tiêu chí khác
        if (documentName != null && !documentName.isEmpty()) {
            predicates.add(criteriaBuilder.equal(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.DOCUMENT).get(Document_.NAME), documentName));
        }

        if (documentCode != null && !documentCode.isEmpty()) {
            predicates.add(criteriaBuilder.equal(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.DOCUMENT).get(Document_.CODE), documentCode));
        }

        if (status != null) {
            predicates.add(criteriaBuilder.equal(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.STATUS), status));
        }

        if (requestType != null && !requestType.isEmpty()) {
            predicates.add(criteriaBuilder.like(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.ACTION), "%" + requestType + "%"));
        }

        if (minDate != null) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.PROCESSING_TIME_REQUEST), minDate));
        }

        if (maxDate != null) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(requestRetrieveLicenseRoot.get(RequestRetrieveLicense_.PROCESSING_TIME_REQUEST), maxDate));
        }

        retrieveLicenseCriteriaQuery.where(predicates.toArray(new Predicate[0]));

        Query<RequestRetrieveLicense> queryRetrieve = (Query<RequestRetrieveLicense>) entityManager.createQuery(retrieveLicenseCriteriaQuery);
        List<RequestRetrieveLicense> retrieveLicenses = queryRetrieve.getResultList();

        List<CombinedRequestDTO> combinedRequests = new ArrayList<>();

        // Filter và map data vào RequestEditLicense
        combinedRequests.addAll(editLicenses.stream().map(editLicense -> CombinedRequestDTO.builder().id(editLicense.getId()).action(editLicense.getAction())
            .type(RequestLiscenseEnum.EDIT).sttExecution(editLicense.getSttExecution())
            .requestUsername(editLicense.getRequestUser().getFullName())
            .processingTimeRequest(editLicense.getProcessingTimeRequest())
            .status(editLicense.getStatus().name()).documentName(editLicense.getDocument().getName())
            .reason(editLicense.getReason())
            .documentCode(editLicense.getDocument().getCode()).build()).collect(Collectors.toList()));

        // Filter và map data vào RequestRetrieveLicense
        combinedRequests.addAll(retrieveLicenses.stream().map(retrieveLicense -> CombinedRequestDTO.builder().id(retrieveLicense.getId())
            .action(retrieveLicense.getAction()).type(RequestLiscenseEnum.RETRIEVE).sttExecution(retrieveLicense.getSttExecution())
            .requestUsername(retrieveLicense.getRequestUser().getFullName())
            .processingTimeRequest(retrieveLicense.getProcessingTimeRequest())
            .status(retrieveLicense.getStatus().name())
            .documentName(retrieveLicense.getDocument().getName())
            .reason(retrieveLicense.getReason())
            .documentCode(retrieveLicense.getDocument().getCode()).build()).collect(Collectors.toList()));

        // Sort by processingTimeRequest
        combinedRequests.sort(Comparator.comparing(CombinedRequestDTO::getProcessingTimeRequest).reversed());

        // Pagination
        int start = (int) Math.min(pageable.getPageNumber() * pageable.getPageSize(), combinedRequests.size());
        int end = (int) Math.min((pageable.getPageNumber() + 1) * pageable.getPageSize(), combinedRequests.size());
        List<CombinedRequestDTO> pageContent = combinedRequests.subList(start, end);

        PageResponseMessage response = new PageResponseMessage(pageable.getPageNumber(), pageable.getPageSize(), (long) combinedRequests.size(), pageContent);

        return response;
    }


    @Transactional
    public RequestEditLicenseDTO requestEditFindById(UUID id) {
        logger.debug("Finding RequestEditLicenseDTO by ID: {}", id);
        RequestEditLicense requestEditLicense = requestEditLicenseRepository.findById(id).orElse(null);

        if (requestEditLicense == null) {
            return null;
        }

        RequestEditLicenseDTO dto = requestEditLicenseMapper.toDto(requestEditLicense);
        return dto;
    }

    @Transactional
    public RequestRetrieveLicenseDTO requestRetrieveFindById(UUID id) {
        logger.debug("Finding RequestRetrieveLicenseDTO by ID: {}", id);
        RequestRetrieveLicense requestRetrieveLicense = requestRetrieveLicenseRepository.findById(id).orElse(null);

        if (requestRetrieveLicense == null) {
            return null;
        }

        RequestRetrieveLicenseDTO dto = requestRetrieveLicenseMapper.toDto(requestRetrieveLicense);
        return dto;
    }

    @Transactional
    public PageResponseMessage pageEditHistoryByRequest(UUID id, Pageable page) {
        logger.debug("Fetching edit history for RequestEditLicense with id: {}", id);

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();

        CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        Root<EditLicenseProcessHistory> countRoot = countQuery.from(EditLicenseProcessHistory.class);

        Predicate condition = builder.equal(countRoot.get(EditLicenseProcessHistory_.REQUEST_EDIT_LICENSE).get(RequestEditLicense_.ID), id);
        Predicate excludeStep1 = builder.notEqual(countRoot.get(EditLicenseProcessHistory_.STT_STEP), 1);

        countQuery.where(builder.and(condition, excludeStep1));
        countQuery.select(builder.count(countRoot));

        Long totalRecords = entityManager.createQuery(countQuery).getSingleResult();

        CriteriaQuery<EditLicenseProcessHistory> query = builder.createQuery(EditLicenseProcessHistory.class);
        Root<EditLicenseProcessHistory> root = query.from(EditLicenseProcessHistory.class);

        query.where(builder.and(builder.equal(root.get(EditLicenseProcessHistory_.REQUEST_EDIT_LICENSE).get(RequestEditLicense_.ID), id),
            builder.notEqual(root.get(EditLicenseProcessHistory_.STT_STEP), 1)));

        query.orderBy(builder.desc(root.get(EditLicenseProcessHistory_.STT_STEP)));

        TypedQuery<EditLicenseProcessHistory> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) page.getOffset());
        typedQuery.setMaxResults(page.getPageSize());

        List<EditLicenseProcessHistory> resultList = typedQuery.getResultList();
        List<EditLicenseProcessHistoryDTO> data = resultList.stream()
            .map(editLicenseProcessHistoryMapper::toDto)
            .collect(Collectors.toList());

        PageResponseMessage response = new PageResponseMessage(page.getPageNumber(), page.getPageSize(), totalRecords, data);

        return response;
    }

    @Transactional
    public PageResponseMessage pageRetrieveHistoryByRequest(UUID id, Pageable page) {
        logger.debug("Fetching retrieve history for RequestRetrieveLicense with ID: {}", id);

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();

        CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
        Root<RetrieveLicenseProcessHistory> countRoot = countQuery.from(RetrieveLicenseProcessHistory.class);

        Predicate condition = builder.equal(countRoot.get(RetrieveLicenseProcessHistory_.REQUEST_RETRIEVE_LICENSE).get(RequestRetrieveLicense_.ID), id);
        Predicate excludeStep1 = builder.notEqual(countRoot.get(RetrieveLicenseProcessHistory_.STT_STEP), 1);

        countQuery.where(builder.and(condition, excludeStep1));
        countQuery.select(builder.count(countRoot));

        Long totalRecords = entityManager.createQuery(countQuery).getSingleResult();

        CriteriaQuery<RetrieveLicenseProcessHistory> query = builder.createQuery(RetrieveLicenseProcessHistory.class);
        Root<RetrieveLicenseProcessHistory> root = query.from(RetrieveLicenseProcessHistory.class);

        query.where(builder.and(builder.equal(root.get(RetrieveLicenseProcessHistory_.REQUEST_RETRIEVE_LICENSE).get(RequestRetrieveLicense_.ID), id),
            builder.notEqual(root.get(RetrieveLicenseProcessHistory_.STT_STEP), 1)));

        query.orderBy(builder.desc(root.get(RetrieveLicenseProcessHistory_.STT_STEP)));

        TypedQuery<RetrieveLicenseProcessHistory> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) page.getOffset());
        typedQuery.setMaxResults(page.getPageSize());

        List<RetrieveLicenseProcessHistory> resultList = typedQuery.getResultList();
        List<RetrieveLicenseProcessHistoryDTO> data = resultList.stream()
            .map(retrieveLicenseProcessHistoryMapper::toDto)
            .collect(Collectors.toList());

        PageResponseMessage response = new PageResponseMessage(page.getPageNumber(), page.getPageSize(), totalRecords, data);

        return response;
    }


}
