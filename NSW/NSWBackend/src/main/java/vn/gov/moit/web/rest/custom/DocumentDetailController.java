package vn.gov.moit.web.rest.custom;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.groupdocs.conversion.internal.c.a.w.internal.UU;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.Status;
import vn.gov.moit.p07.Nsw07BackendService;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.StatusRepository;
import vn.gov.moit.service.custom.IDocumentDetailService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.custom.*;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.PageResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;
import vn.gov.moit.service.dto.custom.response.documentDetail.DocumentDetailDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/documents-detail")
public class DocumentDetailController {
    private final Nsw07BackendService nsw07BackendService;
    private final StatusRepository statusRepository;
    private final DocumentRepository documentRepository;
    private final IDocumentDetailService documentDetailService;

    @GetMapping("/{documentId}")
    public ResponseEntity<IResponseMessage> getDetailThuTuc(@RequestParam String documentTypeCode, @PathVariable UUID documentId) throws Throwable {
        log.debug("REST request to getDetailThuTuc(documentTypeCode: {}, documentId: {})", documentTypeCode, documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.LoadedSuccess(documentDetailService.getDetail(documentTypeCode, documentId)));
    }

    @PostMapping("/add-or-update")
    public ResponseEntity<IResponseMessage> addNewOrUpdate(@RequestParam String documentTypeCode, @RequestBody DocumentDetailDto documentDetailDto) throws JsonProcessingException, InstantiationException, IllegalAccessException {
        log.debug("REST request to add or update document : {}", documentTypeCode);
        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(documentDetailService.addOrUpdate(documentTypeCode, documentDetailDto)));
    }

    @PostMapping("/send-to-attp")
    public ResponseEntity<IResponseMessage> sendToATTP(@RequestBody DocumentDetailDto documentDetailDto, @RequestParam String documentTypeCode) throws JsonProcessingException, InstantiationException, IllegalAccessException {
        log.debug("REST request to send document: {}", documentTypeCode);
        DocumentDetailDto newDto = documentDetailService.addOrUpdate(documentTypeCode, documentDetailDto);

        Status status = new Status();
        if (newDto.getDocument().getStatus() == null) {
            status = statusRepository.findByCode("WAITING_FOR_APPROVE").orElseThrow();
        } else {
            status = statusRepository.findById(newDto.getDocument().getStatus().getId()).orElseThrow();
        }

        newDto.getDocument().setSignDate(Instant.now());
        ResponseDto response;
        if (newDto.getDetailData() instanceof Document04Dto) {
            response = nsw07BackendService.sendDocument04(newDto);
            if (Objects.equals(response.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction(), ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION)) {
                Document document = this.documentRepository.findById(newDto.getDocument().getId()).orElseThrow();
                if (document.getSignDate() == null) {
                    document.setSignDate(Instant.now());
                }
                //        Thanhqn: nếu trạng thái đang yêu cầu bổ sung, chuyển sang trạng thái tiệp nhận bổ sung
                if (status.getCode().equals(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name())) {
                    status = statusRepository.findByCode(ProcessActionDocEnum.AMENDED_PENDING_ACCEPTANCE.name()).orElseThrow(() -> new EntityNotFoundException("Trạng thái không tồn tại"));
                }

                document.setStatus(status);
                this.documentRepository.save(document);
                return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(true));
            }
        }
        if (newDto.getDetailData() instanceof Document01Dto) {
            response = nsw07BackendService.sendDocument01(newDto);
            if (Objects.equals(response.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction(), ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION)) {
                Document document = this.documentRepository.findById(newDto.getDocument().getId()).orElseThrow();
                if (document.getSignDate() == null) {
                    document.setSignDate(Instant.now());
                }
                //        Thanhqn: nếu trạng thái đang yêu cầu bổ sung, chuyển sang trạng thái tiệp nhận bổ sung
                if (status.getCode().equals(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name())) {
                    status = statusRepository.findByCode(ProcessActionDocEnum.AMENDED_PENDING_ACCEPTANCE.name()).orElseThrow(() -> new EntityNotFoundException("Trạng thái không tồn tại"));
                }

                document.setStatus(status);
                this.documentRepository.save(document);
                return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(true));
            }
        }
        if (newDto.getDetailData() instanceof Document03Dto) {
            response = nsw07BackendService.sendDocument03(newDto);
            if (Objects.equals(response.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction(), ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION)) {
                Document document = this.documentRepository.findById(newDto.getDocument().getId()).orElseThrow();
                if (document.getSignDate() == null) {
                    document.setSignDate(Instant.now());
                }
                //        Thanhqn: nếu trạng thái đang yêu cầu bổ sung, chuyển sang trạng thái tiệp nhận bổ sung
                if (status.getCode().equals(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name())) {
                    status = statusRepository.findByCode(ProcessActionDocEnum.AMENDED_PENDING_ACCEPTANCE.name()).orElseThrow(() -> new EntityNotFoundException("Trạng thái không tồn tại"));
                }

                document.setStatus(status);
                this.documentRepository.save(document);
                return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(true));
            }
        }
        if (newDto.getDetailData() instanceof Document09Dto) {
            response = nsw07BackendService.sendDocument09(newDto);
            if (Objects.equals(response.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction(), ServiceMessageConstant.MsgFunction.RESPONSE_SUCCESS_FUNCTION)) {
                Document document = this.documentRepository.findById(newDto.getDocument().getId()).orElseThrow();
                if (document.getSignDate() == null) {
                    document.setSignDate(Instant.now());
                }
                //        Thanhqn: nếu trạng thái đang yêu cầu bổ sung, chuyển sang trạng thái tiệp nhận bổ sung
                if (status.getCode().equals(ProcessActionDocEnum.REQUEST_EDIT_NSW_DOC.name())) {
                    status = statusRepository.findByCode(ProcessActionDocEnum.AMENDED_PENDING_ACCEPTANCE.name()).orElseThrow(() -> new EntityNotFoundException("Trạng thái không tồn tại"));
                }

                document.setStatus(status);
                this.documentRepository.save(document);
                return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(true));
            }
        }
        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(false));
    }

    @PostMapping("/search")
    public ResponseEntity<?> searchThuTuc(@RequestBody DocumentProcessorDto documentProcessorDto, @RequestParam(required = false) Instant receiveDate, @RequestParam(required = false) Instant receiveDateEnd, Pageable pageable) {
        PageResponseMessage result = documentDetailService.searchDocument(documentProcessorDto, receiveDate, receiveDateEnd, pageable);
        log.debug("REST request to search document have total elements: {}", result.getTotalRecord());
        return ResponseEntity.ok().body(result);
    }

    @GetMapping("/search/normal")
    public ResponseEntity<?> searchThuTucNormal(@RequestParam(required = false) String keyword, Pageable pageable) {
        PageResponseMessage result = documentDetailService.searchDocumentNormal(keyword, pageable);
        log.debug("REST request to search document normal have total elements: {}", result.getTotalRecord());
        return ResponseEntity.ok().body(result);
    }

    @PostMapping("/{originalId}/duplicate")
    public ResponseEntity<IResponseMessage> duplicateDocument(@PathVariable UUID originalId) {
        log.debug("REST request duplicate document : {}", originalId);
        return ResponseEntity.ok().body(SuccessResponseMessage.CreatedSuccess(documentDetailService.duplicateDocument(originalId)));
    }

    @PostMapping("/delete/{documentId}")
    public ResponseEntity<IResponseMessage> deleteDocument(@PathVariable UUID documentId) {
        log.debug("REST request delete document : {}", documentId);
        return ResponseEntity.ok().body(SuccessResponseMessage.DeletedSuccess(documentDetailService.deleteDocument(documentId)));
    }
}
