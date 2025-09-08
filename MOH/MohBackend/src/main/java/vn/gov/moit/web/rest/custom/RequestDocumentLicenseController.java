package vn.gov.moit.web.rest.custom;

import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.constant.RequestLiscenseEnum;
import vn.gov.moit.service.custom.IRequestDocumentLicenseService;
import vn.gov.moit.service.dto.custom.request.RequestFinderDTO;
import vn.gov.moit.service.dto.RequestEditLicenseDTO;
import vn.gov.moit.service.dto.RequestRetrieveLicenseDTO;
import vn.gov.moit.service.dto.custom.request.RequestFilterDTO;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.UUID;

@RestController
@RequestMapping("/api/request-document-license")
@Slf4j
public class RequestDocumentLicenseController {

    private final IRequestDocumentLicenseService requestDocumentLicenseService;

    public RequestDocumentLicenseController(IRequestDocumentLicenseService requestDocumentLicenseService) {
        this.requestDocumentLicenseService = requestDocumentLicenseService;
    }

    @GetMapping("/find-approve-by/{documentId}")
    public ResponseEntity<IResponseMessage> findApprove(@PathVariable UUID documentId, @RequestParam RequestLiscenseEnum requestType) {
        log.debug("Finding approve with documentId: {}, requestType: {}", documentId, requestType);
        RequestFinderDTO result = requestDocumentLicenseService.finderDTO(documentId, requestType);

        if (result != null) {
            return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(result));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponseMessage.ItemNotFound());
        }
    }

    @PostMapping("/all-requests")
    public ResponseEntity<IResponseMessage> getAllRequestsByUser(
        @RequestBody RequestFilterDTO requestFilterDTO,
        @PageableDefault(page = 0, size = 20) Pageable pageable)
    {
        log.debug("Fetching all requests by user with filter: {}, pageable: {}", requestFilterDTO, pageable);
        return ResponseEntity.ok().body(requestDocumentLicenseService.findAllRequestsByUser(
            requestFilterDTO, pageable
        ));
    }

    @PostMapping("/all-requests-by-document/{documentId}")
    public ResponseEntity<IResponseMessage> getAllRequestsByDocument(
            @PathVariable UUID documentId,
            @RequestBody RequestFilterDTO requestFilterDTO,
            @PageableDefault(page = 0, size = 20) Pageable pageable)
    {
        log.debug("Fetching all requests by user with filter: {}, pageable: {}", requestFilterDTO, pageable);
        return ResponseEntity.ok().body(requestDocumentLicenseService.findAllRequestsByDocumentId(
                documentId, requestFilterDTO, pageable
        ));
    }

    @GetMapping("/find-by/{requestId}")
    public ResponseEntity<IResponseMessage> findByRequest(@PathVariable UUID requestId, @RequestParam RequestLiscenseEnum requestType) {
        log.debug("Finding approve with requestId: {}, requestType: {}", requestId, requestType);

        if (RequestLiscenseEnum.EDIT.equals(requestType)) {
            RequestEditLicenseDTO result = requestDocumentLicenseService.requestEditFindById(requestId);
            if (result != null) {
                return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(result));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponseMessage.ItemNotFound());
            }
        }

        if (RequestLiscenseEnum.RETRIEVE.equals(requestType)) {
            RequestRetrieveLicenseDTO result = requestDocumentLicenseService.requestRetrieveFindById(requestId);
            if (result != null) {
                return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(result));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponseMessage.ItemNotFound());
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponseMessage.ItemNotFound());
    }

    @GetMapping("/all-history/{requestId}")
    public ResponseEntity<IResponseMessage> findAllHistoryByRequest(
        @PathVariable UUID requestId,
        @RequestParam RequestLiscenseEnum requestType,
        @PageableDefault(page = 0, size = 20) Pageable pageable)
    {
        log.debug("Finding all history by request with requestId: {}, requestType: {}", requestId, requestType);

        if (RequestLiscenseEnum.EDIT.equals(requestType)) {
            return ResponseEntity.ok().body(requestDocumentLicenseService.pageEditHistoryByRequest(
                requestId, pageable
            ));
        }

        if (RequestLiscenseEnum.RETRIEVE.equals(requestType)) {
            return ResponseEntity.ok().body(requestDocumentLicenseService.pageRetrieveHistoryByRequest(
                requestId, pageable
            ));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponseMessage.ItemNotFound());
    }

}
