package vn.gov.moit.service.impl;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.UserDocumentShared;
import vn.gov.moit.repository.UserDocumentSharedRepository;
import vn.gov.moit.service.UserDocumentSharedService;
import vn.gov.moit.service.dto.UserDocumentSharedDTO;
import vn.gov.moit.service.mapper.UserDocumentSharedMapper;

/**
 * Service Implementation for managing {@link vn.gov.moit.domain.UserDocumentShared}.
 */
@Service
@Transactional
public class UserDocumentSharedServiceImpl implements UserDocumentSharedService {

    private final Logger log = LoggerFactory.getLogger(UserDocumentSharedServiceImpl.class);

    private final UserDocumentSharedRepository userDocumentSharedRepository;

    private final UserDocumentSharedMapper userDocumentSharedMapper;

    public UserDocumentSharedServiceImpl(
        UserDocumentSharedRepository userDocumentSharedRepository,
        UserDocumentSharedMapper userDocumentSharedMapper
    ) {
        this.userDocumentSharedRepository = userDocumentSharedRepository;
        this.userDocumentSharedMapper = userDocumentSharedMapper;
    }

    @Override
    public UserDocumentSharedDTO save(UserDocumentSharedDTO userDocumentSharedDTO) {
        log.debug("Request to save UserDocumentShared : {}", userDocumentSharedDTO);
        UserDocumentShared userDocumentShared = userDocumentSharedMapper.toEntity(userDocumentSharedDTO);
        userDocumentShared = userDocumentSharedRepository.save(userDocumentShared);
        return userDocumentSharedMapper.toDto(userDocumentShared);
    }

    @Override
    public UserDocumentSharedDTO update(UserDocumentSharedDTO userDocumentSharedDTO) {
        log.debug("Request to update UserDocumentShared : {}", userDocumentSharedDTO);
        UserDocumentShared userDocumentShared = userDocumentSharedMapper.toEntity(userDocumentSharedDTO);
        userDocumentShared = userDocumentSharedRepository.save(userDocumentShared);
        return userDocumentSharedMapper.toDto(userDocumentShared);
    }

    @Override
    public Optional<UserDocumentSharedDTO> partialUpdate(UserDocumentSharedDTO userDocumentSharedDTO) {
        log.debug("Request to partially update UserDocumentShared : {}", userDocumentSharedDTO);

        return userDocumentSharedRepository
            .findById(userDocumentSharedDTO.getId())
            .map(existingUserDocumentShared -> {
                userDocumentSharedMapper.partialUpdate(existingUserDocumentShared, userDocumentSharedDTO);

                return existingUserDocumentShared;
            })
            .map(userDocumentSharedRepository::save)
            .map(userDocumentSharedMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDocumentSharedDTO> findAll(Pageable pageable) {
        log.debug("Request to get all UserDocumentShareds");
        return userDocumentSharedRepository.findAll(pageable).map(userDocumentSharedMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDocumentSharedDTO> findOne(UUID id) {
        log.debug("Request to get UserDocumentShared : {}", id);
        return userDocumentSharedRepository.findById(id).map(userDocumentSharedMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        log.debug("Request to delete UserDocumentShared : {}", id);
        userDocumentSharedRepository.deleteById(id);
    }
}
