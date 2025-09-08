package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.UserDocumentSharedRepository;
import vn.gov.moit.service.custom.IUserDocumentSharedCustomService;
import vn.gov.moit.service.dto.UserDocumentSharedDTO;
import vn.gov.moit.service.mapper.UserDocumentSharedMapper;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j

@Service
public class UserDocumentSharedCustomServiceImpl implements IUserDocumentSharedCustomService {

    private final UserDocumentSharedRepository userDocumentSharedRepository;

    private final UserDocumentSharedMapper userDocumentSharedMapper;

    @Override
    @Transactional(readOnly = true)
    public List<UserDocumentSharedDTO> getAllByDocument(UUID documentId) {
        log.debug("getAllByDocument(documentId: {}) ", documentId);
        return this.userDocumentSharedMapper.toDto(this.userDocumentSharedRepository.findAllByDocument_Id(documentId));
    }
}
