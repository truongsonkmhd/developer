package vn.gov.moit.service.custom.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.DocumentSupplementReq;
import vn.gov.moit.repository.DocumentSupplementReqRepository;
import vn.gov.moit.service.custom.IDocumentSupplementReqService;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.DocumentResultDto;
import vn.gov.moit.service.dto.DocumentSupplementReqDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.mapper.DocumentResultMapper;
import vn.gov.moit.service.mapper.DocumentSupplementReqMapper;
import vn.gov.moit.util.fileServer.FileServerUtil;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentSupplementReqServiceImpl implements IDocumentSupplementReqService {
    private final FileServerUtil fileServerUtil;
    private final DocumentSupplementReqRepository supplementReqRepository;
    private final DocumentSupplementReqMapper documentSupplementReqMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentSupplementReqDto> getDocResults(UUID documentId) {
        List<DocumentSupplementReq> documentSupplementReqs = supplementReqRepository.results(documentId);
        return documentSupplementReqMapper.toDto(documentSupplementReqs);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentAttachmentDTO getBase64(UUID idFileServer) {
        try {
            String base64File = getBase64File(idFileServer);
            DocumentAttachmentDTO result = new DocumentAttachmentDTO();
            result.setFileBase64Content(base64File);
            return result;
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto downloadFileResult(UUID id) {
        DocumentSupplementReq supplementReq = supplementReqRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        ByteArrayResource byteArrayResource = getByteArray(supplementReq.getIdInFileServer());
        return FileCustomDto.builder()
            .fileName(supplementReq.getFileName())
            .bytes(byteArrayResource.getByteArray())
            .build();
    }

    private String getBase64File(UUID idFileServer) {
        return fileServerUtil.base64File(idFileServer);
    }

    private ByteArrayResource getByteArray(UUID idFileServer) {
        return fileServerUtil.ByteArrayResourceById(idFileServer);
    }
}
