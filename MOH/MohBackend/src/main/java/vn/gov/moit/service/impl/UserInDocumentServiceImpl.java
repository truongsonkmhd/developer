package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.UserInDocument;
import vn.gov.moit.repository.UserInDocumentRepository;
import vn.gov.moit.service.UserInDocumentService;
import vn.gov.moit.service.dto.UserInDocumentDTO;
import vn.gov.moit.service.mapper.UserInDocumentMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.UserInDocument}.
 */
@Service
@Transactional
public class UserInDocumentServiceImpl implements UserInDocumentService {

    private final Logger log = LoggerFactory.getLogger(UserInDocumentServiceImpl.class);

    private final UserInDocumentRepository userInDocumentRepository;

    private final UserInDocumentMapper userInDocumentMapper;

    public UserInDocumentServiceImpl(UserInDocumentRepository userInDocumentRepository, UserInDocumentMapper userInDocumentMapper) {
        this.userInDocumentRepository = userInDocumentRepository;
        this.userInDocumentMapper = userInDocumentMapper;
    }

    @Override
    public UserInDocumentDTO save(UserInDocumentDTO userInDocumentDTO) {
        log.debug("Request to save UserInDocument : {}", userInDocumentDTO);
        UserInDocument userInDocument = userInDocumentMapper.toEntity(userInDocumentDTO);
        userInDocument = userInDocumentRepository.save(userInDocument);
        return userInDocumentMapper.toDto(userInDocument);
    }

    @Override
    public UserInDocumentDTO update(UserInDocumentDTO userInDocumentDTO) {
        log.debug("Request to update UserInDocument : {}", userInDocumentDTO);
        UserInDocument userInDocument = userInDocumentMapper.toEntity(userInDocumentDTO);
        userInDocument = userInDocumentRepository.save(userInDocument);
        return userInDocumentMapper.toDto(userInDocument);
    }

    @Override
    public Optional<UserInDocumentDTO> partialUpdate(UserInDocumentDTO userInDocumentDTO) {
        log.debug("Request to partially update UserInDocument : {}", userInDocumentDTO);

        return userInDocumentRepository
            .findById(userInDocumentDTO.getId())
            .map(existingUserInDocument -> {
                userInDocumentMapper.partialUpdate(existingUserInDocument, userInDocumentDTO);

                return existingUserInDocument;
            })
            .map(userInDocumentRepository::save)
            .map(userInDocumentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserInDocumentDTO> findAll(Pageable pageable) {
        log.debug("Request to get all UserInDocuments");
        return userInDocumentRepository.findAll(pageable).map(userInDocumentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserInDocumentDTO> findOne(UUID id) {
        log.debug("Request to get UserInDocument : {}", id);
        return userInDocumentRepository.findById(id).map(userInDocumentMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete UserInDocument : {}", id);
        userInDocumentRepository.deleteById(id);
    }
}
