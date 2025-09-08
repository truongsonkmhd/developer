package vn.gov.moit.service.custom.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.RequestEditDoc;
import vn.gov.moit.repository.RequestEditDocRepository;
import vn.gov.moit.service.custom.IRequestEditDocCustomService;
import vn.gov.moit.service.custom.ws.impl.WebServiceImpl;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.RequestEditDocDTO;
import vn.gov.moit.service.dto.custom.request.ws.WsDocumentDto;
import vn.gov.moit.service.mapper.RequestEditDocMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class RequestEditDocCustomServiceImpl implements IRequestEditDocCustomService {

    RequestEditDocRepository requestEditDocRepository;
    RequestEditDocMapper requestEditDocMapper;

    @Override
    @Transactional(readOnly = true)
    public RequestEditDocDTO getLatestByDocumentId(UUID documentId) {
        log.debug("getLatestByDocument(documentId: {}): ", documentId);
        List<RequestEditDoc> requestEditDocList = this.requestEditDocRepository.findAllByDocument_Id(documentId);
        RequestEditDocDTO result = null;
        if(requestEditDocList != null && !requestEditDocList.isEmpty()){
            result = this.requestEditDocMapper.toDto(requestEditDocList.stream().sorted((e1, e2) -> e2.getReceiveTime().compareTo(e1.getReceiveTime())).collect(Collectors.toList()).get(0));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestEditDocDTO> getAllByDocumentId(UUID documentId) {
        log.debug("getAllByDocumentId(documentId: {}): ", documentId);
        return this.requestEditDocRepository.findAllByDocument_Id(documentId).stream()
            .sorted((e1, e2) -> e2.getReceiveTime().compareTo(e1.getReceiveTime()))
            .map(this.requestEditDocMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public String getFileBase64ByFileChangeIdAndReqEditDocId(UUID fileChangeId, UUID reqEditDocId) throws JsonProcessingException {
        log.debug("getFileBase64ByFileChangeIdAndReqEditDocId(fileChangeId: {}, reqEditDocId: {})", fileChangeId, reqEditDocId);
        RequestEditDoc requestEditDoc = this.requestEditDocRepository.findById(reqEditDocId)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        WsDocumentDto wsDocumentDto = WebServiceImpl.objectMapper.readValue(requestEditDoc.getDocDataEdit(), WsDocumentDto.class);
        DocumentAttachmentDTO documentAttachmentDTO = wsDocumentDto.getDocumentAttachmentLists().stream().filter(ele -> fileChangeId.equals(ele.getId())).findFirst()
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        return documentAttachmentDTO.getFileBase64Content();
    }


}
