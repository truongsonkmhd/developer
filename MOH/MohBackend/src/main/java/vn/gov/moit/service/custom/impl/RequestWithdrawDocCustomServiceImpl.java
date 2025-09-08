package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.RequestWithdrawDoc;
import vn.gov.moit.repository.RequestWithdrawDocRepository;
import vn.gov.moit.service.custom.IRequestWithdrawDocCustomService;
import vn.gov.moit.service.dto.RequestWithdrawDocDTO;
import vn.gov.moit.service.mapper.RequestWithdrawDocMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class RequestWithdrawDocCustomServiceImpl implements IRequestWithdrawDocCustomService {

    RequestWithdrawDocRepository requestWithdrawDocRepository;
    RequestWithdrawDocMapper requestWithdrawDocMapper;


    @Override
    @Transactional(readOnly = true)
    public RequestWithdrawDocDTO getLatestByDocumentId(UUID documentId) {
        log.debug("getLatestByDocumentId(documentId: {}): ", documentId);
        List<RequestWithdrawDoc> requestWithdrawDocList = this.requestWithdrawDocRepository.findAllByDocument_Id(documentId);
        RequestWithdrawDocDTO result = null;
        if(requestWithdrawDocList != null && !requestWithdrawDocList.isEmpty()){
            result = this.requestWithdrawDocMapper.toDto(requestWithdrawDocList.stream().sorted((e1,e2) -> e2.getReceiveTime().compareTo(e1.getReceiveTime())).toList().get(0));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestWithdrawDocDTO> getAllByDocumentId(UUID documentId) {
        log.debug("getAllByDocumentId(documentId: {}): ", documentId);
        return this.requestWithdrawDocMapper.toDto(this.requestWithdrawDocRepository.findAllByDocument_Id(documentId)
            .stream().sorted((e1, e2) -> e2.getReceiveTime().compareTo(e1.getReceiveTime()))
            .collect(Collectors.toList()));
    }
}
